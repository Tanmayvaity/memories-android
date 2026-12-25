package com.example.memories.feature.feature_feed.presentation.tags

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.R
import com.example.memories.core.presentation.components.AppTopBar
import com.example.memories.core.presentation.components.ErrorStateCard
import com.example.memories.core.presentation.components.ShimmerBox
import com.example.memories.core.presentation.components.TagDeleteBottomSheet
import com.example.memories.core.util.hideWithCallback
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import com.example.memories.feature.feature_feed.presentation.common.SectionState
import com.example.memories.feature.feature_feed.presentation.common.SectionStateContainer
import com.example.memories.feature.feature_feed.presentation.common.isEmpty
import com.example.memories.feature.feature_feed.presentation.components.SearchTextField
import com.example.memories.feature.feature_feed.presentation.search.components.EmptyResultPlaceHolder
import com.example.memories.feature.feature_feed.presentation.tags.components.SortTagsBottomSheet
import com.example.memories.feature.feature_feed.presentation.tags.components.TagActionsBottomSheet
import com.example.memories.feature.feature_feed.presentation.tags.components.TagCard
import com.example.memories.feature.feature_feed.presentation.tags.components.TagCardPlaceholder
import com.example.memories.feature.feature_feed.presentation.tags.components.TagFormBottomSheet
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun TagsRoot(
    modifier: Modifier = Modifier,
    viewmodel: TagsViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onNavigateToTagWithMemory: (AppScreen.TagWithMemories) -> Unit
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val tags by viewmodel.tags.collectAsStateWithLifecycle()
    val inputText by viewmodel.inputText.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.uiEvent.collect { event ->
            when (event) {
                is TagUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TagsScreen(
        state = state,
        tagsState = tags,
        onBack = onBack,
        onEvent = viewmodel::onEvent,
        onNavigateToTagWithMemory = onNavigateToTagWithMemory,
        inputText = inputText
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsScreen(
    modifier: Modifier = Modifier,
    state: TagsState = TagsState(),
    tagsState: SectionState<List<TagWithMemoryCountModel>>,
    onBack: () -> Unit = {},
    onEvent: (TagEvents) -> Unit = {},
    onNavigateToTagWithMemory: (AppScreen.TagWithMemories) -> Unit = {},
    inputText: String = ""
) {
    var showSortBySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val actionsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteTagSheet by remember { mutableStateOf(false) }
    var showActionsSheet by remember { mutableStateOf(false) }
    var showEditTagSheet by remember { mutableStateOf(false) }
    var tagItem by remember { mutableStateOf<TagWithMemoryCountModel?>(null) }
    var showTagSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar(
                title = {
                    Text(
                        text = "Your tags",
                        fontFamily = Fraunces,
                        fontSize = 27.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                showDivider = false,
                showNavigationIcon = true,
                onNavigationIconClick = onBack,
                showAction = true,
                actionContent = {
                    IconButton(onClick = { showSortBySheet = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_filter_list),
                            contentDescription = "Sort tags",
                        )
                    }
                },
            )
        },
        bottomBar = { CreateTagButton(onClick = { showTagSheet = true }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            SearchTextField(
                value = inputText,
                onValueChange = { input ->
                    onEvent(TagEvents.InputTextChange(input))
                },
                modifier = Modifier.padding(horizontal = 20.dp),
                placeholder = "Search tags"
            )
            SectionStateContainer(
                state = tagsState,
                loadingContent = {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        userScrollEnabled = false
                    ) {
                        item { ShimmerBox(Modifier.size(width = 90.dp, height = 12.dp)) } // tag count
                        items(8) { TagCardPlaceholder() }
                    }
                },

                emptyContent = {
                    EmptyResultPlaceHolder(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        showTextOnly = true,
                        emptyText = if (inputText.isBlank()) "No tags yet" else "No tags found"
                    )
                },
                errorContent = { error ->
                    ErrorStateCard(
                        onRetryClick = {}
                    )
                },
                successContent = { tags ->
                    Text(
                        text = "${if (inputText.isBlank()) "All tags" else "Found"} · ${tags.size}".uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp),
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tags, key = { it.tagId }) { tag ->
                            TagCard(
                                modifier = Modifier.animateItem(),
                                tag = tag,
                                onClick = {
                                    onNavigateToTagWithMemory(
                                        AppScreen.TagWithMemories(
                                            id = tag.tagId,
                                            tagLabel = tag.tagLabel
                                        )
                                    )
                                },
                                onOpenActions = {
                                    tagItem = tag
                                    showActionsSheet = true
                                }
                            )
                        }
                    }
                },
            )

        }


        if (showSortBySheet) {
            SortTagsBottomSheet(
                onDismiss = {
                    showSortBySheet = false
                },
                onApply = {
                    onEvent(TagEvents.ApplyFilter)
                    showSortBySheet = false
                },
                state = state,
                onOrderBy = { sortOrder ->
                    onEvent(TagEvents.ChangeSortOrderBy(sortOrder))
                },
                onSortBy = {
                    onEvent(TagEvents.ChangeSortBy(it))
                }
            )
        }
        if (showTagSheet) {
            TagFormBottomSheet(
                onDismiss = { showTagSheet = false },
                isLoading = state.isTagInserting,
                onSubmit = { name, color ->
                    if (name.isEmpty() || name.isBlank()) {
                        Toast.makeText(
                            context,
                            "Tag name cannot be empty",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TagFormBottomSheet
                    }
                    onEvent(TagEvents.CreateTag(name, color))
                    showTagSheet = false
                }
            )
        }

        if (showActionsSheet && tagItem != null) {
            val hideSheet = { onHidden: () -> Unit ->
                actionsSheetState.hideWithCallback(scope) {
                    showActionsSheet = false
                    onHidden()
                }
            }
            TagActionsBottomSheet(
                tagLabel = tagItem!!.tagLabel,
                state = actionsSheetState,
                onDismiss = {
                    hideSheet {
                        tagItem = null
                    }
                },
                onEdit = {
                    hideSheet { showEditTagSheet = true }
                },
                onDelete = {
                    hideSheet { showDeleteTagSheet = true }
                }
            )
        }

        if (showEditTagSheet && tagItem != null) {
            TagFormBottomSheet(
                isEdit = true,
                initialName = tagItem!!.tagLabel,
                initialColor = tagItem!!.color,
                isLoading = state.isTagUpdating,
                onDismiss = {
                    showEditTagSheet = false
                    tagItem = null
                },
                onSubmit = { name, color ->
                    if (name.isEmpty() || name.isBlank()) {
                        Toast.makeText(
                            context,
                            "Tag name cannot be empty",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TagFormBottomSheet
                    }
                    onEvent(TagEvents.UpdateTag(id = tagItem!!.tagId, name = name, color = color))
                    showEditTagSheet = false
                    tagItem = null
                }
            )
        }

        if (showDeleteTagSheet && tagItem != null) {
            val hideSheet = {
                sheetState.hideWithCallback(scope) { showDeleteTagSheet = false }
            }
            TagDeleteBottomSheet(
                tagLabel = tagItem!!.tagLabel,
                state = sheetState,
                onDismiss = {
                    hideSheet()
                    tagItem = null
                },
                onConfirm = {
                    onEvent(TagEvents.DeleteTag(tagItem!!.tagId))
                    hideSheet()
                }
            )
        }

    }
}


/** Stays at the bottom of the screen while the tags scroll. */
@Composable
private fun CreateTagButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)
            .fillMaxWidth()
            .height(56.dp),
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(9.dp))
        Text(text = "Create new tag", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@PreviewLightDark
@Composable
private fun TagsScreenPreview() {
    MemoriesTheme {
        TagsScreen(
            tagsState = SectionState.Success(
                listOf(
                    TagWithMemoryCountModel("1", "travel", 124, "#B4542A"),
                    TagWithMemoryCountModel("2", "family", 98, "#3F6B4A"),
                    TagWithMemoryCountModel("3", "anime", 1),
                )
            )
        )
    }
}
