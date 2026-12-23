package com.example.memories.core.presentation.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.memories.R
import com.example.memories.core.presentation.MenuItem
import com.example.memories.ui.theme.MemoriesTheme

/** Asks where the new media should come from. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPickerSheet(
    onDismiss: () -> Unit,
    onDeviceCamera: () -> Unit,
    onCustomCamera: () -> Unit,
    onGallery: () -> Unit,
    onWeb: () -> Unit,
    onInternal : () -> Unit
) {
    ActionSelectorBottomSheet(
        onDismiss = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetTitle = "Add media",
        items = listOf(
            MenuItem(
                title = "Memories camera",
                icon = R.drawable.ic_aperture,
                content = "Capture with the built-in camera",
                isPrimary = true,
                onClick = onCustomCamera
            ),
            MenuItem(
                title = "Device camera",
                icon = R.drawable.ic_camera,
                content = "Open your phone's camera app",
                onClick = onDeviceCamera
            ),
            MenuItem(
                title = "Choose from gallery",
                icon = R.drawable.ic_image,
                content = "Select from your device photos",
                onClick = onGallery
            ),
            MenuItem(
                title = "Internal storage",
                icon = R.drawable.ic_directory,
                content = "Browse the files on your device",
                onClick = onInternal
            ),
            MenuItem(
                title = "Choose from the web",
                icon = R.drawable.ic_web,
                content = "Photos and videos from Pexels",
                onClick = onWeb
            )
        )
    )
}

@PreviewLightDark
@Composable
private fun MediaPickerSheetPreview() {
    MemoriesTheme {
        MediaPickerSheet(
            onDismiss = {},
            onDeviceCamera = {},
            onCustomCamera = {},
            onGallery = {},
            onWeb = {},
            onInternal = {}
        )
    }
}
