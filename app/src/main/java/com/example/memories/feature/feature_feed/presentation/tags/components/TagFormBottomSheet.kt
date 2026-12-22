package com.example.memories.feature.feature_feed.presentation.tags.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.domain.model.DEFAULT_TAG_COLOR
import com.example.memories.core.presentation.components.ColorPickerDialog
import com.example.memories.core.presentation.components.SectionLabel
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.core.util.toTagColor
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Suggested tag colors as hex value to spoken name. */
private val SUGGESTED_COLORS = listOf(
    "#B4542A" to "Clay",
    "#3F6B4A" to "Green",
    "#3A5EA8" to "Blue",
    "#8A7A1E" to "Olive",
    "#6B4FA8" to "Purple",
    DEFAULT_TAG_COLOR to "Grey",
)

/** Creates a tag, or edits one when [isEdit] is set. [onSubmit] gets the name and the "#RRGGBB" color. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagFormBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (name: String, color: String) -> Unit,
    isLoading : Boolean,
    initialName : String = "",
    initialColor : String = SUGGESTED_COLORS.first().first,
    isEdit : Boolean = false,
) {
    var tagName by rememberSaveable { mutableStateOf(initialName) }
    var selectedColor by rememberSaveable { mutableStateOf(initialColor) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = if (isEdit) "Edit tag" else "Create new tag",
                fontFamily = Fraunces,
                fontSize = 22.sp,
                letterSpacing = 0.sp,
            )
            Text(
                text = "Choose a short, descriptive name.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            SectionLabel(text = "Tag name")
            OutlinedTextField(
                value = tagName,
                onValueChange = { tagName = it },
                placeholder = { Text(text = "e.g. Summer Vacation") },
                singleLine = true,
                shape = RoundedCornerShape(17.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth(),
            )
            SectionLabel(text = "Suggestion colours")
            ColorSwatches(
                selected = selectedColor,
                onSelect = { selectedColor = it },
                onPickCustom = { showColorPicker = true },
                modifier = Modifier.padding(top = 4.dp),
            )
            SheetButtons(
                confirmText = if (isEdit) "Save changes" else "Create tag",
                onCancel = onDismiss,
                onConfirm = { onSubmit(tagName, selectedColor) },
                isLoading = isLoading,
                modifier = Modifier.padding(top = 20.dp),
            )
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = selectedColor,
            onDismiss = { showColorPicker = false },
            onConfirm = {
                selectedColor = it
                showColorPicker = false
            },
        )
    }
}

/** The suggested colors, then one for a custom color that opens the color picker. */
@Composable
private fun ColorSwatches(
    selected: String,
    onSelect: (String) -> Unit,
    onPickCustom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCustom = SUGGESTED_COLORS.none { (hex, _) -> hex.equals(selected, ignoreCase = true) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SUGGESTED_COLORS.forEach { (hex, name) ->
            Swatch(
                color = hex.toTagColor(),
                description = name,
                selected = hex.equals(selected, ignoreCase = true),
                onClick = { onSelect(hex) },
            )
        }
        val customColor =
            if (isCustom) selected.toTagColor() else MaterialTheme.colorScheme.secondaryContainer
        Swatch(
            color = customColor,
            description = "Custom colour",
            selected = isCustom,
            onClick = onPickCustom,
        ) {
            Icon(
                imageVector = if (isCustom) Icons.Default.Edit else Icons.Default.Add,
                contentDescription = null,
                tint = if (customColor.luminance() > 0.4f) Color.Black else Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun Swatch(
    color: Color,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val outline = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description }
            .border(2.dp, outline, RoundedCornerShape(16.dp))
            .padding(4.dp)
            .background(color, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@PreviewLightDark
@Composable
private fun TagFormBottomSheetCreatePreview() {
    MemoriesTheme {
        TagFormBottomSheet(
            onDismiss = {},
            onSubmit = { _, _ -> },
            isLoading = false
        )
    }
}

@PreviewLightDark
@Composable
private fun TagFormBottomSheetEditPreview() {
    MemoriesTheme {
        TagFormBottomSheet(
            onDismiss = {},
            onSubmit = { _, _ -> },
            isLoading = false,
            initialName = "Summer Vacation",
            initialColor = "#2A8C8C",
            isEdit = true
        )
    }
}
