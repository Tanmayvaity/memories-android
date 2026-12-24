package com.example.memories.feature.feature_other

import com.example.memories.feature.feature_other.presentation.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.usecase.GetMediaSizeByMonthUseCase
import com.example.memories.feature.feature_other.domain.usecase.MediaManagementUseCaseWrapper
import com.example.memories.feature.feature_other.presentation.viewmodels.ManageMediaEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.ManageMediaViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

class ManageMediaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val month = YearMonth.of(2026, 11)
    private val hiddenSizes = MutableSharedFlow<Map<YearMonth, Long>>()
    private val getSizes = mockk<GetMediaSizeByMonthUseCase> {
        every { this@mockk.invoke(false) } returns flowOf(mapOf(month to 100L))
        every { this@mockk.invoke(true) } returns hiddenSizes
    }
    private val useCases = mockk<MediaManagementUseCaseWrapper>(relaxed = true) {
        every { getMediaSizeByMonthUseCase } returns getSizes
    }

    @Test
    fun switchingToHiddenNeverShowsTheVisibleSizes() = runTest {
        val viewModel = ManageMediaViewModel(useCases, mockk(relaxed = true))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.monthSizes.collect {}
        }
        assertEquals(mapOf(month to 100L), viewModel.monthSizes.value)

        viewModel.onEvent(ManageMediaEvents.SetShowHidden(true))
        assertEquals(emptyMap<YearMonth, Long>(), viewModel.monthSizes.value)

        hiddenSizes.emit(mapOf(month to 7L))
        assertEquals(mapOf(month to 7L), viewModel.monthSizes.value)
    }

    @Test
    fun theEyeButtonReportsHiddenMediaToTheLock() = runTest {
        val lockHelper = mockk<HiddenLockHelper>(relaxed = true)
        val viewModel = ManageMediaViewModel(useCases, lockHelper)

        viewModel.onEvent(ManageMediaEvents.SetShowHidden(true))
        verify { lockHelper.setHiddenOpen(viewModel, true) }

        viewModel.onEvent(ManageMediaEvents.SetShowHidden(false))
        verify { lockHelper.setHiddenOpen(viewModel, false) }
    }
}
