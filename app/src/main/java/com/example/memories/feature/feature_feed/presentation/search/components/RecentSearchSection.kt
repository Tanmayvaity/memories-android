package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.ErrorStateCard
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.common.SectionStateContainer
import com.example.memories.ui.theme.MemoriesTheme

/** Memories opened from the search results, as chips. */
@Composable
fun RecentSearchSection(
    searchState: SectionState<List<MemoryWithMediaModel>>,
    modifier: Modifier = Modifier,
    onRecentSearchItemClick: (String) -> Unit = {},
    onClearAllClick: () -> Unit = {},
    onDeleteSearchClick: (String) -> Unit = {},
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 20.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(text = "Recent searches")
            if (searchState is SectionState.Success) {
                TextButton(onClick = onClearAllClick) {
                    Text(text = "Clear all", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        SectionStateContainer(
            state = searchState,
            loadingContent = {},
            emptyContent = {
                Text(
                    text = "Memories you open from search will show up here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            },
            errorContent = {
                ErrorStateCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    onRetryClick = {},
                )
            },
            successContent = { recentSearches ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(recentSearches, key = { it.memory.memoryId }) { item ->
                        RecentSearchChip(
                            modifier = Modifier.animateItem(),
                            memoryItem = item,
                            onClick = { onRecentSearchItemClick(item.memory.memoryId) },
                            onRemoveClick = { onDeleteSearchClick(item.memory.memoryId) },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun RecentSearchChip(
    memoryItem: MemoryWithMediaModel,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val media = memoryItem.mediaList.firstOrNull()
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(start = if (media != null) 6.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (media != null) {
                AsyncImage(
                    model = media.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(36.dp)
                        .clip(CircleShape),
                )
            }
            Text(
                text = memoryItem.memory.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp),
            )
            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove ${memoryItem.memory.title} from recent searches",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecentSearchSectionPreview() {
    MemoriesTheme {
        Surface {
            RecentSearchSection(
                searchState = SectionState.Success(List(3) { MemoryWithMediaModel() }),
            )
        }
    }
}
