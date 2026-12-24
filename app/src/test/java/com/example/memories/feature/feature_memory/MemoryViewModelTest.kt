package com.example.memories.feature.feature_memory

import androidx.lifecycle.SavedStateHandle
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.Result
import com.example.memories.core.presentation.MediaResult
import com.example.memories.feature.feature_memory.domain.usecase.MemoryUseCase
import com.example.memories.feature.feature_memory.presentation.CreationState
import com.example.memories.feature.feature_memory.presentation.MemoryEvents
import com.example.memories.feature.feature_memory.presentation.MemoryViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MemoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val memory = MemoryWithMediaModel(
        memory = MemoryModel(
            title = "Trip",
            content = "Hills",
            memoryForTimeStamp = LocalDate.of(2026, 11, 25)
        )
    )
    private val useCases = mockk<MemoryUseCase>(relaxed = true) {
        every { fetchRemoteImagesUseCase() } returns emptyFlow()
        every { fetchRemoteVideosUseCase() } returns emptyFlow()
        coEvery { fetchMemoryByIdUseCase(any()) } returns flowOf(memory)
        coEvery { createMemoryUseCase(any(), any(), any(), any(), any()) } returns Result.Success("")
    }

    @Test
    fun aNewMemoryStartsWithToday() = runTest {
        val viewModel = MemoryViewModel(useCases, SavedStateHandle())

        assertEquals(LocalDate.now(), viewModel.memoryState.value.memoryForTimeStamp)
    }

    @Test
    fun editingKeepsTheDateOfTheMemory() = runTest {
        val viewModel = MemoryViewModel(useCases, SavedStateHandle(mapOf("memoryId" to "1")))

        val state = viewModel.memoryState.value
        assertEquals(CreationState.UPDATE, state.creationState)
        assertEquals(LocalDate.of(2026, 11, 25), state.memoryForTimeStamp)
    }

    @Test
    fun creatingWithoutTitleAndTextMarksBothAndSavesNothing() = runTest {
        val viewModel = MemoryViewModel(useCases, SavedStateHandle())
        assertFalse(viewModel.memoryState.value.isTitleMissing)

        viewModel.onEvent(MemoryEvents.CreateMemory(emptyList(), title = "", content = ""))

        assertTrue(viewModel.memoryState.value.isTitleMissing)
        assertTrue(viewModel.memoryState.value.isContentMissing)
        coVerify(exactly = 0) { useCases.createMemoryUseCase(any(), any(), any(), any(), any()) }

        viewModel.onEvent(MemoryEvents.TitleChanged("Trip"))
        assertFalse(viewModel.memoryState.value.isTitleMissing)
        assertTrue(viewModel.memoryState.value.isContentMissing)
    }

    @Test
    fun creatingWithTitleAndTextSaves() = runTest {
        val viewModel = MemoryViewModel(useCases, SavedStateHandle())
        viewModel.onEvent(MemoryEvents.TitleChanged("Trip"))
        viewModel.onEvent(MemoryEvents.ContentChanged("Hills"))

        viewModel.onEvent(MemoryEvents.CreateMemory(emptyList(), title = "Trip", content = "Hills"))

        coVerify { useCases.createMemoryUseCase(emptyList(), "Trip", "Hills", emptyList(), LocalDate.now()) }
    }

    @Test
    fun savingAnEditWithoutTextMarksItAndSavesNothing() = runTest {
        val viewModel = MemoryViewModel(useCases, SavedStateHandle(mapOf("memoryId" to "1")))
        viewModel.onEvent(MemoryEvents.ContentChanged(" "))

        viewModel.onEvent(MemoryEvents.UpdateMemory(emptyList()))

        assertTrue(viewModel.memoryState.value.isContentMissing)
        coVerify(exactly = 0) { useCases.updateMemoryUseCase(any(), any()) }
    }

    @Test
    fun aFailedEditShowsAnErrorAndKeepsTheChanges() = runTest {
        coEvery { useCases.updateMemoryUseCase(any(), any()) } returns
                Result.Error(IllegalStateException("Bitmap is null"))
        val viewModel = MemoryViewModel(useCases, SavedStateHandle(mapOf("memoryId" to "1")))
        viewModel.onEvent(MemoryEvents.TitleChanged("New title"))

        viewModel.onEvent(MemoryEvents.UpdateMemory(emptyList()))

        assertEquals(MediaResult.Error("Couldn't save your changes"), viewModel.mediaResultChannel.first())
        assertEquals("New title", viewModel.memoryState.value.title)
        assertFalse(viewModel.memoryState.value.isLoading)
    }
}
