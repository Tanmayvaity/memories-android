package com.example.memories.feature.feature_feed.presentation.tags.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.presentation.components.OptionChips
import com.example.memories.core.presentation.components.SectionLabel
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.feature.feature_feed.domain.model.SortOrder
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.feature.feature_feed.presentation.tags.SortBy
import com.example.memories.feature.feature_feed.presentation.tags.TagsState
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortTagsBottomSheet(
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    state : TagsState = TagsState(),
    onOrderBy : (SortOrder) -> Unit = {},
    onSortBy : (SortBy) -> Unit = {},
) {
    val orders = listOf(SortOrder.Descending, SortOrder.Ascending)
    val selectedOrder = orders.indexOf(state.orderByType)
    val orderPosition by animateFloatAsState(targetValue = selectedOrder.toFloat(), label = "order")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Sort tags by",
                fontFamily = Fraunces,
                fontSize = 22.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            OptionChips(
                options = SortBy.entries,
                selected = state.sortByType,
                onSelect = onSortBy,
            )
            SectionLabel(text = "Order by")
            AnimatedSegmentedRow(
                selectedIndex = selectedOrder,
                options = orders.map { it.title },
                onSelect = { onOrderBy(orders[it]) },
                pagerPosition = orderPosition,
                modifier = Modifier
                    .padding(top = 5.dp)
                    .fillMaxWidth(),
            )
            SheetButtons(
                confirmText = "Apply sorting",
                onCancel = onDismiss,
                onConfirm = onApply,
                modifier = Modifier.padding(top = 20.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SortTagsBottomSheetPreview() {
    MemoriesTheme {
        SortTagsBottomSheet(onDismiss = {}, onApply = { })
    }
}
