package com.example.memories.feature.feature_firebase.data


import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.model.SignUpResult
import com.example.memories.feature.feature_firebase.domain.model.UsernameResult
import com.example.memories.feature.feature_firebase.domain.model.UsernameValidator
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FirebaseManager {
    private val auth: FirebaseAuth = Firebase.auth
    private val db: FirebaseFirestore = Firebase.firestore

    val isUserLoggedIn: Boolean
        get() = auth.currentUser != null

    fun getCurrentUser(): FirebaseUserData? = auth.currentUser?.toUserData()

    fun signOut() {
        auth.signOut()
    }

    /** Mirrors the display name onto the Auth profile; an empty [displayName] removes it. */
    suspend fun updateDisplayName(displayName: String) {
        val user = auth.currentUser ?: throw IllegalStateException("No signed-in user to rename")
        user.updateProfile(
            userProfileChangeRequest { this.displayName = displayName.takeIf { it.isNotEmpty() } }
        ).await()
    }

    /** Reads `users/{uid}` (email filled from Auth); null when the document doesn't exist yet. Throws on failure. */
    suspend fun getProfile(uid: String): FirebaseUserData? {
        val doc = db.collection(USERS).document(uid).get().await()
        if (!doc.exists()) return null
        return FirebaseUserData(
            uid = uid,
            email = auth.currentUser?.takeIf { it.uid == uid }?.email,
            displayName = doc.getString(FIELD_DISPLAY_NAME),
            username = doc.getString(FIELD_USERNAME),
        )
    }

    /** A hint only: [claimUsername] is what actually guarantees uniqueness. Throws on failure. */
    suspend fun isUsernameAvailable(username: String, uid: String): Boolean {
        val claim = db.collection(USERNAMES).document(username).get().await()
        return !claim.exists() || claim.getString(FIELD_UID) == uid
    }

    /**
     * Claims [username] for [uid] in one transaction: creates `usernames/{username}`, frees the
     * previous handle on a rename, and merges the handle (and [displayName], when given) into
     * `users/{uid}`. Fails with [UsernameResult.Taken] if another account holds the handle.
     */
    suspend fun claimUsername(uid: String, username: String, displayName: String?): UsernameResult {
        if (!UsernameValidator.isValid(username)) return UsernameResult.Invalid
        val claimRef = db.collection(USERNAMES).document(username)
        val userRef = db.collection(USERS).document(uid)

        return try {
            val storedDisplayName = db.runTransaction { transaction ->
                // Firestore needs every read before the first write.
                val claim = transaction.get(claimRef)
                val user = transaction.get(userRef)
                if (claim.exists() && claim.getString(FIELD_UID) != uid) throw UsernameTakenException()

                // All writes below commit together or not at all, so the previous handle is only
                // freed when the new one is actually claimed.
                transaction.set(claimRef, mapOf(FIELD_UID to uid))
                val previous = user.getString(FIELD_USERNAME)
                if (previous != null && previous != username) {
                    transaction.delete(db.collection(USERNAMES).document(previous))
                }
                val data = buildMap {
                    put(FIELD_USERNAME, username)
                    displayName?.let { put(FIELD_DISPLAY_NAME, it) }
                    put(FIELD_UPDATED_AT, FieldValue.serverTimestamp())
                    if (!user.exists()) put(FIELD_CREATED_AT, FieldValue.serverTimestamp())
                }
                transaction.set(userRef, data, SetOptions.merge())
                displayName ?: user.getString(FIELD_DISPLAY_NAME)
            }.await()
            UsernameResult.Success(storedDisplayName)
        } catch (e: UsernameTakenException) {
            UsernameResult.Taken
        } catch (e: FirebaseFirestoreException) {
            // The transaction rethrows our exception wrapped as ABORTED on some SDK paths.
            when {
                e.cause is UsernameTakenException -> UsernameResult.Taken
                e.code == FirebaseFirestoreException.Code.UNAVAILABLE -> UsernameResult.NoNetwork
                else -> UsernameResult.Unknown(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.cause is UsernameTakenException) UsernameResult.Taken else UsernameResult.Unknown(e)
        }
    }

    suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): SignUpResult {
        val normalizedEmail = email.trim()
        if (normalizedEmail.isBlank()) return SignUpResult.InvalidEmail
        if (password.isBlank()) return SignUpResult.WeakPassword

        return try {
            val result = auth.createUserWithEmailAndPassword(normalizedEmail, password).await()
            val user = result.user
            if (user == null) {
                SignUpResult.Unknown(IllegalStateException("Firebase returned no user after sign-up"))
            } else {
                SignUpResult.Success(user)
            }
        } catch (e: FirebaseAuthUserCollisionException) {
            SignUpResult.EmailAlreadyInUse
        } catch (e: FirebaseAuthWeakPasswordException) {
            SignUpResult.WeakPassword
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            SignUpResult.InvalidEmail
        } catch (e: FirebaseTooManyRequestsException) {
            SignUpResult.TooManyRequests
        } catch (e: FirebaseNetworkException) {
            SignUpResult.NoNetwork
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SignUpResult.Unknown(e)
        }
    }

    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): SignUpResult {
        val normalizedEmail = email.trim()
        if (normalizedEmail.isBlank()) return SignUpResult.InvalidEmail
        if (password.isBlank()) return SignUpResult.InvalidCredentials

        return try {
            val result = auth.signInWithEmailAndPassword(normalizedEmail, password).await()
            val user = result.user
            if (user == null) {
                SignUpResult.Unknown(IllegalStateException("Firebase returned no user after sign-in"))
            } else {
                SignUpResult.Success(user)
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            // Disabled account, or (with email-enumeration protection off) no such account.
            if (e.errorCode == "ERROR_USER_DISABLED") SignUpResult.AccountDisabled
            else SignUpResult.InvalidCredentials
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            // Badly formatted email, or wrong password / unknown account (ERROR_INVALID_CREDENTIAL).
            if (e.errorCode == "ERROR_INVALID_EMAIL") SignUpResult.InvalidEmail
            else SignUpResult.InvalidCredentials
        } catch (e: FirebaseTooManyRequestsException) {
            SignUpResult.TooManyRequests
        } catch (e: FirebaseNetworkException) {
            SignUpResult.NoNetwork
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SignUpResult.Unknown(e)
        }
    }

    private class UsernameTakenException : Exception("Username already taken")

    private fun FirebaseUser.toUserData(): FirebaseUserData {
        return FirebaseUserData(
            uid = uid,
            email = email,
            displayName = displayName,
        )
    }

    companion object {
        private const val USERS = "users"
        private const val USERNAMES = "usernames"
        private const val FIELD_UID = "uid"
        private const val FIELD_USERNAME = "username"
        private const val FIELD_DISPLAY_NAME = "displayName"
        private const val FIELD_CREATED_AT = "createdAt"
        private const val FIELD_UPDATED_AT = "updatedAt"
    }
}
