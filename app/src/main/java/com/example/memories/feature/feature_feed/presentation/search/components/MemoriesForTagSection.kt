package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel

// Tile shapes repeat in this order so the two columns stay uneven.
private val TILE_RATIOS = listOf(0.85f, 1.2f, 1.25f, 0.9f)

fun LazyStaggeredGridScope.memoriesForTagSection(
    memoriesForTag: LazyPagingItems<MemoryWithMediaModel>,
    onMemoryClick: (String) -> Unit,
    onNavigateToMemoryCreate: () -> Unit = {}
) {
    if (memoriesForTag.itemCount > 0) {
        items(
            key = { index -> memoriesForTag[index]?.memory?.memoryId ?: index },
            count = memoriesForTag.itemCount
        ) { index ->
            val item = memoriesForTag[index] ?: return@items
            MemoryTile(
                memoryItem = item,
                onClick = { onMemoryClick(item.memory.memoryId) },
                // Text-only tiles take the height of their text.
                modifier = if (item.mediaList.isEmpty()) Modifier.fillMaxWidth()
                else Modifier.fillMaxWidth().aspectRatio(TILE_RATIOS[index % TILE_RATIOS.size]),
            )
        }
    } else if (memoriesForTag.loadState.refresh is LoadState.NotLoading) {
        item(span = StaggeredGridItemSpan.FullLine) {
            SectionEmptyRow(
                icon = R.drawable.ic_feed,
                text = "No memories with this tag yet",
                actionText = "Create",
                onActionClick = onNavigateToMemoryCreate,
            )
        }
    }
}
