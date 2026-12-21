package com.example.memories.feature.feature_remote_sync.domain.repository

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult

interface RemoteSyncRepository {
    val isUserLoggedIn: Boolean

    fun getCurrentUser(): RemoteUserData?

    fun signOut()

    suspend fun updateDisplayName(displayName: String)

    suspend fun getProfile(uid: String): RemoteUserData?

    suspend fun isUsernameAvailable(username: String, uid: String): Boolean

    suspend fun claimUsername(uid: String, username: String, displayName: String?): UsernameResult

    suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult

    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): AuthResult
}