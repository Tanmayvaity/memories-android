package com.example.memories.feature.feature_remote_sync.data

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

/** Placeholder until the Spring Boot API is wired in: nobody is signed in and every call fails cleanly. */
class SpringBootSyncRepositoryImpl : RemoteSyncRepository {
    override val isUserLoggedIn: Boolean = false

    override fun getCurrentUser(): RemoteUserData? = null

    override fun signOut() = Unit

    override suspend fun updateDisplayName(displayName: String) = throw notConnected()

    override suspend fun getProfile(uid: String): RemoteUserData? = throw notConnected()

    override suspend fun isUsernameAvailable(username: String, uid: String): Boolean =
        throw notConnected()

    override suspend fun claimUsername(
        uid: String,
        username: String,
        displayName: String?,
    ): UsernameResult = UsernameResult.Unknown(notConnected())

    override suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult = AuthResult.Unknown(notConnected())

    override suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult = AuthResult.Unknown(notConnected())

    private fun notConnected() =
        UnsupportedOperationException("The Spring Boot backend isn't connected yet")
}
