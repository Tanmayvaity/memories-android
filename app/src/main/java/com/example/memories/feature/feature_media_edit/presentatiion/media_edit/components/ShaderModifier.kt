package com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

/** Draws the content through [shaderCode], or unchanged when it is null. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun Modifier.shader(shaderCode: String?): Modifier {
    if (shaderCode == null) return this
    val shader = remember(shaderCode) { RuntimeShader(shaderCode) }
    val needsResolution = remember(shaderCode) { "resolution" in shaderCode }
    return graphicsLayer {
        if (needsResolution) {
            // Must always be set (else the RuntimeShader throws), so it is 1px while not measured yet.
            shader.setFloatUniform("resolution", maxOf(size.width, 1f), maxOf(size.height, 1f))
        }
        renderEffect = RenderEffect
            .createRuntimeShaderEffect(shader, "inputShader")
            .asComposeRenderEffect()
    }
}
