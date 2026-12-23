package com.example.memories.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** Cancel and confirm side by side, for the bottom of sheets and dialogs. */
@Composable
fun SheetButtons(
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    isLoading: Boolean = false,
    cancelEnabled: Boolean = true,
    confirmColors: ButtonColors = ButtonDefaults.buttonColors(),
    loadingText: String? = null,
    cancelText: String = "Cancel",
) {
    val shape = RoundedCornerShape(18.dp)
    val padding = PaddingValues(horizontal = 12.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCancel,
            enabled = cancelEnabled,
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = padding,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        ) {
            Text(text = cancelText, fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = onConfirm,
            enabled = confirmEnabled && !isLoading,
            shape = shape,
            colors = confirmColors,
            contentPadding = padding,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
                loadingText?.let {
                    Text(
                        text = it,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 9.dp),
                    )
                }
            } else {
                Text(text = confirmText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SheetButtonsPreview() {
    MemoriesTheme {
        SheetButtons(confirmText = "Create tag", onCancel = {}, onConfirm = {})
    }
}
