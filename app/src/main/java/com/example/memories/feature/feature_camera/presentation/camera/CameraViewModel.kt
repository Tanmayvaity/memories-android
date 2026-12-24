package com.example.memories.feature.feature_camera.presentation.camera

import android.net.Uri
import android.provider.SyncStateContract.Helpers.update
import android.util.Log
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.MediaResult
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.feature.feature_camera.domain.model.LensFacing
import com.example.memories.feature.feature_camera.domain.usecase.CameraUseCases
import com.example.memories.feature.feature_other.domain.usecase.CameraSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val cameraUseCase: CameraUseCases,
    private val cameraSettingsUseCase: CameraSettingsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CameraState>(
        CameraState(isShutterSoundRequired = cameraUseCase.isShutterSoundRequiredUseCase())
    )
    val state = _state.asStateFlow()
    private val _capturedMediaUri = MutableStateFlow<UriType>(UriType())
    val capturedMediaUri = _capturedMediaUri.asStateFlow()

    private val _mediaEventChannel = Channel<MediaResult<String?>>()
    val mediaEventFlow = _mediaEventChannel.receiveAsFlow()

    private var captureJob: Job? = null
    private var timerJob: Job? = null
    private var pictureTimerJob: Job? = null

    init {
        onEvent(CameraEvent.SurfaceCallback)
        observeZoomRange()
        observeSettings()

//        Log.d(TAG, "${_state.value.cameraSettingsState.toString()}")
    }

    companion object {
        const val TAG = "CameraViewModel"
    }

    private fun bindToCamera(
        lifecycleOwner: LifecycleOwner,
        lensFacing: LensFacing,
        torch: Boolean,
        mirrorSelfies: Boolean
    ) {
        viewModelScope.launch {
            cameraUseCase.bindToCameraUseCase(lifecycleOwner, lensFacing, torch, mirrorSelfies)
        }
    }

    private fun observeZoomRange() {
        viewModelScope.launch {
            cameraUseCase.getZoomRangeUseCase().collect { range ->
                _state.update { it.copy(zoomRange = range) }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            cameraSettingsUseCase.observeState().collect { settings ->
                _state.update { it.copy(cameraSettingsState = settings) }
            }
        }
    }

    //  Camera Events
    fun onEvent(event: CameraEvent) {
        when (event) {
            is CameraEvent.Preview -> {
                val lensFacing = _state.value.lensFacing
                val torch = _state.value.torchState
                val mirrorSelfies = _state.value.cameraSettingsState?.mirrorImage == true
                // Binding resets the camera to 1x
                _state.update { it.copy(zoomRatio = 1f) }
                bindToCamera(event.lifecycleOwner, lensFacing, torch, mirrorSelfies)
            }

            is CameraEvent.SurfaceCallback -> {
                cameraUseCase.setSurfaceCallbackUseCase { surfaceRequest ->
                    _state.update { _state.value.copy(surfaceRequest = surfaceRequest) }
                }
            }

            is CameraEvent.TorchToggle -> {
                _state.update { _state.value.copy(torchState = !_state.value.torchState) }
                cameraUseCase.torchToggleUseCase(_state.value.torchState)
            }

            CameraEvent.ChangeLensFacing -> {
                _state.update {
                    _state.value.copy(
                        lensFacing = if (_state.value.lensFacing == LensFacing.BACK) LensFacing.FRONT else LensFacing.BACK
                    )
                }
            }

            CameraEvent.PhotoMode -> {
                _state.update {
                    _state.value.copy(
                        mode = CameraMode.PHOTO
                    )
                }
                reset()
                Log.d(TAG, "onEvent: photo mode")
            }

            CameraEvent.PortraitMode -> {
                _state.update {
                    _state.value.copy(
                        mode = CameraMode.PORTRAIT
                    )
                }
                reset()
                Log.d(TAG, "onEvent: portrait mode")
            }

            CameraEvent.VideoMode -> {
                _state.update {
                    _state.value.copy(
                        mode = CameraMode.VIDEO
                    )
                }
                reset()
                Log.d(TAG, "onEvent: video mode")
            }

            is CameraEvent.Zoom -> {
                _state.update {
                    _state.value.copy(
                        zoomRatio = event.ratio
                    )
                }
                cameraUseCase.zoomUseCase(event.ratio)
//                Log.d("CameraViewModel", "zoom : ${event.scale}")

            }


            CameraEvent.Reset -> {
                reset()
            }

            is CameraEvent.ToggleAspectRatio -> {
                _state.update {
                    _state.value.copy(
                        aspectRatio = if (_state.value.aspectRatio == AspectRatio.RATIO_16_9) AspectRatio.RATIO_4_3 else AspectRatio.RATIO_16_9
                    )
                }

                cameraUseCase.setAspectRatioUseCase(_state.value.aspectRatio)
            }

            is CameraEvent.TapToFocus -> {
                cameraUseCase.tapToFocusUseCase(event.offset)
            }

            is CameraEvent.Take -> {
                if (_state.value.mode == CameraMode.VIDEO) {
                    _state.update {
                        it.copy(videoState = VideoState.Started, timeElapsed = 0)
                    }
                }

                captureJob = viewModelScope.launch {

                    _state.update { it.copy(cameraMediaSaving = true) }

                    val result = cameraUseCase.takeMediaUseCase(
                        cameraMode = _state.value.mode,
                        playShutterSound = _state.value.cameraSettingsState?.shutterSound == true
                    )
                    when (result) {
                        is Result.Error -> {
                            _mediaEventChannel.send(MediaResult.Error(result.error.message!!))
                            Log.e(TAG, "onEvent: error : ${result.error.message} ")
                            timerJob?.cancel()
                            _state.update {
                                it.copy(cameraMediaSaving = false, videoState = VideoState.Idle)
                            }
                        }

                        is Result.Success -> {
                            _state.update { it.copy(cameraMediaSaving = false) }
                            val uriType = UriType(
                                uri = result.data.toString(),
                                type = result.data!!.type
                            )
                            result.data?.let { it ->
                                _mediaEventChannel.send(MediaResult.Success(it.uri))
                                Log.d(TAG, "onEvent: success ${it.uri.toString()}")
                                Log.d(TAG, "onEvent: mode : ${state.value.mode}")
                            }

//                            _capturedMediaUri.update { result.data!! }
//                            Log.d(TAG, "onEvent: success ${_capturedMediaUri.value.uri.toString()}")
                        }

                    }
//                    Log.i(TAG, "onEvent: videoState = ${_state.value.videoState}")
                }

                if (_state.value.videoState == VideoState.Started) {
                    timerJob = viewModelScope.launch {
                        while (isActive) {
                            delay(1000)
                            _state.update {
                                if (it.videoState == VideoState.Pause) it
                                else it.copy(timeElapsed = it.timeElapsed + 1)
                            }
                        }
                    }
                }
            }

            is CameraEvent.Pause -> {
                _state.update {
                    it.copy(videoState = VideoState.Pause)
                }
                cameraUseCase.pauseRecordingUseCase()
                Log.i(TAG, "onEvent: videoState = ${_state.value.videoState}")
            }

            is CameraEvent.Resume -> {
                _state.update {
                    it.copy(videoState = VideoState.Resume)
                }
                cameraUseCase.resumeRecordingUseCase()
                Log.i(TAG, "onEvent: videoState = ${_state.value.videoState}")
            }

            is CameraEvent.Stop -> {
                timerJob?.cancel()
                _state.update {
                    it.copy(videoState = VideoState.Stop)
                }
                cameraUseCase.stopRecordingUseCase()
                _state.update {
                    it.copy(
                        videoState = VideoState.Idle
                    )
                }
                Log.i(TAG, "onEvent: videoState = ${_state.value.videoState}")
            }

            is CameraEvent.Cancel -> {
                // Cancelled first, so the closed recording isn't returned as a captured video
                captureJob?.cancel()
                cameraUseCase.cancelRecordingUseCase()
                timerJob?.cancel()
                _state.update {
                    it.copy(videoState = VideoState.Idle, cameraMediaSaving = false)
                }
                reset()
            }

            is CameraEvent.ToggleSetting -> {
                viewModelScope.launch {
                    cameraSettingsUseCase.toggle(event.setting)
                }
            }

            CameraEvent.Timer -> {
                cancelTimer()
                pictureTimerJob = viewModelScope.launch {
                    _state.update {
                        it.copy(
                            timerMode = TimerMode.Running,
                            timerSecondsLeft = it.captureTimer.seconds
                        )
                    }
                    while (_state.value.timerSecondsLeft > 0) {
                        delay(1000)
                        _state.update { it.copy(timerSecondsLeft = it.timerSecondsLeft - 1) }
                    }
                    _state.update { it.copy(timerMode = TimerMode.Idle) }
                    onEvent(CameraEvent.Take)
                }
            }

            CameraEvent.CancelTimer -> {
                cancelTimer()
                Log.d(TAG, "onEvent: CancelTimer called")
            }

            CameraEvent.ChangeTimer -> {
                _state.update {
                    val timers = CaptureTimer.entries
                    it.copy(captureTimer = timers[(it.captureTimer.ordinal + 1) % timers.size])
                }
            }

            is CameraEvent.SetTimer -> {
                _state.update { it.copy(captureTimer = event.timer) }
            }

        }
    }

    private fun reset() {
        _capturedMediaUri.update { it.copy(uri = null, type = null) }
        _state.update { it.copy(timeElapsed = 0) }
    }

    private fun cancelTimer() {
        pictureTimerJob?.cancel()
        pictureTimerJob = null
        _state.update { it.copy(timerMode = TimerMode.Idle, timerSecondsLeft = 0) }
        Log.d(TAG, "onEvent: picture timer job cancelled")
    }


}