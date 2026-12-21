package com.example.memories.feature.feature_remote_sync.domain.model

/**
 * The signed-in user, whichever backend the flavor uses. [username] (the unique handle) is null
 * until the profile is loaded, or if the user hasn't picked one.
 */
data class RemoteUserData(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val username: String? = null,
)
