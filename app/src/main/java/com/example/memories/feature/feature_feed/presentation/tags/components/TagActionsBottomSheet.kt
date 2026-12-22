package com.example.memories.feature.feature_feed.presentation.tags.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.memories.R
import com.example.memories.core.presentation.MenuItem
import com.example.memories.core.presentation.components.ActionSelectorBottomSheet
import com.example.memories.ui.theme.MemoriesTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagActionsBottomSheet(
    tagLabel: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    state: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    ActionSelectorBottomSheet(
        sheetTitle = tagLabel,
        sheetState = state,
        onDismiss = onDismiss,
        items = listOf(
            MenuItem(
                title = "Edit tag",
                content = "Change its name or colour",
                icon = R.drawable.ic_edit,
                onClick = onEdit,
            ),
            MenuItem(
                title = "Delete tag",
                content = "Its memories are kept",
                icon = R.drawable.ic_delete,
                isDestructive = true,
                onClick = onDelete,
            ),
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun TagActionsBottomSheetPreview() {
    MemoriesTheme {
        TagActionsBottomSheet(
            tagLabel = "Summer Vacation",
            onDismiss = {},
            onEdit = {},
            onDelete = {}
        )
    }
}
