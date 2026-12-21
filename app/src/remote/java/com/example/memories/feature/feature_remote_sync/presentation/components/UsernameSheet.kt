package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameAvailability
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameValidator
import com.example.memories.ui.theme.MemoriesTheme
import kotlinx.coroutines.launch

private const val MAX_DISPLAY_NAME_LENGTH = 30

/**
 * Lets the user claim a unique handle and, optionally, a display name.
 *
 * First time ([currentUsername] null): the handle is optional, but skipping is confirmed. Any
 * dismissal (Skip, swipe, scrim tap, back) opens a dialog that explains what they lose; confirming
 * or dismissing it closes both, "Choose username" returns to the sheet.
 *
 * Editing ([currentUsername] set): the fields start with the current values and any dismissal
 * just closes the sheet, since the user keeps their handle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernameSheet(
    defaultName: String,
    currentUsername: String?,
    currentDisplayName: String?,
    availability: UsernameAvailability,
    onUsernameChange: (String) -> Unit,
    onSave: (username: String, displayName: String) -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    var showSkipDialog by rememberSaveable { mutableStateOf(false) }
    var allowHide by rememberSaveable { mutableStateOf(false) }
    // Read through State so the sheet state's lambda (a remember key) doesn't change with it.
    val saving by rememberUpdatedState(isSaving)
    val isEditing = currentUsername != null
    val editing by rememberUpdatedState(isEditing)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            // Swipe down and scrim taps ask first instead of closing the sheet.
            if (target == SheetValue.Hidden && !allowHide && !editing) {
                if (!saving) showSkipDialog = true
                false
            } else {
                true
            }
        },
    )

    fun close() {
        showSkipDialog = false
        allowHide = true
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = { if (allowHide || isEditing) onDismiss() else showSkipDialog = true },
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
    ) {
        BackHandler(enabled = !isSaving) { if (isEditing) close() else showSkipDialog = true }
        UsernameSheetContent(
            defaultName = defaultName,
            isEditing = isEditing,
            initialUsername = currentUsername.orEmpty(),
            initialDisplayName = currentDisplayName.orEmpty(),
            availability = availability,
            isSaving = isSaving,
            onUsernameChange = onUsernameChange,
            onSave = onSave,
            onSkip = { if (isEditing) close() else showSkipDialog = true },
        )
    }

    if (showSkipDialog) {
        SkipUsernameDialog(
            onSkip = ::close,
            onChooseUsername = { showSkipDialog = false },
        )
    }
}

@Composable
fun UsernameSheetContent(
    defaultName: String,
    availability: UsernameAvailability,
    isSaving: Boolean,
    onUsernameChange: (String) -> Unit,
    onSave: (username: String, displayName: String) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    initialUsername: String = "",
    initialDisplayName: String = "",
) {
    var username by rememberSaveable { mutableStateOf(initialUsername) }
    var displayName by rememberSaveable { mutableStateOf(initialDisplayName) }

    // A prefilled handle still needs a check so Save can enable (your own handle reads as Available).
    LaunchedEffect(Unit) {
        if (username.isNotEmpty()) onUsernameChange(username)
    }
    val canSave = !isSaving && username.isNotEmpty() && availability == UsernameAvailability.Available

    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (isEditing) "Edit username" else "Choose a username",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Your username lets friends find you, share memories with you and see your " +
                    "comments. You can change it later.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        OutlinedTextField(
            value = username,
            onValueChange = { input ->
                username = UsernameValidator.normalize(input).take(UsernameValidator.MAX_LENGTH)
                onUsernameChange(username)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Username") },
            prefix = { Text(text = "@") },
            singleLine = true,
            enabled = !isSaving,
            isError = username.isNotEmpty() &&
                    (availability is UsernameAvailability.Invalid || availability == UsernameAvailability.Taken),
            supportingText = {
                AvailabilityLine(
                    availability = availability,
                    isCurrent = isEditing && username == initialUsername,
                    hasInput = username.isNotEmpty(),
                )
            },
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                keyboardType = KeyboardType.Ascii,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
        )

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it.take(MAX_DISPLAY_NAME_LENGTH) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Display name (optional)") },
            placeholder = { Text(text = defaultName) },
            singleLine = true,
            enabled = !isSaving,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
        )

        Button(
            onClick = { onSave(username, displayName) },
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(50.dp),
        ) {
            if (isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(text = "Save")
            }
        }
        TextButton(
            onClick = onSkip,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = if (isEditing) "Cancel" else "Skip for now")
        }
    }
}

/** What the line under the username field says; equal values don't re-animate. */
private data class AvailabilityVisual(
    val text: String,
    val color: Color,
    val showSpinner: Boolean = false,
)

/**
 * The line under the username field. Hint, spinner and verdict share one slot and cross-fade, so
 * the hop from "Checking…" to the answer reads as a change rather than a jump.
 */
@Composable
private fun AvailabilityLine(
    availability: UsernameAvailability,
    isCurrent: Boolean,
    hasInput: Boolean,
) {
    val visual = when {
        !hasInput -> AvailabilityVisual(
            text = "Letters, numbers, . and _",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        availability == UsernameAvailability.Idle || availability == UsernameAvailability.Checking ->
            AvailabilityVisual(
                text = "Checking…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                showSpinner = true,
            )
        // Your own handle reads as Available, so say so instead of implying it's free.
        availability == UsernameAvailability.Available -> if (isCurrent) AvailabilityVisual(
            text = "This is your current username",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ) else AvailabilityVisual(
            text = "Available",
            color = Color(0xFF2E7D32),
        )
        availability == UsernameAvailability.Taken -> AvailabilityVisual(
            text = "That username is taken",
            color = MaterialTheme.colorScheme.error,
        )
        availability is UsernameAvailability.Invalid -> AvailabilityVisual(
            text = availability.reason,
            color = MaterialTheme.colorScheme.error,
        )
        else -> AvailabilityVisual(
            text = "Couldn't check. Are you online?",
            color = MaterialTheme.colorScheme.error,
        )
    }

    AnimatedContent(
        targetState = visual,
        transitionSpec = {
            // The verdict rises into place as the old line falls away.
            (fadeIn(tween(durationMillis = 180, delayMillis = 40)) +
                    slideInVertically(tween(durationMillis = 220)) { height -> height / 2 })
                .togetherWith(
                    fadeOut(tween(durationMillis = 120)) +
                            slideOutVertically(tween(durationMillis = 220)) { height -> -height / 2 }
                )
                .using(SizeTransform(clip = false))
        },
        label = "username availability",
    ) { target ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (target.showSpinner) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.5.dp,
                    color = target.color,
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(text = target.text, color = target.color)
        }
    }
}

@Composable
private fun SkipUsernameDialog(
    onSkip: () -> Unit,
    onChooseUsername: () -> Unit,
) {
    AlertDialog(
        // Dismissing the warning counts as accepting it.
        onDismissRequest = onSkip,
        title = { Text(text = "Skip username?") },
        text = {
            Text(
                text = "Without a username, friends can't find you or share memories with you, " +
                        "and you won't be able to comment. You can set one later from your account."
            )
        },
        confirmButton = {
            TextButton(onClick = onChooseUsername) { Text(text = "Choose username") }
        },
        dismissButton = {
            TextButton(onClick = onSkip) { Text(text = "Skip") }
        },
    )
}

@PreviewLightDark
@Composable
private fun UsernameSheetAvailablePreview() {
    MemoriesTheme {
        Surface {
            UsernameSheetContent(
                defaultName = "Tanmay",
                availability = UsernameAvailability.Available,
                isSaving = false,
                onUsernameChange = {},
                onSave = { _, _ -> },
                onSkip = {},
                initialUsername = "tanmay.v",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun UsernameSheetCheckingPreview() {
    MemoriesTheme {
        Surface {
            UsernameSheetContent(
                defaultName = "Tanmay",
                availability = UsernameAvailability.Checking,
                isSaving = false,
                onUsernameChange = {},
                onSave = { _, _ -> },
                onSkip = {},
                initialUsername = "tanmay.v",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun UsernameSheetTakenPreview() {
    MemoriesTheme {
        Surface {
            UsernameSheetContent(
                defaultName = "Tanmay",
                availability = UsernameAvailability.Taken,
                isSaving = false,
                onUsernameChange = {},
                onSave = { _, _ -> },
                onSkip = {},
                initialUsername = "tanmay",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun UsernameSheetEmptyPreview() {
    MemoriesTheme {
        Surface {
            UsernameSheetContent(
                defaultName = "Tanmay",
                availability = UsernameAvailability.Idle,
                isSaving = false,
                onUsernameChange = {},
                onSave = { _, _ -> },
                onSkip = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun UsernameSheetEditingPreview() {
    MemoriesTheme {
        Surface {
            UsernameSheetContent(
                defaultName = "Tanmay",
                availability = UsernameAvailability.Available,
                isSaving = false,
                onUsernameChange = {},
                onSave = { _, _ -> },
                onSkip = {},
                isEditing = true,
                initialUsername = "tanmay.v",
                initialDisplayName = "Tanmay Vaity",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SkipUsernameDialogPreview() {
    MemoriesTheme {
        SkipUsernameDialog(onSkip = {}, onChooseUsername = {})
    }
}
