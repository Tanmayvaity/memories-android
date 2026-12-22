package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch

/**
 * Previews a memory's share card and, on confirm, captures it to a bitmap (via a [GraphicsLayer])
 * and hands it back through [onShare].
 */
@Composable
fun ShareMemoryCardDialog(
    memory: MemoryWithMediaModel,
    isSharing: Boolean,
    isDownloading: Boolean,
    onShare: (Bitmap) -> Unit,
    onDownload: (Bitmap) -> Unit,
    onDismiss: () -> Unit,
    isShareMode : Boolean = false
) {
    val graphicsLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val isWorking = isSharing || isDownloading

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Share as image",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                // Only this subtree is captured.
                Column(
                    modifier = Modifier.drawWithContent {
                        graphicsLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(graphicsLayer)
                    }
                ) {
                    MemoryShareCard(memory = memory)
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isWorking,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(8.dp))
                    // Share is clay in light and paper in dark; Download is always ink/paper.
                    val isClay = isShareMode && !LocalTheme.current
                    val containerColor =
                        if (isClay) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    val contentColor =
                        if (isClay) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
                    Button(
                        enabled = !isWorking,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor,
                            disabledContainerColor = containerColor,
                            disabledContentColor = contentColor
                        ),
                        onClick = {
                            scope.launch {
                                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                if (isShareMode) onShare(bitmap) else onDownload(bitmap)
                            }
                        }
                    ) {
                        if (isWorking) {
                            CircularProgressIndicator(
                                color = contentColor,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(
                                    if (isShareMode) R.drawable.ic_share else R.drawable.ic_download
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isSharing -> "Sharing"
                                isDownloading -> "Saving"
                                isShareMode -> "Share"
                                else -> "Download"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ShareMemoryCardDialogPreview() {
    MemoriesTheme {
        ShareMemoryCardDialog(
            memory = MemoryWithMediaModel(
                memory = MemoryModel(
                    title = "Really Emotional title bitch",
                    content = "Really long content"
                ),
            ),
            isShareMode = true,
            isSharing = true,
            isDownloading = false,
            onShare = {},
            onDownload = {},
            onDismiss = {}
        )
    }
}
