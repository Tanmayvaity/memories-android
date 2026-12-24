package com.example.memories.feature.feature_other

import android.os.SystemClock
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockDuration
import com.example.memories.feature.feature_other.domain.model.LockMethod
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HiddenLockHelperTest {

    private val savedMethod = MutableStateFlow(LockMethod.CUSTOM_PIN.name)
    private val savedDuration = MutableStateFlow(LockDuration.ONE_MINUTE.name)
    private val appSettingRepository = mockk<AppSettingRepository> {
        every { hiddenMemoryLockMethod } returns savedMethod
        every { hiddenMemoryLockDuration } returns savedDuration
        coEvery { isCustomPinCorrect(any()) } returns false
        coEvery { isCustomPinCorrect("1234") } returns true
    }
    private val helper = HiddenLockHelper(appSettingRepository)
    private val hiddenScreen = Any()
    private var now = 1_000_000L

    @Before
    fun setUp() {
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } answers { now }
    }

    @After
    fun tearDown() = unmockkStatic(SystemClock::class)

    private suspend fun leaveAppFor(millis: Long) {
        helper.onAppBackground()
        now += millis
        helper.lockIfExpired()
    }

    @Test
    fun getLockMethodReturnsTheSavedOne() = runTest {
        assertEquals(LockMethod.CUSTOM_PIN, helper.getLockMethod())
    }

    @Test
    fun isPinCorrectOnlyAcceptsTheSavedPin() = runTest {
        assertTrue(helper.isPinCorrect("1234"))
        assertFalse(helper.isPinCorrect("0000"))
    }

    @Test
    fun anUnlockLastsForTheLockDuration() = runTest {
        assertFalse(helper.isUnlocked())

        helper.onUnlocked()
        now += 59_999
        assertTrue(helper.isUnlocked())
        now += 1
        assertFalse(helper.isUnlocked())

        savedDuration.value = LockDuration.THIRTY_MINUTES.name
        assertTrue(helper.isUnlocked())
    }

    @Test
    fun getLockToAskSkipsAValidUnlockOnlyWhenAllowed() = runTest {
        assertEquals(LockMethod.CUSTOM_PIN, helper.getLockToAsk(skipIfUnlocked = true))

        helper.onUnlocked()
        assertEquals(LockMethod.NONE, helper.getLockToAsk(skipIfUnlocked = true))
        assertEquals(LockMethod.CUSTOM_PIN, helper.getLockToAsk(skipIfUnlocked = false))
    }

    @Test
    fun immediatelyNeverStaysUnlocked() = runTest {
        savedDuration.value = LockDuration.IMMEDIATELY.name
        helper.onUnlocked()

        assertFalse(helper.isUnlocked())
    }

    @Test
    fun withoutALockItIsAlwaysUnlocked() = runTest {
        savedMethod.value = LockMethod.NONE.name
        helper.setHiddenOpen(hiddenScreen, true)
        leaveAppFor(60_000)

        assertTrue(helper.isUnlocked())
        assertFalse(helper.isLocked.value)
    }

    @Test
    fun comingBackLocksAnOpenHiddenScreenOnlyAfterTheDuration() = runTest {
        helper.setHiddenOpen(hiddenScreen, true)
        helper.onUnlocked()

        leaveAppFor(30_000)
        assertFalse(helper.isLocked.value)
        leaveAppFor(30_000)
        assertTrue(helper.isLocked.value)
    }

    @Test
    fun comingBackDoesNotLockWhenNothingHiddenIsOpen() = runTest {
        helper.setHiddenOpen(hiddenScreen, true)
        helper.setHiddenOpen(hiddenScreen, false)
        leaveAppFor(60_000)

        assertFalse(helper.isLocked.value)
    }

    @Test
    fun rotatingTheOpenHiddenScreenDoesNotLock() = runTest {
        helper.setHiddenOpen(hiddenScreen, true)
        helper.onHiddenScreenRestored()
        helper.lockIfExpired()

        assertFalse(helper.isLocked.value)
    }

    @Test
    fun aHiddenScreenRestoredAfterTheAppWasClosedIsLocked() = runTest {
        helper.onHiddenScreenRestored()
        helper.lockIfExpired()

        assertTrue(helper.isLocked.value)
    }

    @Test
    fun openingTheAppFreshForgetsTheUnlock() = runTest {
        helper.onUnlocked()
        helper.reset()

        assertFalse(helper.isUnlocked())
    }
}
