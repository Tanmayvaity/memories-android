package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.presentation.components.ErrorStateCard
import com.example.memories.core.presentation.components.ShimmerChips
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.common.SectionStateContainer
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun ExploreByCategorySection(
    tagsState: SectionState<List<TagModel>>,
    selectedTagId: String?,
    modifier: Modifier = Modifier,
    onTagSelected: (TagModel) -> Unit = {},
    onCreateTagClick: () -> Unit = {},
    lazyListState: LazyListState = rememberLazyListState(),
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Explore by tag", modifier = Modifier.padding(horizontal = 20.dp))
        SectionStateContainer(
            state = tagsState,
            loadingContent = {
                // 6dp above and below: the real chips take 48dp to stay easy to tap.
                ShimmerChips(
                    chipHeight = 36.dp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            },
            emptyContent = {
                SectionEmptyRow(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    icon = R.drawable.ic_tag,
                    text = "No tags yet",
                    actionText = "Create tag",
                    onActionClick = onCreateTagClick,
                )
            },
            errorContent = { errorText ->
                ErrorStateCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    reasonText = errorText ?: "Check your connection",
                    onRetryClick = {},
                )
            },
            successContent = { tags ->
                LazyRow(
                    state = lazyListState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(tags, key = { it.tagId }) { tag ->
                        TagFilterChip(
                            label = tag.label,
                            selected = tag.tagId == selectedTagId,
                            onClick = { onTagSelected(tag) },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun TagFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Text(
            text = "#$label",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ExploreByCategorySectionPreview() {
    val tags = listOf("travel", "family", "anime").map { TagModel(label = it) }
    MemoriesTheme {
        Surface {
            ExploreByCategorySection(
                tagsState = SectionState.Success(tags),
                selectedTagId = tags.first().tagId,
            )
        }
    }
}
