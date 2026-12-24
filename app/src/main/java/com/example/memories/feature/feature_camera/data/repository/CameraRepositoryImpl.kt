package com.example.memories.feature.feature_camera.data.repository

import android.annotation.SuppressLint
import android.net.Uri
import androidx.camera.core.SurfaceRequest
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.LifecycleOwner
import com.example.memories.core.data.data_source.CameraSettingsDatastore
import com.example.memories.core.data.data_source.media.MediaManager
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_camera.data.data_source.CameraManager
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.LensFacing
import com.example.memories.feature.feature_camera.domain.repository.CameraRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class CameraRepositoryImpl @Inject constructor(
    private val cameraManager : CameraManager,
    private val mediaManager: MediaManager,
    private val cameraSettingsDatastore: CameraSettingsDatastore
) : CameraRepository {
    override val zoomRange: StateFlow<ClosedFloatingPointRange<Float>> = cameraManager.zoomRange

    override fun setSurfaceCallback(callback: (SurfaceRequest) -> Unit) {
        cameraManager.setSurfaceRequestCallback(callback)
    }

    override suspend fun bindToCamera(
        lifecycleOwner: LifecycleOwner,
        lensFacing: LensFacing,
        torch : Boolean
    ) {
        cameraManager.bindToCamera(lifecycleOwner, lensFacing, torch)
    }

    override fun torchToggle(torch: Boolean) {
        cameraManager.torchToggle(torch)
    }

    override fun setZoomRatio(ratio: Float) {
        cameraManager.setZoomRatio(ratio)
    }

    override suspend  fun takePicture(): Result<UriType> {
        val file = mediaManager.createMediaFile()
        return cameraManager.takePicture(file)
    }

    override fun setAspectRatio(aspect: AspectRatio) {
        cameraManager.setAspectRatio(aspect)
    }

    override fun tapToFocus(offset: Offset) {
        cameraManager.tapToFocus(offset)
    }

    @SuppressLint("MissingPermission")
    override suspend  fun takeVideo(): Result<UriType> {
        return cameraManager.takeVideo()
    }

    override fun pauseRecording() {
       cameraManager.pauseRecording()
    }

    override fun resumeRecording() {
        cameraManager.resumeRecording()
    }

    override fun stopRecording() {
        cameraManager.stopRecording()
    }

    override fun cancelRecording() {
        cameraManager.cancelRecording()
    }

    override suspend fun getCameraSettingsState(): CameraSettingsState {
        return cameraSettingsDatastore.getState()
    }
}