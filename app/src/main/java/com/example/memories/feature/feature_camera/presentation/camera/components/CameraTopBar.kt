package com.example.memories.feature.feature_camera.presentation.camera.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.ui.theme.ClayTintDark
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.OnClayTintDark
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextSoft
import com.example.memories.ui.theme.QuietDark
import java.util.Locale

val CameraTopBarHeight = 62.dp

private val ControlShape = RoundedCornerShape(16.dp)

/** Close on the left; ratio, timer, torch and settings on the right; the running time while recording. */
@Composable
fun CameraTopBar(
    modifier: Modifier = Modifier,
    showControls: Boolean = true,
    aspectRatio: AspectRatio = AspectRatio.RATIO_4_3,
    captureTimer: CaptureTimer = CaptureTimer.OFF,
    isTorchOn: Boolean = false,
    isTimerRunning: Boolean = false,
    isRecording: Boolean = false,
    isPaused: Boolean = false,
    recordedSeconds: Long = 0,
    onClose: () -> Unit = {},
    onAspectRatioClick: () -> Unit = {},
    onTimerClick: () -> Unit = {},
    onTorchClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CameraTopBarHeight)
            .padding(horizontal = 18.dp)
    ) {
        CameraIconButton(
            icon = R.drawable.ic_close,
            contentDescription = "Close camera",
            onClick = onClose,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        if (isRecording) {
            RecordingTime(
                seconds = recordedSeconds,
                isPaused = isPaused,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (showControls) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isRecording && !isTimerRunning) {
                    CameraChip(
                        text = aspectRatio.label,
                        contentDescription = "Aspect ratio ${aspectRatio.label}",
                        onClick = onAspectRatioClick
                    )
                    CameraChip(
                        text = captureTimer.label,
                        contentDescription = "Timer ${captureTimer.label}",
                        icon = R.drawable.ic_timer,
                        isOn = captureTimer != CaptureTimer.OFF,
                        onClick = onTimerClick
                    )
                }
                CameraIconButton(
                    icon = if (isTorchOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off,
                    contentDescription = if (isTorchOn) "Turn torch off" else "Turn torch on",
                    isOn = isTorchOn,
                    onClick = onTorchClick
                )
                if (!isRecording && !isTimerRunning) {
                    CameraIconButton(
                        icon = R.drawable.ic_adjust,
                        contentDescription = "Camera settings",
                        onClick = onSettingsClick
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOn: Boolean = false
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(ControlShape)
            .background(if (isOn) PaperText else ControlColor)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = if (isOn) Ink else PaperText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CameraChip(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    @DrawableRes icon: Int? = null,
    isOn: Boolean = false
) {
    val contentColor = if (isOn) Ink else PaperText
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(ControlShape)
            .background(if (isOn) PaperText else ControlColor)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

@Composable
private fun RecordingTime(
    seconds: Long,
    isPaused: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isPaused) QuietDark else ClayTintDark)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(if (isPaused) PaperTextSoft else OnClayTintDark, CircleShape)
        )
        Text(
            text = String.format(Locale.ENGLISH, "%02d:%02d", seconds / 60, seconds % 60),
            color = if (isPaused) PaperText else OnClayTintDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
private fun CameraTopBarPreview() {
    MemoriesTheme {
        CameraTopBar(captureTimer = CaptureTimer.THREE_SECONDS)
    }
}

@Preview
@Composable
private fun CameraTopBarRecordingPreview() {
    MemoriesTheme {
        CameraTopBar(isRecording = true, recordedSeconds = 14, isTorchOn = true)
    }
}
