package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.presentation.components.SheetButtons
import com.example.memories.feature.feature_other.presentation.ThemeTypes
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.Paper

/** Lets the user pick a theme; nothing changes until Apply is tapped. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeBottomSheet(
    currentTheme: ThemeTypes,
    onApplyTheme: (ThemeTypes) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    state: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var selectedTheme by rememberSaveable { mutableStateOf(currentTheme) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Change theme",
                fontFamily = Fraunces,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Text(
                text = "Choose your preferred theme",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, top = 6.dp, end = 2.dp),
            )
            Row(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                ThemeTypes.entries.forEach { theme ->
                    ThemeOption(
                        theme = theme,
                        isSelected = theme == selectedTheme,
                        onClick = { selectedTheme = theme },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            SheetButtons(
                confirmText = "Apply theme",
                onCancel = onDismiss,
                onConfirm = { onApplyTheme(selectedTheme) },
                modifier = Modifier.padding(top = 20.dp),
            )
        }
    }
}

@Composable
private fun ThemeOption(
    theme: ThemeTypes,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.semantics { role = Role.RadioButton },
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        contentColor = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
        border = if (isSelected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ThemeSwatch(theme = theme)
            Text(
                text = theme.title,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}

/** Shows the theme's background color; System is half light, half dark. */
@Composable
private fun ThemeSwatch(theme: ThemeTypes) {
    val shape = RoundedCornerShape(12.dp)
    val swatchColors = when (theme) {
        ThemeTypes.LIGHT -> listOf(Paper)
        ThemeTypes.DARK -> listOf(Ink)
        ThemeTypes.SYSTEM -> listOf(Paper, Ink)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
    ) {
        swatchColors.forEach { color ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@PreviewLightDark
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeBottomSheetPreview() {
    MemoriesTheme {
        ThemeBottomSheet(
            currentTheme = ThemeTypes.SYSTEM,
            onApplyTheme = {},
            onDismiss = {}
        )
    }
}
