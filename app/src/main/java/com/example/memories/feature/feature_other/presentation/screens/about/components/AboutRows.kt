package com.example.memories.feature.feature_other.presentation.screens.about.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.memories.R

/** One card with the What's new, credits and source rows. */
@Composable
fun AboutRows(
    version: String,
    onWhatsNewClick: () -> Unit,
    onCreditsClick: () -> Unit,
    onSourceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            AboutRow(
                icon = R.drawable.ic_sparkle,
                title = "What's new",
                description = version,
                onClick = onWhatsNewClick
            )
            RowDivider()
            AboutRow(
                icon = R.drawable.ic_terms,
                title = "Credits & licences",
                description = "Libraries, fonts and Pexels",
                onClick = onCreditsClick
            )
            RowDivider()
            AboutRow(
                icon = R.drawable.ic_github,
                title = "Source on GitHub",
                description = "Tanmayvaity/memories-android",
                opensBrowser = true,
                onClick = onSourceClick
            )
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(start = 62.dp)
    )
}

@Composable
private fun AboutRow(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    onClick: () -> Unit,
    opensBrowser: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            modifier = Modifier.size(34.dp)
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
                color = colors.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(
                if (opensBrowser) R.drawable.ic_link_external else R.drawable.ic_right
            ),
            contentDescription = if (opensBrowser) "Opens in browser" else null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
    }
}
