package com.example.memories.feature.feature_feed.presentation.search.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Fills the search screen in place of all its sections while there are no memories. */
@Composable
fun SearchEmptyState(onCreateMemoryClick: () -> Unit, modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = painterResource(R.drawable.ic_feed),
        title = "No memories yet",
        text = "Once you save a few, you can search them here, look back on this day, and explore them by tag.",
        modifier = modifier,
    ) {
        Button(
            onClick = onCreateMemoryClick,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.heightIn(min = 54.dp),
        ) {
            Text(text = "Create a memory", fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Shown in the open search bar while Describe has no search behind it. */
@Composable
fun DescribeSearchStatus(modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = painterResource(R.drawable.ic_sparkle),
        title = "Describe is coming soon",
        text = "Find a memory by what you remember about it, even if you don't know its title.",
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ) {
            Text(
                text = "Describe will look at your words, tags, photos, and what is said in videos.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

/** Shown in the open search bar while People has no search behind it. */
@Composable
fun PeopleSearchStatus(modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = rememberVectorPainter(Icons.Outlined.Person),
        title = "People is coming soon",
        text = "You'll be able to find other people here by their username.",
        modifier = modifier,
    )
}

@Composable
private fun CenteredMessage(
    icon: Painter,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 34.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(23.dp)
                    .size(40.dp),
            )
        }
        Text(
            text = title,
            fontFamily = Fraunces,
            fontSize = 28.sp,
            lineHeight = 33.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 26.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        if (footer != null) {
            Spacer(Modifier.height(26.dp))
            footer()
        }
    }
}

/** One-line card for a single empty section, with the action that fills it. */
@Composable
fun SectionEmptyRow(
    @DrawableRes icon: Int,
    text: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onActionClick) {
                Text(text = actionText, color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SearchEmptyStatePreview() {
    MemoriesTheme {
        Surface { SearchEmptyState(onCreateMemoryClick = {}) }
    }
}
