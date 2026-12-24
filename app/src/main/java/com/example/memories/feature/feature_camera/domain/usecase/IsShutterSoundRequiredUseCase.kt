package com.example.memories.feature.feature_camera.domain.usecase

import com.example.memories.feature.feature_camera.domain.repository.CameraRepository

class IsShutterSoundRequiredUseCase(
    val repository: CameraRepository
) {
    operator fun invoke(): Boolean = repository.isShutterSoundRequired
}
