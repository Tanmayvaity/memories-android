package com.example.memories.feature.feature_other.presentation

import android.os.SystemClock
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_other.domain.model.LockDuration
import com.example.memories.feature.feature_other.domain.model.LockMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Checks the hidden memories lock and remembers how long an unlock lasts. */
@Singleton
class HiddenLockHelper @Inject constructor(
    private val appSettingRepository: AppSettingRepository
) {
    private var unlockedAt: Long? = null // never saved, so closing the app locks again
    private var wasInBackground = false
    private val openHiddenScreens = mutableSetOf<Any>()

    /** True while the lock has to cover the open hidden screen. */
    val isLocked: StateFlow<Boolean>
        field = MutableStateFlow(false)

    /** The part of this class that HiddenLockPrompt may use. */
    val lockActions = HiddenLockActions(
        getLockToAsk = ::getLockToAsk,
        isPinCorrect = ::isPinCorrect,
        onLockPassed = ::onUnlocked
    )

    val isHiddenAreaOpen: Boolean
        get() = openHiddenScreens.isNotEmpty()

    suspend fun getLockMethod(): LockMethod =
        LockMethod.valueOf(appSettingRepository.hiddenMemoryLockMethod.first())

    suspend fun isPinCorrect(pin: String): Boolean =
        appSettingRepository.isCustomPinCorrect(pin)

    /** True when no lock is set, or the last unlock is newer than the lock duration. */
    suspend fun isUnlocked(): Boolean {
        if (getLockMethod() == LockMethod.NONE) return true
        val duration = LockDuration.valueOf(appSettingRepository.hiddenMemoryLockDuration.first())
        val start = unlockedAt ?: return false
        return SystemClock.elapsedRealtime() - start < duration.millis
    }

    /** The saved lock; NONE if [skipIfUnlocked] is set and the last unlock is still valid. */
    suspend fun getLockToAsk(skipIfUnlocked: Boolean): LockMethod =
        if (skipIfUnlocked && isUnlocked()) LockMethod.NONE else getLockMethod()

    fun onUnlocked() {
        unlockedAt = SystemClock.elapsedRealtime()
    }

    /** Tells whether [screen] shows hidden memories right now. */
    fun setHiddenOpen(screen: Any, isOpen: Boolean) {
        if (isOpen) openHiddenScreens += screen else openHiddenScreens -= screen
    }

    fun onAppBackground() {
        wasInBackground = true
    }

    /** Locks the open hidden screen if the time ran out while the app was in the background. */
    suspend fun lockIfExpired() {
        if (!wasInBackground) return
        if (isHiddenAreaOpen && !isUnlocked()) isLocked.update { true }
        wasInBackground = false
    }

    fun removeCover() {
        isLocked.update { false }
    }

    /** Forgets the unlock; for when the app is opened fresh. */
    fun reset() {
        unlockedAt = null
        onLeftRestoredScreen()
        removeCover()
    }

    /** Android closed the app in the background and brings it back to a hidden screen. */
    fun onHiddenScreenRestored() {
        if (isHiddenAreaOpen) return // only a rotation, the screens are still known
        setHiddenOpen(RestoredScreen, true)
        onAppBackground()
    }

    fun onLeftRestoredScreen() = setHiddenOpen(RestoredScreen, false)

    private object RestoredScreen
}
