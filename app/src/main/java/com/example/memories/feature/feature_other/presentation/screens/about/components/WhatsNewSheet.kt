package com.example.memories.feature.feature_other.presentation.screens.about.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

data class ReleaseNote(
    val title: String,
    val description: String
)

// Sample notes until we decide where they come from.
private val sampleNotes = listOf(
    ReleaseNote(
        title = "Tag colors",
        description = "Give each tag its own color, so it is easier to spot on your memories."
    ),
    ReleaseNote(
        title = "A calmer filter sheet",
        description = "Filtering and sorting the feed live in one sheet, with chips instead of menus."
    ),
    ReleaseNote(
        title = "Hidden memories",
        description = "Keep some memories out of the feed, behind a fingerprint or PIN."
    )
)

/** Timeline of release notes, newest first. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewSheet(
    version: String,
    onDismiss: () -> Unit,
    notes: List<ReleaseNote> = sampleNotes
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Text(
                    text = "What's new",
                    fontFamily = Fraunces,
                    fontSize = 22.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Text(
                        text = version,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            notes.forEachIndexed { index, note ->
                ReleaseNoteItem(
                    note = note,
                    label = when (index) {
                        0 -> "THIS RELEASE"
                        1 -> "EARLIER"
                        else -> null
                    },
                    isLatest = index == 0,
                    isLast = index == notes.lastIndex
                )
            }
        }
    }
}

@Composable
private fun ReleaseNoteItem(
    note: ReleaseNote,
    label: String?,
    isLatest: Boolean,
    isLast: Boolean
) {
    val colors = MaterialTheme.colorScheme
    // outline is see-through, so it is mixed with the sheet color to hide the line behind the dot.
    val dotColor =
        if (isLatest) colors.tertiary else colors.outline.compositeOver(colors.surfaceContainerHigh)
    // Centers the dot on the first line of text: the small label, or the taller title.
    val dotTop = if (label != null) 2.dp else 8.dp
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .width(11.dp)
                .fillMaxHeight()
        ) {
            // The line runs from the first dot to the last one.
            if (!(isLatest && isLast)) {
                VerticalDivider(
                    color = colors.outline,
                    modifier = when {
                        isLatest -> Modifier.padding(top = dotTop)
                        isLast -> Modifier.height(dotTop)
                        else -> Modifier
                    }
                )
            }
            Box(
                modifier = Modifier
                    .offset(y = dotTop)
                    .size(if (isLatest) 11.dp else 9.dp)
                    .background(dotColor, CircleShape)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, bottom = if (isLast) 0.dp else 22.dp)
        ) {
            label?.let {
                Text(
                    text = it,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Text(
                text = note.title,
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                letterSpacing = 0.sp
            )
            Text(
                text = note.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun WhatsNewSheetPreview() {
    MemoriesTheme {
        WhatsNewSheet(version = "1.0", onDismiss = {})
    }
}
