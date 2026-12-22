package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.core.presentation.components.GeneralAlertSheet
import com.example.memories.core.util.hideWithCallback

private const val DELETE_CONFIRMATION = "DELETE"

/** Asks to confirm unhiding or deleting everything; [mustTypeDelete] when no lock protects a deletion. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenDataActionSheet(
    action: LockedAction,
    mustTypeDelete: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var typedText by rememberSaveable { mutableStateOf("") }
    val isDelete = action == LockedAction.DELETE_ALL
    val showTextField = isDelete && mustTypeDelete
    GeneralAlertSheet(
        title = "${action.title}?",
        content = if (isDelete) {
            "Every hidden memory and its photos and videos will be deleted from this phone. This cannot be undone."
        } else {
            "They will show in the feed again, where anyone using this phone can see them."
        },
        icon = if (isDelete) R.drawable.ic_delete else R.drawable.ic_not_hidden,
        confirmText = if (isDelete) "Delete all" else "Unhide all",
        isDestructive = isDelete,
        confirmEnabled = !showTextField || typedText == DELETE_CONFIRMATION,
        state = sheetState,
        onDismiss = { sheetState.hideWithCallback(scope, onDismiss) },
        onConfirm = {
            sheetState.hideWithCallback(scope) {
                onDismiss()
                onConfirm()
            }
        }
    ) {
        if (showTextField) {
            OutlinedTextField(
                value = typedText,
                onValueChange = { typedText = it },
                placeholder = { Text(text = stringResource(R.string.type_delete_to_confirm)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                shape = RoundedCornerShape(17.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
            )
        }
    }
}
