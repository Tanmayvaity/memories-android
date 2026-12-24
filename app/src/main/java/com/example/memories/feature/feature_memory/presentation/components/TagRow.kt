package com.example.memories.feature.feature_memory.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.core.domain.model.TagModel
import com.example.memories.ui.theme.MemoriesTheme

/** The tags of the memory; the first one is clay, like on the detail screen. Ends with "Add tag". */
@Composable
fun TagRow(
    tags: List<TagModel>,
    onAddClick: () -> Unit,
    onTagClick: (TagModel) -> Unit,
    onRemoveClick: (TagModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        tags.forEachIndexed { index, tag ->
            RemovableTagChip(
                label = tag.label,
                isFirst = index == 0,
                onClick = { onTagClick(tag) },
                onRemoveClick = { onRemoveClick(tag) }
            )
        }
        AddTagChip(onClick = onAddClick)
    }
}

/** Tapping the name opens the tag, tapping the cross takes it off this memory. */
@Composable
private fun RemovableTagChip(
    label: String,
    isFirst: Boolean,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (isFirst) colors.tertiaryContainer else colors.secondaryContainer,
        contentColor = if (isFirst) colors.onTertiaryContainer else colors.onSecondaryContainer,
        modifier = Modifier.height(36.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f, fill = false)
                    .clickable(onClickLabel = "Open tag", onClick = onClick)
                    .padding(start = 13.dp, end = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$label",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .clickable(onClick = onRemoveClick)
                    .padding(start = 6.dp, end = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "Remove tag $label",
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun AddTagChip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.height(36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 13.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "Add tag",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun TagRowPreview() {
    MemoriesTheme {
        TagRow(
            tags = listOf("travel", "family", "monsoon").map { TagModel(label = it) },
            onAddClick = {},
            onTagClick = {},
            onRemoveClick = {}
        )
    }
}
