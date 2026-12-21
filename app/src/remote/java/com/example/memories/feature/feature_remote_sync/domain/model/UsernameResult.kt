package com.example.memories.feature.feature_remote_sync.domain.model

/** Outcome of claiming a handle. */
sealed interface UsernameResult {
    data class Success(val displayName: String?) : UsernameResult
    /** Another account already holds this handle. */
    data object Taken : UsernameResult
    /** The handle breaks [UsernameValidator]'s rules. */
    data object Invalid : UsernameResult
    data object NoNetwork : UsernameResult
    data class Unknown(val cause: Throwable) : UsernameResult
}
