package com.example.memories.feature.feature_feed.presentation.hidden

import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.HiddenUseCase
import com.example.memories.feature.feature_other.domain.model.LockDuration
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.util.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HiddenMemoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(lockMethod: LockMethod, lockDuration: LockDuration, sync: Boolean): HiddenMemoryViewModel {
        val hiddenUseCase = mockk<HiddenUseCase>(relaxed = true) {
            every { getHiddenMemoryCountUseCase() } returns flowOf(18)
        }
        val settings = mockk<AppSettingRepository>(relaxed = true) {
            every { hiddenMemoryLockMethod } returns flowOf(lockMethod.name)
            every { hiddenMemoryLockDuration } returns flowOf(lockDuration.name)
            every { syncHiddenMemories } returns flowOf(sync)
        }
        return HiddenMemoryViewModel(hiddenUseCase, mockk(relaxed = true), settings, mockk(relaxed = true))
    }

    @Test
    fun `state reads the count, lock and sync settings`() = runTest {
        val state = viewModel(LockMethod.CUSTOM_PIN, LockDuration.THIRTY_MINUTES, sync = true)
            .state.filterNotNull().first()

        assertEquals(HiddenMemoryState(18, true, LockDuration.THIRTY_MINUTES, true), state)
    }

    @Test
    fun `lock is not set when the lock method is none`() = runTest {
        val state = viewModel(LockMethod.NONE, LockDuration.ONE_MINUTE, sync = false)
            .state.filterNotNull().first()

        assertEquals(false, state.isLockSet)
    }
}
