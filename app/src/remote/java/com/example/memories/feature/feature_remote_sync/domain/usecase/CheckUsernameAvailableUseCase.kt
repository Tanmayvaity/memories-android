package com.example.memories.feature.feature_remote_sync.domain.usecase

import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameValidator
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import kotlin.coroutines.cancellation.CancellationException

/** Live availability hint for a handle; validates locally before touching the network. */
class CheckUsernameAvailableUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
) {
    suspend operator fun invoke(username: String, uid: String): UsernameAvailability {
        UsernameValidator.validate(username)?.let { return UsernameAvailability.Invalid(it) }
        return runCatching {
            remoteSyncRepository.isUsernameAvailable(username, uid)
        }.fold(
            onSuccess = { available ->
                if (available) UsernameAvailability.Available else UsernameAvailability.Taken
            },
            onFailure = { e ->
                if (e is CancellationException) throw e
                UsernameAvailability.Error
            }
        )
    }
}
