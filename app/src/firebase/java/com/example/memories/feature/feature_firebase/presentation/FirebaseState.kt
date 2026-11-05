package com.example.memories.feature.feature_firebase.presentation

import com.example.memories.core.domain.model.LocalRetention
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.model.UsernameAvailability

data class FirebaseState(
    val authMode: AuthMode = AuthMode.LOGIN,
    val userState: UiState<FirebaseUserData>? = null,
    val localRetention: LocalRetention = LocalRetention.Default,
    val syncOverCellular: Boolean = false,
    val syncHiddenMemories: Boolean = false,
    // True once users/{uid} was read successfully (even if it didn't exist), so a failed read
    // isn't mistaken for "no username".
    val isProfileLoaded: Boolean = false,
    val usernameAvailability: UsernameAvailability = UsernameAvailability.Idle,
    val isSavingUsername: Boolean = false,
) {
    val isSignedIn: Boolean
        get() = userState is UiState.Success

    val isAuthLoading: Boolean
        get() = userState is UiState.Loading
}
