package com.example.memories.feature.feature_camera.presentation.camera.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.domain.model.CameraSetting
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.core.presentation.components.AnimatedSegmentedRow
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** The camera settings within reach while taking photos. Always dark, like the camera. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraSettingsSheet(
    settings: CameraSettingsState,
    isShutterSoundRequired: Boolean,
    aspectRatio: AspectRatio,
    captureTimer: CaptureTimer,
    onSettingClick: (CameraSetting) -> Unit,
    onAspectRatioChange: (AspectRatio) -> Unit,
    onTimerChange: (CaptureTimer) -> Unit,
    onDismiss: () -> Unit
) {
    MemoriesTheme(darkTheme = true) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            CameraSettingsContent(
                settings = settings,
                isShutterSoundRequired = isShutterSoundRequired,
                aspectRatio = aspectRatio,
                captureTimer = captureTimer,
                onSettingClick = onSettingClick,
                onAspectRatioChange = onAspectRatioChange,
                onTimerChange = onTimerChange
            )
        }
    }
}

@Composable
private fun CameraSettingsContent(
    settings: CameraSettingsState,
    isShutterSoundRequired: Boolean,
    aspectRatio: AspectRatio,
    captureTimer: CaptureTimer,
    onSettingClick: (CameraSetting) -> Unit,
    onAspectRatioChange: (AspectRatio) -> Unit,
    onTimerChange: (CaptureTimer) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = "Camera",
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 21.sp
        )

        SectionTitle(text = "Framing")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OptionRow(
                options = AspectRatio.entries.map { it.label },
                selectedIndex = aspectRatio.ordinal,
                onSelect = { onAspectRatioChange(AspectRatio.entries[it]) },
                modifier = Modifier.weight(1f)
            )
            OptionRow(
                options = CaptureTimer.entries.map { it.label },
                selectedIndex = captureTimer.ordinal,
                onSelect = { onTimerChange(CaptureTimer.entries[it]) },
                modifier = Modifier.weight(1f)
            )
        }

        SectionTitle(text = "Capture")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            settingTiles(settings, isShutterSoundRequired).chunked(2).forEach { tiles ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tiles.forEach { tile ->
                        SettingTileCard(
                            tile = tile,
                            onClick = { onSettingClick(tile.setting) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 16.dp, bottom = 9.dp)
    )
}

@Composable
private fun OptionRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val position by animateFloatAsState(selectedIndex.toFloat(), label = "selected option")
    AnimatedSegmentedRow(
        selectedIndex = selectedIndex,
        options = options,
        onSelect = onSelect,
        pagerPosition = position,
        indicatorColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier.height(48.dp)
    )
}

@Composable
private fun SettingTileCard(
    tile: SettingTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        if (tile.isOn) colors.primary else colors.surfaceVariant,
        label = "tile"
    )
    val contentColor = if (tile.isOn) colors.onPrimary else colors.onSurface
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(17.dp))
            .background(containerColor)
            .toggleable(
                value = tile.isOn,
                enabled = tile.enabled,
                role = Role.Switch,
                onValueChange = { onClick() }
            )
            .padding(13.dp)
    ) {
        Icon(
            painter = painterResource(tile.icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = tile.title,
            color = contentColor,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 9.dp)
        )
        Text(
            text = if (tile.isOn) tile.onText else "Off",
            color = if (tile.isOn) contentColor.copy(alpha = 0.7f) else colors.onSurfaceVariant,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

private data class SettingTile(
    val setting: CameraSetting,
    val title: String,
    @DrawableRes val icon: Int,
    val isOn: Boolean,
    val onText: String = "On",
    val enabled: Boolean = true
)

private fun settingTiles(settings: CameraSettingsState, isShutterSoundRequired: Boolean) = listOf(
    SettingTile(CameraSetting.GRID_LINES, "Grid lines", R.drawable.ic_grid, settings.gridLines),
    SettingTile(
        CameraSetting.SHUTTER_SOUND, "Shutter sound", R.drawable.ic_volume_on,
        isOn = settings.shutterSound || isShutterSoundRequired,
        onText = if (isShutterSoundRequired) "Required in your region" else "On",
        enabled = !isShutterSoundRequired
    ),
    SettingTile(
        CameraSetting.SAVE_LOCATION, "Save location", R.drawable.ic_location, settings.saveLocation
    ),
    SettingTile(CameraSetting.WATERMARK, "Watermark", R.drawable.ic_watermark, settings.watermark),
    SettingTile(
        CameraSetting.HEIF_PICTURES, "HEIF photos", R.drawable.ic_image, settings.heifPictures,
        onText = "On · smaller files"
    ),
    SettingTile(
        CameraSetting.HEVC_VIDEOS, "HEVC video", R.drawable.ic_video, settings.hevcVideos,
        onText = "On · smaller files"
    ),
    SettingTile(
        CameraSetting.MIRROR_IMAGE, "Mirror selfies", R.drawable.ic_flip, settings.mirrorImage,
        onText = "Save as previewed"
    ),
    SettingTile(
        CameraSetting.FLIP_CAMERA, "Flip to switch", R.drawable.ic_up, settings.flipCameraUsingSwipe
    )
)

@Preview
@Composable
private fun CameraSettingsSheetPreview() {
    MemoriesTheme(darkTheme = true) {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
            CameraSettingsContent(
                settings = CameraSettingsState(
                    gridLines = true,
                    shutterSound = false,
                    saveLocation = true,
                    watermark = true,
                    heifPictures = true,
                    mirrorImage = true,
                    flipCameraUsingSwipe = false
                ),
                isShutterSoundRequired = false,
                aspectRatio = AspectRatio.RATIO_4_3,
                captureTimer = CaptureTimer.THREE_SECONDS,
                onSettingClick = {},
                onAspectRatioChange = {},
                onTimerChange = {}
            )
        }
    }
}
