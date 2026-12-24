package com.example.memories.feature.feature_media_edit.presentation.media_edit

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.R
import com.example.memories.core.domain.model.MediaActionType
import com.example.memories.core.domain.model.Photo
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.domain.model.Video
import com.example.memories.core.presentation.MenuItem
import com.example.memories.core.presentation.components.ActionSelectorBottomSheet
import com.example.memories.core.presentation.components.AddFirstMediaBox
import com.example.memories.core.presentation.components.AnimatedSegmentedRow
import com.example.memories.core.presentation.components.MediaCaptureHost
import com.example.memories.core.presentation.components.MediaStrip
import com.example.memories.core.presentation.components.rememberMediaPages
import com.example.memories.core.util.startChooser
import com.example.memories.feature.feature_media_edit.domain.model.FilterType
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.AdjustState
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.EditTool
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.EditorState
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaEditOneTimeEvents
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaEvents
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaViewModel
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.RotationDirection
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.AdjustPanel
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.CropPanel
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.EditMediaPager
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.FilterPanel
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.VideoNotice
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components.shader
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun MediaEditRoot(
    modifier: Modifier = Modifier,
    viewModel: MediaViewModel = hiltViewModel(),
    onBackPress: () -> Unit = {},
    onNextClick: (AppScreen.Memory) -> Unit = {},
    onNavigateToCamera: (AppScreen.Camera) -> Unit = {},
    takenUri: String? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val remoteImages =  viewModel.remoteImages.collectAsLazyPagingItems()
    val remoteVideos = viewModel.remoteVideos.collectAsLazyPagingItems()
    val snackBarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.downloadEvents.collect { event ->
            when (event) {
                is MediaEditOneTimeEvents.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(
                        message = event.value,
                        duration = SnackbarDuration.Short
                    )
                }

                is MediaEditOneTimeEvents.ShowShareChooser -> {
                    context.startChooser(event.value)
                }

                is MediaEditOneTimeEvents.NavigateToMemory -> {
                    onNextClick(AppScreen.Memory(null, event.value))
                }
            }
        }
    }

    LaunchedEffect(takenUri) {
        if (takenUri != null &&
            state.currentPosition != null &&
            state.mediaActionType == MediaActionType.CUSTOM_APP_CAMERA_FEATURE
        ) {
            viewModel.onEvent(
                MediaEvents.AddMediaUri(
                    UriType(takenUri, Type.fromUri(takenUri.toUri(), context)),
                    state.currentPosition!!
                )
            )
            viewModel.onEvent(MediaEvents.UpdateMediaActionType(MediaActionType.NONE))
        }
    }

    MediaEditScreen(
        state = state,
        filterShaders = viewModel.filterShaders,
        remoteImages = remoteImages,
        remoteVideos = remoteVideos,
        onEvent = viewModel::onEvent,
        onBackPress = onBackPress,
        onNextClick = onNextClick,
        onNavigateToCamera = onNavigateToCamera,
        snackBarHostState = snackBarHostState
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaEditScreen(
    state: EditorState = EditorState(),
    filterShaders: Map<FilterType, String> = emptyMap(),
    remoteImages : LazyPagingItems<Photo>,
    remoteVideos : LazyPagingItems<Video>,
    onEvent: (MediaEvents) -> Unit = {},
    onBackPress: () -> Unit = {},
    onNextClick: (AppScreen.Memory) -> Unit = {},
    onNavigateToCamera: (AppScreen.Camera) -> Unit = {},
    snackBarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val sheetState = rememberModalBottomSheetState()
    var showEditBottomSheet by remember { mutableStateOf(false) }
    var showMediaPickerSheet by remember { mutableStateOf(false) }
    var showMediaTypeSheet by remember { mutableStateOf(false) }
    var loadingItemIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    val pages = rememberMediaPages(
        media = state.uriMap,
        downloadingSlots = state.downloadingPositions,
        onRemove = { slot -> onEvent(MediaEvents.RemoveMediaUri(slot)) }
    )
    val selectedSlot = pages.selectedSlot
    val hasSelectedMedia = selectedSlot != null && state.hasMediaAt(selectedSlot)
    // From the pages, so the tools stay while a removed item slides away.
    val selectedMedia = pages.media[selectedSlot]
    val activeTool = state.initialActiveTool

    // Adds an item to an empty slot, or changes the one that is there.
    val pickMedia: (Int) -> Unit = { slot ->
        onEvent(MediaEvents.UpdateCurrentPosition(slot))
        showMediaPickerSheet = true
    }

    LaunchedEffect(state.isDownloading) {
        if (!state.isDownloading) {
            showEditBottomSheet = false
        }
    }

    LaunchedEffect(state.isSharing) {
        if (!state.isSharing) {
            showEditBottomSheet = false
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            MediaEditTopBar(
                onBackPress = onBackPress,
                onMoreClick = { showEditBottomSheet = true },
                onNextClick = { onEvent(MediaEvents.SaveMultipleImages) },
                isMoreEnabled = hasSelectedMedia,
                isNextEnabled = state.uriMap.isNotEmpty(),
                isLoading = state.isDownloadingForNavigation
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            if (pages.slots.isEmpty()) {
                AddFirstMediaBox(
                    onClick = { pickMedia(0) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                )
            } else {
                EditMediaPager(
                    pages = pages,
                    adjustStates = state.adjustStateMap,
                    showCropFrame = activeTool == EditTool.CROP,
                    onChange = pickMedia,
                    // Takes the height the tools leave free.
                    modifier = Modifier.weight(1f)
                )
                MediaStrip(
                    pages = pages,
                    onAdd = pickMedia,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    thumbnailModifier = { slot ->
                        val edits = state.adjustStateMap[slot]
                        if (edits == null) Modifier
                        else Modifier
                            .rotate(edits.rotationDegrees)
                            .shader(edits.shaderStep.shaderCode)
                    }
                )
            }

            if (selectedMedia?.type?.isVideoFile() == true) {
                VideoNotice(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp))
            } else {
                val photo = selectedMedia?.takeIf { it.type?.isImageFile() == true }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    if (selectedSlot != null && photo != null) {
                        ToolPanel(
                            tool = activeTool,
                            slot = selectedSlot,
                            photo = photo,
                            state = state,
                            filterShaders = filterShaders,
                            onEvent = onEvent,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
                ToolTabs(
                    activeTool = activeTool,
                    enabled = photo != null,
                    onToolSelected = { tool -> onEvent(MediaEvents.EditToolStateChange(tool)) },
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)
                )
            }
        }
    }

    if (showEditBottomSheet && selectedSlot != null) {
        val uri = state.uriMap[selectedSlot]?.uri?.toUri()
        val degrees = state.adjustStateMap[selectedSlot]?.rotationDegrees ?: 0f
        MoreOptionsSheet(
            sheetState = sheetState,
            onDismiss = { showEditBottomSheet = false },
            loadingItemIndex = loadingItemIndex,
            loadingState = state.isDownloading || state.isSharing,
            onDownloadImage = { index ->
                loadingItemIndex = index
                onEvent(MediaEvents.DownloadMedia(uri = uri, page = selectedSlot, degrees = degrees))
            },
            onSharingImage = { index ->
                loadingItemIndex = index
                onEvent(MediaEvents.ShareMedia(uri = uri, page = selectedSlot, degrees = degrees))
            }
        )
    }

    MediaCaptureHost(
        tempMediaUri = state.tempMediaUri,
        mediaActionType = state.mediaActionType,
        mediaType = state.mediaType,
        currentPosition = state.currentPosition,
        showPickerSheet = showMediaPickerSheet,
        showTypeSheet = showMediaTypeSheet,
        onPickerSheetDismiss = { showMediaPickerSheet = false },
        onTypeSheetDismiss = { showMediaTypeSheet = false },
        onShowTypeSheet = { showMediaTypeSheet = true },
        onRequestDeviceCameraUri = { type -> onEvent(MediaEvents.OpenDeviceCamera(type)) },
        onUpdateMediaActionType = { type -> onEvent(MediaEvents.UpdateMediaActionType(type)) },
        onMediaSelected = { uriType, position ->
            onEvent(MediaEvents.AddMediaUri(uriType, position))
        },
        onWebMediaSelected = { url, isVideo, position ->
            onEvent(MediaEvents.SelectWebMedia(url, isVideo, position))
        },
        onNavigateToCamera = { onNavigateToCamera(AppScreen.Camera) },
        remoteImages = remoteImages,
        remoteVideos = remoteVideos,
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediaEditTopBar(
    onBackPress: () -> Unit,
    onMoreClick: () -> Unit,
    onNextClick: () -> Unit,
    isMoreEnabled: Boolean,
    isNextEnabled: Boolean,
    isLoading: Boolean,
) {
    TopAppBar(
        title = {
            Text(
                text = "Edit",
                fontFamily = Fraunces,
                fontSize = 21.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        },
        navigationIcon = {
            TopBarIconButton(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Go back",
                onClick = onBackPress,
                modifier = Modifier.padding(start = 16.dp)
            )
        },
        actions = {
            TopBarIconButton(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                onClick = onMoreClick,
                enabled = isMoreEnabled
            )
            NextButton(
                onClick = onNextClick,
                enabled = isNextEnabled,
                isLoading = isLoading,
                modifier = Modifier.padding(start = 10.dp, end = 16.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun TopBarIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSurface,
            disabledContainerColor = colors.secondaryContainer.copy(alpha = 0.5f)
        ),
        modifier = modifier.size(44.dp)
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun NextButton(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.tertiary,
            contentColor = colors.onTertiary,
            // Only faded when there is nothing to save, not while saving.
            disabledContainerColor = colors.tertiary.copy(alpha = if (enabled) 1f else 0.4f),
            disabledContentColor = colors.onTertiary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.height(44.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Text(text = "Next", fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tools
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ToolTabs(
    activeTool: EditTool,
    enabled: Boolean,
    onToolSelected: (EditTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val position by animateFloatAsState(activeTool.ordinal.toFloat(), label = "tool_tab")
    AnimatedSegmentedRow(
        selectedIndex = if (enabled) activeTool.ordinal else -1,
        options = EditTool.entries.map { it.label },
        onSelect = { index -> onToolSelected(EditTool.entries[index]) },
        pagerPosition = position,
        indicatorColor = if (enabled) colors.primary else Color.Transparent,
        selectedTextColor = colors.onPrimary,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun ToolPanel(
    tool: EditTool,
    slot: Int,
    photo: UriType,
    state: EditorState,
    filterShaders: Map<FilterType, String>,
    onEvent: (MediaEvents) -> Unit,
    modifier: Modifier = Modifier,
) {
    val edits = state.adjustStateMap[slot] ?: AdjustState()
    when (tool) {
        EditTool.FILTER -> FilterPanel(
            photo = photo,
            filterShaders = filterShaders,
            selectedFilter = edits.filterType,
            onSelect = { filter -> onEvent(MediaEvents.ApplyFilter(slot, filter)) },
            modifier = modifier
        )

        EditTool.ADJUST -> AdjustPanel(
            selectedType = edits.currentAdjustType,
            valueOf = { type -> state.getAdjustmentValue(type, slot) },
            onSelect = { type -> onEvent(MediaEvents.AdjustTypeStateChange(type, slot)) },
            onValueChange = { value -> onEvent(MediaEvents.AdjustTypeValueChange(value, slot)) },
            onResetSelected = { onEvent(MediaEvents.OnAdjustTypeValueClick(slot)) },
            onResetAll = { onEvent(MediaEvents.ResetAdjustments(slot)) },
            modifier = modifier
        )

        EditTool.CROP -> {
            val rotate = { direction: RotationDirection ->
                onEvent(MediaEvents.ChangeRotation(value = 90f, direction = direction, page = slot))
            }
            CropPanel(
                onRotateLeft = { rotate(RotationDirection.LEFT) },
                onRotateRight = { rotate(RotationDirection.RIGHT) },
                modifier = modifier
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom Sheet
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreOptionsSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onDownloadImage: (Int) -> Unit,
    onSharingImage: (Int) -> Unit,
    loadingState: Boolean,
    loadingItemIndex: Int? = null,
) {
    ActionSelectorBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        sheetTitle = "More options",
        showLoading = loadingState,
        loadingItemIndex = loadingItemIndex,
        items = listOf(
            MenuItem(
                title = "Save to device",
                icon = R.drawable.ic_download,
                content = "Save a copy to your local gallery",
                onClick = {
                    if (!loadingState) onDownloadImage(0)
                }
            ),
            MenuItem(
                title = "Share to social",
                icon = R.drawable.ic_share,
                content = "Share without saving to your gallery",
                onClick = {
                    if (!loadingState) onSharingImage(1)
                }
            )
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Preview
// ─────────────────────────────────────────────────────────────────────────────

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@PreviewLightDark
@Composable
private fun MediaEditScreenPreview() {
    MemoriesTheme {
        MediaEditScreen(
            state = EditorState(
                initialActiveTool = EditTool.ADJUST,
                uriMap = mapOf(0 to UriType("", Type.IMAGE_JPG), 1 to UriType("", Type.VIDEO_MP4))
            ),
            remoteImages = flowOf(PagingData.from(emptyList<Photo>())).collectAsLazyPagingItems(),
            remoteVideos = flowOf(PagingData.from(emptyList<Video>())).collectAsLazyPagingItems()
        )
    }
}
