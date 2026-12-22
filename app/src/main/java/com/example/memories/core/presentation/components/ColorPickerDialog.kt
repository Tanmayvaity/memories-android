package com.example.memories.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.memories.core.util.toHexString
import com.example.memories.core.util.toTagColor
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController

/** Color wheel with a brightness slider. Colors go in and out as "#RRGGBB". */
@Composable
fun ColorPickerDialog(
    initialColor: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val controller = rememberColorPickerController()
    val startColor = remember(initialColor) { initialColor.toTagColor() }
    var pickedColor by remember { mutableStateOf(initialColor) }

    // Not the slider's own initialColor: with that set, its knob never moves again.
    LaunchedEffect(controller) {
        val brightness = maxOf(startColor.red, startColor.green, startColor.blue)
        controller.setBrightness(brightness, fromUser = false)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Pick a colour",
                        fontFamily = Fraunces,
                        fontSize = 22.sp,
                        letterSpacing = 0.sp,
                        modifier = Modifier.weight(1f),
                    )
                    PickedColorLabel(color = { pickedColor })
                }
                HsvColorPicker(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .size(230.dp),
                    controller = controller,
                    initialColor = startColor,
                    // Setting up the wheel also reports a color; only the user's picks count.
                    onColorChanged = { if (it.fromUser) pickedColor = it.color.toHexString() },
                )
                BrightnessSlider(
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .fillMaxWidth()
                        .height(30.dp),
                    controller = controller,
                    borderRadius = 15.dp,
                    borderSize = 1.dp,
                    borderColor = MaterialTheme.colorScheme.outline,
                )
                SheetButtons(
                    confirmText = "Use colour",
                    onCancel = onDismiss,
                    onConfirm = { onConfirm(pickedColor) },
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        }
    }
}

/** Takes a lambda so that dragging only redraws this label, not the wheel. */
@Composable
private fun PickedColorLabel(color: () -> String) {
    Text(
        text = color(),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(
        modifier = Modifier
            .size(28.dp)
            .background(color().toTagColor(), RoundedCornerShape(9.dp)),
    )
}

@PreviewLightDark
@Composable
private fun ColorPickerDialogPreview() {
    MemoriesTheme {
        ColorPickerDialog(initialColor = "#3F6B4A", onDismiss = {}, onConfirm = {})
    }
}
