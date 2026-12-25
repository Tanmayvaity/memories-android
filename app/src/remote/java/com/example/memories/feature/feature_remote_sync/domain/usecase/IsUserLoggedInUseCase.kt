package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

class IsUserLoggedInUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
) {
    suspend operator fun invoke(): Boolean = remoteSyncRepository.isUserLoggedIn()
}
