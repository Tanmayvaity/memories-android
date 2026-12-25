package com.example.memories.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey

private const val LOADING_TILE_COUNT = 12

@Composable
fun <T : Any> PagedMediaGrid(
    items: LazyPagingItems<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    columns: Int = 2,
    loadingAspectRatio: Float = 1f,
    emptyText: String = "No media found",
    itemContent: @Composable (T) -> Unit
) {
    val refresh = items.loadState.refresh

    when {
        refresh is LoadState.Loading && items.itemCount == 0 -> {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columns),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                userScrollEnabled = false,
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                items(LOADING_TILE_COUNT) {
                    ShimmerBox(Modifier.fillMaxWidth().aspectRatio(loadingAspectRatio), radius = 18.dp)
                }
            }
        }

        refresh is LoadState.Error && items.itemCount == 0 -> {
            ErrorStateCard(reasonText = refresh.error.message.toString()) {
                items.retry()
            }
        }

        items.itemCount == 0 -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columns),
                state = gridState,
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                items(
                    count = items.itemCount,
                    key = items.itemKey { key(it) }
                ) { index ->
                    items[index]?.let { item ->
                        itemContent(item)
                    }
                }
                item(span = StaggeredGridItemSpan.FullLine) {
                    AppendStateFooter(
                        appendState = items.loadState.append,
                        onRetry = { items.retry() },
                        loadingContent = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(columns) {
                                    ShimmerBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(loadingAspectRatio),
                                        radius = 18.dp
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}