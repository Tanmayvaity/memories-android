package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Back arrow and title at the top of a settings screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(
    title: String,
    onBack: () -> Unit,
    titleSize: TextUnit = 25.sp,
    showBack: Boolean = true,
    isBackEnabled: Boolean = true
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontFamily = Fraunces,
                fontSize = titleSize
            )
        },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack, enabled = isBackEnabled) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background
        )
    )
}

@PreviewLightDark
@Composable
private fun SettingsTopBarPreview() {
    MemoriesTheme {
        SettingsTopBar(title = "Storage", onBack = {})
    }
}
