package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

class SignInWithEmailAndPasswordUseCase(
    private val remoteSyncRepository: RemoteSyncRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String
    ): AuthResult {
        return remoteSyncRepository.signInWithEmailAndPassword(
            email, password
        )
    }
}