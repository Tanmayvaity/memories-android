package com.example.memories.feature.feature_feed.presentation.tags_with_memory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCard
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCardPlaceholder
import com.example.memories.feature.feature_feed.presentation.components.PagedListContainer
import com.example.memories.feature.feature_feed.presentation.search.components.EmptyResultPlaceHolder
import com.example.memories.feature.feature_feed.presentation.tags.components.memoryCountLabel
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

@Composable
fun TagWithMemoryRoot(
    modifier: Modifier = Modifier,
    viewmodel : TagWithMemoryViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToMemory : (AppScreen.MemoryDetail) -> Unit
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val memories =  viewmodel.memoriesForTag.collectAsLazyPagingItems()
    TagWithMemoryScreen(
        state = state,
        onEvent = viewmodel::onEvent,
        onBack = onBack,
        onNavigateToMemory = onNavigateToMemory,
        memories = memories
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagWithMemoryScreen(
    modifier: Modifier = Modifier,
    state : TagWithMemoryState = TagWithMemoryState(),
    onEvent : (TagWithMemoryEvents) -> Unit = {},
    onBack : () -> Unit = {},
    onNavigateToMemory: (AppScreen.MemoryDetail) -> Unit = {},
    memories : LazyPagingItems<MemoryWithMediaModel>
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TagTopBar(
                label = state.label.orEmpty(),
                memoryCount = state.memoryCount,
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        // A Box, because the empty and error states ignore the list's modifier.
        Box(modifier = Modifier.padding(innerPadding)) {
            PagedListContainer(
                items = memories,
                loadingItem = { MemoryRowCardPlaceholder() },
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemKey = { it.memory.memoryId },
                emptyContent = {
                    EmptyResultPlaceHolder(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        showTextOnly = true,
                        emptyText = "No memories with this tag yet"
                    )
                },
            ) { item ->
                MemoryRowCard(
                    modifier = Modifier.animateItem(),
                    memoryItem = item,
                    onClick = {
                        onNavigateToMemory(AppScreen.MemoryDetail(memoryId = item.memory.memoryId))
                    },
                )
            }
        }
    }
}

/** Large tag name that shrinks into the bar on scroll. The memory count stays under it. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TagTopBar(
    label: String,
    memoryCount: Int?,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    TwoRowsTopAppBar(
        title = { expanded ->
            Text(
                text = "#$label",
                fontFamily = Fraunces,
                fontSize = if (expanded) 40.sp else 22.sp,
                // Long names shrink before they are cut off.
                autoSize = if (expanded) TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 40.sp) else null,
                lineHeight = if (expanded) 44.sp else 26.sp,
                letterSpacing = 0.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = if (expanded) 6.dp else 0.dp),
            )
        },
        subtitle = { expanded ->
            Text(
                // Blank until the count is loaded, so the name doesn't jump.
                text = memoryCount?.let { memoryCountLabel(it) }.orEmpty(),
                style = if (expanded) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (expanded) {
                    Modifier.padding(start = 6.dp, top = 6.dp, end = 6.dp, bottom = 8.dp)
                } else {
                    Modifier
                },
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back to previous screen",
                )
            }
        },
        expandedHeight = 152.dp,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@PreviewLightDark
@Composable
private fun TagWithMemoryScreenPreview() {
    MemoriesTheme {
        val previewMemories = List(5) {
            MemoryWithMediaModel(
                memory = MemoryModel(
                    memoryId = "$it",
                    title = "Party Time",
                    content = "Some Content",
                    memoryForTimeStamp = LocalDate.of(2026, 10, 2),
                )
            )
        }
        TagWithMemoryScreen(
            state = TagWithMemoryState(
                label = "travel",
                memoryCount = 5,
            ),
            memories = flowOf(PagingData.from(previewMemories)).collectAsLazyPagingItems()
        )
    }
}
