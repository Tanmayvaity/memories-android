package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.formatDate
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import java.time.LocalDate

/** Memory tile sized by the caller: the first photo or video with the title over it, or a paper card when there is no media. */
@Composable
fun MemoryTile(
    memoryItem: MemoryWithMediaModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleSize: TextUnit = 16.sp,
    showDate: Boolean = true,
) {
    val media = memoryItem.mediaList.firstOrNull()
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = if (media != null) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = if (media != null) Color.White else colors.onSurface,
        border = if (media != null) null else BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Box {
            if (media != null) {
                AsyncImage(
                    model = media.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                // Keeps the white title readable on bright photos.
                Box(Modifier.matchParentSize().background(PhotoScrim))
                if (media.type.isVideoFile()) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Video",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(20.dp),
                    )
                }
            }
            TileText(
                memory = memoryItem.memory,
                titleSize = titleSize,
                showDate = showDate,
                showContent = media == null,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            )
        }
    }
}

@Composable
private fun TileText(
    memory: MemoryModel,
    titleSize: TextUnit,
    showDate: Boolean,
    showContent: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val date = memory.memoryForTimeStamp
        if (showDate && date != null) {
            Text(
                text = date.formatDate(format = "dd MMM yyyy").uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                maxLines = 1,
            )
        }
        Text(
            text = memory.title,
            fontFamily = Fraunces,
            fontSize = titleSize,
            lineHeight = titleSize * 1.2f,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (showContent && memory.content.isNotBlank()) {
            Text(
                text = memory.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val PhotoScrim = Brush.verticalGradient(
    0.35f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.72f),
)

@PreviewLightDark
@Composable
private fun MemoryTilePreview() {
    MemoriesTheme {
        MemoryTile(
            memoryItem = MemoryWithMediaModel(
                memory = MemoryModel(
                    title = "Trip to the Hills",
                    content = "A peaceful day in the mountains",
                    memoryForTimeStamp = LocalDate.of(2026, 10, 2),
                ),
                mediaList = listOf(MediaModel(memoryId = "", uri = "")),
            ),
            onClick = {},
            modifier = Modifier.size(width = 222.dp, height = 140.dp),
        )
    }
}
