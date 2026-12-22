package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.SyncStatus
import com.example.memories.feature.feature_remote_sync.navigation.IS_REMOTE_SYNC_ENABLED
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

/** Says whether the memory reached the account. Shows nothing while it is pending or in the base flavor. */
@Composable
fun MemorySyncStatus(syncStatus: SyncStatus, modifier: Modifier = Modifier) {
    if (!IS_REMOTE_SYNC_ENABLED) return
    val isDark = LocalTheme.current
    when (syncStatus) {
        SyncStatus.SYNCED -> StatusLine(
            text = "Synced to your account",
            isDark = isDark,
            modifier = modifier,
        )

        SyncStatus.SYNC_FAILED -> StatusLine(
            text = "Sync failed",
            isDark = isDark,
            isError = true,
            modifier = modifier,
        )

        else -> Unit
    }
}

@Composable
private fun StatusLine(
    text: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val containerColor = when {
        isError -> MaterialTheme.colorScheme.errorContainer
        isDark -> SageTintDark
        else -> SageTint
    }
    val contentColor = when {
        isError -> MaterialTheme.colorScheme.onErrorContainer
        isDark -> SageDark
        else -> SageDeep
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(contentColor, CircleShape)
            )
            Text(text = text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview
@Composable
private fun StatusLinePreview() {
    MemoriesTheme(darkTheme = false) {
        StatusLine(text = "Synced to your account", isDark = false)
    }
}
