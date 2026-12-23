package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import coil3.compose.AsyncImage
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.MediaPager
import com.example.memories.core.util.formatTime
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch

/** Shows one memory's media full screen, always on a dark background. */
@Composable
fun FullScreenMediaDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    uriList: List<UriType> = emptyList(),
    page: Int = 0,
    memoryTitle: String = "Summer Beach Trip",
    memoryTime: Long = System.currentTimeMillis(),
    onDownload: (Uri, Type) -> Unit = {_,_ ->},
    onShare: (Uri) -> Unit = {},
    isDownloading: Boolean = false,
    isSharing: Boolean = false,
    contentScale: ContentScale = ContentScale.Fit,
    onPlayIconClick : (Uri) -> Unit = {}
) {

    val pagerState = rememberPagerState(initialPage = page) { uriList.size }
    val scope = rememberCoroutineScope()

    fun onActionsClickCallback(block: (Uri, Type) -> Unit) {
        val current = uriList.getOrNull(pagerState.currentPage) ?: return
        val uri = current.uri ?: return
        val type = current.type ?: return
        block(uri.toUri(), type)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.let { window ->
                // The background is dark in both themes, so the system bar icons must be light.
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }

        MemoriesTheme(darkTheme = true) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .systemBarsPadding()
            ) {
                MediaViewerHeader(
                    title = memoryTitle,
                    date = memoryTime.formatTime(format = "dd MMM yyyy"),
                    currentPage = pagerState.currentPage,
                    pageCount = uriList.size,
                    onClose = onDismiss
                )
                MediaPager(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    uris = uriList,
                    imageContentScale = contentScale,
                    pagerState = pagerState,
                    isActive = true,
                    showPageIndicator = false
                )
                if (uriList.size > 1) {
                    MediaThumbnailRow(
                        uriList = uriList,
                        currentPage = pagerState.currentPage,
                        onThumbnailClick = { index ->
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
                MediaViewerButtons(
                    onShare = { onActionsClickCallback { uri, _ -> onShare(uri) } },
                    onDownload = { onActionsClickCallback(onDownload) },
                    isSharing = isSharing,
                    isDownloading = isDownloading,
                    modifier = Modifier.padding(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun MediaViewerHeader(
    title: String,
    date: String,
    currentPage: Int,
    pageCount: Int,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = onClose,
            shape = RoundedCornerShape(16.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = colors.onSurface.copy(alpha = 0.14f),
                contentColor = colors.onSurface
            ),
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                fontFamily = Fraunces,
                fontSize = 16.sp,
                lineHeight = 19.sp,
                letterSpacing = 0.sp,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = date,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.sp,
                color = colors.onSurfaceVariant
            )
        }
        if (pageCount > 1) {
            Text(
                text = "${currentPage + 1} of $pageCount",
                fontSize = 12.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Medium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MediaThumbnailRow(
    uriList: List<UriType>,
    currentPage: Int,
    onThumbnailClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentPage - 1).coerceAtLeast(0))

    LaunchedEffect(currentPage) {
        listState.animateScrollToItem((currentPage - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        itemsIndexed(uriList) { index, item ->
            val isCurrent = index == currentPage
            val borderColor by animateColorAsState(
                targetValue = if (isCurrent) colors.onSurface else colors.onSurface.copy(alpha = 0f),
                animationSpec = tween(200),
                label = "thumbnailBorder"
            )
            AsyncImage(
                model = item.uri,
                contentDescription = "Item ${index + 1} of ${uriList.size}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(62.dp)
                    .border(
                        width = 2.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.secondaryContainer)
                    .selectable(selected = isCurrent) { onThumbnailClick(index) }
            )
        }
    }
}

@Composable
private fun MediaViewerButtons(
    onShare: () -> Unit,
    onDownload: () -> Unit,
    isSharing: Boolean,
    isDownloading: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onShare,
            enabled = !isSharing,
            shape = shape,
            border = BorderStroke(1.dp, colors.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.onSurface,
                disabledContentColor = colors.onSurface
            ),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
        ) {
            MediaViewerButtonContent(text = "Share", isLoading = isSharing)
        }
        Button(
            onClick = onDownload,
            enabled = !isDownloading,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = colors.primary,
                disabledContentColor = colors.onPrimary
            ),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
        ) {
            MediaViewerButtonContent(text = "Download", isLoading = isDownloading)
        }
    }
}

@Composable
private fun MediaViewerButtonContent(text: String, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            color = LocalContentColor.current,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp)
        )
    } else {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}


@Preview
@Composable
private fun FullScreenMediaDialogPreview() {
    val data = List(5) { UriType("", Type.IMAGE_JPG) }

    MemoriesTheme {
        FullScreenMediaDialog(
            onDismiss = {},
            onConfirm = {},
            uriList = data,
        )
    }
}
