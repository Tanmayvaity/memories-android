package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.memories.feature.feature_other.domain.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.feature.feature_other.presentation.BiometricPromptManager
import com.example.memories.feature.feature_other.presentation.BiometricResult
import com.example.memories.feature.feature_other.presentation.lockSettingsIntent
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.BiometricResultBottomSheet
import com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components.BiometricSheetAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Asks for the hidden memories lock; [skipIfUnlocked] accepts an unlock that is still valid. */
@Composable
fun HiddenLockPrompt(
    lockHelper: HiddenLockHelper,
    message: String,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit,
    skipIfUnlocked: Boolean = false
) {
    // NONE also stands for a lock that was passed recently enough.
    val lockMethod by produceState<LockMethod?>(initialValue = null) {
        val canSkip = skipIfUnlocked && lockHelper.isUnlocked()
        value = if (canSkip) LockMethod.NONE else lockHelper.getLockMethod()
    }
    val onLockPassed = {
        lockHelper.onUnlocked()
        onUnlocked()
    }
    when (val method = lockMethod) {
        null -> Unit
        LockMethod.NONE -> LaunchedEffect(Unit) { onUnlocked() }
        LockMethod.CUSTOM_PIN -> CustomPinPrompt(
            message = message,
            isPinCorrect = lockHelper::isPinCorrect,
            onUnlocked = onLockPassed,
            onCancel = onCancel
        )

        LockMethod.DEVICE_BIOMETRIC, LockMethod.DEVICE_PATTERN -> DeviceLockPrompt(
            lockMethod = method,
            message = message,
            onUnlocked = onLockPassed,
            onCancel = onCancel
        )
    }
}

@Composable
private fun CustomPinPrompt(
    message: String,
    isPinCorrect: suspend (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isPinWrong by remember { mutableStateOf(false) }

    SetupPinDialog(
        pinType = PinType.UNLOCK,
        unlockMessage = message,
        hasErrorOccured = isPinWrong,
        onPinChange = { pin ->
            scope.launch {
                if (isPinCorrect(pin)) {
                    onUnlocked()
                } else {
                    isPinWrong = true
                    delay(300)
                    isPinWrong = false
                }
            }
        },
        onDismiss = { reason ->
            if (reason == PinDismissReason.CANCELLED) onCancel()
        }
    )
}

@Composable
private fun DeviceLockPrompt(
    lockMethod: LockMethod,
    message: String,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val currentOnUnlocked by rememberUpdatedState(onUnlocked)
    var problem by remember { mutableStateOf<BiometricResult?>(null) }
    val biometricManager = remember(context) {
        (context as? AppCompatActivity)?.let { BiometricPromptManager(it) }
    }

    fun showPrompt() {
        biometricManager?.showBiometricPrompt(
            title = "Unlock hidden memories",
            description = message,
            lockMethod = lockMethod
        )
    }

    // Has to collect before the prompt shows, or the first result is lost.
    LaunchedEffect(biometricManager) {
        biometricManager?.biometricResults?.collect { result ->
            when (result) {
                is BiometricResult.AuthenticationSuccess -> currentOnUnlocked()
                // The system prompt is still open and lets the user try again.
                is BiometricResult.AuthenticationFailed -> Unit
                else -> problem = result
            }
        }
    }
    LaunchedEffect(biometricManager) { showPrompt() }

    problem?.let { result ->
        BiometricResultBottomSheet(
            result = result,
            canUseCustomPin = false
        ) { action ->
            problem = null
            when (action) {
                BiometricSheetAction.RETRY -> showPrompt()
                BiometricSheetAction.OPEN_SETTINGS -> {
                    context.startActivity(lockSettingsIntent(lockMethod))
                    onCancel()
                }

                else -> onCancel()
            }
        }
    }
}
