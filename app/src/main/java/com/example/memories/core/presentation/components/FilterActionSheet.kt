package com.example.memories.core.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.feature.feature_feed.domain.model.FetchType
import com.example.memories.feature.feature_feed.domain.model.FilterOption
import com.example.memories.feature.feature_feed.domain.model.SortOrder
import com.example.memories.feature.feature_feed.domain.model.SortType
import com.example.memories.feature.feature_feed.presentation.feed.FeedState
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlin.enums.EnumEntries

/**
 * Feed filter and sort sheet: chips for Show and Sort by, and a sliding switch for Order by.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterActionSheet(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String,
    onReset: () -> Unit = {},
    fetchTypeEntries: EnumEntries<FetchType> = FetchType.entries,
    onFetchTypeClick: (FetchType) -> Unit = {},
    sortByEntries: EnumEntries<SortType> = SortType.entries,
    onSortByClick: (SortType) -> Unit = {},
    onOrderByClick: (SortOrder) -> Unit = {},
    onApplyFilter: () -> Unit = {},
    state: FeedState = FeedState()
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontFamily = Fraunces,
                    fontSize = 22.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onReset,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.tertiary
                    ),
                ) {
                    Text(text = "Reset", fontWeight = FontWeight.SemiBold)
                }
            }

            SectionLabel(text = "Show")
            OptionChips(
                options = fetchTypeEntries,
                selected = state.type,
                onSelect = onFetchTypeClick,
            )
            SectionLabel(text = "Sort by")
            OptionChips(
                options = sortByEntries,
                selected = state.sortType,
                onSelect = onSortByClick,
            )
            SectionLabel(text = "Order by")
            OrderRow(
                sortType = state.sortType,
                selected = state.orderByType,
                onSelect = onOrderByClick,
            )

            Button(
                onClick = onApplyFilter,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(text = "Apply filters", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Small uppercase heading above a group of options in a sheet. */
@Composable
fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

/** Single-choice chips, used by the filter and sort sheets. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T : FilterOption> OptionChips(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                selected = isSelected,
                onClick = { onSelect(option) },
                modifier = Modifier.semantics { role = Role.RadioButton },
                shape = CircleShape,
                color = if (isSelected) colors.primary else colors.surfaceContainerLow,
                contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
                border = if (isSelected) null else BorderStroke(1.dp, colors.outline),
            ) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/** Order by, with the selection sliding between the two options. */
@Composable
private fun OrderRow(
    sortType: SortType,
    selected: SortOrder,
    onSelect: (SortOrder) -> Unit,
) {
    val orders = listOf(SortOrder.Descending, SortOrder.Ascending)
    val selectedIndex = orders.indexOf(selected)
    val position by animateFloatAsState(targetValue = selectedIndex.toFloat(), label = "order")

    AnimatedSegmentedRow(
        selectedIndex = selectedIndex,
        options = orders.map { it.labelFor(sortType) },
        onSelect = { onSelect(orders[it]) },
        pagerPosition = position,
        modifier = Modifier
            .padding(top = 5.dp)
            .fillMaxWidth(),
    )
}

/** "Newest first" / "Oldest first" for dates, "Z to A" / "A to Z" for titles. */
private fun SortOrder.labelFor(sortType: SortType): String = when (this) {
    SortOrder.Descending -> if (sortType == SortType.Title) "Z to A" else "Newest first"
    SortOrder.Ascending -> if (sortType == SortType.Title) "A to Z" else "Oldest first"
}

@PreviewLightDark
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterActionSheetPreview() {
    MemoriesTheme {
        FilterActionSheet(title = "Filter & sort")
    }
}
