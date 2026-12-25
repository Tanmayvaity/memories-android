package com.example.memories.feature.feature_feed.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.memories.core.presentation.components.AppendStateFooter
import com.example.memories.core.presentation.components.ErrorStateCard

private const val LOADING_ITEM_COUNT = 5

@Composable
fun <T : Any> PagedListContainer(
    items: LazyPagingItems<T>,
    loadingItem: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(16.dp),
    emptyContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "No memories found")
        }
    },
    errorContent: @Composable (Throwable) -> Unit = {
        ErrorStateCard(
            reasonText = "Unknown error occurred while fetching memories"
        ) { }
    },
    itemKey: ((T) -> Any)? = null,
    itemContentType: ((T) -> Any?)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val refresh = items.loadState.refresh

    when {
        refresh is LoadState.Loading && items.itemCount == 0 -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = verticalArrangement,
                userScrollEnabled = false,
            ) {
                items(LOADING_ITEM_COUNT) { loadingItem() }
            }
        }

        refresh is LoadState.Error && items.itemCount == 0 -> {
            errorContent(refresh.error)
        }

        items.itemCount == 0 -> {
            emptyContent()
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = contentPadding,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = verticalArrangement,
            ) {
                items(
                    count = items.itemCount,
                    key = itemKey?.let { items.itemKey(it) },
                    contentType = itemContentType?.let { items.itemContentType(it) } ?: {null}
                ) { index ->
                    items[index]?.let { item -> itemContent(item) }
                }

                item {
                    AppendStateFooter(
                        appendState = items.loadState.append,
                        onRetry = { items.retry() },
                        loadingContent = loadingItem
                    )
                }
            }
        }
    }
}