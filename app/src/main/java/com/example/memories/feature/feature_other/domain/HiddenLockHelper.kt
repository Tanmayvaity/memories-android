package com.example.memories.feature.feature_other.domain

import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_other.domain.model.LockMethod
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Reads the hidden memories lock and checks the custom PIN. */
class HiddenLockHelper @Inject constructor(
    private val appSettingRepository: AppSettingRepository
) {
    suspend fun getLockMethod(): LockMethod =
        LockMethod.valueOf(appSettingRepository.hiddenMemoryLockMethod.first())

    suspend fun isPinCorrect(pin: String): Boolean =
        appSettingRepository.isCustomPinCorrect(pin)
}
