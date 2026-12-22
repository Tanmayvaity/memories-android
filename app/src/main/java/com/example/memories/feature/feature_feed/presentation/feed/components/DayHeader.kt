package com.example.memories.feature.feature_feed.presentation.feed.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.util.dayHeaderLabel
import com.example.memories.core.util.formatTime
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Large day numeral with a hairline, shown above the first memory of each day. */
@Composable
fun DayHeader(timestamp: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = timestamp.formatTime(format = "d"),
            fontFamily = Fraunces,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = timestamp.dayHeaderLabel().uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun DayHeaderPreview() {
    MemoriesTheme {
        DayHeader(timestamp = System.currentTimeMillis())
    }
}
