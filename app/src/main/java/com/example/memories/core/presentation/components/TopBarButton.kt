package com.example.memories.core.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** Main action in a top bar. While loading it shows a spinner, with [loadingText] beside it if there is one. */
@Composable
fun TopBarButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.tertiary,
            contentColor = colors.onTertiary,
            // Only faded when there is nothing to save, not while saving.
            disabledContainerColor = colors.tertiary.copy(alpha = if (enabled) 1f else 0.4f),
            disabledContentColor = colors.onTertiary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.height(44.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            loadingText?.let {
                Text(
                    text = it,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        } else {
            Text(text = text, fontWeight = FontWeight.SemiBold)
        }
    }
}

@PreviewLightDark
@Composable
private fun TopBarButtonPreview() {
    MemoriesTheme {
        TopBarButton(text = "Create", onClick = {})
    }
}
