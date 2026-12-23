package com.example.memories.feature.feature_other

import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.data.repository.DeleteAllDataServiceImpl
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import com.example.memories.feature.feature_other.presentation.viewmodels.DeleteAllDataViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DeleteAllDataViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val summary = DeleteAllDataSummary(
        memoryCount = 3,
        hiddenMemoryCount = 1,
        mediaCount = 5,
        tagCount = 2,
        databaseBytes = 10L,
        mediaBytes = 20L
    )
    private val service = mockk<DeleteAllDataServiceImpl> {
        coEvery { getSummary() } returns summary
    }

    @Test
    fun failedSummaryCanBeLoadedAgain() = runTest {
        coEvery { service.getSummary() } throws IllegalStateException() andThen summary
        val viewModel = DeleteAllDataViewModel(service)
        assertTrue(viewModel.summary.value is UiState.Error)

        viewModel.loadSummary()

        assertEquals(UiState.Success(summary), viewModel.summary.value)
    }

    @Test
    fun deletionFollowsTheServiceAndStartsOnlyOnce() = runTest {
        val statuses = MutableSharedFlow<DeletionStatus>()
        every { service.deleteAllData() } returns statuses
        val viewModel = DeleteAllDataViewModel(service)
        assertEquals(DeletionStatus.Idle, viewModel.deletion.value)

        viewModel.deleteAllData()
        viewModel.deleteAllData()
        assertEquals(DeletionStatus.InProgress(), viewModel.deletion.value)
        verify(exactly = 1) { service.deleteAllData() }

        statuses.emit(DeletionStatus.InProgress(deletedMedia = 2, totalMedia = 5))
        assertEquals(DeletionStatus.InProgress(2, 5), viewModel.deletion.value)

        statuses.emit(DeletionStatus.Success)
        assertEquals(DeletionStatus.Success, viewModel.deletion.value)
    }

    @Test
    fun failedDeletionCanBeTriedAgain() = runTest {
        every { service.deleteAllData() } returnsMany listOf(
            flow { throw IllegalStateException() },
            flow { emit(DeletionStatus.Success) }
        )
        val viewModel = DeleteAllDataViewModel(service)

        viewModel.deleteAllData()
        assertEquals(DeletionStatus.Error(), viewModel.deletion.value)

        viewModel.deleteAllData()
        assertEquals(DeletionStatus.Success, viewModel.deletion.value)
    }
}
