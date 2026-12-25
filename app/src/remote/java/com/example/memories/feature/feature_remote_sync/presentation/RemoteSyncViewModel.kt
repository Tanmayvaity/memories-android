package com.example.memories.feature.feature_remote_sync.presentation

import kotlinx.coroutines.flow.combine
import com.example.memories.core.domain.repository.AppSettingRepository
import kotlinx.coroutines.flow.launchIn
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.model.Result
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.usecase.RemoteSyncUseCaseWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameValidator
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class RemoteSyncViewModel @Inject constructor(
    private val remoteSyncUseCases: RemoteSyncUseCaseWrapper,
    private val appSettingRepository: AppSettingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        RemoteSyncState(
            isRestoringSession = true,
            supportsUsernames = remoteSyncUseCases.supportsUsernamesUseCase(),
        )
    )
    val state = _state.asStateFlow()

    private val _oneTimeUiEvents = Channel<RemoteSyncUiEvent>()
    val oneTimeUiEvents = _oneTimeUiEvents.receiveAsFlow()

    private val usernameQuery = MutableStateFlow("")

    init {
        restoreSession()
        viewModelScope.launch {
            usernameQuery.collectLatest(::checkUsernameAvailability)
        }
        combine(
            appSettingRepository.localRetention,
            appSettingRepository.syncOverCellular,
            appSettingRepository.syncHiddenMemories,
        ) { retention, overCellular, hiddenMemories ->
            _state.update {
                it.copy(
                    localRetention = retention,
                    syncOverCellular = overCellular,
                    syncHiddenMemories = hiddenMemories,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: RemoteSyncEvents) {
        when (event) {
            is RemoteSyncEvents.SignInEvent -> signIn(event.email, event.password)
            is RemoteSyncEvents.CreateUserEvent -> createUser(event.email, event.password)
            RemoteSyncEvents.LogoutEvent -> logout()
            is RemoteSyncEvents.AuthModeChanged -> {
                _state.update { it.copy(authMode = event.mode) }
            }
            is RemoteSyncEvents.LocalRetentionChanged -> viewModelScope.launch {
                remoteSyncUseCases.setLocalRetentionUseCase(event.retention)
            }
            is RemoteSyncEvents.SyncOverCellularChanged -> viewModelScope.launch {
                remoteSyncUseCases.setSyncOverCellularUseCase(event.enabled)
            }
            is RemoteSyncEvents.SyncHiddenMemoriesChanged -> viewModelScope.launch {
                remoteSyncUseCases.setSyncHiddenMemoriesUseCase(event.enabled)
            }
            is RemoteSyncEvents.UsernameChanged -> usernameQuery.value = event.username
            is RemoteSyncEvents.UsernameSubmitted -> claimUsername(event.username, event.displayName)
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val currentUser = remoteSyncUseCases.getCurrentUserUseCase()
            _state.update {
                it.copy(
                    userState = currentUser?.let { user -> UiState.Success(user) },
                    isRestoringSession = false,
                )
            }
            // Not prompting here: the sheet is offered after sign-in / sign-up, not on every visit.
            currentUser?.let { loadProfile(it.uid, it.displayName) }
        }

    }

    private fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(userState = UiState.Loading) }
            when (val result = remoteSyncUseCases.signInWithEmailAndPasswordUseCase(email, password)) {
                is AuthResult.Success -> {
                    when (val update = remoteSyncUseCases.updateCurrentUserUseCase(result.user.uid)) {
                        is Result.Success -> Log.d(TAG, "current user set to ${result.user.uid}; local memories, media and tags claimed")
                        is Result.Error -> Log.e(TAG, "failed to set current user to ${result.user.uid}", update.error)
                    }
                    _state.update {
                        it.copy(userState = UiState.Success(result.user))
                    }
                    val profile = loadProfile(result.user.uid, result.user.displayName)
                    // Only when the read worked: a failed read must not ask a user who has a handle.
                    if (profile is Result.Success && profile.data?.username == null) {
                        offerUsername()
                    }
                }
                else -> {
                    Log.w(TAG, "sign in failed: $result", (result as? AuthResult.Unknown)?.cause)
                    _state.update { it.copy(userState = null) }
                    _oneTimeUiEvents.send(
                        if (result == AuthResult.InvalidCredentials) RemoteSyncUiEvent.InvalidCredentials
                        else RemoteSyncUiEvent.ShowToast(result.toErrorMessage())
                    )
                }
            }
        }
    }

    private fun createUser(email: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(userState = UiState.Loading) }
            when (val result = remoteSyncUseCases.createUserWithEmailAndPasswordUseCase(email, password)) {
                is AuthResult.Success -> {
                    when (val update = remoteSyncUseCases.updateCurrentUserUseCase(result.user.uid)) {
                        is Result.Success -> Log.d(TAG, "current user set to ${result.user.uid}; local memories, media and tags claimed")
                        is Result.Error -> Log.e(TAG, "failed to set current user to ${result.user.uid}", update.error)
                    }
                    _state.update {
                        it.copy(userState = UiState.Success(result.user), isProfileLoaded = true)
                    }
                    offerUsername()
                }
                else -> {
                    Log.w(TAG, "sign up failed: $result", (result as? AuthResult.Unknown)?.cause)
                    _state.update { it.copy(userState = null) }
                    _oneTimeUiEvents.send(RemoteSyncUiEvent.ShowToast(result.toErrorMessage()))
                }
            }
        }
    }

    private suspend fun offerUsername() {
        if (_state.value.supportsUsernames) {
            _oneTimeUiEvents.send(RemoteSyncUiEvent.ShowUsernameSheet)
        }
    }

    private suspend fun loadProfile(uid: String, authDisplayName: String?): Result<RemoteUserData> {
        val result = remoteSyncUseCases.getProfileUseCase(uid)
        if (result !is Result.Success) return result
        val profile = result.data

        val profileName = profile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
        val authName = authDisplayName?.trim()?.takeIf { it.isNotEmpty() }
        _state.update { current ->
            val user = (current.userState as? UiState.Success)?.data
            current.copy(
                userState = user?.let {
                    UiState.Success(
                        it.copy(
                            username = profile?.username,
                            displayName = profileName,
                        )
                    )
                } ?: current.userState,
                isProfileLoaded = true,
            )
        }
        if (profileName != authName) {
            remoteSyncUseCases.updateDisplayNameUseCase(profileName.orEmpty())
        }
        return result
    }

    private suspend fun checkUsernameAvailability(username: String) {
        if (username.isEmpty()) {
            _state.update { it.copy(usernameAvailability = UsernameAvailability.Idle) }
            return
        }
        UsernameValidator.validate(username)?.let { reason ->
            _state.update { it.copy(usernameAvailability = UsernameAvailability.Invalid(reason)) }
            return
        }
        val uid = signedInUid() ?: return
        _state.update { it.copy(usernameAvailability = UsernameAvailability.Checking) }
        delay(USERNAME_CHECK_DEBOUNCE_MS.milliseconds)
        val availability = remoteSyncUseCases.checkUsernameAvailableUseCase(username, uid)
        _state.update { it.copy(usernameAvailability = availability) }
    }

    private fun claimUsername(username: String, displayName: String) {
        val uid = signedInUid() ?: return
        val name = displayName.trim().takeIf { it.isNotEmpty() }
        viewModelScope.launch {
            _state.update { it.copy(isSavingUsername = true) }
            val result = remoteSyncUseCases.claimUsernameUseCase(uid, username, name)
            _state.update { it.copy(isSavingUsername = false) }
            when (result) {
                is UsernameResult.Success -> {
                    _state.update { current ->
                        val user = (current.userState as? UiState.Success)?.data
                        current.copy(
                            userState = user?.let {
                                UiState.Success(
                                    it.copy(
                                        username = username,
                                        displayName = result.displayName,
                                    )
                                )
                            } ?: current.userState,
                            isProfileLoaded = true,
                            usernameAvailability = UsernameAvailability.Idle,
                        )
                    }
                    usernameQuery.value = ""
                    _oneTimeUiEvents.send(RemoteSyncUiEvent.UsernameSaved)
                }
                UsernameResult.Taken ->
                    _state.update { it.copy(usernameAvailability = UsernameAvailability.Taken) }
                else -> {
                    Log.w(TAG, "claim username failed: $result", (result as? UsernameResult.Unknown)?.cause)
                    _oneTimeUiEvents.send(RemoteSyncUiEvent.ShowToast(result.toErrorMessage()))
                }
            }
        }
    }

    private fun signedInUid(): String? = (_state.value.userState as? UiState.Success)?.data?.uid

    private fun logout() {
        viewModelScope.launch {
            when (val signOut = remoteSyncUseCases.signOutUseCase()) {
                is Result.Success -> Log.d(TAG, "signed out; current user reset to local")
                is Result.Error -> Log.e(TAG, "sign out failed", signOut.error)
            }
            _state.update { it.copy(userState = null, isProfileLoaded = false) }
        }

    }

    private fun AuthResult.toErrorMessage(): String = when (this) {
        AuthResult.EmailAlreadyInUse -> "This email is already registered"
        AuthResult.WeakPassword -> "Use at least 8 characters for your password"
        AuthResult.InvalidEmail -> "Enter a valid email address"
        AuthResult.InvalidCredentials -> "Incorrect email or password"
        AuthResult.AccountDisabled -> "This account has been disabled"
        AuthResult.TooManyRequests -> "Too many attempts. Try again later."
        AuthResult.NoNetwork -> "No network connection. Try again."
        is AuthResult.Unknown -> cause.message ?: "Something went wrong. Try again."
        is AuthResult.Success -> ""
    }

    private fun UsernameResult.toErrorMessage(): String = when (this) {
        UsernameResult.NoNetwork -> "You're offline. Connect to choose a username."
        UsernameResult.Invalid -> "That username isn't allowed"
        UsernameResult.Taken -> "That username is taken"
        is UsernameResult.Unknown -> "Couldn't save your username. Try again."
        is UsernameResult.Success -> ""
    }

    companion object {
        private const val TAG = "RemoteSyncViewModel"
        private const val USERNAME_CHECK_DEBOUNCE_MS = 400L
    }
}
