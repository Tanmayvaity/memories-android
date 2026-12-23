package com.example.memories.feature.feature_feed.presentation.search.components

import android.R.attr.contentDescription
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.memories.R
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.SEARCH_RESULT_LIMIT
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.feature.feature_feed.presentation.components.MemoryRowCard
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.feature.feature_feed.presentation.search.SearchMode
import com.example.memories.feature.feature_feed.presentation.search.SearchState
import com.example.memories.feature.feature_feed.presentation.search.SearchStatus
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch
import kotlin.math.exp

private val SearchBarShape = RoundedCornerShape(20.dp)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MemorySearchBar(
    searchText: String,
    state: SearchState,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit = {},
    onClearInput: () -> Unit = {},
    onItemClick : (String) -> Unit = {},
    onCrossClick : (String) -> Unit = {},
    status : SearchStatus = SearchStatus.IDLE,
    onModeChange : (SearchMode) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    // Every search starts on Words, also when the open bar is lost on rotation.
    LaunchedEffect(expanded) {
        if (!expanded) onModeChange(SearchMode.WORDS)
    }
    val horizontalPadding by animateDpAsState(
        targetValue = if (expanded) 0.dp else 20.dp,
        label = "searchBarPadding"
    )

    SearchBar(
        tonalElevation = 0.dp,
        shape = SearchBarShape,
        modifier = modifier
            .padding(horizontal = horizontalPadding),
        colors = SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface,
            dividerColor = Color.Transparent,
        ),
        inputField = {
            SearchBarDefaults.InputField(
                query = searchText,
//                onQueryChange = { onEvent(SearchEvents.InputTextChange(it)) },
                onQueryChange = {
                    onQueryChange(it)
                },
                onSearch = {},
                expanded = expanded,
                onExpandedChange = {
                    expanded = it
                },
                placeholder = { Text(state.mode.placeholder) },

                trailingIcon = {

                    if(status == SearchStatus.SEARCHING){
                        ContainedLoadingIndicator(
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    if (searchText.isNotEmpty() && status != SearchStatus.SEARCHING) {
                        IconButton(onClick = {
                            onClearInput()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                            )
                        }
                    }
                },
                leadingIcon = {
                    IconButton(
                        onClick = {
                            if (expanded) expanded = false
                        }
                    ) {
                        Icon(
                            imageVector = if (expanded)
                                Icons.AutoMirrored.Filled.ArrowBack
                            else
                                Icons.Outlined.Search,
                            contentDescription = null
                        )
                    }
                },
                modifier = Modifier
                    // The bar grows to the screen edges when it opens; this keeps the box itself in place.
                    .padding(horizontal = (20.dp - horizontalPadding).coerceAtLeast(0.dp))
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, SearchBarShape)
                    .border(
                        width = if (expanded) 1.5.dp else 1.dp,
                        color = if (expanded) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.outlineVariant,
                        shape = SearchBarShape,
                    )
            )
        },
        expanded = expanded,
        onExpandedChange = {
            expanded = it
        }
    ) {
        if (SearchMode.available.size > 1) {
            SearchModeRow(mode = state.mode, onModeChange = onModeChange)
        }

        when (state.mode) {
            SearchMode.WORDS -> WordSearchResults(
                searchText = searchText,
                state = state,
                status = status,
                onItemClick = onItemClick,
                onCrossClick = onCrossClick,
            )
            SearchMode.DESCRIBE -> DescribeSearchStatus(Modifier.imePadding())
            SearchMode.PEOPLE -> PeopleSearchStatus(Modifier.imePadding())
        }
    }
}

@Composable
private fun SearchModeRow(mode: SearchMode, onModeChange: (SearchMode) -> Unit) {
    val modes = SearchMode.available
    val selectedIndex = modes.indexOf(mode)
    val position by animateFloatAsState(selectedIndex.toFloat(), label = "searchMode")
    AnimatedSegmentedRow(
        selectedIndex = selectedIndex,
        options = modes.map { it.label },
        icons = modes.map { if (it == SearchMode.DESCRIBE) R.drawable.ic_sparkle else null },
        onSelect = { onModeChange(modes[it]) },
        pagerPosition = position,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
    )
}

@Composable
private fun WordSearchResults(
    searchText: String,
    state: SearchState,
    status: SearchStatus,
    onItemClick: (String) -> Unit,
    onCrossClick: (String) -> Unit,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.not_found))
    Box(modifier = Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // The previous list stays visible while a search runs, so it gets no label until the status settles.
            val label = when (status) {
                SearchStatus.IDLE -> "Recent searches"
                SearchStatus.SETTLED -> resultCountLabel(state.searchResults.size)
                else -> null
            }
            if (label != null && state.searchResults.isNotEmpty()) {
                item(key = "label") { SectionLabel(text = label) }
            }
            items(
                items = state.searchResults,
                key = { it.memory.memoryId }
            ) { item ->
                MemoryRowCard(
                    modifier = Modifier.animateItem(),
                    memoryItem = item,
                    // Idle rows are recent searches, which match no query.
                    highlight = if (status == SearchStatus.IDLE) "" else searchText,
                    onClick = { onItemClick(item.memory.memoryId) },
                    trailingContent = {
                        // Only recent searches can be removed; a search result has nothing to remove.
                        if (searchText.isBlank()) {
                            IconButton(onClick = { onCrossClick(item.memory.memoryId) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove ${item.memory.title} from recent searches",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                )
            }
        }
        if(status == SearchStatus.SETTLED && state.searchResults.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LottieAnimation(
                    composition = composition,
                    modifier = Modifier.height(260.dp),
                    speed = 2f,
                    iterations = 1
                )
                Text(
                    text = "No memories found",
                    fontFamily = Fraunces,
                    fontSize = 23.sp,
                )
            }
        }
    }
}

/** Label above the results. The search stops at a limit, so a full list isn't shown as the total. */
private fun resultCountLabel(count: Int): String = when {
    count >= SEARCH_RESULT_LIMIT -> "Latest $SEARCH_RESULT_LIMIT matches"
    count == 1 -> "1 memory found"
    else -> "$count memories found"
}


@PreviewLightDark
@Composable
fun MemorySearchBarPreview(modifier: Modifier = Modifier) {
    val data = List(0){ MemoryWithMediaModel() }
    MemoriesTheme {
        MemorySearchBar(
            searchText = "zzzz",
            state = SearchState(
                searchResults = data ,
            ),
            status = SearchStatus.SETTLED
        )
    }
}
