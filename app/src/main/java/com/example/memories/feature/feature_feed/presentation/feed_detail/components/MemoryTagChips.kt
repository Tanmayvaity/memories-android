package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.domain.model.TagModel
import com.example.memories.ui.theme.MemoriesTheme

/** All tags of a memory as "#label" chips; the first one is clay, like on the feed card. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryTagChips(
    tags: List<TagModel>,
    modifier: Modifier = Modifier,
    onTagClick: ((TagModel) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEachIndexed { index, tag ->
            Surface(
                shape = CircleShape,
                color = if (index == 0) colors.tertiaryContainer else colors.secondaryContainer,
                contentColor = if (index == 0) colors.onTertiaryContainer else colors.onSecondaryContainer,
                modifier = if (onTagClick == null) Modifier else Modifier
                    .clip(CircleShape)
                    .clickable { onTagClick(tag) },
            ) {
                Text(
                    text = "#${tag.label}",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryTagChipsPreview() {
    MemoriesTheme {
        MemoryTagChips(tags = listOf("travel", "family", "monsoon").map { TagModel(label = it) })
    }
}
