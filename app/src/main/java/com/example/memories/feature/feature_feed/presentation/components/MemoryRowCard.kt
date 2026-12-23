package com.example.memories.feature.feature_feed.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.formatTime
import com.example.memories.core.util.isSameDayAs
import com.example.memories.feature.feature_feed.presentation.feed.components.countLabel
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/**
 * Compact memory row: thumbnail, date, title and media count (or the text when there is no media).
 * @param headerDay the day header this row sits under; the memory's own date is hidden when it matches.
 * @param highlight text to color wherever it appears in the title, such as a search query.
 */
@Composable
fun MemoryRowCard(
    memoryItem: MemoryWithMediaModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    headerDay: Long? = null,
    highlight: String = "",
    onLongClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {},
) {
    val memory = memoryItem.memory
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = shape,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                memoryItem.mediaList.firstOrNull()?.let { MemoryThumbnail(it) }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    memory.memoryForTimeStamp?.takeUnless {
                        headerDay != null && it.isSameDayAs(headerDay)
                    }?.let { date ->
                        Text(
                            text = date.formatTime(format = "dd MMM yyyy").uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = memory.title.highlighted(highlight, colors.tertiary),
                        fontFamily = Fraunces,
                        fontSize = 17.sp,
                        lineHeight = 21.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val detail = memoryItem.mediaList.countLabel() ?: memory.content
                    if (detail.isNotBlank()) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                trailingContent()
            }
            footer()
        }
    }
}

private fun String.highlighted(query: String, color: Color) = buildAnnotatedString {
    append(this@highlighted)
    if (query.isBlank()) return@buildAnnotatedString
    var start = this@highlighted.indexOf(query, ignoreCase = true)
    while (start >= 0) {
        addStyle(SpanStyle(color = color), start, start + query.length)
        start = this@highlighted.indexOf(query, start + query.length, ignoreCase = true)
    }
}

@Composable
private fun MemoryThumbnail(media: MediaModel) {
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = media.uri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (media.type.isVideoFile()) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Video",
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryRowCardPreview() {
    MemoriesTheme {
        MemoryRowCard(
            memoryItem = MemoryWithMediaModel(
                memory = MemoryModel(
                    title = "Hospital week",
                    content = "",
                    memoryForTimeStamp = 1_791_000_000_000,
                ),
                mediaList = List(4) { MediaModel(memoryId = "", uri = "") },
            ),
            onClick = {},
        )
    }
}
