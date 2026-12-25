package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.ErrorStateCard
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.common.SectionStateContainer

@Composable
fun RecentMemoriesSection(
    recentMemoriesState: SectionState<List<MemoryWithMediaModel>>,
    onItemClick: (String) -> Unit,
    onNavigateToMemoryCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Recent memories", modifier = Modifier.padding(horizontal = 20.dp))
        SectionStateContainer(
            state = recentMemoriesState,
            loadingContent = {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = false,
                ) {
                    items(5) {
                        ShimmerBox(Modifier.size(width = 112.dp, height = 136.dp), radius = 20.dp)
                    }
                }
            },
            emptyContent = {
                SectionEmptyRow(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    icon = R.drawable.ic_feed,
                    text = "No memories yet",
                    actionText = "Create",
                    onActionClick = onNavigateToMemoryCreate,
                )
            },
            errorContent = { errorText ->
                ErrorStateCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    reasonText = errorText ?: "Check your connection",
                    onRetryClick = {},
                )
            },
            successContent = { memories ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(memories, key = { it.memory.memoryId }) { item ->
                        MemoryTile(
                            memoryItem = item,
                            onClick = { onItemClick(item.memory.memoryId) },
                            titleSize = 14.sp,
                            showDate = false,
                            modifier = Modifier.size(width = 112.dp, height = 136.dp),
                        )
                    }
                }
            },
        )
    }
}
