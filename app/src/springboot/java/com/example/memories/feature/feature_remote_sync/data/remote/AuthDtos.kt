package com.example.memories.feature.feature_remote_sync.data.remote

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData

data class RegisterRequest(
    val email: String,
    val password: String,
)

/** A null field is left out of the JSON, and the backend keeps its current value. */
data class UpdateUserRequest(
    val username: String? = null,
    val displayName: String? = null,
)

data class UsernameAvailabilityResponse(
    val available: Boolean,
)

data class UserResponse(
    val id: String,
    val email: String,
    val username: String?,
    val displayName: String?,
) {
    fun toUserData() = RemoteUserData(
        uid = id,
        email = email,
        displayName = displayName,
        username = username,
    )
}

/** The body of every error response from the backend. */
data class ApiError(
    val message: String?,
    /** What was wrong with each rejected request field, by field name; empty otherwise. */
    val fieldErrors: Map<String, String>?,
)
