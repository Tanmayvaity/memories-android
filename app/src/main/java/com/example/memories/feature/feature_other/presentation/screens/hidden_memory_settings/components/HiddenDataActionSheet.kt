package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.example.memories.R
import com.example.memories.core.presentation.components.GeneralAlertSheet
import com.example.memories.core.util.hideWithCallback

enum class HiddenDataAction(
    val title: String,
    val warning: String,
    val lockMessage: String
) {
    UNHIDE_ALL(
        title = "Unhide all hidden memories",
        warning = "They will show in the feed again, where anyone using this phone can see them.",
        lockMessage = "Confirm it's you to unhide all hidden memories."
    ),
    DELETE_ALL(
        title = "Delete all hidden memories",
        warning = "Every hidden memory will be removed. This cannot be undone.",
        lockMessage = "Confirm it's you to delete all hidden memories."
    )
}

/** Asks to confirm [action]; [onConfirm] runs once the sheet has closed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenDataActionSheet(
    action: HiddenDataAction,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val isDelete = action == HiddenDataAction.DELETE_ALL
    GeneralAlertSheet(
        title = "${action.title}?",
        content = action.warning,
        icon = if (isDelete) R.drawable.ic_delete else R.drawable.ic_not_hidden,
        confirmText = if (isDelete) "Delete all" else "Unhide all",
        isDestructive = isDelete,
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
