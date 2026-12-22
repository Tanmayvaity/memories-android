package com.example.memories.feature.feature_feed.presentation.feed_detail

import android.R.attr.type
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.core.presentation.components.MediaPager
import com.example.memories.core.presentation.components.MemoryDeleteBottomSheet
import com.example.memories.core.util.formatTime
import com.example.memories.core.util.hideWithCallback
import com.example.memories.core.util.startChooser
import com.example.memories.core.util.startMediaChooser
import com.example.memories.feature.feature_feed.presentation.common.MemoryAction
import com.example.memories.feature.feature_feed.presentation.feed_detail.components.FullScreenMediaDialog
import com.example.memories.feature.feature_feed.presentation.feed_detail.components.MemoryActionBar
import com.example.memories.feature.feature_feed.presentation.feed_detail.components.MemorySyncStatus
import com.example.memories.feature.feature_feed.presentation.feed_detail.components.MemoryTagChips
import com.example.memories.feature.feature_feed.presentation.feed_detail.components.ShareMemoryCardDialog
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun MemoryDetailRoot(
    modifier: Modifier = Modifier,
    viewmodel: MemoryDetailViewModel = hiltViewModel<MemoryDetailViewModel>(),
    onBack: () -> Unit = {},
    onNavigateToMemory: (AppScreen) -> Unit = {},
    onTagClick: (AppScreen.TagWithMemories) -> Unit,
    memoryId: String
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val isLoading by viewmodel.isLoading.collectAsStateWithLifecycle()
    val isDeleting by viewmodel.isDeleting.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackBarState = remember { SnackbarHostState() }

    LaunchedEffect(memoryId) {
        memoryId?.let { id ->
            viewmodel.onEvent(MemoryDetailEvents.Fetch(id))
        }

    }


    LaunchedEffect(Unit) {
        viewmodel.eventFlow.collect { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    Toast.makeText(context, event.message.toString(), Toast.LENGTH_SHORT).show()
                    when (event.type) {
                        UiEvent.ToastType.DELETE -> {
                            onBack()
                        }

                        else -> {}

                    }
                }

                is UiEvent.Error -> {
                    snackBarState.showSnackbar(
                        message = event.message.toString()
                    )
                }

                is UiEvent.ShowShareChooser -> {
                    context.startChooser(event.value)
                }

                is UiEvent.ShowMediaChooser -> {
                    context.startMediaChooser(event.uri)
                }


            }
        }
    }

    MemoryDetailScreen(
        state = state,
        onEvent = viewmodel::onEvent,
        onBack = onBack,
        onNavigateToMemory = onNavigateToMemory,
        isLoading = isLoading,
        isDeleting = isDeleting,
        onTagClick = onTagClick,
        snackBarState = snackBarState
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryDetailScreen(
    modifier: Modifier = Modifier,
    state: MemoryDetailState = MemoryDetailState(),
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    onEvent: (MemoryDetailEvents) -> Unit = {},
    onBack: () -> Unit = {},
    onNavigateToMemory: (AppScreen) -> Unit = {},
    onTagClick: (AppScreen.TagWithMemories) -> Unit = {},
    snackBarState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val context = LocalContext.current
    val pagerState =
        rememberPagerState { state.memory?.mediaList?.size ?: 0 }
    val scrollState = rememberScrollState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var showImageDetail by rememberSaveable { mutableStateOf(false) }
    var showShareCard by remember { mutableStateOf(false) }
    val memory = state.memory
    var isShareMode by rememberSaveable { mutableStateOf(true) }
    val isScrollingDown by remember {
        var previousScrollOffset = 0
        derivedStateOf {
            val currentOffset = scrollState.value
            val scrollingDown = currentOffset > previousScrollOffset
            previousScrollOffset = currentOffset
            scrollingDown
        }
    }
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
        }
    }
    LaunchedEffect(state.isSharing,state.isDownloading) {
        if(!state.isSharing){
            showShareCard = false
        }
        if(!state.isDownloading){
            showShareCard = false
        }
    }

    LaunchedEffect(showImageDetail) {
        if(showImageDetail && exoPlayer.isPlaying){
            exoPlayer.pause()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = memory != null && !isLoading && !isScrollingDown,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                if (memory == null) return@AnimatedVisibility
                val item = memory.memory
                MemoryActionBar(
                    isFavourite = item.favourite,
                    isHidden = item.hidden,
                    onFavouriteClick = {
                        onEvent(
                            MemoryDetailEvents.Action(
                                MemoryAction.ToggleFavourite(item.memoryId, item.favourite)
                            )
                        )
                    },
                    onHideClick = {
                        onEvent(
                            MemoryDetailEvents.Action(
                                MemoryAction.ToggleHidden(item.memoryId, item.hidden)
                            )
                        )
                    },
                    onDeleteClick = { showDeleteDialog = true },
                    onEditClick = {
                        onNavigateToMemory(AppScreen.Memory(item.memoryId, emptyList()))
                    }
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                // Top only: the text scrolls behind the floating action bar.
                .padding(top = innerPadding.calculateTopPadding())
                .fillMaxSize()
        ) {
            if (memory != null && !isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    if (memory.mediaList.isNotEmpty()) {
                        MediaPager(
                            uris = memory.mediaList.map { UriType(it.uri, it.type) },
                            pagerHeight = 310.dp,
                            imageContentScale = ContentScale.Crop,
                            pagerState = pagerState,
                            fillVideo = true,
                            isActive = true,
                            player = exoPlayer
                        )
                    } else {
                        // Keeps the title below the floating top buttons.
                        Spacer(Modifier.height(56.dp))
                    }
                    MemoryText(
                        memory = memory,
                        onTagClick = { tag ->
                            onTagClick(
                                AppScreen.TagWithMemories(
                                    tagLabel = tag.label,
                                    id = tag.tagId
                                )
                            )
                        }
                    )
                }
            }
            if (isLoading) {
                LoadingIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    text = "Fetching Memory"
                )
            }
            AnimatedVisibility(
                visible = !isScrollingDown,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DetailTopButtons(
                    showActions = memory != null && !isLoading,
                    hasMedia = !memory?.mediaList.isNullOrEmpty(),
                    onBack = onBack,
                    onOpenMedia = { showImageDetail = true },
                    onDownload = {
                        showShareCard = true
                        isShareMode = false
                    },
                    onShare = {
                        showShareCard = true
                        isShareMode = true
                    }
                )
            }
        }
    }
    if (memory != null && (showDeleteDialog || isDeleting)) {
//        GeneralAlertSheet(
//            title = "Delete Memory Alert",
//            content = "Are you sure you want to delete this memory",
//            onDismiss = {
//                showDeleteDialog = false
//            },
//            state = sheetState,
//            onConfirm = {
//                showDeleteDialog = false
//                onEvent(
//                    MemoryDetailEvents.Action(
//                        MemoryAction.Delete(
//                            memory = memory!!.memory,
//                            uriList = memory.mediaList.map { it.uri }
//                        )
//                    )
//                )
//            },
//            isLoading = isDeleting
//        )

        val hideSheet = {
            sheetState.hideWithCallback(scope) { showDeleteDialog = false }
        }

        MemoryDeleteBottomSheet(
            memoryTitle = memory.memory.title,
            mediaCount = memory.mediaList.size,
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                onEvent(
                    MemoryDetailEvents.Action(
                        MemoryAction.Delete(
                            memory!!.memory,
                            memory.mediaList.map { it -> it.uri })
                    )
                )
                showDeleteDialog = false
            },
            state = sheetState,
            isLoading = isDeleting
        )


    }

    if (showImageDetail && memory != null) {
//        val itemUri = memory.mediaList[pagerState.currentPage].uri.toUri()
        FullScreenMediaDialog(
            onDismiss = {
                showImageDetail = false
            },
            onConfirm = {
                showImageDetail = false
            },
            uriList = memory?.mediaList?.map { UriType(it.uri, it.type) } ?: emptyList(),
            memoryTitle = memory.memory.title,
            memoryTime = memory.memory.memoryForTimeStamp!!,
            page = pagerState.currentPage,
            isFavourite = memory.memory.favourite,
            isDownloading = state.isDownloading,
            isSharing = state.isSharing,
            onFavourite = {
                onEvent(
                    MemoryDetailEvents.Action(
                        MemoryAction.ToggleFavourite(
                            memory.memory.memoryId,
                            memory.memory.favourite
                        )
                    )
                )
            },
            onDownload = { uri, type ->
                onEvent(
                    MemoryDetailEvents.DownloadMedia(
                        uri = uri,
                        type = type
                    )
                )
            },
            onShare = { uri ->
                onEvent(
                    MemoryDetailEvents.ShareMedia(
                        uri = uri
                    )
                )
            },
            onPlayIconClick = { uri ->
                onEvent(
                    MemoryDetailEvents.PlayVideo(uri)
                )
            }

        )
    }

    if (showShareCard && memory != null) {
        ShareMemoryCardDialog(
            memory = memory,
            isSharing = state.isSharing,
            isDownloading = state.isDownloading,
            onShare = { bitmap ->
                onEvent(MemoryDetailEvents.ShareAsImage(bitmap))
//                showShareCard = false
            },
            onDownload = { bitmap ->
                onEvent(MemoryDetailEvents.DownloadAsImage(bitmap))
            },
            onDismiss = { showShareCard = false },
            isShareMode = isShareMode
        )
    }


}

/** Date and title, then the tags and the sync state, then the note. Only the text can be selected. */
@Composable
private fun MemoryText(
    memory: MemoryWithMediaModel,
    onTagClick: (TagModel) -> Unit,
) {
    val item = memory.memory
    SelectionContainer {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 120.dp)
        ) {
            Text(
                text = (item.memoryForTimeStamp ?: item.timeStamp)
                    .formatTime(format = "EEE, dd MMM yyyy")
                    .uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.title,
                fontFamily = Fraunces,
                fontSize = 29.sp,
                lineHeight = 34.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            DisableSelection {
                if (memory.tagsList.isNotEmpty()) {
                    MemoryTagChips(
                        tags = memory.tagsList,
                        onTagClick = onTagClick,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
                MemorySyncStatus(
                    syncStatus = item.syncStatus,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
            if (item.content.isNotBlank()) {
                Text(
                    text = item.content,
                    fontSize = 15.sp,
                    lineHeight = 25.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.padding(top = 18.dp)
                )
            }
        }
    }
}

/** Back on the left; open media, save and share on the right, floating over the media. */
@Composable
private fun DetailTopButtons(
    showActions: Boolean,
    hasMedia: Boolean,
    onBack: () -> Unit,
    onOpenMedia: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DetailTopButton(
            painter = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowBack),
            contentDescription = "Go to the previous screen",
            onClick = onBack
        )
        Spacer(Modifier.weight(1f))
        if (showActions) {
            if (hasMedia) {
                DetailTopButton(
                    painter = painterResource(R.drawable.ic_open),
                    contentDescription = "Open media",
                    onClick = onOpenMedia
                )
            }
            DetailTopButton(
                painter = painterResource(R.drawable.ic_download),
                contentDescription = "Save memory as image",
                onClick = onDownload
            )
            DetailTopButton(
                painter = painterResource(R.drawable.ic_share),
                contentDescription = "Share memory as image",
                onClick = onShare
            )
        }
    }
}

@Composable
private fun DetailTopButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier
                .padding(12.dp)
                .size(20.dp)
        )
    }
}

@PreviewLightDark
@Preview
@Composable
fun MemoryDetailScreenPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        MemoryDetailScreen(
            state = MemoryDetailState(
                memory = MemoryWithMediaModel(
                    memory = MemoryModel(
                        title = "Really Emotional title bitch",
                        content = "Really long content"
                    ),
                )
            )
        )
    }
}
