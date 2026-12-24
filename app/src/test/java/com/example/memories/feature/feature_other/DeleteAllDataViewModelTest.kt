package com.example.memories.feature.feature_other

import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.data.repository.DeleteAllDataServiceImpl
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import com.example.memories.feature.feature_other.presentation.viewmodels.DeleteAllDataViewModel
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteAllDataViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val everything = DeleteAllDataSummary(
        includesHidden = true,
        memoryCount = 3,
        hiddenMemoryCount = 1,
        mediaCount = 5,
        tagCount = 2,
        databaseBytes = 10L,
        mediaBytes = 20L
    )
    private val exceptHidden = everything.copy(includesHidden = false, memoryCount = 2)
    private val includesHidden = MutableStateFlow(true)
    private val service = mockk<DeleteAllDataServiceImpl> {
        coEvery { getSummary(true) } returns everything
        coEvery { getSummary(false) } returns exceptHidden
        every { followRunningDeletion() } returns emptyFlow()
    }
    private val settings = mockk<AppSettingRepository> {
        every { deleteAllIncludesHidden } returns includesHidden
        coEvery { setDeleteAllIncludesHidden(any()) } answers { includesHidden.value = firstArg() }
    }

    /** Collects the summary too, as the screen does. */
    private fun TestScope.viewModel() = DeleteAllDataViewModel(service, settings, mockk(relaxed = true)).also {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { it.summary.collect {} }
    }

    @Test
    fun failedSummaryCanBeLoadedAgain() = runTest {
        coEvery { service.getSummary(true) } throws IllegalStateException() andThen everything
        val viewModel = viewModel()
        assertTrue(viewModel.summary.value is UiState.Error)

        viewModel.reloadSummary()

        assertEquals(UiState.Success(everything), viewModel.summary.value)
    }

    @Test
    fun savedChoiceDecidesWhatIsShownAndDeleted() = runTest {
        every { service.deleteAllData(any()) } returns flowOf(DeletionStatus.Success)
        val viewModel = viewModel()
        assertEquals(UiState.Success(everything), viewModel.summary.value)

        viewModel.setIncludeHidden(false)
        assertEquals(UiState.Success(exceptHidden), viewModel.summary.value)

        viewModel.deleteAllData()
        verify(exactly = 1) { service.deleteAllData(false) }
    }

    @Test
    fun choiceChangesAtOnceButDeletingWaitsForTheNewSummary() = runTest {
        val counted = CompletableDeferred<DeleteAllDataSummary>()
        coEvery { service.getSummary(false) } coAnswers { counted.await() }
        every { service.deleteAllData(any()) } returns flowOf(DeletionStatus.Success)
        val viewModel = viewModel()

        viewModel.setIncludeHidden(false)
        viewModel.deleteAllData()

        assertEquals(
            UiState.Success(everything.copy(includesHidden = false, isReloading = true)),
            viewModel.summary.value
        )
        verify(exactly = 0) { service.deleteAllData(any()) }

        counted.complete(exceptHidden)
        viewModel.deleteAllData()

        assertEquals(UiState.Success(exceptHidden), viewModel.summary.value)
        verify(exactly = 1) { service.deleteAllData(false) }
    }

    @Test
    fun deletionFollowsTheServiceAndStartsOnlyOnce() = runTest {
        val statuses = MutableSharedFlow<DeletionStatus>()
        every { service.deleteAllData(true) } returns statuses
        val viewModel = viewModel()
        assertEquals(DeletionStatus.Idle, viewModel.deletion.value)

        viewModel.deleteAllData()
        viewModel.deleteAllData()
        assertEquals(DeletionStatus.InProgress(), viewModel.deletion.value)
        verify(exactly = 1) { service.deleteAllData(any()) }

        statuses.emit(DeletionStatus.InProgress(deletedMedia = 2, totalMedia = 5))
        assertEquals(DeletionStatus.InProgress(2, 5), viewModel.deletion.value)

        statuses.emit(DeletionStatus.Success)
        assertEquals(DeletionStatus.Success, viewModel.deletion.value)
    }

    @Test
    fun runningDeletionBlocksDeletingAndTheChoiceAfterReopening() = runTest {
        every { service.followRunningDeletion() } returns
            MutableStateFlow(DeletionStatus.InProgress(deletedMedia = 1, totalMedia = 5))
        val viewModel = viewModel()
        assertEquals(DeletionStatus.InProgress(1, 5), viewModel.deletion.value)

        viewModel.deleteAllData()
        viewModel.setIncludeHidden(false)

        verify(exactly = 0) { service.deleteAllData(any()) }
        coVerify(exactly = 0) { settings.setDeleteAllIncludesHidden(any()) }
    }

    @Test
    fun failedDeletionCanBeTriedAgain() = runTest {
        every { service.deleteAllData(true) } returnsMany listOf(
            flow { throw IllegalStateException() },
            flow { emit(DeletionStatus.Success) }
        )
        val viewModel = viewModel()

        viewModel.deleteAllData()
        assertEquals(DeletionStatus.Error(), viewModel.deletion.value)

        viewModel.deleteAllData()
        assertEquals(DeletionStatus.Success, viewModel.deletion.value)
    }
}
