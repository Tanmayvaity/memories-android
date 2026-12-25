package com.example.memories.feature.feature_other.presentation.screens.analytics.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.core.presentation.components.ShimmerChips
import com.example.memories.feature.feature_other.domain.model.TagCount

/** The most-used tags with their memory counts. Tapping one opens its memories. */
@Composable
fun TopTagChips(
    tags: List<TagCount>,
    onTagClick: (TagCount) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = "MOST-USED TAGS",
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .semantics { heading() }
        )
        if (isLoading) {
            ShimmerChips(chipHeight = 34.dp, modifier = Modifier.padding(vertical = 7.dp))
            return@Column
        }
        if (tags.isEmpty()) {
            Text(
                text = "No tags used yet",
                fontSize = 13.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, top = 10.dp)
            )
        }
        // Each chip already reserves a 48dp touch area, which spaces the lines apart.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            tags.forEach { tag ->
                Surface(
                    onClick = { onTagClick(tag) },
                    shape = CircleShape,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    ProvideTextStyle(
                        LocalTextStyle.current.copy(
                            color = colors.onSurfaceVariant,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                            // Only the name is cut when it's too long; the count always shows.
                            Text(
                                text = "#${tag.label}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(text = " · ${tag.count.grouped()}", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
