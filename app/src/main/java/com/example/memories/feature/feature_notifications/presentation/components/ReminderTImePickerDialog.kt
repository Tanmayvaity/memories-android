package com.example.memories.feature.feature_notifications.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Hour and minute boxes to type in, plus AM/PM. Takes and returns the hour in 24-hour form. */
@Composable
fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ReminderTimePickerContent(
            initialHour = initialHour,
            initialMinute = initialMinute,
            onDismiss = onDismiss,
            onConfirm = onConfirm
        )
    }
}

@Composable
private fun ReminderTimePickerContent(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var hour by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(to12Hour(initialHour).twoDigits()))
    }
    var minute by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialMinute.twoDigits()))
    }
    var isPm by rememberSaveable { mutableStateOf(initialHour >= 12) }
    val hourFocus = remember { FocusRequester() }
    val minuteFocus = remember { FocusRequester() }

    val pickedHour = hour.text.toIntOrNull()?.takeIf { it in 1..12 }
    val pickedMinute = minute.text.toIntOrNull()
    val confirm = {
        if (pickedHour != null && pickedMinute != null) {
            onConfirm(to24Hour(pickedHour, isPm), pickedMinute)
        }
    }

    LaunchedEffect(Unit) { hourFocus.requestFocus() }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "SET REMINDER TIME",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                color = colors.onSurfaceVariant
            )
            Row(
                modifier = Modifier.padding(top = 18.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeBox(
                    label = "Hour",
                    value = hour,
                    onValueChange = {
                        val typedDigit = it.text != hour.text
                        hour = it
                        if (typedDigit && it.text.length == 2) minuteFocus.requestFocus()
                    },
                    maxValue = 12,
                    imeAction = ImeAction.Next,
                    onImeAction = { minuteFocus.requestFocus() },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(hourFocus)
                )
                Text(
                    text = ":",
                    fontFamily = Fraunces,
                    fontSize = 30.sp,
                    color = colors.onSurfaceVariant
                )
                TimeBox(
                    label = "Minute",
                    value = minute,
                    onValueChange = { minute = it },
                    maxValue = 59,
                    imeAction = ImeAction.Done,
                    onImeAction = confirm,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(minuteFocus)
                )
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PeriodOption(text = "AM", selected = !isPm, onClick = { isPm = false })
                    PeriodOption(text = "PM", selected = isPm, onClick = { isPm = true })
                }
            }
            SheetButtons(
                confirmText = "Confirm",
                onCancel = onDismiss,
                onConfirm = confirm,
                confirmEnabled = pickedHour != null && pickedMinute != null
            )
        }
    }
}

/** A two-digit box. It is filled while focused, and selects its text so typing replaces it. */
@Composable
private fun TimeBox(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    maxValue: Int,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }
    val contentColor = if (isFocused) colors.onPrimary else colors.onSurface

    // Runs after the tap has placed the cursor, which would otherwise clear the selection.
    LaunchedEffect(isFocused) {
        if (isFocused) onValueChange(value.copy(selection = TextRange(0, value.text.length)))
    }

    BasicTextField(
        value = value,
        onValueChange = { new ->
            val isValid = new.text.length <= 2 &&
                    new.text.all { it in '0'..'9' } &&
                    (new.text.toIntOrNull() ?: 0) <= maxValue
            if (isValid) onValueChange(new)
        },
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = Fraunces,
            fontSize = 38.sp,
            textAlign = TextAlign.Center,
            color = contentColor
        ),
        cursorBrush = SolidColor(contentColor),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .semantics { contentDescription = label },
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isFocused) colors.primary else colors.surfaceContainerLow,
                border = if (isFocused) null else BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    innerTextField()
                }
            }
        }
    )
}

@Composable
private fun PeriodOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Surface(
        shape = shape,
        color = if (selected) colors.primary else colors.secondaryContainer,
        contentColor = if (selected) colors.onPrimary else colors.onSecondaryContainer,
        modifier = Modifier
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')

internal fun to12Hour(hour: Int): Int = if (hour % 12 == 0) 12 else hour % 12

internal fun to24Hour(hour: Int, isPm: Boolean): Int = hour % 12 + if (isPm) 12 else 0

@PreviewLightDark
@Composable
private fun ReminderTimePickerDialogPreview() {
    MemoriesTheme {
        ReminderTimePickerContent(
            initialHour = 21,
            initialMinute = 30,
            onDismiss = {},
            onConfirm = { _, _ -> }
        )
    }
}
