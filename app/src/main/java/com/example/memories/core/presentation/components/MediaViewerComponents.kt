package com.example.memories.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.memories.ui.theme.MemoriesTheme

/** Full screen dialog for photos and videos, always on a dark background. */
@Composable
fun DarkFullScreenDialog(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.let { window ->
                // The background is dark in both themes, so the system bar icons must be light.
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }

        MemoriesTheme(darkTheme = true) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .systemBarsPadding(),
                content = content
            )
        }
    }
}

/** Square button in the header of a media viewer. */
@Composable
fun MediaViewerIconButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = colors.onSurface.copy(alpha = 0.14f),
            contentColor = colors.onSurface
        ),
        modifier = modifier.size(44.dp)
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Button below the media in a viewer; filled for the main action, otherwise outlined. */
@Composable
fun MediaViewerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFilled: Boolean = false,
    isLoading: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    if (isFilled) {
        Button(
            onClick = onClick,
            enabled = !isLoading,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = colors.primary,
                disabledContentColor = colors.onPrimary
            ),
            modifier = modifier.height(50.dp)
        ) {
            MediaViewerButtonContent(text = text, isLoading = isLoading)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = !isLoading,
            shape = shape,
            border = BorderStroke(1.dp, colors.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.onSurface,
                disabledContentColor = colors.onSurface
            ),
            modifier = modifier.height(50.dp)
        ) {
            MediaViewerButtonContent(text = text, isLoading = isLoading)
        }
    }
}

@Composable
private fun MediaViewerButtonContent(text: String, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            color = LocalContentColor.current,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp)
        )
    } else {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}
