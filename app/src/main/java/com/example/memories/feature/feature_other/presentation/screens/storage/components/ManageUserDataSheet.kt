package com.example.memories.feature.feature_other.presentation.screens.storage.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.presentation.components.GeneralAlertSheet
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.core.presentation.components.SectionLabel
import com.example.memories.core.util.hideWithCallback
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.common.SectionStateContainer
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCard
import com.example.memories.feature.feature_feed.presentation.components.PagedListContainer
import com.example.memories.feature.feature_feed.presentation.components.SearchTextField
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private const val MEMORIES_TAB = 0

/** Lists memories, tags and recent searches to open or delete. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUserDataSheet(
    onDismiss: () -> Unit,
    onNavigateToMemoryDetail: (String) -> Unit,
    memoryQuery: String,
    tagQuery: String,
    tags: SectionState<List<TagWithMemoryCountModel>>,
    recentSearches: SectionState<List<MemoryWithMediaModel>>,
    latestMemories: LazyPagingItems<MemoryWithMediaModel>,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    pagerState: PagerState = rememberPagerState(pageCount = { 2 }),
    showHidden: Boolean = false,
    onMemoryQueryChange: (String) -> Unit = {},
    onShowHiddenChange: (Boolean) -> Unit = {},
    onDeleteMemories: (List<MemoryWithMediaModel>) -> Unit = {},
    onDeleteRecentSearch: (String) -> Unit = {},
    onClearAllRecentSearches: () -> Unit = {},
    onTagQueryChange: (String) -> Unit = {},
    onDeleteTags: (List<String>) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    // Starts empty for each list, or "Delete" could remove memories that are no longer shown.
    val selectedMemories = remember(showHidden) { mutableStateMapOf<String, MemoryWithMediaModel>() }
    val selectedTagIds = remember { mutableStateMapOf<String, Unit>() }
    var isConfirmingDelete by remember { mutableStateOf(false) }

    val isMemoriesTab = pagerState.currentPage == MEMORIES_TAB
    val selectedCount = if (isMemoriesTab) selectedMemories.size else selectedTagIds.size

    fun clearSelection() {
        if (isMemoriesTab) selectedMemories.clear() else selectedTagIds.clear()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            SheetHeader(selectedCount = selectedCount, onClearSelection = ::clearSelection)
            AnimatedSegmentedRow(
                selectedIndex = pagerState.currentPage,
                onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
                options = listOf("Memories", "Searches & tags"),
                pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                modifier = Modifier.padding(top = 6.dp)
            )
            HorizontalPager(
                state = pagerState,
                pageSpacing = 20.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 14.dp)
            ) { page ->
                if (page == MEMORIES_TAB) {
                    MemoriesTab(
                        query = memoryQuery,
                        memories = latestMemories,
                        selected = selectedMemories,
                        showHidden = showHidden,
                        onShowHiddenChange = onShowHiddenChange,
                        onQueryChange = onMemoryQueryChange,
                        onMemoryClick = { id ->
                            onNavigateToMemoryDetail(id)
                            onDismiss()
                        }
                    )
                } else {
                    SearchesAndTagsTab(
                        tagQuery = tagQuery,
                        tags = tags,
                        selectedTagIds = selectedTagIds,
                        recentSearches = recentSearches,
                        onTagQueryChange = onTagQueryChange,
                        onDeleteRecentSearch = onDeleteRecentSearch,
                        onClearAllRecentSearches = onClearAllRecentSearches,
                        onRecentSearchClick = { id ->
                            onNavigateToMemoryDetail(id)
                            onDismiss()
                        }
                    )
                }
            }
            AnimatedVisibility(visible = selectedCount > 0) {
                DeleteSelectedButton(onClick = { isConfirmingDelete = true })
            }
        }
    }

    if (isConfirmingDelete) {
        DeleteSelectedSheet(
            count = selectedCount,
            isMemories = isMemoriesTab,
            onDismiss = { isConfirmingDelete = false },
            onConfirm = {
                if (isMemoriesTab) onDeleteMemories(selectedMemories.values.toList())
                else onDeleteTags(selectedTagIds.keys.toList())
                clearSelection()
            }
        )
    }
}

/** Shows the sheet's title, or the number of selected items. */
@Composable
private fun SheetHeader(selectedCount: Int, onClearSelection: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (selectedCount > 0) "$selectedCount selected" else "Manage user data",
            fontFamily = Fraunces,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp)
        )
        if (selectedCount > 0) {
            ClayTextButton(text = "Clear selection", onClick = onClearSelection)
        }
    }
}

@Composable
private fun DeleteSelectedButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier
            .padding(top = 12.dp, bottom = 16.dp)
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text = "Delete selected", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteSelectedSheet(
    count: Int,
    isMemories: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val items = when {
        isMemories -> if (count == 1) "memory" else "memories"
        else -> if (count == 1) "tag" else "tags"
    }
    GeneralAlertSheet(
        title = "Delete $count $items?",
        content = if (isMemories) {
            "This also deletes the photos and videos inside. This cannot be undone."
        } else {
            "Your memories stay, but they lose ${if (count == 1) "this tag" else "these tags"}. This cannot be undone."
        },
        state = sheetState,
        onDismiss = { sheetState.hideWithCallback(scope, onDismiss) },
        onConfirm = {
            sheetState.hideWithCallback(scope) {
                onDismiss()
                onConfirm()
            }
        }
    )
}

/* ---------------------------- Memories tab ---------------------------- */

@Composable
private fun MemoriesTab(
    query: String,
    memories: LazyPagingItems<MemoryWithMediaModel>,
    selected: MutableMap<String, MemoryWithMediaModel>,
    showHidden: Boolean,
    onShowHiddenChange: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onMemoryClick: (String) -> Unit
) {
    val selectionMode = selected.isNotEmpty()

    fun toggle(item: MemoryWithMediaModel) {
        val id = item.memory.memoryId
        if (selected.containsKey(id)) selected.remove(id) else selected[id] = item
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SheetSearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = "Search memories"
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableChip(
                text = "Visible",
                selected = !showHidden,
                onClick = { if (showHidden) onShowHiddenChange(false) }
            )
            SelectableChip(
                text = "Hidden",
                selected = showHidden,
                onClick = { if (!showHidden) onShowHiddenChange(true) }
            )
        }
        PagedListContainer(
            items = memories,
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemKey = { it.memory.memoryId },
            emptyContent = {
                CenterMessage(
                    when {
                        query.isNotBlank() -> "No memories found"
                        showHidden -> "No hidden memories"
                        else -> "No memories yet"
                    }
                )
            }
        ) { item ->
            val isSelected = selected.containsKey(item.memory.memoryId)
            MemoryRowCard(
                memoryItem = item,
                selected = isSelected,
                onClick = { if (selectionMode) toggle(item) else onMemoryClick(item.memory.memoryId) },
                onLongClick = { toggle(item) },
                trailingContent = {
                    if (selectionMode) SelectionMarker(selected = isSelected)
                }
            )
        }
    }
}

@Composable
private fun SelectionMarker(selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .padding(end = 4.dp)
            .size(22.dp)
            .background(if (selected) colors.primary else Color.Transparent, CircleShape)
            .border(1.5.dp, if (selected) colors.primary else colors.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = colors.onPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/* ----------------------- Searches & tags tab ----------------------- */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchesAndTagsTab(
    tagQuery: String,
    tags: SectionState<List<TagWithMemoryCountModel>>,
    selectedTagIds: MutableMap<String, Unit>,
    recentSearches: SectionState<List<MemoryWithMediaModel>>,
    onTagQueryChange: (String) -> Unit,
    onDeleteRecentSearch: (String) -> Unit,
    onClearAllRecentSearches: () -> Unit,
    onRecentSearchClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SheetSearchField(
                value = tagQuery,
                onValueChange = onTagQueryChange,
                placeholder = "Search tags"
            )
        }
        item { SectionLabel(text = "Tags") }
        item {
            SectionStateContainer(
                state = tags,
                loadingContent = { SectionLoading() },
                emptyContent = { CenterMessage("No tags found", height = 120.dp) },
                errorContent = { CenterMessage("Something went wrong", height = 120.dp) },
                successContent = { tagList ->
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tagList.forEach { tag ->
                            val isSelected = selectedTagIds.containsKey(tag.tagId)
                            SelectableChip(
                                text = "#${tag.tagLabel} · ${tag.memoryCount}",
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) selectedTagIds.remove(tag.tagId)
                                    else selectedTagIds[tag.tagId] = Unit
                                }
                            )
                        }
                    }
                }
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .alignByBaseline()
                ) {
                    SectionLabel(text = "Recent searches")
                }
                if (recentSearches is SectionState.Success) {
                    ClayTextButton(
                        text = "Clear all",
                        onClick = onClearAllRecentSearches,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
        }
        when (recentSearches) {
            is SectionState.Success -> items(
                items = recentSearches.data,
                key = { it.memory.memoryId }
            ) { item ->
                MemoryRowCard(
                    memoryItem = item,
                    onClick = { onRecentSearchClick(item.memory.memoryId) },
                    modifier = Modifier.animateItem(),
                    trailingContent = {
                        IconButton(onClick = { onDeleteRecentSearch(item.memory.memoryId) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = "Remove from recent searches",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
            }

            is SectionState.Loading -> item { SectionLoading() }
            is SectionState.Empty -> item { CenterMessage("No recent searches", height = 120.dp) }
            is SectionState.Error -> item { CenterMessage("Something went wrong", height = 120.dp) }
        }
    }
}

/* ----------------------------- shared ----------------------------- */

@Composable
private fun SheetSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    SearchTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun ClayTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionLoading() {
    LoadingIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        showText = false
    )
}

@Composable
private fun CenterMessage(text: String, height: Dp = 200.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun ManageUserDataSheetPreview() {
    MemoriesTheme {
        val memories = List(5) { MemoryWithMediaModel() }
        ManageUserDataSheet(
            onDismiss = {},
            onNavigateToMemoryDetail = {},
            memoryQuery = "",
            tagQuery = "",
            tags = SectionState.Success(
                listOf(TagWithMemoryCountModel(tagId = "1", tagLabel = "travel", memoryCount = 23))
            ),
            recentSearches = SectionState.Success(memories),
            latestMemories = flowOf(PagingData.from(memories)).collectAsLazyPagingItems()
        )
    }
}
