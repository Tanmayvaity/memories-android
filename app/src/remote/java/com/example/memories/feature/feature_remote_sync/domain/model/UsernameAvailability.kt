package com.example.memories.feature.feature_remote_sync.domain.model

/** Live hint while the user types a handle. Only the claim transaction is authoritative. */
sealed interface UsernameAvailability {
    data object Idle : UsernameAvailability
    data object Checking : UsernameAvailability
    data object Available : UsernameAvailability
    data object Taken : UsernameAvailability
    data class Invalid(val reason: String) : UsernameAvailability
    /** The check itself failed (e.g. offline); Save stays disabled. */
    data object Error : UsernameAvailability
}
