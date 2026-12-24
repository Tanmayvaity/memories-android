package com.example.memories.feature.feature_feed.presentation.search

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.RevealBottomBarWhenNotScrollable
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.search.components.ExploreByCategorySection
import com.example.memories.feature.feature_feed.presentation.search.components.MemorySearchBar
import com.example.memories.feature.feature_feed.presentation.search.components.RecentSearchSection
import com.example.memories.feature.feature_feed.presentation.search.components.SearchEmptyState
import com.example.memories.navigation.AppScreen
import com.example.memories.navigation.BOTTOM_BAR_SPACE
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.feature.feature_feed.presentation.search.components.OnThisDaySection
import com.example.memories.feature.feature_feed.presentation.search.components.RecentMemoriesSection
import com.example.memories.feature.feature_feed.presentation.search.components.memoriesForTagSection
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@SuppressLint("NewApi")
@Composable
fun SearchRoot(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel<SearchViewModel>(),
    onBottomBarVisibilityToggle : (Boolean) -> Unit,
    onNavigate: (AppScreen) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val memoriesForTag = viewModel.memoriesForTag.collectAsLazyPagingItems()
    val searchText by viewModel.inputText.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    SearchScreen(
        modifier = modifier,
        state = state,
        searchText = searchText,
        onEvent = viewModel::onEvent,
        onNavigateToMemoryDetail = onNavigate,
        onNavigateToMemoryCreate = onNavigate,
        onNavigateToTagCreate = onNavigate,
        memoriesForTag = memoriesForTag,
        status = status,
        onBottomBarVisibilityToggle = onBottomBarVisibilityToggle
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    state: SearchState = SearchState(),
    searchText: String = "",
    onEvent: (SearchEvents) -> Unit = {},
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit = {},
    onNavigateToMemoryCreate: (AppScreen.Memory) -> Unit = {},
    onNavigateToTagCreate: (AppScreen.Tags) -> Unit = {},
    memoriesForTag: LazyPagingItems<MemoryWithMediaModel>,
    status : SearchStatus = SearchStatus.IDLE,
    onBottomBarVisibilityToggle : (Boolean) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val lazyGridState = rememberLazyStaggeredGridState()
    val tagListState = rememberLazyListState()

    RevealBottomBarWhenNotScrollable(lazyGridState) {
        onBottomBarVisibilityToggle(true)
    }

    LaunchedEffect(state.selectedTag) {
        if(state.tags is SectionState.Success && state.tags.data.isNotEmpty() && state.selectedTag != null){
            Log.d("SearchScreen", "SearchScreen: ${state.selectedTag} ")
            tagListState.animateScrollToItem(state.tags.data.indexOf(state.selectedTag))
        }
    }



    Scaffold(
        topBar = {
            MemorySearchBar(
                searchText = searchText,
                onQueryChange = { it ->
                    onEvent(SearchEvents.InputTextChange(it))
                },
                onClearInput = {
                    onEvent(SearchEvents.ClearInput)
                },
                onCrossClick = { id ->
                    onEvent(SearchEvents.DeleteSearch(id))
                },
                state = state,
                onItemClick = { memoryId ->
                    Log.d("SearchScreen", "SearchScreen: clicked")
                    onEvent(SearchEvents.AddSearch(memoryId))
                    onNavigateToMemoryDetail(AppScreen.MemoryDetail(memoryId))
                },
                status = status,
                onModeChange = { mode ->
                    onEvent(SearchEvents.SelectMode(mode))
                }

            )

        },
    ) { innerPadding ->
        // Recent searches can hold memories even when the user has none of their own.
        if (state.recentMemories is SectionState.Empty && state.recentSearches !is SectionState.Success) {
            SearchEmptyState(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(bottom = BOTTOM_BAR_SPACE),
                onCreateMemoryClick = { onNavigateToMemoryCreate(AppScreen.Memory()) },
            )
            return@Scaffold
        }
        LazyVerticalStaggeredGrid(
            state = lazyGridState,
            columns = StaggeredGridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp, top = 8.dp, end = 20.dp, bottom = BOTTOM_BAR_SPACE + 16.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalItemSpacing = 8.dp
        ) {
            if (state.recentSearches !is SectionState.Empty) {
                item(
                    span = StaggeredGridItemSpan.FullLine
                ) {
                    RecentSearchSection(
                        modifier = Modifier.fullBleed(),
                        onRecentSearchItemClick = { id ->
                            onEvent(SearchEvents.AddSearch(id))
                            onNavigateToMemoryDetail(
                                AppScreen.MemoryDetail(id)
                            )
                        },
                        onClearAllClick = {
                            onEvent(SearchEvents.DeleteAllSearch)
                        },
                        onDeleteSearchClick = { id ->
                            onEvent(SearchEvents.DeleteSearch(id))
                        },
                        searchState = state.recentSearches,
                    )
                }
            }

            if (state.onThisDay.isNotEmpty()) {
                item(
                    span = StaggeredGridItemSpan.FullLine
                ) {
                    OnThisDaySection(
                        modifier = Modifier.fullBleed().padding(top = 14.dp),
                        onThisDayMemories = state.onThisDay,
                        onMemoryClick = { id ->
                            onNavigateToMemoryDetail(AppScreen.MemoryDetail(id))
                        }
                    )
                }
            }
            item(
                span = StaggeredGridItemSpan.FullLine
            ) {
                RecentMemoriesSection(
                    modifier = Modifier.fullBleed().padding(top = 14.dp),
                    recentMemoriesState = state.recentMemories,
                    onItemClick = { id ->
                        onNavigateToMemoryDetail(AppScreen.MemoryDetail(id))
                    },
                    onNavigateToMemoryCreate = {
                        onNavigateToMemoryCreate(AppScreen.Memory())
                    }
                )
            }
            item(
                key = "tags",
                span = StaggeredGridItemSpan.FullLine
            ) {
                ExploreByCategorySection(
                    modifier = Modifier.fullBleed().padding(top = 14.dp, bottom = 4.dp),
                    tagsState = state.tags,
                    selectedTagId = state.selectedTag?.tagId,
                    lazyListState = tagListState,
                    onTagSelected = { tag ->
                        onEvent(SearchEvents.SelectTag(tag))
                        scope.launch {
                            lazyGridState.animateScrollToItem(
                                index = lazyGridState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.key == "tags" }?.index
                                    ?: 0
                            )
                        }
                    },
                    onCreateTagClick = {
                        onNavigateToTagCreate(AppScreen.Tags)
                    }
                )
            }
            if (state.tags is SectionState.Success && state.tags.data.isNotEmpty()) {
                memoriesForTagSection(
                    memoriesForTag = memoriesForTag,
                    onMemoryClick = { id ->
                        onNavigateToMemoryDetail(AppScreen.MemoryDetail(id))
                    },
                    onNavigateToMemoryCreate = {
                        onNavigateToMemoryCreate(AppScreen.Memory())
                    }
                )
            }
        }


    }


}

/** Widens a section over the grid's 20dp side padding, so its row scrolls to the screen edges. */
private fun Modifier.fullBleed() = layout { measurable, constraints ->
    val extra = 40.dp.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = extra))
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Preview
@Composable
fun SearchScreenPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        val previewMemories = List(30) { MemoryWithMediaModel() }
        SearchScreen(
            state = SearchState(
//                recentSearches = SectionState.Success(previewMemories),
//                tags = SectionState.Success(
//                    listOf(
//                        TagModel(label = "Anime"),
//                        TagModel(label = "Another")
//                    )
//                ),
//                recentMemories = SectionState.Success(previewMemories),
//                recentSearch = emptyList()

                recentSearches = SectionState.Empty,
                tags = SectionState.Empty,
                recentMemories = SectionState.Empty

            ),
            memoriesForTag = flowOf(PagingData.from(previewMemories)).collectAsLazyPagingItems()
        )
    }
}

