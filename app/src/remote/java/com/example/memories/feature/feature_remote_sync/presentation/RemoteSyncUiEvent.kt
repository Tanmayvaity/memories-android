package com.example.memories.feature.feature_remote_sync.presentation

/** One-time UI events from [RemoteSyncViewModel], consumed once by `RemoteSyncRoot`. */
sealed interface RemoteSyncUiEvent {
    /** A Toast, not a snackbar: it draws above the modal AuthSheet, so errors are visible while it's open. */
    data class ShowToast(val message: String) : RemoteSyncUiEvent

    /** Sign-in rejected with wrong email or password: shown inline on the auth fields. */
    data object InvalidCredentials : RemoteSyncUiEvent

    /** After sign-up, or a sign-in to an account without a handle: offer the username sheet. */
    data object ShowUsernameSheet : RemoteSyncUiEvent

    /** The handle was claimed: close the username sheet. */
    data object UsernameSaved : RemoteSyncUiEvent
}
