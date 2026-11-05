package com.example.memories.feature.feature_firebase.domain.repository

import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.model.SignUpResult
import com.example.memories.feature.feature_firebase.domain.model.UsernameResult

interface RemoteSyncRepository {
    val isUserLoggedIn: Boolean

    fun getCurrentUser(): FirebaseUserData?

    fun signOut()

    suspend fun updateDisplayName(displayName: String)

    suspend fun getProfile(uid: String): FirebaseUserData?

    suspend fun isUsernameAvailable(username: String, uid: String): Boolean

    suspend fun claimUsername(uid: String, username: String, displayName: String?): UsernameResult

    suspend fun createUserWithEmailAndPassword(
        email: String,
        password: String,
    ): SignUpResult

    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String,
    ): SignUpResult
}