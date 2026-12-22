package com.example.memories.feature.feature_other.presentation.screens.components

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** Opens the remote sync screen. Its colors are inverted: dark in light mode, light in dark mode. */
@Composable
fun RemoteSyncCard(
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val softContent = colors.inverseOnSurface.copy(alpha = 0.7f)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.inverseOnSurface.copy(alpha = 0.14f),
                contentColor = colors.inverseOnSurface,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_remote_sync),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Remote sync",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = softContent
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_right),
                contentDescription = null,
                tint = softContent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RemoteSyncCardPreview() {
    MemoriesTheme {
        RemoteSyncCard(status = "Signed in · all synced", onClick = {})
    }
}
