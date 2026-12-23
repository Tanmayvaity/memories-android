package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.formatDate
import com.example.memories.core.util.toLocalDate
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.Sage
import com.example.memories.ui.theme.SageDark

/**
 * A fixed-width, self-contained card that renders a memory (hero media + title + date + note +
 * tags + branding). Designed to be captured to a bitmap and shared.
 */
@Composable
fun MemoryShareCard(
    memory: MemoryWithMediaModel,
    modifier: Modifier = Modifier
) {
    val previewMode = LocalInspectionMode.current
    val item = memory.memory
    val hero = memory.mediaList.firstOrNull()

    Card(
        modifier = modifier.width(320.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            // Hero
            if (hero?.uri != null) {
                AsyncImage(
                    model = if (previewMode) R.drawable.ic_launcher_background else hero.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(158.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.tertiary,
                                    if (LocalTheme.current) SageDark else Sage
                                )
                            )
                        )
                )
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = item.title,
                    fontFamily = Fraunces,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = (item.memoryForTimeStamp ?: item.timeStamp.toLocalDate())
                        .formatDate(format = "d MMMM yyyy"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (item.content.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (memory.tagsList.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    MemoryTagChips(tags = memory.tagsList.take(6))
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_memory),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Memories",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MemoryShareCardPreview() {
    MemoriesTheme {
        MemoryShareCard(memory = MemoryWithMediaModel())
    }
}
