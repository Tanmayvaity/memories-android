package com.example.memories.feature.feature_remote_sync.domain.usecase

import android.util.Log
import com.example.memories.core.domain.model.Result
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository
import kotlin.coroutines.cancellation.CancellationException

class UpdateDisplayNameUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
) {
    suspend operator fun invoke(displayName: String): Result<Unit> {
        return runCatching {
            remoteSyncRepository.updateDisplayName(displayName.trim())
        }.fold(
            onSuccess = { Result.Success(Unit) },
            onFailure = { e ->
                if (e is CancellationException) throw e
                Log.e(TAG, "error while updating display name error : ${e.message}")
                Result.Error(e)
            }
        )
    }

    companion object {
        private const val TAG = "UpdateDisplayNameUseCase"
    }
}
