package com.example.memories.feature.feature_other

import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.domain.repository.MemoryRepository
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.DeleteAllHiddenMemoriesUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.HiddenUseCase
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenMemorySettingEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenMemorySettingViewModel
import com.example.memories.feature.feature_other.presentation.viewmodels.HiddenScreenOneTimeEvent
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HiddenMemorySettingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val appSettingRepository = mockk<AppSettingRepository>(relaxed = true) {
        coEvery { isCustomPinCorrect(any()) } returns false
        coEvery { isCustomPinCorrect("1234") } returns true
    }
    private val memoryRepository = mockk<MemoryRepository>(relaxed = true)
    private val deleteAllHiddenMemoriesUseCase = mockk<DeleteAllHiddenMemoriesUseCase>(relaxed = true)
    private val hiddenUseCase = mockk<HiddenUseCase> {
        every { deleteAllHiddenMemoriesUseCase } returns this@HiddenMemorySettingViewModelTest.deleteAllHiddenMemoriesUseCase
    }
    private val viewModel =
        HiddenMemorySettingViewModel(appSettingRepository, memoryRepository, hiddenUseCase)

    @Test
    fun checkPinReportsWhetherThePinIsCorrect() = runTest {
        viewModel.onEvent(HiddenMemorySettingEvents.CheckPin("1234"))
        assertEquals(HiddenScreenOneTimeEvent.PinChecked(isCorrect = true), viewModel.events.first())

        viewModel.onEvent(HiddenMemorySettingEvents.CheckPin("0000"))
        assertEquals(HiddenScreenOneTimeEvent.PinChecked(isCorrect = false), viewModel.events.first())

        coVerify(exactly = 0) { deleteAllHiddenMemoriesUseCase() }
        coVerify(exactly = 0) { memoryRepository.unHideAllHiddenMemories() }
    }

    @Test
    fun deleteAllHiddenMemoriesGoesThroughTheUseCase() = runTest {
        viewModel.onEvent(HiddenMemorySettingEvents.DeleteAllHiddenMemories)

        assertEquals(
            HiddenScreenOneTimeEvent.ShowToast("All hidden memories deleted"),
            viewModel.events.first()
        )
        coVerify(exactly = 1) { deleteAllHiddenMemoriesUseCase() }
    }
}
