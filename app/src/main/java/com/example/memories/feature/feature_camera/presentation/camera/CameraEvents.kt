package com.example.memories.feature.feature_camera.presentation.camera

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.LifecycleOwner
import com.example.memories.core.domain.model.CameraSetting
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import java.io.File

sealed class CameraEvent {
    object SurfaceCallback : CameraEvent()
    data class Preview(
        val lifecycleOwner: LifecycleOwner,
    ) : CameraEvent()
    object TorchToggle : CameraEvent()
    object ChangeLensFacing : CameraEvent()
    object PhotoMode : CameraEvent()
    object PortraitMode : CameraEvent()
    object VideoMode : CameraEvent()
    data class Zoom(val ratio: Float) : CameraEvent()

    object  Take: CameraEvent()
    object Reset : CameraEvent()
    object ToggleAspectRatio : CameraEvent()
    data class TapToFocus(val offset: Offset): CameraEvent()

    object Pause : CameraEvent()
    object Resume : CameraEvent()
    object Stop : CameraEvent()

    object Cancel : CameraEvent()
    object Timer : CameraEvent()
    object CancelTimer : CameraEvent()

    object ChangeTimer : CameraEvent()
    data class SetTimer(val timer: CaptureTimer) : CameraEvent()

    data class ToggleSetting(val setting: CameraSetting) : CameraEvent()
}