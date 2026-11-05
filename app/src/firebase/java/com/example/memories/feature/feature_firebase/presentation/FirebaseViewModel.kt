package com.example.memories.feature.feature_firebase.presentation

import kotlinx.coroutines.flow.combine
import com.example.memories.core.domain.repository.AppSettingRepository
import kotlinx.coroutines.flow.launchIn
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.model.Result
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.model.SignUpResult
import com.example.memories.feature.feature_firebase.domain.usecase.RemoteSyncUseCaseWrapper
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.example.memories.feature.feature_firebase.domain.model.UsernameAvailability
import com.example.memories.feature.feature_firebase.domain.model.UsernameResult
import com.example.memories.feature.feature_firebase.domain.model.UsernameValidator
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class FirebaseViewModel @Inject constructor(
    private val remoteSyncUseCases: RemoteSyncUseCaseWrapper,
    private val appSettingRepository: AppSettingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FirebaseState())
    val state = _state.asStateFlow()

    private val _oneTimeUiEvents = Channel<FirebaseUiEvent>()
    val oneTimeUiEvents = _oneTimeUiEvents.receiveAsFlow()

    // What the user is typing in the username sheet; checked against Firestore after a pause.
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

    fun onEvent(event: FirebaseEvents) {
        when (event) {
            is FirebaseEvents.SignInEvent -> signIn(event.email, event.password)
            is FirebaseEvents.CreateUserEvent -> createUser(event.email, event.password)
            FirebaseEvents.LogoutEvent -> logout()
            is FirebaseEvents.AuthModeChanged -> {
                _state.update { it.copy(authMode = event.mode) }
            }
            is FirebaseEvents.LocalRetentionChanged -> viewModelScope.launch {
                remoteSyncUseCases.setLocalRetentionUseCase(event.retention)
            }
            is FirebaseEvents.SyncOverCellularChanged -> viewModelScope.launch {
                remoteSyncUseCases.setSyncOverCellularUseCase(event.enabled)
            }
            is FirebaseEvents.SyncHiddenMemoriesChanged -> viewModelScope.launch {
                remoteSyncUseCases.setSyncHiddenMemoriesUseCase(event.enabled)
            }
            is FirebaseEvents.UsernameChanged -> usernameQuery.value = event.username
            is FirebaseEvents.UsernameSubmitted -> claimUsername(event.username, event.displayName)
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val currentUser = remoteSyncUseCases.getCurrentUserUseCase()
            _state.update {
                it.copy(
                    userState = currentUser?.let { user -> UiState.Success(user) }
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
                is SignUpResult.Success -> {
                    when (val update = remoteSyncUseCases.updateCurrentUserUseCase(result.user.uid)) {
                        is Result.Success -> Log.d(TAG, "current user set to ${result.user.uid}; local memories, media and tags claimed")
                        is Result.Error -> Log.e(TAG, "failed to set current user to ${result.user.uid}", update.error)
                    }
                    _state.update {
                        it.copy(userState = UiState.Success(result.user.toUserData()))
                    }
                    val profile = loadProfile(result.user.uid, result.user.displayName)
                    // Only when the read worked: a failed read must not ask a user who has a handle.
                    if (profile is Result.Success && profile.data?.username == null) {
                        _oneTimeUiEvents.send(FirebaseUiEvent.ShowUsernameSheet)
                    }
                }
                else -> {
                    Log.w(TAG, "sign in failed: $result", (result as? SignUpResult.Unknown)?.cause)
                    _state.update { it.copy(userState = null) }
                    _oneTimeUiEvents.send(
                        if (result == SignUpResult.InvalidCredentials) FirebaseUiEvent.InvalidCredentials
                        else FirebaseUiEvent.ShowToast(result.toErrorMessage())
                    )
                }
            }
        }
    }

    private fun createUser(email: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(userState = UiState.Loading) }
            when (val result = remoteSyncUseCases.createUserWithEmailAndPasswordUseCase(email, password)) {
                is SignUpResult.Success -> {
                    when (val update = remoteSyncUseCases.updateCurrentUserUseCase(result.user.uid)) {
                        is Result.Success -> Log.d(TAG, "current user set to ${result.user.uid}; local memories, media and tags claimed")
                        is Result.Error -> Log.e(TAG, "failed to set current user to ${result.user.uid}", update.error)
                    }
                    _state.update {
                        it.copy(userState = UiState.Success(result.user.toUserData()))
                    }
                    _oneTimeUiEvents.send(FirebaseUiEvent.ShowUsernameSheet)
                }
                else -> {
                    Log.w(TAG, "sign up failed: $result", (result as? SignUpResult.Unknown)?.cause)
                    _state.update { it.copy(userState = null) }
                    _oneTimeUiEvents.send(FirebaseUiEvent.ShowToast(result.toErrorMessage()))
                }
            }
        }
    }

    /**
     * Loads users/{uid} and merges its handle and display name into the signed-in user. Firestore
     * is the source of truth, so a stale Auth name (renamed on another device, or a failed mirror)
     * is overwritten, never the other way round.
     */
    private suspend fun loadProfile(uid: String, authDisplayName: String?): Result<FirebaseUserData> {
        val result = remoteSyncUseCases.getProfileUseCase(uid)
        if (result !is Result.Success) return result
        val profile = result.data

        val firestoreName = profile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
        val authName = authDisplayName?.trim()?.takeIf { it.isNotEmpty() }
        _state.update { current ->
            val user = (current.userState as? UiState.Success)?.data
            current.copy(
                userState = user?.let {
                    UiState.Success(
                        it.copy(
                            username = profile?.username,
                            displayName = firestoreName,
                        )
                    )
                } ?: current.userState,
                isProfileLoaded = true,
            )
        }
        // A stale mirror (renamed on another device, a failed mirror, or an old "@handle"
        // placeholder) is overwritten with Firestore's name; empty clears it.
        if (firestoreName != authName) {
            remoteSyncUseCases.updateDisplayNameUseCase(firestoreName.orEmpty())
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
        // Empty: the claim keeps whatever display name users/{uid} already has.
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
                    _oneTimeUiEvents.send(FirebaseUiEvent.UsernameSaved)
                }
                UsernameResult.Taken ->
                    _state.update { it.copy(usernameAvailability = UsernameAvailability.Taken) }
                else -> {
                    Log.w(TAG, "claim username failed: $result", (result as? UsernameResult.Unknown)?.cause)
                    _oneTimeUiEvents.send(FirebaseUiEvent.ShowToast(result.toErrorMessage()))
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

    private fun FirebaseUser.toUserData(): FirebaseUserData {
        return FirebaseUserData(
            uid = uid,
            email = email,
            displayName = displayName,
        )
    }

    private fun SignUpResult.toErrorMessage(): String = when (this) {
        SignUpResult.EmailAlreadyInUse -> "This email is already registered"
        SignUpResult.WeakPassword -> "Use at least 6 characters for your password"
        SignUpResult.InvalidEmail -> "Enter a valid email address"
        SignUpResult.InvalidCredentials -> "Incorrect email or password"
        SignUpResult.AccountDisabled -> "This account has been disabled"
        SignUpResult.TooManyRequests -> "Too many attempts. Try again later."
        SignUpResult.NoNetwork -> "No network connection. Try again."
        is SignUpResult.Unknown -> cause.message ?: "Something went wrong. Try again."
        is SignUpResult.Success -> ""
    }

    private fun UsernameResult.toErrorMessage(): String = when (this) {
        UsernameResult.NoNetwork -> "You're offline. Connect to choose a username."
        UsernameResult.Invalid -> "That username isn't allowed"
        UsernameResult.Taken -> "That username is taken"
        is UsernameResult.Unknown -> "Couldn't save your username. Try again."
        is UsernameResult.Success -> ""
    }

    companion object {
        private const val TAG = "FirebaseViewModel"
        private const val USERNAME_CHECK_DEBOUNCE_MS = 400L
    }
}
