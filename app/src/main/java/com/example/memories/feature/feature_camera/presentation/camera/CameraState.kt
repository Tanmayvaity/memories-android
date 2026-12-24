package com.example.memories.feature.feature_camera.presentation.camera

import androidx.camera.core.SurfaceRequest
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.feature.feature_camera.domain.model.LensFacing
import com.example.memories.feature.feature_feed.presentation.feed_detail.UiEvent

data class CameraState(
    val surfaceRequest: SurfaceRequest? = null,
    val mode : CameraMode = CameraMode.PHOTO,
    val lensFacing : LensFacing = LensFacing.BACK,
    val torchState : Boolean = false,
    val zoomRatio : Float = 1f,
    val zoomRange : ClosedFloatingPointRange<Float> = 1f..1f,
//    val exposureValue : Int = 0,
    val aspectRatio : AspectRatio = AspectRatio.RATIO_4_3,
    val videoState : VideoState = VideoState.Idle,
    val cameraSettingsState : CameraSettingsState? = null,
    val isShutterSoundRequired : Boolean = false,
    val captureTimer : CaptureTimer = CaptureTimer.OFF,
    val timerMode : TimerMode = TimerMode.Idle,
    val timeElapsed : Long = 0L,
    val timerSecondsLeft : Int = 0,
    val cameraMediaSaving : Boolean = false
) {
    /** True from the start of a recording until it stops, also while it is paused. */
    val isRecording: Boolean
        get() = videoState == VideoState.Started ||
                videoState == VideoState.Pause ||
                videoState == VideoState.Resume
}

sealed class TimerMode{
    object Idle : TimerMode()
    object Running : TimerMode()
}


sealed class VideoState{
    object Idle : VideoState()
    object Started : VideoState()
    object Resume : VideoState()
    object Pause : VideoState()
    object Stop : VideoState()
}




