package com.example.memories.feature.feature_feed.presentation.tags.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.util.toTagColor
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import com.example.memories.ui.theme.MemoriesTheme

/** One tag: its color, name and memory count. The ⋮ button and a long press both open its actions. */
@Composable
fun TagCard(
    tag: TagWithMemoryCountModel,
    onClick: () -> Unit,
    onOpenActions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onOpenActions),
        shape = shape,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            val swatch = RoundedCornerShape(4.dp)
            Spacer(
                modifier = Modifier
                    .size(12.dp)
                    .background(tag.color.toTagColor(), swatch)
                    // Keeps colors that are close to the card's own visible.
                    .border(1.dp, colors.outline, swatch),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = tag.tagLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = memoryCountLabel(tag.memoryCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            IconButton(onClick = onOpenActions) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Options for ${tag.tagLabel}",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** "1 memory", "124 memories". */
fun memoryCountLabel(count: Int): String = "$count ${if (count == 1) "memory" else "memories"}"

@PreviewLightDark
@Composable
private fun TagCardPreview() {
    MemoriesTheme {
        TagCard(
            tag = TagWithMemoryCountModel(
                tagId = "1",
                tagLabel = "travel",
                memoryCount = 124,
                color = "#B4542A",
            ),
            onClick = {},
            onOpenActions = {},
        )
    }
}
