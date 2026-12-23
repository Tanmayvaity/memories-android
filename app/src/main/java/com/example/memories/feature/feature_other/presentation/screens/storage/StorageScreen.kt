package com.example.memories.feature.feature_other.presentation.screens.storage

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.UiState
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_other.domain.model.StorageStats
import com.example.memories.feature.feature_other.presentation.screens.components.HiddenLockPrompt
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.storage.components.ManageDataChoiceSheet
import com.example.memories.feature.feature_other.presentation.screens.storage.components.ManageUserDataSheet
import com.example.memories.feature.feature_other.presentation.viewmodels.StorageEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.StorageViewModel
import com.example.memories.ui.theme.ChartBlue
import com.example.memories.ui.theme.ChartBlueDark
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf

@Composable
fun StorageRoot(
    onBack: () -> Unit,
    onNavigateToMemoryDetail: (String) -> Unit = {},
    onNavigateToManageMedia: () -> Unit = {},
    viewModel: StorageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isDeletingCache by viewModel.deletingCache.collectAsStateWithLifecycle()
    val memoryQuery by viewModel.memoryQuery.collectAsStateWithLifecycle()
    val tagQuery by viewModel.tagQuery.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val latestMemories = viewModel.latestMemories.collectAsLazyPagingItems()
    val showHidden by viewModel.showHidden.collectAsStateWithLifecycle()
    var isAskingForLock by remember { mutableStateOf(false) }

    StorageScreen(
        state = state,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        isDeletingCache = isDeletingCache,
        onNavigateToMemoryDetail = onNavigateToMemoryDetail,
        onNavigateToManageMedia = onNavigateToManageMedia,
        memoryQuery = memoryQuery,
        tagQuery = tagQuery,
        tags = tags,
        recentSearches = recentSearches,
        latestMemories = latestMemories,
        showHidden = showHidden,
        onShowHiddenChange = { show ->
            if (show) isAskingForLock = true
            else viewModel.onEvent(StorageEvents.SetShowHidden(false))
        }
    )

    if (isAskingForLock) {
        HiddenLockPrompt(
            lockHelper = viewModel.hiddenLockHelper,
            message = "Confirm it's you to show hidden memories.",
            skipIfUnlocked = true,
            onUnlocked = {
                isAskingForLock = false
                viewModel.onEvent(StorageEvents.SetShowHidden(true))
            },
            onCancel = { isAskingForLock = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(
    state: UiState<StorageStats> = UiState.Loading,
    onEvent : (StorageEvents) -> Unit = {},
    onBack: () -> Unit = {},
    isDeletingCache : Boolean = false,
    onNavigateToMemoryDetail: (String) -> Unit = {},
    onNavigateToManageMedia: () -> Unit = {},
    memoryQuery: String = "",
    tagQuery: String = "",
    tags: SectionState<List<TagWithMemoryCountModel>> = SectionState.Loading,
    recentSearches: SectionState<List<MemoryWithMediaModel>> = SectionState.Loading,
    latestMemories: LazyPagingItems<MemoryWithMediaModel> =
        flowOf(PagingData.empty<MemoryWithMediaModel>()).collectAsLazyPagingItems(),
    showHidden: Boolean = false,
    onShowHiddenChange: (Boolean) -> Unit = {},
) {
    var showChoiceSheet by remember { mutableStateOf(false) }
    var showUserDataSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Storage",
                        fontFamily = Fraunces,
                        fontSize = 25.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (state is UiState.Success) {
                StorageActions(
                    cacheBytes = state.data.cacheBytes,
                    isDeletingCache = isDeletingCache,
                    onManageData = { showChoiceSheet = true },
                    onClearCache = { onEvent(StorageEvents.DeleteCache) }
                )
            }
        }
    ) { innerPadding ->
        when (state) {
            is UiState.Loading -> LoadingIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                text = "Calculating storage"
            )

            is UiState.Success -> StorageContent(
                stats = state.data,
                modifier = Modifier.padding(innerPadding)
            )

            is UiState.Error -> StorageError(
                message = state.message,
                onRetry = { onEvent(StorageEvents.Refresh) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showChoiceSheet) {
        ManageDataChoiceSheet(
            onDismiss = { showChoiceSheet = false },
            onManageMedia = {
                onNavigateToManageMedia()
                showChoiceSheet = false
            },
            onManageUserData = {
                showUserDataSheet = true
                showChoiceSheet = false
            }
        )
    }

    if (showUserDataSheet) {
        ManageUserDataSheet(
            onDismiss = {
                showUserDataSheet = false
                // Or the next opening would show them without the lock.
                onEvent(StorageEvents.SetShowHidden(false))
            },
            onNavigateToMemoryDetail = onNavigateToMemoryDetail,
            memoryQuery = memoryQuery,
            tagQuery = tagQuery,
            tags = tags,
            recentSearches = recentSearches,
            latestMemories = latestMemories,
            showHidden = showHidden,
            onShowHiddenChange = onShowHiddenChange,
            onDeleteMemories = {
                onEvent(StorageEvents.DeleteMemories(it))
            },
            onDeleteRecentSearch = {
                onEvent(StorageEvents.DeleteRecentSearch(it))
            },
            onClearAllRecentSearches = {
                onEvent(StorageEvents.ClearAllRecentSearches)
            },
            onTagQueryChange = {
                onEvent(StorageEvents.TagQueryChange(it))
            },
            onDeleteTags = {
                onEvent(StorageEvents.DeleteTags(it))
            },
            onMemoryQueryChange = {
                onEvent(StorageEvents.MemoryQueryChange(it))
            }
        )
    }
}

@Composable
private fun StorageContent(stats: StorageStats, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val memoriesColor = colors.tertiary
    val cacheColor = if (LocalTheme.current) ChartBlueDark else ChartBlue
    val appColor = colors.outline

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 20.dp)
    ) {
        TotalSize(size = Formatter.formatFileSize(context, stats.total))
        Spacer(modifier = Modifier.height(20.dp))
        StorageBar(
            segments = listOf(
                stats.userBytes to memoriesColor,
                stats.cacheBytes to cacheColor,
                stats.appBytes to appColor
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        SettingsSection(title = "Storage breakdown") {
            BreakdownRow(
                color = memoriesColor,
                title = "User memories",
                description = "Photos, videos & entries",
                size = Formatter.formatShortFileSize(context, stats.userBytes)
            )
            BreakdownRow(
                color = cacheColor,
                title = "Cache",
                description = "Temporary files & preloads",
                size = Formatter.formatShortFileSize(context, stats.cacheBytes)
            )
            BreakdownRow(
                color = appColor,
                title = "App",
                description = "The installed app itself",
                size = Formatter.formatShortFileSize(context, stats.appBytes),
                showDivider = false
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Clearing the cache never removes saved memories, journal entries, or " +
                "account information.",
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceVariant, RoundedCornerShape(20.dp))
                .padding(16.dp)
        )
    }
}

@Composable
private fun TotalSize(size: String) {
    val colors = MaterialTheme.colorScheme
    // "1.42 GB" is drawn as a large number with a small unit.
    val unitStart = size.indexOfLast { it.isWhitespace() }.takeIf { it >= 0 } ?: size.length
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TOTAL APP SIZE",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
            color = colors.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = buildAnnotatedString {
                append(size.substring(0, unitStart))
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 24.sp,
                        color = colors.onSurfaceVariant
                    )
                ) {
                    append(size.substring(unitStart))
                }
            },
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 56.sp,
            lineHeight = 64.sp
        )
    }
}

/** One bar split by size; an empty segment is left out. */
@Composable
private fun StorageBar(segments: List<Pair<Long, Color>>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        segments.filter { (bytes, _) -> bytes > 0L }.forEach { (bytes, color) ->
            Box(
                modifier = Modifier
                    .weight(bytes.toFloat())
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    color: Color,
    title: String,
    description: String,
    size: String,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Text(
            text = size,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
    if (showDivider) {
        HorizontalDivider(
            color = colors.outlineVariant,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
    }
}

@Composable
private fun StorageActions(
    cacheBytes: Long,
    isDeletingCache: Boolean,
    onManageData: () -> Unit,
    onClearCache: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val cacheSize = Formatter.formatShortFileSize(LocalContext.current, cacheBytes)
    Surface(color = colors.background) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onManageData,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(text = "Manage data", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onClearCache,
                enabled = !isDeletingCache,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (isDeletingCache) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(text = "Clear cache · $cacheSize", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StorageError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onRetry, shape = RoundedCornerShape(18.dp)) {
            Text(text = "Try again")
        }
    }
}

private val previewStats = StorageStats(
    appBytes = 230_000_000L,
    dataBytes = 1_210_000_000L,
    cacheBytes = 318_000_000L,
    total = 1_440_000_000L
)

@PreviewLightDark
@Composable
private fun StorageScreenPreview() {
    MemoriesTheme {
        StorageScreen(state = UiState.Success(previewStats))
    }
}

@PreviewLightDark
@Composable
private fun StorageScreenLoadingPreview() {
    MemoriesTheme {
        StorageScreen(state = UiState.Loading)
    }
}

@PreviewLightDark
@Composable
private fun StorageScreenErrorPreview() {
    MemoriesTheme {
        StorageScreen(state = UiState.Error("Couldn't read the app's storage"))
    }
}
