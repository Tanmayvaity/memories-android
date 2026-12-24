package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** Fills a settings screen that failed to load: the reason and a "Try again" button. */
@Composable
fun SettingsErrorMessage(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onRetry, shape = RoundedCornerShape(18.dp)) {
            Text(text = "Try again")
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsErrorMessagePreview() {
    MemoriesTheme {
        SettingsErrorMessage(message = "Couldn't read the app's storage", onRetry = {})
    }
}
