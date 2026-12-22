package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** One on/off row for a [SettingsSection]. Tapping anywhere on the row flips the switch. */
@Composable
fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                // The row handles the tap.
                onCheckedChange = null,
                enabled = enabled,
                // An icon-sized thumb content keeps the thumb full size when the switch is off.
                thumbContent = { Spacer(Modifier.size(SwitchDefaults.IconSize)) },
                colors = SwitchDefaults.colors(
                    uncheckedThumbColor = colors.surfaceContainerLow,
                    uncheckedTrackColor = colors.outline,
                    uncheckedBorderColor = Color.Transparent,
                    disabledUncheckedThumbColor = colors.surfaceContainerLow,
                    disabledUncheckedTrackColor = colors.outlineVariant,
                    disabledUncheckedBorderColor = Color.Transparent
                )
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = colors.outlineVariant,
                modifier = Modifier.padding(horizontal = 15.dp)
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsSwitchRowPreview() {
    MemoriesTheme {
        SettingsSection(title = "Composition") {
            SettingsSwitchRow(
                title = "Show grid lines",
                description = "Show grid lines on the camera preview",
                checked = true,
                onCheckedChange = {}
            )
            SettingsSwitchRow(
                title = "Save selfies as previewed",
                description = "Save selfies as they appear on the screen",
                checked = false,
                onCheckedChange = {},
                showDivider = false
            )
        }
    }
}
