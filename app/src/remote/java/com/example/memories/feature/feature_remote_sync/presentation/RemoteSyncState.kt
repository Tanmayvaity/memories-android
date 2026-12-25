package com.example.memories.feature.feature_remote_sync.presentation

import com.example.memories.core.domain.model.LocalRetention
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability

data class RemoteSyncState(
    val authMode: AuthMode = AuthMode.LOGIN,
    val userState: UiState<RemoteUserData>? = null,
    val isRestoringSession: Boolean = false,
    val localRetention: LocalRetention = LocalRetention.Default,
    val syncOverCellular: Boolean = false,
    val syncHiddenMemories: Boolean = false,
    val supportsUsernames: Boolean = false,
    val isProfileLoaded: Boolean = false,
    val usernameAvailability: UsernameAvailability = UsernameAvailability.Idle,
    val isSavingUsername: Boolean = false,
) {
    val isSignedIn: Boolean
        get() = userState is UiState.Success

    val isAuthLoading: Boolean
        get() = userState is UiState.Loading

    val canSetUsername: Boolean
        get() = supportsUsernames && isProfileLoaded &&
                (userState as? UiState.Success)?.data?.username == null
}
