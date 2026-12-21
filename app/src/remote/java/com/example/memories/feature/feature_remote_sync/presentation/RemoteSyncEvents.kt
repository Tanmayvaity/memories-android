package com.example.memories.feature.feature_remote_sync.presentation

import com.example.memories.core.domain.model.LocalRetention

sealed interface RemoteSyncEvents {
    data class SignInEvent(val email: String, val password: String) : RemoteSyncEvents
    data class CreateUserEvent(val email: String, val password: String) : RemoteSyncEvents
    data object LogoutEvent : RemoteSyncEvents
    data class AuthModeChanged(val mode: AuthMode) : RemoteSyncEvents
    data class LocalRetentionChanged(val retention: LocalRetention) : RemoteSyncEvents
    data class SyncOverCellularChanged(val enabled: Boolean) : RemoteSyncEvents
    data class SyncHiddenMemoriesChanged(val enabled: Boolean) : RemoteSyncEvents
    data class UsernameChanged(val username: String) : RemoteSyncEvents
    data class UsernameSubmitted(val username: String, val displayName: String) : RemoteSyncEvents
}
