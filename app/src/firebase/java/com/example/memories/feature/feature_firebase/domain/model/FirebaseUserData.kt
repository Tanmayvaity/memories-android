package com.example.memories.feature.feature_firebase.domain.model

/**
 * The signed-in user. [uid], [email] and [displayName] come from Firebase Auth; [username] (the
 * unique handle) comes from the Firestore `users/{uid}` document and is null until it's loaded or
 * if the user hasn't picked one. [displayName] is reconciled with Firestore when that loads.
 */
data class FirebaseUserData(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val username: String? = null,
)
