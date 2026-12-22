package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


enum class PinType {
    SETUP,
    CONFIRM,
    UNLOCK
}

enum class PinDismissReason {
    CANCELLED,    // user pressed X or back
    SUCCESS       // pin setup/verification completed
}

@Composable
fun SetupPinDialog(
    modifier: Modifier = Modifier,
    onDismiss: (PinDismissReason) -> Unit = {},
    onPinChange: (String) -> Unit = {},
    pinType: PinType = PinType.SETUP,
    hasErrorOccured : Boolean = false,
    showChecking : Boolean = false,
    unlockMessage: String = "Enter your PIN to open your hidden memories."
) {
    var pin by rememberSaveable { mutableStateOf("") }
    var confirmPin by rememberSaveable { mutableStateOf("") }
    var currentPinType by rememberSaveable(pinType) { mutableStateOf(pinType) }
    val scope = rememberCoroutineScope()

    var isError by remember { mutableStateOf(false) }
    var errorText by rememberSaveable { mutableStateOf("") }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError) {
        if (isError) {
            repeat(3) {
                shakeOffset.animateTo(10f, tween(40))
                shakeOffset.animateTo(-10f, tween(40))
            }
            shakeOffset.animateTo(0f, tween(40))
            isError = false
        }
    }

    LaunchedEffect(hasErrorOccured) {
        if (hasErrorOccured) {
            isError = true
            errorText = "Wrong PIN. Try again."
            pin = ""
        }
    }

    Dialog(
        onDismissRequest = {
            onDismiss(PinDismissReason.CANCELLED)
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = modifier
                .padding(20.dp)
                .widthIn(max = 380.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = 12.dp)
                ) {
                    if (showChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    IconButton(onClick = { onDismiss(PinDismissReason.CANCELLED) }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = currentPinType,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "pinTypeText"
                ) { type ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = when (type) {
                                PinType.SETUP -> "Create a PIN"
                                PinType.CONFIRM -> "Confirm your PIN"
                                PinType.UNLOCK -> "Enter your PIN"
                            },
                            fontFamily = Fraunces,
                            fontSize = 24.sp,
                            lineHeight = 29.sp,
                            letterSpacing = 0.sp
                        )
                        Text(
                            text = when (type) {
                                PinType.SETUP -> "This PIN will be used to protect your hidden memories."
                                PinType.CONFIRM -> "Enter the same PIN again."
                                PinType.UNLOCK -> unlockMessage
                            },
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            letterSpacing = 0.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                PinDotRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .offset(x = shakeOffset.value.dp),
                    pin = if (currentPinType == PinType.CONFIRM) confirmPin else pin
                )

                // Always takes up its line, so the pad doesn't jump when an error shows.
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )

                PinPad(
                    onDigitClick = { digit ->
                        val currentPin = if (currentPinType == PinType.CONFIRM) confirmPin else pin
                        if (currentPin.length >= 4) return@PinPad
                        errorText = ""

                        scope.launch {
                            when (currentPinType) {
                                PinType.SETUP -> {
                                    pin += digit.toString()
                                    if (pin.length == 4) {
                                        delay(100)
                                        currentPinType = PinType.CONFIRM
                                    }
                                }

                                PinType.CONFIRM -> {
                                    confirmPin += digit.toString()
                                    if (confirmPin.length == 4) {
                                        delay(300)
                                        if (pin == confirmPin) {
                                            onPinChange(pin)
                                            onDismiss(PinDismissReason.SUCCESS)
                                        } else {
                                            isError = true
                                            errorText = "The PINs don't match. Try again."
                                            confirmPin = ""
                                        }
                                    }
                                }

                                PinType.UNLOCK -> {
                                    pin += digit.toString()
                                    if (pin.length == 4) {
                                        delay(300)
                                        onPinChange(pin)
                                        onDismiss(PinDismissReason.SUCCESS)
                                    }
                                }
                            }
                        }
                    },
                    onBackSpaceClick = {
                        when (currentPinType) {
                            PinType.SETUP, PinType.UNLOCK -> {
                                pin = pin.dropLast(1)
                            }

                            PinType.CONFIRM -> {
                                confirmPin = confirmPin.dropLast(1)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Preview
@Composable
private fun SetupPinDialogPreview() {
    MemoriesTheme {
        SetupPinDialog(
            onDismiss = {}
        )
    }
}