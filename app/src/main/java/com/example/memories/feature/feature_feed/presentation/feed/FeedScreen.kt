package com.example.memories.feature.feature_feed.presentation.feed

import com.example.memories.feature.feature_feed.presentation.feed.components.DayHeader
import com.example.memories.feature.feature_feed.presentation.feed.components.FeedTopBar
import com.example.memories.feature.feature_feed.presentation.feed.components.SyncStatusBanner
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import android.R.attr.onClick
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.FilterActionSheet
import com.example.memories.core.presentation.components.GeneralAlertSheet
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.core.presentation.components.MemoryDeleteBottomSheet
import com.example.memories.core.util.RevealBottomBarWhenNotScrollable
import com.example.memories.core.util.hideWithCallback
import com.example.memories.core.util.rememberActiveItemKey
import com.example.memories.core.util.rememberSettledActiveKey
import com.example.memories.feature.feature_feed.domain.model.FetchType
import com.example.memories.feature.feature_feed.domain.model.SortType
import com.example.memories.feature.feature_feed.presentation.common.MemoryAction
import com.example.memories.feature.feature_feed.presentation.common.MemoryListItem
import com.example.memories.feature.feature_feed.presentation.components.PagedListContainer
import com.example.memories.feature.feature_feed.presentation.feed.components.MemoryItemCard
import com.example.memories.feature.feature_feed.presentation.hidden.HiddenMemoryEvents
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch


@Composable
fun FeedRoot(
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel(),
    onNavigateToImageEdit: (AppScreen.MediaEdit) -> Unit,
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit,
    onNavigateToMemoryCreate: (AppScreen.Memory) -> Unit,
    onBottomBarVisibilityToggle: (Boolean) -> Unit,
    // TODO: navigate to the Sync status screen once it exists.
    onNavigateToSyncStatus: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val memories = viewModel.memories.collectAsLazyPagingItems()
    FeedScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateToImageEdit = onNavigateToImageEdit,
        onNavigateToMemoryDetail = onNavigateToMemoryDetail,
        onNavigateToMemoryCreate = onNavigateToMemoryCreate,
        onBottomBarVisibilityToggle = onBottomBarVisibilityToggle,
        onNavigateToSyncStatus = onNavigateToSyncStatus,
        memories = memories
    )


}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedScreen(
    state: FeedState,
    onEvent: (FeedEvents) -> Unit,
    onNavigateToImageEdit: (AppScreen.MediaEdit) -> Unit = {},
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit = {},
    onNavigateToMemoryCreate: (AppScreen.Memory) -> Unit = {},
    onBottomBarVisibilityToggle: (Boolean) -> Unit = {},
    onNavigateToSyncStatus: () -> Unit = {},
    memories: LazyPagingItems<MemoryListItem>,
) {
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentItem by remember { mutableStateOf<MemoryWithMediaModel?>(null) }
    var expandFab by rememberSaveable() { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val lazyListState = rememberLazyListState()
    var currentScrollValue by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var currentMemoryEntryMode by remember { mutableStateOf<MemoryEntryMode?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
        }
    }
    val activeKey = rememberSettledActiveKey(
        listState = lazyListState,
        isCandidate = { it.contentType == MemoryListItem.Entry::class }
    )


    val isScrollingUp by remember {
        var previousIndex = 0
        var previousOffset = 0
        derivedStateOf {
            val currentIndex = lazyListState.firstVisibleItemIndex
            val currentOffset = lazyListState.firstVisibleItemScrollOffset
            val scrollingUp = if (currentIndex == 0 && currentOffset == 0) {
                true
            } else if (currentIndex != previousIndex) {
                currentIndex < previousIndex  // compare by item index, not offset
            } else {
                currentOffset < previousOffset
            }
            previousIndex = currentIndex
            previousOffset = currentOffset
            scrollingUp
        }.also {
            previousIndex = lazyListState.firstVisibleItemIndex
            previousOffset = lazyListState.firstVisibleItemScrollOffset
        }
    }

    RevealBottomBarWhenNotScrollable(lazyListState) {
        onBottomBarVisibilityToggle(true)
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(lazyListState.isScrollInProgress) {
        if(lazyListState.isScrollInProgress){
            exoPlayer.pause()
        }
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            val summary = state.syncSummary
            // Keep the last non-null summary so the exit animation doesn't render an empty card.
            var lastSummary by remember { mutableStateOf(summary) }
            if (summary != null) lastSummary = summary
            Column {
                FeedTopBar(
                    onFilterClick = { showSheet = true },
                    scrollBehavior = scrollBehavior,
                )
                AnimatedVisibility(
                    visible = summary != null && summary.pendingCount > 0 && !state.isSyncCardDismissed,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    val shown = lastSummary ?: return@AnimatedVisibility
                    SyncStatusBanner(
                        summary = shown,
                        onClick = onNavigateToSyncStatus,
                        onDismiss = { onEvent(FeedEvents.DismissSyncCard) },
                    )
                }
            }
        },
        floatingActionButton = {

            val items = listOf(
                Triple(
                    MemoryEntryMode.CreateMemory,
                    Icons.Default.AddCircle,
                    "Create Memory"
                ),
                Triple(MemoryEntryMode.EditImage, Icons.Outlined.Edit, "Edit Media"),
            )



            FloatingActionButtonMenu(
                modifier = Modifier.animateFloatingActionButton(
                    visible = isScrollingUp,
                    alignment = Alignment.TopCenter,
                ),
                expanded = expandFab,
                button = {
                    ToggleFloatingActionButton(
                        checked = expandFab,
                        onCheckedChange = {
                            expandFab = it
                        },
                        containerColor = ToggleFloatingActionButtonDefaults.containerColor(
                            initialColor = MaterialTheme.colorScheme.tertiary,
                            finalColor = MaterialTheme.colorScheme.primary,
                        ),
                        containerSize = { 62.dp },
                        containerCornerRadius = { 22.dp },
                    ) {
                        Icon(
                            imageVector = if (expandFab) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = if (expandFab) "Close create menu" else "Create a memory",
                            tint = if (expandFab) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onTertiary
                            }
                        )
                    }
                }
            ) {
                items.forEachIndexed { index, item ->
                    FloatingActionButtonMenuItem(
                        onClick = {
                            expandFab = false
                            currentMemoryEntryMode = item.first
                            if (currentMemoryEntryMode == MemoryEntryMode.CreateMemory) {
                                onNavigateToMemoryCreate(
                                    AppScreen.Memory(
                                        memoryId = null,
                                        emptyList()
                                    )
                                )
                                return@FloatingActionButtonMenuItem
                            }
                            if (currentMemoryEntryMode == MemoryEntryMode.EditImage) {
                                onBottomBarVisibilityToggle(false)
                                onNavigateToImageEdit(AppScreen.MediaEdit)
                            }
                        },
                        text = { Text(item.third) },
                        icon = {
                            Icon(
                                imageVector = item.second,
                                contentDescription = null
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

        }
    ) { innerPadding ->
        PagedListContainer(
            items = memories,
            modifier = Modifier.padding(innerPadding),
            lazyListState = lazyListState,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            itemKey = { it.key },
            itemContentType = { it::class },
        ) { item ->
            when (item) {
                is MemoryListItem.DateHeader -> DayHeader(
                    timestamp = item.timestamp,
                    modifier = Modifier.animateItem()
                )

                is MemoryListItem.Entry -> {
                    val memory = item.memory
                    val isPlayerActive = activeKey.value == item.key

                    MemoryItemCard(
                        modifier = Modifier.animateItem(),
                        memoryItem = memory,
                        isPlayerActive = isPlayerActive,
                        headerDay = item.headerDate,
                        onClick = {
                            onNavigateToMemoryDetail(AppScreen.MemoryDetail(memory.memory.memoryId))
                        },
                        onHideButtonClick = {
                            onEvent(
                                FeedEvents.Action(
                                    MemoryAction.ToggleHidden(
                                        memory.memory.memoryId,
                                        memory.memory.hidden
                                    )
                                )
                            )
                        },
                        onFavouriteButtonClick = {
                            onEvent(
                                FeedEvents.Action(
                                    MemoryAction.ToggleFavourite(
                                        memory.memory.memoryId,
                                        memory.memory.favourite
                                    )
                                )
                            )
                        },
                        onDeleteButtonClick = {
                            currentItem = memory
                            showDeleteDialog = true
                        },
                        player = exoPlayer
                    )
                }
            }
        }

        if (currentItem != null && (showDeleteDialog || state.isDeleting)) {
            val hideSheet = {
                sheetState.hideWithCallback(scope) { showDeleteDialog = false }
            }
            MemoryDeleteBottomSheet(
                memoryTitle = currentItem!!.memory.title,
                mediaCount = currentItem!!.mediaList.size,
                onDismiss = {
                    hideSheet()
                },
                onConfirm = {
                    onEvent(
                        FeedEvents.Action(
                            MemoryAction.Delete(
                                currentItem!!.memory,
                                currentItem!!.mediaList.map { it -> it.uri })
                        )
                    )
                    hideSheet()
                },
                state = sheetState,
                isLoading = state.isDeleting
            )

        }
        if (showSheet) {
            FilterActionSheet(
                onDismiss = {
                    showSheet = false
                    onEvent(FeedEvents.ResetFilterState)
                },
                onReset = {
                    onEvent(FeedEvents.ResetFilterState)
                },
                onApplyFilter = {
                    onEvent(FeedEvents.ApplyFilter)
                    showSheet = false
                    scope.launch {
                        lazyListState.scrollToItem(0)
                    }
                },
                state = state,
                title = "Filter & sort",
                sheetState = sheetState,
                onFetchTypeClick = { type ->
                    onEvent(FeedEvents.ChangeFetchType(type))
                },
                onSortByClick = { sortType ->
                    onEvent(FeedEvents.ChangeSortType(sortType))
                },
                onOrderByClick = { orderType ->
                    onEvent(FeedEvents.ChangeSortOrderBy(orderType))
                },
                fetchTypeEntries = FetchType.entries,
                sortByEntries = SortType.entries,
            )
        }
    }
}

@Preview
@Composable
fun FeedScreenPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        val previewMemories = List(30) { MemoryListItem.Entry(MemoryWithMediaModel()) }
        FeedScreen(
            state = FeedState(),
            onEvent = {},
            memories = flowOf(PagingData.from<MemoryListItem>(previewMemories)).collectAsLazyPagingItems()
        )
    }
}

