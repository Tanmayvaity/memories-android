package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

class GetCurrentUserUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
) {
    suspend operator fun invoke(): RemoteUserData? = remoteSyncRepository.getCurrentUser()
}
