package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.ui.theme.MemoriesTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogoutSheet(
    email: String? = null,
    onConfirmLogout: () -> Unit = {},
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val account = if (email.isNullOrBlank()) "" else " as $email"
    RemoteSyncSheet(onDismiss = onDismiss, sheetState = sheetState) {
        SheetHeading(
            title = "Sign out?",
            description = "Your memories stay on this device, but they won't sync until you sign " +
                    "back in$account."
        )
        SheetButtons(
            confirmText = "Sign out",
            onCancel = onDismiss,
            onConfirm = onConfirmLogout,
            modifier = Modifier.padding(top = 22.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun LogoutSheetPreview() {
    MemoriesTheme {
        LogoutSheet(email = "john.doe@gmail.com")
    }
}
