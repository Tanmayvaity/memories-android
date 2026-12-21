package com.example.memories.feature.feature_remote_sync.domain.usecase

import android.util.Log
import com.example.memories.core.domain.model.Result
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import com.example.memories.feature.feature_remote_sync.domain.repository.RemoteSyncRepository

class ClaimUsernameUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
    private val updateDisplayNameUseCase: UpdateDisplayNameUseCase,
) {
    suspend operator fun invoke(uid: String, username: String, displayName: String?): UsernameResult {
        val name = displayName?.trim()?.takeIf { it.isNotEmpty() }
        val result = remoteSyncRepository.claimUsername(uid, username, name)
        if (result is UsernameResult.Success) {
            // Empty clears the Auth name: the handle is never mirrored as a display name.
            val mirror = updateDisplayNameUseCase(result.displayName.orEmpty())
            if (mirror is Result.Error) Log.w(TAG, "claimed @$username but the Auth name wasn't updated")
        }
        return result
    }

    companion object {
        private const val TAG = "ClaimUsernameUseCase"
    }
}
