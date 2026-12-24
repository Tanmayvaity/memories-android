package com.example.memories.feature.feature_camera.domain.usecase

import com.example.memories.feature.feature_camera.domain.repository.CameraRepository

class ZoomUseCase(
    val repository: CameraRepository
) {
    operator fun invoke(ratio: Float) {
        repository.setZoomRatio(ratio)
    }
}