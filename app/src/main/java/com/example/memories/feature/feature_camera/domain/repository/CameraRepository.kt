package com.example.memories.feature.feature_camera.domain.repository

import android.net.Uri
import androidx.camera.core.SurfaceRequest
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.LifecycleOwner
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.LensFacing
import kotlinx.coroutines.flow.StateFlow

interface CameraRepository {
    /** Smallest and largest zoom ratio of the bound camera. */
    val zoomRange: StateFlow<ClosedFloatingPointRange<Float>>

    fun setSurfaceCallback(callback: (SurfaceRequest) -> Unit)

    suspend fun bindToCamera(
        lifecycleOwner: LifecycleOwner,
        lensFacing: LensFacing,
        torch : Boolean
    )

    fun torchToggle(torch : Boolean)

    fun setZoomRatio(ratio: Float)

    suspend fun takePicture(): Result<UriType>

    fun setAspectRatio(aspect : AspectRatio)

    fun tapToFocus(offset: Offset)

    suspend fun takeVideo(): Result<UriType>

    fun pauseRecording()
    fun resumeRecording()
    fun stopRecording()

    fun cancelRecording()

    suspend fun getCameraSettingsState(): CameraSettingsState
}