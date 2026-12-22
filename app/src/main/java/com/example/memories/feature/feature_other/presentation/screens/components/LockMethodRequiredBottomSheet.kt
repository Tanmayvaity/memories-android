package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun LockMethodRequiredBottomSheet(
    onDismiss: () -> Unit,
    onGoToSettings: () -> Unit,
) {
    InfoBottomSheet(
        icon = Icons.Outlined.Lock,
        title = "Lock method required",
        subtitle = "The lock you chose for hidden memories isn't available on this device right now. " +
            "Check it, or pick another one, in the hidden memories settings.",
        onDismiss = onDismiss
    ) {
        SheetButtons(
            confirmText = "Go to settings",
            onCancel = onDismiss,
            onConfirm = onGoToSettings
        )
    }
}

@PreviewLightDark
@Composable
private fun LockMethodRequiredBottomSheetPreview() {
    MemoriesTheme {
        LockMethodRequiredBottomSheet(onDismiss = {}, onGoToSettings = {})
    }
}
