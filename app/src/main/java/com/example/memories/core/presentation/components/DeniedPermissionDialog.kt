package com.example.memories.core.presentation.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** Says that a permission is missing, and offers to open the system settings. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionDeniedSheet(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Permission not granted",
    message: String = "This feature needs access to continue. Enable it in your system settings.",
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    GeneralAlertSheet(
        modifier = modifier,
        title = title,
        content = message,
        icon = R.drawable.ic_warning,
        confirmText = "Open settings",
        isDestructive = false,
        state = sheetState,
        onDismiss = onDismiss,
        onConfirm = onOpenSettings,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun PermissionDeniedSheetPreview() {
    MemoriesTheme {
        PermissionDeniedSheet(onDismiss = {}, onOpenSettings = {})
    }
}
