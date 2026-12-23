package com.example.memories.feature.feature_memory.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.domain.model.TagModel
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Picks the tags of a memory, and creates or deletes tags. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectTagBottomSheet(
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    onDismiss: () -> Unit,
    savedTags: List<TagModel> = emptyList(),
    tagQuery: String,
    selectedTags: List<TagModel> = emptyList(),
    onTagQueryChange: (String) -> Unit = {},
    onTagItemClick: (TagModel) -> Unit = {},
    onCreateTagClick: (String) -> Unit = {},
    onCrossClick: (TagModel) -> Unit = {},
    onClearTextClick: () -> Unit = {},
    onResetCLick: () -> Unit = {}
) {
    val newTagName = tagQuery.trim()
    val searchFocus = remember { FocusRequester() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            SheetHeader(onReset = onResetCLick)
            TagSearchField(
                query = tagQuery,
                onQueryChange = onTagQueryChange,
                onClear = onClearTextClick,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .focusRequester(searchFocus),
            )
            CreateTagRow(
                name = newTagName,
                onClick = {
                    if (newTagName.isEmpty()) searchFocus.requestFocus()
                    else onCreateTagClick(newTagName)
                },
                modifier = Modifier.padding(top = 14.dp),
            )
            Text(
                text = "All tags",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, top = 20.dp, bottom = 10.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                if (savedTags.isEmpty()) {
                    Text(
                        text = if (tagQuery.isBlank()) "No tags yet. Type a name to create one." else "No tags match your search.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 2.dp),
                    )
                } else {
                    TagChips(
                        tags = savedTags,
                        selectedTags = selectedTags,
                        onClick = onTagItemClick,
                        onDeleteClick = onCrossClick,
                    )
                }
            }
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(
                    text = when (selectedTags.size) {
                        0 -> "Done"
                        1 -> "Done · 1 tag"
                        else -> "Done · ${selectedTags.size} tags"
                    },
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SheetHeader(onReset: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Add tags",
            fontFamily = Fraunces,
            fontSize = 22.sp,
            letterSpacing = 0.sp,
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp),
        )
        TextButton(
            onClick = onReset,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.tertiary
            ),
        ) {
            Text(text = "Reset", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TagSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(text = "Search for tags") },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear text",
                        modifier = Modifier
                            .size(22.dp)
                            .background(colors.secondaryContainer, CircleShape)
                            .padding(4.dp),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerLow,
            unfocusedContainerColor = colors.surfaceContainerLow,
            focusedBorderColor = colors.outline,
            unfocusedPlaceholderColor = colors.onSurfaceVariant,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun CreateTagRow(name: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .background(colors.tertiary, RoundedCornerShape(11.dp)),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = colors.onTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = if (name.isEmpty()) "Create tag" else "Create \"$name\"",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (name.isEmpty()) "Tap to type a name for it"
                    else "Tap to add this tag to your collection",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagChips(
    tags: List<TagModel>,
    selectedTags: List<TagModel>,
    onClick: (TagModel) -> Unit,
    onDeleteClick: (TagModel) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        tags.forEach { tag ->
            SelectableTagChip(
                label = tag.label,
                isSelected = tag in selectedTags,
                onClick = { onClick(tag) },
                onDeleteClick = { onDeleteClick(tag) },
            )
        }
    }
}

@Composable
private fun SelectableTagChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (isSelected) colors.onPrimary else colors.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) colors.primary else colors.surfaceContainerLow)
            .then(
                if (isSelected) Modifier
                else Modifier.border(BorderStroke(1.dp, colors.outline), CircleShape)
            )
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(start = 14.dp),
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDeleteClick),
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Delete $label",
                tint = contentColor.copy(alpha = 0.6f),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun SelectTagBottomSheetPreview() {
    val tags = listOf("monsoon", "travel", "family", "outdoors", "anime").map { TagModel(label = it) }
    MemoriesTheme {
        SelectTagBottomSheet(
            onDismiss = {},
            tagQuery = "mon",
            savedTags = tags,
            selectedTags = tags.take(1),
        )
    }
}
