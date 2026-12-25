package com.example.memories.feature.feature_remote_sync.data

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

class FirebaseSyncRepositoryImpl(
    private val firebaseManager: FirebaseManager
) : RemoteSyncRepository {
    override val supportsUsernames: Boolean = true

    override suspend fun isUserLoggedIn(): Boolean = firebaseManager.isUserLoggedIn

    override suspend fun getCurrentUser(): RemoteUserData? = firebaseManager.getCurrentUser()

    override suspend fun signOut() {
        firebaseManager.signOut()
    }

    override suspend fun updateDisplayName(displayName: String) {
        firebaseManager.updateDisplayName(displayName)
    }

    override suspend fun getProfile(uid: String): RemoteUserData? = firebaseManager.getProfile(uid)

    override suspend fun isUsernameAvailable(username: String, uid: String): Boolean =
        firebaseManager.isUsernameAvailable(username, uid)

    override suspend fun claimUsername(
        uid: String,
        username: String,
        displayName: String?,
    ): UsernameResult = firebaseManager.claimUsername(uid, username, displayName)

    override suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult {
        return firebaseManager.createUserWithEmailAndPassword(email, password)
    }

    override suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult {
        return firebaseManager.signInWithEmailAndPassword(email, password)
    }
}