package com.example.memories.feature.feature_feed.presentation.feed.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.memories.R
import com.example.memories.core.presentation.MenuItem
import com.example.memories.core.presentation.components.ActionSelectorBottomSheet
import com.example.memories.core.util.hideWithCallback
import com.example.memories.ui.theme.MemoriesTheme

/** Opened by the feed's + button: create a memory or edit media. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedCreateSheet(
    onDismiss: () -> Unit,
    onCreateMemory: () -> Unit,
    onEditMedia: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Let the sheet slide away before opening the next screen.
    fun dismissThen(action: () -> Unit) {
        sheetState.hideWithCallback(scope) {
            onDismiss()
            action()
        }
    }

    ActionSelectorBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        sheetTitle = "What would you like to do?",
        items = listOf(
            MenuItem(
                title = "Create memory",
                content = "Write about a moment and add photos or videos",
                icon = R.drawable.ic_create,
                isPrimary = true,
                onClick = { dismissThen(onCreateMemory) },
            ),
            MenuItem(
                title = "Edit media",
                content = "Crop, filter and adjust a photo",
                icon = R.drawable.ic_edit,
                onClick = { dismissThen(onEditMedia) },
            ),
        ),
    )
}

@PreviewLightDark
@Composable
private fun FeedCreateSheetPreview() {
    MemoriesTheme {
        FeedCreateSheet(
            onDismiss = {},
            onCreateMemory = {},
            onEditMedia = {},
        )
    }
}
