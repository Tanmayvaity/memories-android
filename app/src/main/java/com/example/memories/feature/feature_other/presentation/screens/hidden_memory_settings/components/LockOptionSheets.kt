package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.util.hideWithCallback
import com.example.memories.feature.feature_other.domain.model.LockDuration
import com.example.memories.feature.feature_other.domain.model.LockMethod
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

private data class LockOption<T>(
    val value: T,
    val title: String,
    val description: String? = null,
    @DrawableRes val icon: Int? = null
)

@Composable
fun LockMethodSheet(
    current: LockMethod,
    onSelect: (LockMethod) -> Unit,
    onDismiss: () -> Unit
) {
    LockOptionSheet(
        title = "Lock method",
        subtitle = "Choose how your hidden memories open",
        options = LockMethod.entries.map { LockOption(it, it.title, it.description, it.icon) },
        current = current,
        onSelect = onSelect,
        onDismiss = onDismiss
    )
}

@Composable
fun LockDurationSheet(
    current: LockDuration,
    onSelect: (LockDuration) -> Unit,
    onDismiss: () -> Unit
) {
    LockOptionSheet(
        title = "Lock duration",
        subtitle = "Choose when they lock again after you unlock them",
        options = LockDuration.entries.map { LockOption(it, it.title) },
        current = current,
        onSelect = onSelect,
        onDismiss = onDismiss
    )
}

/** One card per option; a tap closes the sheet, then reports the option if it is a new one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> LockOptionSheet(
    title: String,
    subtitle: String,
    options: List<LockOption<T>>,
    current: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                fontFamily = Fraunces,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 6.dp, bottom = 16.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.selectableGroup()
            ) {
                options.forEach { option ->
                    LockOptionRow(
                        option = option,
                        isSelected = option.value == current,
                        onClick = {
                            sheetState.hideWithCallback(scope) {
                                onDismiss()
                                if (option.value != current) onSelect(option.value)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LockOptionRow(option: LockOption<*>, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = if (isSelected) BorderStroke(2.dp, colors.primary)
        else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.RadioButton }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            option.icon?.let {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .background(colors.secondaryContainer, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        painter = painterResource(it),
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                option.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            RadioButton(selected = isSelected, onClick = null)
        }
    }
}

@PreviewLightDark
@Composable
private fun LockMethodSheetPreview() {
    MemoriesTheme {
        LockMethodSheet(current = LockMethod.DEVICE_BIOMETRIC, onSelect = {}, onDismiss = {})
    }
}
