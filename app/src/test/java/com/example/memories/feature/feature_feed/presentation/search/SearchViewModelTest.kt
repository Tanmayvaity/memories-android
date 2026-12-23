package com.example.memories.feature.feature_feed.presentation.search

import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.SearchUseCase
import com.example.memories.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val match = MemoryWithMediaModel(memory = MemoryModel(memoryId = "1", title = "Beach trip", content = ""))
    private val searchUseCase = mockk<SearchUseCase>(relaxed = true)
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        every { searchUseCase.fetchRecentSearchUseCase() } returns flowOf(emptyList())
        coEvery { searchUseCase.fetchMemoryByIdsUseCase(any()) } returns flowOf(emptyList())
        every { searchUseCase.fetchTagUseCase() } returns flowOf(emptyList())
        every { searchUseCase.fetchRecentMemoriesUseCase() } returns flowOf(emptyList())
        every { searchUseCase.fetchOnThisDayUseCase() } returns flowOf(emptyList())
        coEvery { searchUseCase.searchByTitleUseCase(any()) } returns flowOf(listOf(match))
        viewModel = SearchViewModel(searchUseCase)
    }

    @Test
    fun `describe and people do not run the word search`() = runTest(mainDispatcherRule.dispatcher) {
        backgroundScope.launch { viewModel.state.collect {} }

        listOf(SearchMode.DESCRIBE, SearchMode.PEOPLE).forEach { mode ->
            viewModel.onEvent(SearchEvents.SelectMode(mode))
            viewModel.onEvent(SearchEvents.InputTextChange("trip $mode"))
            advanceTimeBy(1_000)

            assertEquals(mode, viewModel.state.value.mode)
            assertEquals(emptyList<MemoryWithMediaModel>(), viewModel.state.value.searchResults)
            assertEquals(SearchStatus.IDLE, viewModel.status.value)
        }
        coVerify(exactly = 0) { searchUseCase.searchByTitleUseCase(any()) }
    }

    @Test
    fun `going back to words searches the text that was typed`() = runTest(mainDispatcherRule.dispatcher) {
        backgroundScope.launch { viewModel.state.collect {} }
        viewModel.onEvent(SearchEvents.SelectMode(SearchMode.DESCRIBE))
        viewModel.onEvent(SearchEvents.InputTextChange("trip"))

        viewModel.onEvent(SearchEvents.SelectMode(SearchMode.WORDS))
        advanceTimeBy(1_000)

        assertEquals("trip", viewModel.state.value.inputText)
        assertEquals(listOf(match), viewModel.state.value.searchResults)
        assertEquals(SearchStatus.SETTLED, viewModel.status.value)
    }
}
