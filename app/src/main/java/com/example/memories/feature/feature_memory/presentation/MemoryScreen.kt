package com.example.memories.feature.feature_memory.presentation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.R
import com.example.memories.core.domain.model.MediaActionType
import com.example.memories.core.domain.model.Photo
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.domain.model.Video
import com.example.memories.core.presentation.MediaResult
import com.example.memories.core.presentation.components.MediaCaptureHost
import com.example.memories.core.presentation.components.TagDeleteBottomSheet
import com.example.memories.core.util.datePickerMillisToLocalDate
import com.example.memories.core.util.formatDate
import com.example.memories.feature.feature_memory.domain.model.MediaSlot
import com.example.memories.feature.feature_memory.presentation.components.CustomTextField
import com.example.memories.feature.feature_memory.presentation.components.MediaPreviewDialog
import com.example.memories.feature.feature_memory.presentation.components.MemoryMediaSection
import com.example.memories.feature.feature_memory.presentation.components.RecommendedTagsRow
import com.example.memories.feature.feature_memory.presentation.components.ReminderDatePickerDialog
import com.example.memories.feature.feature_memory.presentation.components.SelectTagBottomSheet
import com.example.memories.feature.feature_memory.presentation.components.TagRow
import com.example.memories.navigation.AppScreen
import com.example.memories.navigation.TopLevelScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import java.time.LocalDate
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun MemoryRoot(
    modifier: Modifier = Modifier,
    viewModel: MemoryViewModel = hiltViewModel<MemoryViewModel>(),
    onBackPress: () -> Unit,
    onGoToHomeScreen: (TopLevelScreen.Feed) -> Unit,
    onTagClick: (AppScreen.TagWithMemories) -> Unit,
    onNavigateToCamera: (AppScreen.Camera) -> Unit,
    uriList: List<UriType>,
    takenUri: String?,
) {
    val state by viewModel.memoryState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val remoteImages = viewModel.remoteImages.collectAsLazyPagingItems()
    val remoteVideos = viewModel.remoteVideos.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        if (state.creationState == CreationState.CREATE && uriList.isNotEmpty()) {
            viewModel.onEvent(MemoryEvents.UpdateList(uriList))
        }
    }

    LaunchedEffect(takenUri) {
        if (takenUri != null && state.currentPosition != null && state.type == MediaActionType.CUSTOM_APP_CAMERA_FEATURE) {
            viewModel.onEvent(
                MemoryEvents.AddMediaUri(
                    UriType(takenUri, Type.fromUri(takenUri.toUri(), context)),
                    state.currentPosition!!
                )
            )
            viewModel.onEvent(MemoryEvents.UpdateMediaActionType(MediaActionType.NONE))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.mediaResultChannel.collect { result ->
            when (result) {
                is MediaResult.Error -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = result.message,
                            withDismissAction = true,
                            duration = SnackbarDuration.Short
                        )
                    }
                }

                is MediaResult.Success<CreationState> -> {
                    when (result.data) {
                        CreationState.CREATE -> onGoToHomeScreen(TopLevelScreen.Feed)
                        CreationState.UPDATE -> onBackPress()
                    }
                }
            }
        }
    }

    MemoryScreen(
        onBackPress = onBackPress,
        onEvent = viewModel::onEvent,
        state = state,
        onTagClick = onTagClick,
        onNavigateToCamera = onNavigateToCamera,
        snackbarHostState = snackbarHostState,
        remoteImages = remoteImages,
        remoteVideos = remoteVideos
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(
    onBackPress: () -> Unit = {},
    onEvent: (MemoryEvents) -> Unit = {},
    state: MemoryState,
    onTagClick: (AppScreen.TagWithMemories) -> Unit = {},
    onNavigateToCamera: (AppScreen.Camera) -> Unit = {},
    snackbarHostState: SnackbarHostState,
    remoteImages : LazyPagingItems<Photo>,
    remoteVideos : LazyPagingItems<Video>,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showTagBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showTagDeleteDialog by remember { mutableStateOf(false) }
    var showMediaPickerSelectorSheet by remember { mutableStateOf(false) }
    var showMediaTypeSelectorSheet by remember { mutableStateOf(false) }
    var tagItem by remember { mutableStateOf<TagModel?>(null) }
    var previewSlot by remember { mutableStateOf<Int?>(null) }

    val tagBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Lifecycle observer
    var lifecycle by remember { mutableStateOf(Lifecycle.Event.ON_CREATE) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event -> lifecycle = event }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Main content
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MemoryTopBar(
                state = state,
                onBackPress = onBackPress,
                onEvent = onEvent
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp)
        ) {
            MemoryMediaSection(
                media = state.uriMap,
                downloadingSlots = state.downloadingPositions,
                onPick = { slot ->
                    onEvent(MemoryEvents.UpdateCurrentPosition(slot))
                    showMediaPickerSelectorSheet = true
                },
                onRemove = { slot -> onEvent(MemoryEvents.RemoveMediaUri(slot)) },
                onPreview = { slot -> previewSlot = slot }
            )

            DateButton(
                date = state.memoryForTimeStamp,
                onClick = { showDatePicker = true },
                modifier = Modifier.padding(top = 10.dp)
            )

            CustomTextField(
                isHintVisible = state.isTitleHintVisible,
                hintContent = state.titleHintContent,
                content = state.title,
                onValueChange = { onEvent(MemoryEvents.TitleChanged(it)) },
                onFocusChanged = { onEvent(MemoryEvents.TitleFocusChanged(it)) },
                cursorBrushColor = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                fontFamily = Fraunces,
                lineHeight = 35.sp
            )
            if (state.isTitleMissing) {
                FieldError(
                    text = if (state.creationState == CreationState.CREATE) "Add a title to create this memory"
                    else "Add a title to save this memory",
                    attempt = state.failedSaveAttempts
                )
            }

            TagRow(
                tags = state.tagsSelectedForThisMemory,
                onAddClick = { showTagBottomSheet = true },
                onTagClick = { tag ->
                    onTagClick(AppScreen.TagWithMemories(id = tag.tagId, tagLabel = tag.label))
                },
                onRemoveClick = { tag -> onEvent(MemoryEvents.RemoveTagsFromTextField(tag)) },
                modifier = Modifier.padding(top = 12.dp)
            )
            RecommendedTagsRow(
                tags = state.recommendedTags,
                isLoading = state.isSuggestingTags,
                onAccept = { label -> onEvent(MemoryEvents.AcceptRecommendedTag(label)) },
                modifier = Modifier.padding(top = 14.dp)
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            CustomTextField(
                isHintVisible = state.isContentHintVisible,
                hintContent = state.contentHintContent,
                content = state.content,
                onValueChange = { onEvent(MemoryEvents.ContentChanged(it)) },
                onFocusChanged = { onEvent(MemoryEvents.ContentFocusChanged(it)) },
                cursorBrushColor = MaterialTheme.colorScheme.tertiary,
                fontSize = 15.sp,
                lineHeight = 25.sp
            )
            if (state.isContentMissing) {
                FieldError(
                    text = "Write a few words about it",
                    attempt = state.failedSaveAttempts,
                    // The title comes first when both are missing.
                    scrollIntoView = !state.isTitleMissing
                )
            }
        }

        // Bottom sheets & dialogs
        MediaCaptureHost(
            tempMediaUri = state.tempMediaUri,
            mediaActionType = state.type,
            mediaType = state.mediaType,
            currentPosition = state.currentPosition,
            showPickerSheet = showMediaPickerSelectorSheet,
            showTypeSheet = showMediaTypeSelectorSheet,
            onPickerSheetDismiss = { showMediaPickerSelectorSheet = false },
            onTypeSheetDismiss = { showMediaTypeSelectorSheet = false },
            onShowTypeSheet = { showMediaTypeSelectorSheet = true },
            onRequestDeviceCameraUri = { type ->
                onEvent(MemoryEvents.UpdateMediaType(type))
                onEvent(MemoryEvents.OpenDeviceCamera(type))
            },
            onUpdateMediaActionType = { type -> onEvent(MemoryEvents.UpdateMediaActionType(type)) },
            onMediaSelected = { uriType, position ->
                onEvent(MemoryEvents.AddMediaUri(uriType, position))
            },
            onWebMediaSelected = { url, isVideo, position ->
                onEvent(MemoryEvents.SelectWebMedia(url, isVideo, position))
            },
            onNavigateToCamera = { onNavigateToCamera(AppScreen.Camera) },
            remoteImages = remoteImages,
            remoteVideos = remoteVideos
        )

        previewSlot?.let { slot ->
            // Only filled slots are pageable, so the grid index has to be mapped onto its
            // position within the ordered media list before handing it to the pager.
            val filledSlots = state.uriMap.entries.sortedBy { it.key }
            val page = filledSlots.indexOfFirst { it.key == slot }
            if (page == -1) {
                previewSlot = null
            } else {
                MediaPreviewDialog(
                    uriList = filledSlots.map { it.value },
                    initialPage = page,
                    onDismiss = { previewSlot = null }
                )
            }
        }

        if (showDatePicker) {
            ReminderDatePickerDialog(
                onDismiss = {
                    showDatePicker = false
                    focusManager.clearFocus()
                },
                onConfirm = { dateInMillis ->
                    onEvent(MemoryEvents.DateChanged(dateInMillis?.datePickerMillisToLocalDate()))
                    focusManager.clearFocus()
                    showDatePicker = false
                },
                datePickerState = rememberDatePickerState(
                    initialSelectedDate = state.memoryForTimeStamp,
                    selectableDates = object : SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            return utcTimeMillis.datePickerMillisToLocalDate() <= LocalDate.now()
                        }

                        @RequiresApi(Build.VERSION_CODES.O)
                        override fun isSelectableYear(year: Int): Boolean {
                            return year <= LocalDate.now().year
                        }
                    }
                )
            )
        }

        if (showTagBottomSheet) {
            SelectTagBottomSheet(
                onDismiss = {
                    scope.launch {
                        tagBottomSheetState.hide()
                        showTagBottomSheet = false
                    }
                },
                tagQuery = state.tagTextFieldValue,
                selectedTags = state.tagsSelectedForThisMemory,
                onTagQueryChange = { newText ->
                    if (!newText.contains("\n")) {
                        onEvent(MemoryEvents.TagsTextFieldContentChanged(newText))
                    }
                },
                onCreateTagClick = { tag ->
                    if (tag.isNotEmpty()) {
                        onEvent(MemoryEvents.AddTag(tag))
                        onEvent(MemoryEvents.TagsTextFieldContentChanged(""))
                    }
                },
                onTagItemClick = { tag ->
                    if (tag in state.tagsSelectedForThisMemory) {
                        onEvent(MemoryEvents.RemoveTagsFromTextField(tag))
                    } else {
                        onEvent(MemoryEvents.UpdateTagsInTextField(tag))
                    }
                },
                onCrossClick = { tag ->
                    tagItem = tag
                    showTagDeleteDialog = true
                },
                onResetCLick = { onEvent(MemoryEvents.Reset) },
                onClearTextClick = { onEvent(MemoryEvents.TagsTextFieldContentChanged("")) },
                savedTags = state.totalNumberOfTags,
                sheetState = tagBottomSheetState
            )
        }

        if (showTagDeleteDialog && tagItem != null) {
            TagDeleteBottomSheet(
                tagLabel = tagItem!!.label,
                onDismiss = {
                    showTagDeleteDialog = false
                    tagItem = null
                },
                onConfirm = {
                    onEvent(MemoryEvents.TagDelete(tagItem!!.tagId))
                    onEvent(MemoryEvents.RemoveTagsFromTextField(tagItem!!))
                    showTagDeleteDialog = false
                }
            )
        }
    }
}

// ── Extracted composables ────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemoryTopBar(
    state: MemoryState,
    onBackPress: () -> Unit,
    onEvent: (MemoryEvents) -> Unit,
) {
    val isCreating = state.creationState == CreationState.CREATE
    TopAppBar(
        title = {
            Text(
                text = if (isCreating) "New memory" else "Edit memory",
                fontFamily = Fraunces,
                fontSize = 21.sp,
                letterSpacing = 0.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp)
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackPress,
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    modifier = Modifier.size(21.dp)
                )
            }
        },
        actions = {
            SaveButton(
                text = when {
                    state.isLoading -> "Saving"
                    isCreating -> "Create"
                    else -> "Save"
                },
                isLoading = state.isLoading,
                onClick = {
                    when (state.creationState) {
                        CreationState.CREATE -> {
                            onEvent(
                                MemoryEvents.CreateMemory(
                                    uriList = state.uriMap.entries.sortedBy { it.key }.map { it.value },
                                    title = state.title,
                                    content = state.content
                                )
                            )
                        }

                        CreationState.UPDATE -> {
                            val slots = state.uriMap.entries.sortedBy { it.key }.map { it.value }.map { uriType ->
                                val existing = state.originalMediaList.find { it.uri == uriType.uri }
                                if (existing != null) MediaSlot.Existing(existing)
                                else MediaSlot.New(uriType)
                            }
                            onEvent(MemoryEvents.UpdateMemory(orderedMediaSlots = slots))
                        }
                    }
                },
                modifier = Modifier.padding(end = 16.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun SaveButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.tertiary,
            contentColor = colors.onTertiary,
            disabledContainerColor = colors.tertiary,
            disabledContentColor = colors.onTertiary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.height(44.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(16.dp)
            )
        }
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DateButton(
    date: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = "Change date", onClick = onClick)
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_calender),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = date?.let {
                if (it == LocalDate.now()) it.formatDate(format = "'Today,' EEE d MMM yyyy")
                else it.formatDate(format = "EEE, d MMM yyyy")
            } ?: "Choose a date",
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** Message under an empty field; scrolls to itself on every new [attempt] to save. */
@Composable
private fun FieldError(
    text: String,
    attempt: Int,
    scrollIntoView: Boolean = true,
) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(attempt) {
        if (scrollIntoView) requester.bringIntoView()
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .padding(top = 6.dp)
            .bringIntoViewRequester(requester)
    )
}

// ── Preview ──────────────────────────────────────────────────────────────────

@Preview
@Composable
private fun MemoryScreenPreview() {
    MemoriesTheme {
        MemoryScreen(
            state = MemoryState(isLoading = true),
            snackbarHostState = remember { SnackbarHostState() },
            remoteImages = flowOf(PagingData.from(emptyList<Photo>())).collectAsLazyPagingItems(),
            remoteVideos = flowOf(PagingData.from(emptyList<Video>())).collectAsLazyPagingItems()
        )
    }
}