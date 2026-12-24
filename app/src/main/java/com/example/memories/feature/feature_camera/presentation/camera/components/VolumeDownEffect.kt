package com.example.memories.feature.feature_camera.presentation.camera.components

import android.view.KeyEvent
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView

/** Calls [onPress] for the volume down button instead of lowering the volume. */
@Composable
fun VolumeDownEffect(onPress: () -> Unit) {
    val view = LocalView.current
    val currentOnPress by rememberUpdatedState(onPress)

    DisposableEffect(view) {
        val listener = View.OnUnhandledKeyEventListener { _, event ->
            if (event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
                return@OnUnhandledKeyEventListener false
            }
            // Holding the button repeats the event, but should take only one photo
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) currentOnPress()
            true
        }
        view.addOnUnhandledKeyEventListener(listener)
        onDispose { view.removeOnUnhandledKeyEventListener(listener) }
    }
}
