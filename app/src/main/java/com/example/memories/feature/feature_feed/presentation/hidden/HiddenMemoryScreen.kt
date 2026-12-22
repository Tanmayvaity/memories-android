package com.example.memories.feature.feature_feed.presentation.hidden


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.AppTopBar
import com.example.memories.core.presentation.components.MemoryDeleteBottomSheet
import com.example.memories.core.util.hideWithCallback
import com.example.memories.core.util.rememberSettledActiveKey
import com.example.memories.feature.feature_feed.presentation.common.MemoryAction
import com.example.memories.feature.feature_feed.presentation.common.MemoryListItem
import com.example.memories.feature.feature_feed.presentation.components.PagedListContainer
import com.example.memories.feature.feature_feed.presentation.components.SearchTextField
import com.example.memories.feature.feature_feed.presentation.feed.components.DayHeader
import com.example.memories.feature.feature_feed.presentation.feed.components.MemoryItemCard
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf

@Composable
fun HiddenMemoryRoot(
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit = {},
    onBack: () -> Unit,
    viewModel: HiddenMemoryViewModel = hiltViewModel()
) {
    val memories = viewModel.memories.collectAsLazyPagingItems()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    HiddenMemoryScreen(
        memories = memories,
        inputText = inputText,
        onEvent = viewModel::onEvent,
        onNavigateToMemoryDetail = onNavigateToMemoryDetail,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenMemoryScreen(
    modifier: Modifier = Modifier,
    inputText: String = "",
    memories: LazyPagingItems<MemoryListItem>,
    onEvent: (HiddenMemoryEvents) -> Unit = {},
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit = {},
    onBack: () -> Unit = {}
) {

    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var showDeleteSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentItem by remember { mutableStateOf<MemoryWithMediaModel?>(null) }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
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

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }


    LaunchedEffect(lazyListState.isScrollInProgress) {
        if(lazyListState.isScrollInProgress){
            exoPlayer.pause()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = {
                    Text(
                        text = "Hidden memories",
                        fontFamily = Fraunces,
                        fontSize = 23.sp,
                    )
                },
                showDivider = false,
                showNavigationIcon = true,
                onNavigationIconClick = {
                    onBack()
                }

            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            SearchTextField(
                modifier = Modifier.padding(horizontal = 20.dp),
                value = inputText,
                onValueChange = { input ->
                    onEvent(HiddenMemoryEvents.InputTextChange(input))
                }
            )
            PagedListContainer(
                items = memories,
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            memoryItem = memory,
                            headerDay = item.headerDate,
                            onClick = {
                                onNavigateToMemoryDetail(AppScreen.MemoryDetail(memory.memory.memoryId))
                            },
                            onHideButtonClick = {
                                onEvent(
                                    HiddenMemoryEvents.Action(
                                        MemoryAction.ToggleHidden(
                                            memory.memory.memoryId,
                                            memory.memory.hidden
                                        )
                                    )
                                )
                            },
                            onFavouriteButtonClick = {
                                onEvent(
                                    HiddenMemoryEvents.Action(
                                        MemoryAction.ToggleFavourite(
                                            memory.memory.memoryId,
                                            memory.memory.favourite
                                        )
                                    )
                                )
                            },
                            onDeleteButtonClick = {
                                currentItem = memory
                                showDeleteSheet = true
                            },
                            isPlayerActive = isPlayerActive,
                            player = exoPlayer
                        )
                    }
                }
            }
        }

        if (showDeleteSheet && currentItem != null) {
            val hideSheet = {
                sheetState.hideWithCallback(scope) { showDeleteSheet = false }
            }

            MemoryDeleteBottomSheet(
                onDismiss = {
                    hideSheet()
                },
                onConfirm = {

                    onEvent(
                        HiddenMemoryEvents.Action(
                            MemoryAction.Delete(
                                currentItem!!.memory,
                                currentItem!!.mediaList.map { it -> it.uri })
                        )
                    )
                    hideSheet()
                },
                state = sheetState,
            )
        }
    }
}


@Preview
@Composable
private fun HiddenMemoryScreenPreview() {
    val previewMemories = List(30) { MemoryListItem.Entry(MemoryWithMediaModel()) }
    MemoriesTheme {
        HiddenMemoryScreen(
            memories = flowOf(PagingData.from<MemoryListItem>(previewMemories)).collectAsLazyPagingItems()
        )
    }
}