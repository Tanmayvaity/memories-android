package com.example.memories.feature.feature_feed.presentation.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.SyncSummary
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.Sage
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

/** Slim green sync status line shown under the feed title. */
@Composable
fun SyncStatusBanner(
    summary: SyncSummary,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalTheme.current
    val count = summary.pendingCount
    val memories = if (count == 1) "memory" else "memories"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) SageTintDark else SageTint,
        contentColor = if (isDark) SageDark else SageDeep,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (isDark) SageDark else Sage, CircleShape)
            )
            Text(
                text = if (summary.isUploading) "Syncing $count $memories" else "$count $memories waiting to sync",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss sync status",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun SyncStatusBannerPreview() {
    MemoriesTheme(darkTheme = false) {
        CompositionLocalProvider(LocalTheme provides false) {
            SyncStatusBanner(summary = SyncSummary(pendingCount = 12), onClick = {}, onDismiss = {})
        }
    }
}

@Preview
@Composable
private fun SyncStatusBannerDarkPreview() {
    MemoriesTheme(darkTheme = true) {
        CompositionLocalProvider(LocalTheme provides true) {
            SyncStatusBanner(summary = SyncSummary(pendingCount = 12), onClick = {}, onDismiss = {})
        }
    }
}
