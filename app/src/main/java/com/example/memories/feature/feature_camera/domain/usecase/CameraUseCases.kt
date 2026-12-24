package com.example.memories.feature.feature_camera.domain.usecase

import javax.inject.Inject

data class CameraUseCases @Inject constructor(
    val setSurfaceCallbackUseCase: SetSurfaceCallbackUseCase,
    val bindToCameraUseCase: BindToCameraUseCase,
    val torchToggleUseCase: TorchToggleUseCase,
    val zoomUseCase: ZoomUseCase,
    val getZoomRangeUseCase: GetZoomRangeUseCase,
    val takeMediaUseCase: TakeMediaUseCase,
    val isShutterSoundRequiredUseCase: IsShutterSoundRequiredUseCase,
    val setAspectRatioUseCase: SetAspectRatioUseCase,
    val tapToFocusUseCase: TapToFocusUseCase,
    val resumeRecordingUseCase: ResumeRecordingUseCase,
    val pauseRecordingUseCase: PauseRecordingUseCase,
    val stopRecordingUseCase: StopRecordingUseCase,
    val cancelRecordingUseCase: CancelRecordingUseCase
)