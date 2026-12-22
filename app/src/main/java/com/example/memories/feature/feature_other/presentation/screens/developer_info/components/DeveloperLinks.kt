package com.example.memories.feature.feature_other.presentation.screens.developer_info.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.memories.R

internal const val GITHUB_HANDLE = "Tanmayvaity"
private const val LINKEDIN_PATH = "in/tanmay-vaity"

/** GitHub and LinkedIn rows; each opens in the browser. */
@Composable
fun DeveloperLinks(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LinkRow(
            icon = R.drawable.ic_github,
            title = "GitHub",
            address = "github.com/$GITHUB_HANDLE",
            onClick = { uriHandler.openUri("https://github.com/$GITHUB_HANDLE") }
        )
        LinkRow(
            icon = R.drawable.ic_linkedin,
            title = "LinkedIn",
            address = LINKEDIN_PATH,
            onClick = { uriHandler.openUri("https://www.linkedin.com/$LINKEDIN_PATH") }
        )
    }
}

@Composable
private fun LinkRow(
    @DrawableRes icon: Int,
    title: String,
    address: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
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
                    text = address,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_link_external),
                contentDescription = "Opens in browser",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
