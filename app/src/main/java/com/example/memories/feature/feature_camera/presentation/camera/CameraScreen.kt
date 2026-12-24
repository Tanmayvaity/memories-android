package com.example.memories.feature.feature_camera.presentation.camera

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.viewfinder.compose.MutableCoordinateTransformer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.takeOrElse
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.memories.core.domain.model.CameraSettingsState
import com.example.memories.core.presentation.MediaResult
import com.example.memories.core.presentation.permission.AppPermission
import com.example.memories.core.presentation.permission.PermissionState
import com.example.memories.core.presentation.permission.PermissionStatus
import com.example.memories.core.presentation.permission.rememberPermissionState
import com.example.memories.core.util.createSettingsIntent
import com.example.memories.feature.feature_camera.domain.model.AspectRatio
import com.example.memories.feature.feature_camera.domain.model.CameraMode
import com.example.memories.feature.feature_camera.domain.model.CaptureTimer
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraBottomBar
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraBottomBarHeight
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraPermissionHint
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraPermissionMessage
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraSettingsSheet
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraTopBar
import com.example.memories.feature.feature_camera.presentation.camera.components.CameraTopBarHeight
import com.example.memories.feature.feature_camera.presentation.camera.components.GridLines
import com.example.memories.feature.feature_camera.presentation.camera.components.MicrophonePermissionCard
import com.example.memories.feature.feature_camera.presentation.camera.components.TimerCountdown
import com.example.memories.feature.feature_camera.presentation.camera.components.VolumeDownEffect
import com.example.memories.feature.feature_camera.presentation.camera.components.ZoomSelector
import com.example.memories.feature.feature_other.presentation.screens.components.LightStatusBarIcons
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.PaperText
import kotlinx.coroutines.delay
import java.util.UUID

private const val TAG = "CameraScreen"

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun CameraRoot(
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel<CameraViewModel>(),
    onBack: (String?) -> Unit = {}
) {

    val context = LocalContext.current
    val camera = rememberPermissionState(AppPermission.CAMERA)
    val microphone = rememberPermissionState(AppPermission.RECORD_AUDIO)
    val viewModel: CameraViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()



    LaunchedEffect(Unit) {
        viewModel.mediaEventFlow.collect { event ->
            when (event) {
                is MediaResult.Error -> {
                    Toast.makeText(
                        context,
                        "error : ${event.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is MediaResult.Success -> {
                    onBack(event.data)
                    Log.i(TAG, "CameraScreen: success while capturing ${event.data.toString()}")
                }
            }

        }
    }

    LaunchedEffect(Unit) {
        if (camera.status != PermissionStatus.Granted) camera.request()
    }

    LightStatusBarIcons()

    CameraScreen(
        modifier = modifier,
        camera = camera,
        microphone = microphone,
        state = state,
        onEvent = viewModel::onEvent,
        onBack = {
            onBack(null)
        },
        cameraSettingsState = state.cameraSettingsState
    )


}


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    camera: PermissionState,
    microphone: PermissionState,
    state: CameraState,
    onEvent: (CameraEvent) -> Unit = {},
    onBack: () -> Unit = {},
    cameraSettingsState: CameraSettingsState? = null
) {

    LaunchedEffect(cameraSettingsState) {
        if (cameraSettingsState != null) {
            Log.d(TAG, "CameraScreen: ${cameraSettingsState.toString()}")
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val isCameraGranted = camera.status == PermissionStatus.Granted
    val isTimerRunning = state.timerMode == TimerMode.Running
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val leaveCamera = {
        if (state.isRecording) onEvent(CameraEvent.Cancel)
        onBack()
    }

    DisposableEffect(Unit) {
        val observer = object : LifecycleEventObserver {
            override fun onStateChanged(
                source: LifecycleOwner,
                event: Lifecycle.Event
            ) {
                if (event == Lifecycle.Event.ON_PAUSE) {
                    Log.d(TAG, "onStateChanged: on Pause called")
                    onEvent(CameraEvent.CancelTimer)
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Ink),
    ) {
        if (camera.status == PermissionStatus.NotAsked) {
            CameraPermissionHint(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = CameraTopBarHeight + 8.dp)
            )
        }

        if (camera.status == PermissionStatus.Denied || camera.status == PermissionStatus.Blocked) {
            CameraPermissionMessage(
                isBlocked = camera.status == PermissionStatus.Blocked,
                onAllow = camera.request,
                onOpenSettings = { createSettingsIntent(context) },
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (isCameraGranted) {
            // 4:3 starts below the top bar, 16:9 needs the full height and runs behind it
            val viewfinderTop =
                if (state.aspectRatio == AspectRatio.RATIO_4_3) CameraTopBarHeight else 0.dp
            val viewfinderHeight =
                minOf(maxWidth / state.aspectRatio.ratio, maxHeight - viewfinderTop)
            val hiddenByBottomBar =
                viewfinderTop + viewfinderHeight - (maxHeight - CameraBottomBarHeight)
            val overlayPadding = 14.dp + hiddenByBottomBar.coerceAtLeast(0.dp)
            val isMicrophoneOff = microphone.status == PermissionStatus.Denied ||
                    microphone.status == PermissionStatus.Blocked

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = viewfinderTop)
                    .height(viewfinderHeight)
                    .aspectRatio(state.aspectRatio.ratio, matchHeightConstraintsFirst = true)
            ) {
                CameraViewfinder(state = state, onEvent = onEvent)

                if (cameraSettingsState?.gridLines == true) {
                    GridLines(modifier = Modifier.fillMaxSize())
                }

                when {
                    isTimerRunning -> TimerCountdown(
                        secondsLeft = state.timerSecondsLeft,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    state.mode == CameraMode.VIDEO && isMicrophoneOff -> MicrophonePermissionCard(
                        isBlocked = microphone.status == PermissionStatus.Blocked,
                        onAllow = microphone.request,
                        onOpenSettings = { createSettingsIntent(context) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 18.dp)
                            .padding(bottom = overlayPadding)
                    )

                    else -> ZoomSelector(
                        zoomRange = state.zoomRange,
                        zoomRatio = state.zoomRatio,
                        onZoomChange = { onEvent(CameraEvent.Zoom(it)) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = overlayPadding)
                    )
                }
            }

            val onShutterClick = {
                when {
                    isTimerRunning -> onEvent(CameraEvent.CancelTimer)
                    state.isRecording -> onEvent(CameraEvent.Stop)
                    state.captureTimer != CaptureTimer.OFF -> onEvent(CameraEvent.Timer)
                    else -> onEvent(CameraEvent.Take)
                }
            }

            if (state.mode == CameraMode.PHOTO) {
                VolumeDownEffect(onPress = { if (!state.cameraMediaSaving) onShutterClick() })
            }

            CameraBottomBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                cameraMode = state.mode,
                isRecording = state.isRecording,
                isPaused = state.videoState == VideoState.Pause,
                isTimerRunning = isTimerRunning,
                isSaving = state.cameraMediaSaving && !state.isRecording,
                enabled = state.mode != CameraMode.VIDEO ||
                        microphone.status == PermissionStatus.Granted,
                onShutterClick = onShutterClick,
                onPauseClick = {
                    if (state.videoState == VideoState.Pause) onEvent(CameraEvent.Resume)
                    else onEvent(CameraEvent.Pause)
                },
                onSwitchCamera = { onEvent(CameraEvent.ChangeLensFacing) },
                onCameraModeClick = { mode ->
                    when (mode) {
                        CameraMode.PHOTO -> onEvent(CameraEvent.PhotoMode)
                        CameraMode.PORTRAIT -> onEvent(CameraEvent.PortraitMode)
                        CameraMode.VIDEO -> {
                            onEvent(CameraEvent.VideoMode)
                            if (microphone.status != PermissionStatus.Granted) microphone.request()
                        }
                    }
                }
            )
        }

        CameraTopBar(
            modifier = Modifier.align(Alignment.TopCenter),
            showControls = isCameraGranted,
            aspectRatio = state.aspectRatio,
            captureTimer = state.captureTimer,
            isTorchOn = state.torchState,
            isTimerRunning = isTimerRunning,
            isRecording = state.isRecording,
            isPaused = state.videoState == VideoState.Pause,
            recordedSeconds = state.timeElapsed,
            onClose = leaveCamera,
            onAspectRatioClick = { onEvent(CameraEvent.ToggleAspectRatio) },
            onTimerClick = { onEvent(CameraEvent.ChangeTimer) },
            onTorchClick = { onEvent(CameraEvent.TorchToggle) },
            onSettingsClick = { showSettings = true }
        )
    }

    if (showSettings && cameraSettingsState != null) {
        CameraSettingsSheet(
            settings = cameraSettingsState,
            isShutterSoundRequired = state.isShutterSoundRequired,
            aspectRatio = state.aspectRatio,
            captureTimer = state.captureTimer,
            onSettingClick = { onEvent(CameraEvent.ToggleSetting(it)) },
            onAspectRatioChange = {
                if (it != state.aspectRatio) onEvent(CameraEvent.ToggleAspectRatio)
            },
            onTimerChange = { onEvent(CameraEvent.SetTimer(it)) },
            onDismiss = { showSettings = false }
        )
    }

    // Null until the settings are loaded; the camera has to know this one before it starts
    val mirrorSelfies = cameraSettingsState?.mirrorImage
    LaunchedEffect(
        lifecycleOwner, isCameraGranted, state.lensFacing, state.aspectRatio, mirrorSelfies
    ) {
        if (!isCameraGranted || mirrorSelfies == null) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            onEvent(CameraEvent.Preview(lifecycleOwner))
        }

    }

    BackHandler(
        enabled = true
    ) {
        if (isTimerRunning) {
            onEvent(CameraEvent.CancelTimer)
        } else {
            leaveCamera()
        }
    }
}

/** The live preview: tap to focus, double tap to switch the camera. */
@Composable
private fun CameraViewfinder(
    state: CameraState,
    onEvent: (CameraEvent) -> Unit
) {
    val surfaceRequest = state.surfaceRequest ?: return
    val coordinateTransformer = remember(
        state.aspectRatio, state.lensFacing
    ) { MutableCoordinateTransformer() }

    var autofocusRequest by remember { mutableStateOf(UUID.randomUUID() to Offset.Unspecified) }
    val autofocusRequestId = autofocusRequest.first
    val showAutofocusIndicator = autofocusRequest.second.isSpecified
    // Cache the initial coords for each autofocus request
    val autofocusCoords = remember(autofocusRequestId) { autofocusRequest.second }

    // Queue hiding the request for each unique autofocus tap
    if (showAutofocusIndicator) {
        LaunchedEffect(autofocusRequestId) {
            delay(2000)
            autofocusRequest = autofocusRequestId to Offset.Unspecified
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CameraXViewfinder(
            surfaceRequest = surfaceRequest,
            coordinateTransformer = coordinateTransformer,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(coordinateTransformer) {
                    detectTapGestures(
                        onDoubleTap = { onEvent(CameraEvent.ChangeLensFacing) },
                        onTap = { offset ->
                            with(coordinateTransformer) {
                                onEvent(CameraEvent.TapToFocus(offset.transform()))
                            }
                            autofocusRequest = UUID.randomUUID() to offset
                        }
                    )
                }
        )

        AnimatedVisibility(
            visible = showAutofocusIndicator,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Spacer(
                Modifier
                    .offset { autofocusCoords.takeOrElse { Offset.Zero }.round() }
                    .offset((-24).dp, (-24).dp)
                    .border(1.5.dp, PaperText, CircleShape)
                    .size(48.dp)
            )
        }
    }
}
