package com.example.memories.feature.feature_remote_sync.domain.model

sealed interface AuthResult {
    data class Success(val user: RemoteUserData) : AuthResult
    data object EmailAlreadyInUse : AuthResult
    data object WeakPassword : AuthResult
    /** Email is blank or badly formatted. */
    data object InvalidEmail : AuthResult
    data object InvalidCredentials : AuthResult
    data object AccountDisabled : AuthResult
    data object TooManyRequests : AuthResult
    data object NoNetwork : AuthResult
    data class Unknown(val cause: Throwable) : AuthResult
}