package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memories.LocalTheme
import com.example.memories.feature.feature_other.presentation.BiometricResult
import com.example.memories.feature.feature_other.presentation.screens.components.InfoBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.components.SheetPrimaryButton
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

data class BiometricSheetContent(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val primaryAction: BiometricSheetAction,
    val secondaryAction: BiometricSheetAction? = null
)

enum class BiometricSheetAction(val label: String) {
    OPEN_SETTINGS("Open system settings"),
    USE_CUSTOM_PIN("Use custom PIN"),
    RETRY("Try again"),
    CANCEL("Cancel"),
    DISMISS("Done")
}

/** What the sheet shows; without [canUseCustomPin] the PIN button becomes Cancel. */
fun BiometricResult.toSheetContent(canUseCustomPin: Boolean = true): BiometricSheetContent {
    val fallback =
        if (canUseCustomPin) BiometricSheetAction.USE_CUSTOM_PIN else BiometricSheetAction.CANCEL
    return when (this) {
        is BiometricResult.AuthenticationNotSet -> BiometricSheetContent(
            icon = Icons.Default.Warning,
            title = "Security method not found",
            description = "This lock isn't set up on your device yet. Set it up in your system settings first.",
            primaryAction = BiometricSheetAction.OPEN_SETTINGS,
            secondaryAction = fallback
        )

        is BiometricResult.HardwareUnavailable -> BiometricSheetContent(
            icon = Icons.Default.Warning,
            title = "Biometrics unavailable",
            description = "The fingerprint or face sensor can't be used right now.",
            primaryAction = BiometricSheetAction.RETRY,
            secondaryAction = fallback
        )

        is BiometricResult.FeatureUnavailable -> BiometricSheetContent(
            icon = Icons.Default.Warning,
            title = "Biometrics not supported",
            description = "This device has no fingerprint or face sensor that can lock your hidden memories.",
            primaryAction = fallback
        )

        is BiometricResult.AuthenticationFailed -> BiometricSheetContent(
            icon = Icons.Default.Close,
            title = "Authentication failed",
            description = "Your fingerprint or face was not recognised.",
            primaryAction = BiometricSheetAction.RETRY,
            secondaryAction = fallback
        )

        is BiometricResult.AuthenticationError -> BiometricSheetContent(
            icon = Icons.Default.Warning,
            title = "Authentication error",
            description = error,
            primaryAction = BiometricSheetAction.RETRY,
            secondaryAction = fallback
        )

        is BiometricResult.AuthenticationSuccess -> BiometricSheetContent(
            icon = Icons.Default.Check,
            title = "Lock method set",
            description = "You'll be asked for it whenever you open your hidden memories.",
            primaryAction = BiometricSheetAction.DISMISS
        )
    }
}

@Composable
fun BiometricResultBottomSheet(
    result: BiometricResult,
    canUseCustomPin: Boolean = true,
    onAction: (BiometricSheetAction) -> Unit
) {
    val content = result.toSheetContent(canUseCustomPin)
    val colors = MaterialTheme.colorScheme
    val isDark = LocalTheme.current
    val isSuccess = result is BiometricResult.AuthenticationSuccess

    InfoBottomSheet(
        icon = content.icon,
        title = content.title,
        subtitle = content.description,
        onDismiss = { onAction(BiometricSheetAction.CANCEL) },
        tileColor = when {
            !isSuccess -> colors.errorContainer
            isDark -> SageTintDark
            else -> SageTint
        },
        tileContentColor = when {
            !isSuccess -> colors.onErrorContainer
            isDark -> SageDark
            else -> SageDeep
        },
        isCentered = isSuccess
    ) {
        SheetPrimaryButton(
            text = content.primaryAction.label,
            onClick = { onAction(content.primaryAction) }
        )
        content.secondaryAction?.let { action ->
            OutlinedButton(
                onClick = { onAction(action) },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(text = action.label, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Preview
@Composable
private fun BiometricResultBottomSheetPreview() {
    MemoriesTheme {
        BiometricResultBottomSheet(
            result = BiometricResult.AuthenticationFailed,
            onAction = {}
        )
    }
}
