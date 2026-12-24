package com.example.memories.feature.feature_other.presentation.screens.camera_settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSwitchRow
import com.example.memories.feature.feature_other.presentation.viewmodels.CameraSettingsEvents
import com.example.memories.feature.feature_other.presentation.viewmodels.CameraSettingsViewModel
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun CameraSettingsRoot(
    onBack: () -> Unit,
    viewModel: CameraSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CameraSettingsScreen(
        state = state,
        isShutterSoundRequired = viewModel.isShutterSoundRequired,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraSettingsScreen(
    state: CameraSettingsState = CameraSettingsState(),
    isShutterSoundRequired: Boolean = false,
    onEvent: (CameraSettingsEvents) -> Unit = {},
    onBack: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Camera",
                        fontFamily = Fraunces,
                        fontSize = 25.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSection(title = "Capture settings") {
                SettingsSwitchRow(
                    title = "High efficiency pictures",
                    description = "Save space by capturing pictures in HEIF image format.",
                    checked = state.heifPictures,
                    onCheckedChange = { onEvent(CameraSettingsEvents.HighEfficiencyPicturesToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "High efficiency videos",
                    description = "Save space by capturing videos in HEVC video format.",
                    checked = state.hevcVideos,
                    onCheckedChange = { onEvent(CameraSettingsEvents.HighEfficiencyVideosToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "Shutter sound",
                    description = if (isShutterSoundRequired) {
                        "Always on, because your region requires it."
                    } else {
                        "Create a shutter sound when a photo is captured."
                    },
                    checked = state.shutterSound || isShutterSoundRequired,
                    enabled = !isShutterSoundRequired,
                    onCheckedChange = { onEvent(CameraSettingsEvents.ShutterSoundToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "Save location",
                    description = "Add location to your pictures and videos",
                    checked = state.saveLocation,
                    onCheckedChange = { onEvent(CameraSettingsEvents.SaveLocationToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "Watermark",
                    description = "Set a watermark while capturing photos and videos",
                    checked = state.watermark,
                    onCheckedChange = { onEvent(CameraSettingsEvents.WatermarkToggle(it)) },
                    showDivider = false
                )
            }
            SettingsSection(title = "Composition") {
                SettingsSwitchRow(
                    title = "Show grid lines",
                    description = "Show grid lines on the camera preview",
                    checked = state.gridLines,
                    onCheckedChange = { onEvent(CameraSettingsEvents.GridImageToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "Save selfies as previewed",
                    description = "Save selfies as they appear on the screen",
                    checked = state.mirrorImage,
                    onCheckedChange = { onEvent(CameraSettingsEvents.MirrorImageToggle(it)) }
                )
                SettingsSwitchRow(
                    title = "Toggle between front and back camera",
                    description = "Use an upward flip of the phone",
                    checked = state.flipCameraUsingSwipe,
                    onCheckedChange = { onEvent(CameraSettingsEvents.FlipCameraToggle(it)) },
                    showDivider = false
                )
            }
        }
    }
}

@Preview
@Composable
private fun CameraSettingsScreenPreview() {
    MemoriesTheme(darkTheme = false) {
        CameraSettingsScreen(state = CameraSettingsState(heifPictures = true, gridLines = true))
    }
}

@Preview
@Composable
private fun CameraSettingsScreenDarkPreview() {
    MemoriesTheme(darkTheme = true) {
        CameraSettingsScreen(state = CameraSettingsState(heifPictures = true, gridLines = true))
    }
}
