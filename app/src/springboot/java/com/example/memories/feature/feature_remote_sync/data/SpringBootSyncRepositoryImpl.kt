package com.example.memories.feature.feature_remote_sync.data

import android.util.Log
import com.example.memories.feature.feature_remote_sync.data.data_source.SessionDatastore
import com.example.memories.feature.feature_remote_sync.data.remote.ApiError
import com.example.memories.feature.feature_remote_sync.data.remote.AuthService
import com.example.memories.feature.feature_remote_sync.data.remote.RegisterRequest
import com.example.memories.feature.feature_remote_sync.data.remote.UpdateUserRequest
import com.example.memories.feature.feature_remote_sync.data.remote.UserResponse
import com.example.memories.feature.feature_remote_sync.data.remote.basicCredentials
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection

class SpringBootSyncRepositoryImpl(
    private val authService: AuthService,
    private val sessionDatastore: SessionDatastore,
    private val externalScope: CoroutineScope,
) : RemoteSyncRepository {

    override val supportsUsernames: Boolean = true

    override suspend fun isUserLoggedIn(): Boolean = getCurrentUser() != null

    override suspend fun getCurrentUser(): RemoteUserData? = sessionDatastore.session.first()?.user

    override suspend fun signOut() {
        sessionDatastore.clear()
        // In its own scope: the server keeps no session, so nobody has to wait for this call.
        externalScope.launch {
            try {
                authService.logout()
            } catch (e: IOException) {
                Log.w(TAG, "logout call failed", e)
            } catch (e: HttpException) {
                Log.w(TAG, "logout call failed", e)
            }
        }
    }

    override suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult {
        val normalizedEmail = email.trim()
        if (normalizedEmail.isBlank()) return AuthResult.InvalidEmail
        if (password.isBlank()) return AuthResult.WeakPassword
        return authenticate(password) { authService.register(RegisterRequest(normalizedEmail, password)) }
    }

    override suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult {
        val normalizedEmail = email.trim()
        if (normalizedEmail.isBlank()) return AuthResult.InvalidEmail
        if (password.isBlank()) return AuthResult.InvalidCredentials
        return authenticate(password) {
            authService.login(basicCredentials(normalizedEmail, password))
        }
    }

    override suspend fun getProfile(uid: String): RemoteUserData? =
        saveProfile(authService.getUser()).takeIf { it.uid == uid }

    override suspend fun updateDisplayName(displayName: String) {
        // getProfile and claimUsername already saved the name when the use cases repeat it here.
        if (displayName == getCurrentUser()?.displayName) return
        saveProfile(authService.updateUser(UpdateUserRequest(displayName = displayName)))
    }

    override suspend fun isUsernameAvailable(username: String, uid: String): Boolean =
        authService.checkUsername(username).available

    override suspend fun claimUsername(
        uid: String,
        username: String,
        displayName: String?,
    ): UsernameResult = try {
        val user = saveProfile(authService.updateUser(UpdateUserRequest(username, displayName)))
        UsernameResult.Success(user.displayName)
    } catch (e: HttpException) {
        when (e.code()) {
            HttpURLConnection.HTTP_CONFLICT -> UsernameResult.Taken
            HttpURLConnection.HTTP_BAD_REQUEST -> UsernameResult.Invalid
            else -> UsernameResult.Unknown(e)
        }
    } catch (e: IOException) {
        Log.w(TAG, "can't reach the backend", e)
        UsernameResult.NoNetwork
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        UsernameResult.Unknown(e)
    }

    private suspend fun saveProfile(response: UserResponse): RemoteUserData =
        response.toUserData().also { sessionDatastore.updateProfile(it) }

    private suspend fun authenticate(
        password: String,
        request: suspend () -> UserResponse,
    ): AuthResult {
        val user = try {
            request().toUserData()
        } catch (e: HttpException) {
            return e.toAuthResult()
        } catch (e: IOException) {
            Log.w(TAG, "can't reach the backend", e)
            return AuthResult.NoNetwork
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return AuthResult.Unknown(e)
        }
        return try {
            sessionDatastore.save(user, password)
            AuthResult.Success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Unknown(e)
        }
    }

    private fun HttpException.toAuthResult(): AuthResult {
        val error = runCatching {
            Gson().fromJson(response()?.errorBody()?.string(), ApiError::class.java)
        }.getOrNull()
        val fieldErrors: Map<String, String> = error?.fieldErrors.orEmpty()
        return when {
            code() == HttpURLConnection.HTTP_UNAUTHORIZED -> AuthResult.InvalidCredentials
            code() == HttpURLConnection.HTTP_CONFLICT -> AuthResult.EmailAlreadyInUse
            fieldErrors.containsKey("email") -> AuthResult.InvalidEmail
            else -> AuthResult.Unknown(
                Exception(fieldErrors["password"] ?: error?.message, this)
            )
        }
    }

    private companion object {
        const val TAG = "SpringBootSyncRepository"
    }
}
