package com.example.memories.feature.feature_other

import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_other.domain.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockMethod
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HiddenLockHelperTest {

    private val appSettingRepository = mockk<AppSettingRepository> {
        every { hiddenMemoryLockMethod } returns flowOf(LockMethod.CUSTOM_PIN.name)
        coEvery { isCustomPinCorrect(any()) } returns false
        coEvery { isCustomPinCorrect("1234") } returns true
    }
    private val helper = HiddenLockHelper(appSettingRepository)

    @Test
    fun getLockMethodReturnsTheSavedOne() = runTest {
        assertEquals(LockMethod.CUSTOM_PIN, helper.getLockMethod())
    }

    @Test
    fun isPinCorrectOnlyAcceptsTheSavedPin() = runTest {
        assertTrue(helper.isPinCorrect("1234"))
        assertFalse(helper.isPinCorrect("0000"))
    }
}
