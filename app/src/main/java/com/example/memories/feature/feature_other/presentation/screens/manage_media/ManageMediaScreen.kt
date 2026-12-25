package com.example.memories.feature.feature_other.presentation.screens.manage_media

import android.text.format.DateUtils
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.memories.R
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.AppendStateFooter
import com.example.memories.core.presentation.components.ErrorStateCard
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.core.util.startChooser
import com.example.memories.core.util.startMediaChooser
import com.example.memories.core.util.startMultiShareChooser
import com.example.memories.core.presentation.components.AnimatedSegmentedRow
import com.example.memories.feature.feature_feed.presentation.search.components.SectionLabel
import com.example.memories.feature.feature_other.presentation.screens.components.HiddenLockPrompt
import com.example.memories.feature.feature_other.presentation.screens.manage_media.components.MediaViewerDialog
import com.example.memories.feature.feature_other.presentation.viewmodels.ManageMediaEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.ManageMediaUiEvent
import com.example.memories.feature.feature_other.presentation.viewmodels.ManageMediaViewModel
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.Paper
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun ManageMediaRoot(
    onBack: () -> Unit,
    onNavigateToMemoryDetail: (String) -> Unit = {},
    viewModel: ManageMediaViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val mediaItems = viewModel.media.collectAsLazyPagingItems()
    val monthSizes by viewModel.monthSizes.collectAsStateWithLifecycle()
    val showHidden by viewModel.showHidden.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var isAskingForLock by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is ManageMediaUiEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()

                is ManageMediaUiEvent.Error ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()

                is ManageMediaUiEvent.ShowShareChooser -> context.startChooser(event.uri)
                is ManageMediaUiEvent.ShowMultiShareChooser ->
                    context.startMultiShareChooser(event.uris)

                is ManageMediaUiEvent.ShowMediaChooser -> context.startMediaChooser(event.uri)
            }
        }
    }

    ManageMediaScreen(
        mediaItems = mediaItems,
        monthSizes = monthSizes,
        loadVideoDuration = viewModel::getVideoDuration,
        isDownloading = state.isDownloading,
        isSharing = state.isSharing,
        showHidden = showHidden,
        associatedMemory = state.associatedMemory,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        onShowHiddenChange = { show ->
            if (show) isAskingForLock = true
            else viewModel.onEvent(ManageMediaEvents.SetShowHidden(false))
        },
        onNavigateToMemoryDetail = onNavigateToMemoryDetail
    )

    if (isAskingForLock) {
        HiddenLockPrompt(
            lockActions = viewModel.lockActions,
            message = "Confirm it's you to show hidden media.",
            skipIfUnlocked = true,
            onUnlocked = {
                isAskingForLock = false
                viewModel.onEvent(ManageMediaEvents.SetShowHidden(true))
            },
            onCancel = { isAskingForLock = false }
        )
    }
}

@Composable
fun ManageMediaScreen(
    mediaItems: LazyPagingItems<MediaListItem>,
    monthSizes: Map<YearMonth, Long> = emptyMap(),
    loadVideoDuration: suspend (uri: String) -> Long? = { null },
    isDownloading: Boolean = false,
    isSharing: Boolean = false,
    showHidden: Boolean = false,
    associatedMemory: MemoryWithMediaModel? = null,
    onBack: () -> Unit = {},
    onEvent: (ManageMediaEvents) -> Unit = {},
    onShowHiddenChange: (Boolean) -> Unit = {},
    onNavigateToMemoryDetail: (String) -> Unit = {}
) {
    // Starts empty for each tab, or media that is no longer shown would stay selected.
    val selected = remember(showHidden) { mutableStateMapOf<String, MediaModel>() }
    val selectionMode = selected.isNotEmpty()
    var viewedMedia by remember { mutableStateOf<MediaModel?>(null) }

    fun toggle(media: MediaModel) {
        if (selected.containsKey(media.mediaId)) selected.remove(media.mediaId)
        else selected[media.mediaId] = media
    }

    fun onItemClick(media: MediaModel) {
        if (selectionMode) {
            toggle(media)
        } else {
            viewedMedia = media
            onEvent(ManageMediaEvents.LoadAssociatedMemory(media.memoryId))
        }
    }

    Scaffold(
        topBar = {
            ManageMediaTopBar(
                selectedCount = selected.size,
                onBack = onBack,
                onClearSelection = { selected.clear() },
                onShare = {
                    onEvent(ManageMediaEvents.ShareMultiple(selected.values.toList()))
                    selected.clear()
                },
                onDownload = {
                    onEvent(ManageMediaEvents.DownloadMultiple(selected.values.toList()))
                    selected.clear()
                },
                isBusy = isDownloading || isSharing
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            VisibilityTabs(showHidden = showHidden, onShowHiddenChange = onShowHiddenChange)
            MediaGrid(
                mediaItems = mediaItems,
                monthSizes = monthSizes,
                loadVideoDuration = loadVideoDuration,
                isSelected = { selected.containsKey(it.mediaId) },
                emptyText = if (showHidden) "No hidden media" else "No media yet",
                bottomPadding = innerPadding.calculateBottomPadding(),
                // Lambdas, because Compose sees ::onItemClick as unchanged and keeps an old selectionMode.
                onClick = { onItemClick(it) },
                onLongClick = { toggle(it) }
            )
        }
    }

    viewedMedia?.let { media ->
        MediaViewerDialog(
            media = media,
            associatedMemory = associatedMemory,
            isDownloading = isDownloading,
            isSharing = isSharing,
            onDismiss = {
                viewedMedia = null
                onEvent(ManageMediaEvents.ClearAssociatedMemory)
            },
            onFavourite = { mediaId, current ->
                onEvent(ManageMediaEvents.ToggleFavourite(mediaId, current))
            },
            onDownload = { uri, type ->
                onEvent(ManageMediaEvents.DownloadMedia(uri, type))
            },
            onShare = { uri, type ->
                onEvent(ManageMediaEvents.ShareMedia(uri, type))
            },
            onPlayVideo = { uri ->
                onEvent(ManageMediaEvents.PlayVideo(uri))
            },
            onOpenMemory = { memoryId ->
                viewedMedia = null
                onEvent(ManageMediaEvents.ClearAssociatedMemory)
                onNavigateToMemoryDetail(memoryId)
            }
        )
    }
}

/** Shows the screen's title, or the number of selected items with their actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManageMediaTopBar(
    selectedCount: Int,
    onBack: () -> Unit,
    onClearSelection: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit,
    isBusy: Boolean
) {
    val selectionMode = selectedCount > 0
    TopAppBar(
        title = {
            Text(
                text = if (selectionMode) "$selectedCount selected" else "Manage media",
                fontFamily = Fraunces,
                fontSize = 25.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = if (selectionMode) onClearSelection else onBack) {
                Icon(
                    imageVector = if (selectionMode) Icons.Default.Close
                    else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (selectionMode) "Clear selection" else "Go back"
                )
            }
        },
        actions = {
            if (selectionMode) {
                IconButton(onClick = onShare, enabled = !isBusy) {
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = "Share selected"
                    )
                }
                IconButton(onClick = onDownload, enabled = !isBusy) {
                    Icon(
                        painter = painterResource(R.drawable.ic_download),
                        contentDescription = "Download selected"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun VisibilityTabs(showHidden: Boolean, onShowHiddenChange: (Boolean) -> Unit) {
    val selectedIndex = if (showHidden) 1 else 0
    val position by animateFloatAsState(targetValue = selectedIndex.toFloat(), label = "visibility")
    AnimatedSegmentedRow(
        selectedIndex = selectedIndex,
        options = listOf("Visible media", "Hidden media"),
        onSelect = { index -> if (index != selectedIndex) onShowHiddenChange(index == 1) },
        pagerPosition = position,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
private fun MediaGrid(
    mediaItems: LazyPagingItems<MediaListItem>,
    monthSizes: Map<YearMonth, Long>,
    loadVideoDuration: suspend (uri: String) -> Long?,
    isSelected: (MediaModel) -> Boolean,
    emptyText: String,
    bottomPadding: Dp,
    onClick: (MediaModel) -> Unit,
    onLongClick: (MediaModel) -> Unit
) {
    val refresh = mediaItems.loadState.refresh
    when {
        mediaItems.itemCount > 0 -> LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = bottomPadding + 20.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                count = mediaItems.itemCount,
                key = mediaItems.itemKey { it.key },
                span = { index ->
                    val isHeader = mediaItems.peek(index) is MediaListItem.MonthHeader
                    GridItemSpan(if (isHeader) maxLineSpan else 1)
                },
                contentType = mediaItems.itemContentType { it::class }
            ) { index ->
                when (val item = mediaItems[index]) {
                    is MediaListItem.MonthHeader ->
                        MonthHeader(month = item.month, bytes = monthSizes[item.month])

                    is MediaListItem.Entry -> MediaGridItem(
                        media = item.media,
                        selected = isSelected(item.media),
                        loadVideoDuration = loadVideoDuration,
                        onClick = { onClick(item.media) },
                        onLongClick = { onLongClick(item.media) }
                    )

                    null -> Unit
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                AppendStateFooter(
                    appendState = mediaItems.loadState.append,
                    onRetry = { mediaItems.retry() },
                    loadingContent = {
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            repeat(3) { MediaGridItemPlaceholder(Modifier.weight(1f)) }
                        }
                    }
                )
            }
        }

        refresh is LoadState.Loading -> LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            userScrollEnabled = false,
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { // month
                ShimmerBox(
                    Modifier
                        .padding(top = 10.dp, bottom = 3.dp)
                        .wrapContentWidth(Alignment.Start)
                        .size(width = 150.dp, height = 16.dp)
                )
            }
            items(21) { MediaGridItemPlaceholder() }
        }

        refresh is LoadState.Error -> ErrorStateCard(
            modifier = Modifier.padding(20.dp),
            reasonText = "Your media couldn't be loaded",
            onRetryClick = { mediaItems.retry() }
        )

        else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MediaGridItemPlaceholder(modifier: Modifier = Modifier) {
    ShimmerBox(modifier.aspectRatio(1f), radius = 16.dp)
}

/** "November 2026 · 342 MB"; the size is left out until [bytes] is known. */
@Composable
private fun MonthHeader(month: YearMonth, bytes: Long?) {
    val context = LocalContext.current
    val name = month.format(DateTimeFormatter.ofPattern("LLLL yyyy"))
    SectionLabel(
        text = if (bytes == null) name else "$name · ${Formatter.formatFileSize(context, bytes)}",
        modifier = Modifier.padding(top = 10.dp, bottom = 3.dp)
    )
}

@Composable
private fun MediaGridItem(
    media: MediaModel,
    selected: Boolean,
    loadVideoDuration: suspend (uri: String) -> Long?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.secondaryContainer)
            .semantics { this.selected = selected }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(media.uri)
                .crossfade(true)
                .build(),
            contentDescription = if (media.type.isVideoFile()) "Video" else "Photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (media.type.isVideoFile()) {
            VideoBadge(
                uri = media.uri,
                loadDuration = loadVideoDuration,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
            )
        }
        if (selected) {
            SelectionMarker(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
            )
        }
    }
}

/** Shows the video's length, or a play icon while the length isn't known. */
@Composable
private fun VideoBadge(
    uri: String,
    loadDuration: suspend (uri: String) -> Long?,
    modifier: Modifier = Modifier
) {
    // Saveable, or the file would be read again each time the video scrolls back into view.
    var duration by rememberSaveable(uri) { mutableStateOf<Long?>(null) }
    LaunchedEffect(uri) {
        if (duration == null) duration = loadDuration(uri)
    }

    Box(
        modifier = modifier
            .background(Ink.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        val length = duration
        if (length == null) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Paper,
                modifier = Modifier.size(12.dp)
            )
        } else {
            Text(
                text = DateUtils.formatElapsedTime(length / 1000).removePrefix("0"),
                fontSize = 10.sp,
                lineHeight = 12.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.SemiBold,
                color = Paper
            )
        }
    }
}

@Composable
private fun SelectionMarker(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(22.dp)
            .background(colors.primary, CircleShape)
            // Keeps the marker visible on a photo of the same color.
            .border(1.dp, colors.onPrimary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier.size(13.dp)
        )
    }
}
