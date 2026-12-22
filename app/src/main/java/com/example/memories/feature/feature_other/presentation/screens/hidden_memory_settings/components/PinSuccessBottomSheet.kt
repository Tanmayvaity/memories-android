package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.memories.LocalTheme
import com.example.memories.feature.feature_other.presentation.screens.components.InfoBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.components.SheetPrimaryButton
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

@Composable
fun PinSuccessBottomSheet(
    onDismiss: () -> Unit
) {
    val isDark = LocalTheme.current
    InfoBottomSheet(
        icon = Icons.Default.Check,
        title = "PIN set successfully",
        subtitle = "You can change this in settings anytime.",
        onDismiss = onDismiss,
        tileColor = if (isDark) SageTintDark else SageTint,
        tileContentColor = if (isDark) SageDark else SageDeep,
        isCentered = true
    ) {
        SheetPrimaryButton(text = "Done", onClick = onDismiss)
    }
}

@Preview
@Composable
private fun PinSuccessBottomSheetPreview() {
    MemoriesTheme {
        PinSuccessBottomSheet(
            onDismiss = {}
        )
    }
}
