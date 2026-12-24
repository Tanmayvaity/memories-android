package com.example.memories.feature.feature_camera.domain.usecase

import com.example.memories.feature.feature_camera.domain.repository.CameraRepository
import kotlinx.coroutines.flow.StateFlow

class GetZoomRangeUseCase(
    val repository: CameraRepository
) {
    operator fun invoke(): StateFlow<ClosedFloatingPointRange<Float>> = repository.zoomRange
}
