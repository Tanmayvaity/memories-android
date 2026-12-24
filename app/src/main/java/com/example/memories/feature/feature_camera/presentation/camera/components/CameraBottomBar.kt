package com.example.memories.feature.feature_camera.presentation.camera.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.ui.theme.Clay
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.OnClayTintDark
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextSoft

val CameraBottomBarHeight = 166.dp

// Portrait is hidden until it does more than take a normal photo
private val visibleModes = listOf(CameraMode.PHOTO, CameraMode.VIDEO)

/** Mode pills above the shutter; pause sits left of it while recording, switch camera right. */
@Composable
fun CameraBottomBar(
    modifier: Modifier = Modifier,
    cameraMode: CameraMode = CameraMode.PHOTO,
    isRecording: Boolean = false,
    isPaused: Boolean = false,
    isTimerRunning: Boolean = false,
    isSaving: Boolean = false,
    enabled: Boolean = true,
    onShutterClick: () -> Unit = {},
    onPauseClick: () -> Unit = {},
    onSwitchCamera: () -> Unit = {},
    onCameraModeClick: (CameraMode) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(CameraBottomBarHeight)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ModeSelector(
            cameraMode = cameraMode,
            enabled = !isRecording && !isTimerRunning && !isSaving,
            onCameraModeClick = onCameraModeClick
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isRecording) {
                SideButton(
                    icon = if (isPaused) R.drawable.ic_play else R.drawable.ic_pause,
                    contentDescription = if (isPaused) "Resume recording" else "Pause recording",
                    onClick = onPauseClick
                )
            } else {
                Spacer(modifier = Modifier.size(54.dp))
            }
            ShutterButton(
                isVideo = cameraMode == CameraMode.VIDEO,
                isRecording = isRecording,
                isTimerRunning = isTimerRunning,
                isSaving = isSaving,
                enabled = enabled && !isSaving,
                onClick = onShutterClick
            )
            SideButton(
                icon = R.drawable.ic_camera_flip,
                contentDescription = "Switch camera",
                onClick = onSwitchCamera
            )
        }
    }
}

@Composable
private fun ModeSelector(
    cameraMode: CameraMode,
    enabled: Boolean,
    onCameraModeClick: (CameraMode) -> Unit
) {
    Row(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .background(ScrimColor)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        visibleModes.forEach { mode ->
            val isSelected = mode == cameraMode
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(PaperText.copy(alpha = if (isSelected) 0.2f else 0f))
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.Tab,
                        onClick = { onCameraModeClick(mode) }
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (mode == CameraMode.VIDEO) "Video" else "Photo",
                    color = if (isSelected) PaperText else PaperTextSoft,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ShutterButton(
    isVideo: Boolean,
    isRecording: Boolean,
    isTimerRunning: Boolean,
    isSaving: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val label = when {
        isTimerRunning -> "Cancel timer"
        isRecording -> "Stop recording"
        isVideo -> "Start recording"
        else -> "Take photo"
    }
    val fillColor by animateColorAsState(if (isVideo) Clay else PaperText, label = "shutter fill")

    Box(
        modifier = Modifier
            .size(78.dp)
            .alpha(if (enabled || isSaving) 1f else 0.5f)
            .clip(CircleShape)
            .border(4.dp, if (isRecording) OnClayTintDark else PaperText, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        when {
            isTimerRunning -> Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                tint = PaperText,
                modifier = Modifier.size(30.dp)
            )

            isRecording -> Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Clay, RoundedCornerShape(10.dp))
            )

            else -> Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(fillColor, CircleShape)
            )
        }
        if (isSaving) {
            LoadingIndicator(
                showText = false,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun SideButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ControlColor)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = PaperText,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview
@Composable
private fun CameraBottomBarPreview() {
    MemoriesTheme {
        CameraBottomBar()
    }
}

@Preview
@Composable
private fun CameraBottomBarRecordingPreview() {
    MemoriesTheme {
        CameraBottomBar(cameraMode = CameraMode.VIDEO, isRecording = true)
    }
}
