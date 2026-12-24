package com.example.memories.feature.feature_camera.domain.usecase


import android.net.Uri
import coil3.util.CoilUtils.result
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.feature.feature_camera.domain.repository.CameraRepository
import kotlin.map

class TakeMediaUseCase(
    val repository: CameraRepository
) {
    suspend operator fun invoke(
        cameraMode: CameraMode,
        playShutterSound: Boolean
    ): Result<UriType> {

        return if (cameraMode == CameraMode.PHOTO || cameraMode == CameraMode.PORTRAIT) {
            repository.takePicture(playShutterSound)
        } else {
            repository.takeVideo()
        }





    }
}



