package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** One card of [SettingsRow]s, under a small uppercase label when [title] is set. */
@Composable
fun SettingsSection(
    title: String? = null,
    modifier: Modifier = Modifier,
    rows: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        title?.let {
            Text(
                text = it.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .semantics { heading() }
            )
        }
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = rows)
        }
    }
}

/** One tappable row. [highlighted] tints the icon tile clay, [isDestructive] the whole row; [isLoading] disables it and shows a spinner. */
@Composable
fun SettingsRow(
    @DrawableRes icon: Int,
    title: String,
    description: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    isDestructive: Boolean = false,
    isLoading: Boolean = false,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isLoading, onClick = onClick)
                .padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isDestructive -> colors.errorContainer
                    highlighted -> colors.tertiaryContainer
                    else -> colors.secondaryContainer
                },
                contentColor = when {
                    isDestructive -> colors.onErrorContainer
                    highlighted -> colors.onTertiaryContainer
                    else -> colors.onSecondaryContainer
                },
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDestructive) colors.onErrorContainer else colors.onSurface
                )
                description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 1.5.dp,
                    modifier = Modifier.size(17.dp)
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_right),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = colors.outlineVariant,
                // Starts under the text: 15 padding + 38 tile + 13 gap.
                modifier = Modifier.padding(start = 66.dp)
            )
        }
    }
}

/** A row without an icon that shows its current [value] before the arrow. */
@Composable
fun SettingsValueRow(
    title: String,
    onClick: () -> Unit,
    value: String? = null,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        value?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                letterSpacing = 0.sp,
                color = colors.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_right),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
    }
    if (showDivider) {
        HorizontalDivider(
            color = colors.outlineVariant,
            modifier = Modifier.padding(horizontal = 15.dp)
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsSectionPreview() {
    MemoriesTheme {
        SettingsSection(title = "Privacy and security") {
            SettingsRow(
                icon = R.drawable.ic_lock,
                title = "Hidden memories security",
                description = "Choose how to protect access",
                onClick = {}
            )
            SettingsRow(
                icon = R.drawable.ic_not_hidden,
                title = "Unlock hidden memories",
                description = "Fingerprint or face",
                highlighted = true,
                showDivider = false,
                onClick = {}
            )
        }
    }
}
