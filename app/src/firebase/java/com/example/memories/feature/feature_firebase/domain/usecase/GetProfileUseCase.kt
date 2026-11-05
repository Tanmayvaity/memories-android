package com.example.memories.feature.feature_firebase.domain.usecase

import android.util.Log
import com.example.memories.core.domain.model.Result
import com.example.memories.feature.feature_firebase.domain.model.FirebaseUserData
import com.example.memories.feature.feature_firebase.domain.repository.RemoteSyncRepository
import kotlin.coroutines.cancellation.CancellationException

/** Loads `users/{uid}`. Success with null data means the user has no profile document yet. */
class GetProfileUseCase(
    private val remoteSyncRepository: RemoteSyncRepository,
) {
    suspend operator fun invoke(uid: String): Result<FirebaseUserData> {
        return runCatching {
            remoteSyncRepository.getProfile(uid)
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { e ->
                if (e is CancellationException) throw e
                Log.e(TAG, "error while loading profile error : ${e.message}")
                Result.Error(e)
            }
        )
    }

    companion object {
        private const val TAG = "GetProfileUseCase"
    }
}
