package com.example.memories.feature.feature_other.presentation.screens.manage_media.components

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.memories.R
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.DarkFullScreenDialog
import com.example.memories.core.presentation.components.MediaPager
import com.example.memories.core.presentation.components.MediaViewerButton
import com.example.memories.core.presentation.components.MediaViewerIconButton
import com.example.memories.core.util.formatTime
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/**
 * Shows one photo or video of the Manage media grid full screen, with the memory it belongs to.
 * There is no delete here on purpose: media is only deleted through its memory.
 */
@Composable
fun MediaViewerDialog(
    media: MediaModel,
    associatedMemory: MemoryWithMediaModel?,
    onDismiss: () -> Unit,
    isDownloading: Boolean = false,
    isSharing: Boolean = false,
    onFavourite: (mediaId: String, currentFavouriteState: Boolean) -> Unit = { _, _ -> },
    onDownload: (uri: Uri, type: Type) -> Unit = { _, _ -> },
    onShare: (uri: Uri, type: Type) -> Unit = { _, _ -> },
    onPlayVideo: (uri: Uri) -> Unit = {},
    onOpenMemory: (memoryId: String) -> Unit = {}
) {
    val pagerState = rememberPagerState { 1 }
    var isFavourite by remember(media.mediaId) { mutableStateOf(media.favourite) }

    DarkFullScreenDialog(onDismiss = onDismiss) {
        ViewerHeader(
            date = media.timeStamp.formatTime(format = "dd MMM yyyy"),
            isFavourite = isFavourite,
            onClose = onDismiss,
            onFavourite = {
                onFavourite(media.mediaId, isFavourite)
                isFavourite = !isFavourite
            }
        )
        MediaPager(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            uris = listOf(UriType(media.uri, media.type)),
            imageContentScale = ContentScale.Fit,
            pagerState = pagerState,
            isActive = true,
            showPageIndicator = false
        )
        Column(
            modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (associatedMemory != null) {
                MemorySource(title = associatedMemory.memory.title)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MediaViewerButton(
                    text = "Share",
                    onClick = { onShare(media.uri.toUri(), media.type) },
                    isLoading = isSharing,
                    modifier = Modifier.weight(1f)
                )
                MediaViewerButton(
                    text = "Download",
                    onClick = { onDownload(media.uri.toUri(), media.type) },
                    isLoading = isDownloading,
                    modifier = Modifier.weight(1f)
                )
            }
            MediaViewerButton(
                text = "Open memory",
                onClick = { onOpenMemory(media.memoryId) },
                isFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ViewerHeader(
    date: String,
    isFavourite: Boolean,
    onClose: () -> Unit,
    onFavourite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MediaViewerIconButton(
            painter = rememberVectorPainter(Icons.Default.Close),
            contentDescription = "Close",
            onClick = onClose
        )
        Text(
            text = date,
            fontSize = 12.sp,
            letterSpacing = 0.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        MediaViewerIconButton(
            painter = painterResource(
                if (isFavourite) R.drawable.ic_favourite_filled else R.drawable.ic_favourite
            ),
            contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
            onClick = onFavourite
        )
    }
}

/** Names the memory that the media belongs to. */
@Composable
private fun MemorySource(title: String) {
    Column(
        modifier = Modifier.padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "From memory",
            fontSize = 12.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = title.ifBlank { "Untitled" },
            fontFamily = Fraunces,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@PreviewLightDark
@Composable
private fun MediaViewerDialogPreview() {
    MemoriesTheme {
        MediaViewerDialog(
            media = MediaModel(memoryId = "1", uri = "", type = Type.IMAGE_JPG),
            associatedMemory = MemoryWithMediaModel(),
            onDismiss = {}
        )
    }
}
