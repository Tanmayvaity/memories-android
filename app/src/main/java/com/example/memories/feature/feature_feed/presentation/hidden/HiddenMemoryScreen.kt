package com.example.memories.feature.feature_feed.presentation.hidden

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.AppTopBar
import com.example.memories.core.presentation.components.MemoryDeleteBottomSheet
import com.example.memories.core.util.hideWithCallback
import com.example.memories.feature.feature_feed.presentation.common.MemoryAction
import com.example.memories.feature.feature_feed.presentation.common.MemoryListItem
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCard
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCardPlaceholder
import com.example.memories.feature.feature_feed.presentation.components.PagedListContainer
import com.example.memories.feature.feature_feed.presentation.components.SearchTextField
import com.example.memories.feature.feature_feed.presentation.feed.components.DayHeader
import com.example.memories.feature.feature_feed.presentation.feed.components.MemoryCardFooter
import com.example.memories.feature.feature_feed.presentation.feed.components.MemoryItemCard
import com.example.memories.feature.feature_other.domain.model.LockDuration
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
    val state by viewModel.state.collectAsStateWithLifecycle()
    HiddenMemoryScreen(
        state = state,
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
    state: HiddenMemoryState? = null,
    inputText: String = "",
    memories: LazyPagingItems<MemoryListItem>,
    onEvent: (HiddenMemoryEvents) -> Unit = {},
    onNavigateToMemoryDetail: (AppScreen.MemoryDetail) -> Unit = {},
    onBack: () -> Unit = {}
) {

    val focusManager = LocalFocusManager.current
    var showDeleteSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentItem by remember { mutableStateOf<MemoryWithMediaModel?>(null) }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            AppTopBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Hidden memories",
                            fontFamily = Fraunces,
                            fontSize = 23.sp,
                        )
                        state?.let { LockStatusChip(isLockSet = it.isLockSet) }
                    }
                },
                showDivider = false,
                showNavigationIcon = true,
                onNavigationIconClick = {
                    onBack()
                }

            )
        },
        bottomBar = {
            state?.let { LockNote(isLockSet = it.isLockSet, lockDuration = it.lockDuration) }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            state?.let {
                Text(
                    text = it.summaryText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
                )
            }
            SearchTextField(
                modifier = Modifier.padding(horizontal = 20.dp),
                value = inputText,
                onValueChange = { input ->
                    onEvent(HiddenMemoryEvents.InputTextChange(input))
                }
            )
            PagedListContainer(
                items = memories,
                loadingItem = { MemoryRowCardPlaceholder() },
                lazyListState = lazyListState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemKey = { it.key },
                itemContentType = { it::class },
            ) { item ->
                when (item) {
                    is MemoryListItem.DateHeader -> DayHeader(
                        date = item.date,
                        modifier = Modifier.animateItem()
                    )

                    is MemoryListItem.Entry -> {
                        val memory = item.memory
                        val openMemory = {
                            onNavigateToMemoryDetail(AppScreen.MemoryDetail(memory.memory.memoryId))
                        }
                        val unhide = {
                            onEvent(
                                HiddenMemoryEvents.Action(
                                    MemoryAction.ToggleHidden(memory.memory.memoryId, memory.memory.hidden)
                                )
                            )
                        }
                        val toggleFavourite = {
                            onEvent(
                                HiddenMemoryEvents.Action(
                                    MemoryAction.ToggleFavourite(memory.memory.memoryId, memory.memory.favourite)
                                )
                            )
                        }
                        val askToDelete = {
                            currentItem = memory
                            showDeleteSheet = true
                        }
                        // Text-only memories have no thumbnail, so they use the Feed card instead of the row.
                        if (memory.mediaList.isEmpty()) {
                            MemoryItemCard(
                                modifier = Modifier.animateItem(),
                                memoryItem = memory,
                                headerDay = item.headerDate,
                                onClick = openMemory,
                                onHideButtonClick = unhide,
                                onFavouriteButtonClick = toggleFavourite,
                                onDeleteButtonClick = askToDelete,
                            )
                        } else {
                            MemoryRowCard(
                                modifier = Modifier.animateItem(),
                                memoryItem = memory,
                                headerDay = item.headerDate,
                                onClick = openMemory,
                                footer = {
                                    MemoryCardFooter(
                                        modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                                        memoryItem = memory,
                                        onFavouriteClick = toggleFavourite,
                                        onHideClick = unhide,
                                        onDeleteClick = askToDelete,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        if (showDeleteSheet && currentItem != null) {
            val hideSheet = {
                sheetState.hideWithCallback(scope) { showDeleteSheet = false }
            }

            MemoryDeleteBottomSheet(
                memoryTitle = currentItem!!.memory.title,
                mediaCount = currentItem!!.mediaList.size,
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


/** "Locked" when a lock method is set, otherwise "Hidden". */
@Composable
private fun LockStatusChip(isLockSet: Boolean) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(if (isLockSet) R.drawable.ic_lock else R.drawable.ic_hidden),
                contentDescription = null,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = if (isLockSet) "Locked" else "Hidden",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/** Bottom note saying when the screen locks again, from the lock settings. */
@Composable
private fun LockNote(isLockSet: Boolean, lockDuration: LockDuration) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_time),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = if (isLockSet) lockDuration.noteText() else "No lock is set for hidden memories",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun LockDuration.noteText(): String = when (this) {
    LockDuration.IMMEDIATELY -> "Locks again as soon as you leave"
    LockDuration.ONE_MINUTE -> "Locks again one minute after you unlock"
    LockDuration.THIRTY_MINUTES -> "Locks again 30 minutes after you unlock"
}

private fun HiddenMemoryState.summaryText(): String {
    val count = "$hiddenCount ${if (hiddenCount == 1) "memory" else "memories"} kept out of the feed."
    val where = if (isSyncEnabled) "They also sync to your account."
    else "They stay on this device and never leave it unless you say so."
    return "$count $where"
}

@Preview
@Composable
private fun HiddenMemoryScreenPreview() {
    val previewMemories = List(30) { MemoryListItem.Entry(MemoryWithMediaModel()) }
    MemoriesTheme {
        HiddenMemoryScreen(
            state = HiddenMemoryState(hiddenCount = 30, isLockSet = true),
            memories = flowOf(PagingData.from<MemoryListItem>(previewMemories)).collectAsLazyPagingItems()
        )
    }
}
