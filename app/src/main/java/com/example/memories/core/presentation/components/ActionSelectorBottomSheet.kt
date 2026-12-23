package com.example.memories.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.presentation.MenuItem
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

/** Sheet with a title and one card per action. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionSelectorBottomSheet(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(),
    sheetTitle: String = "More Options",
    items: List<MenuItem> = emptyList(),
    showLoading: Boolean = false,
    loadingItemIndex: Int? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = sheetTitle,
                fontFamily = Fraunces,
                fontSize = 20.sp,
                letterSpacing = 0.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 8.dp),
            )
            items.forEachIndexed { index, item ->
                ActionRow(
                    item = item,
                    isLoading = showLoading && loadingItemIndex == index,
                )
            }
        }
    }
}

@Composable
private fun ActionRow(item: MenuItem, isLoading: Boolean) {
    val colors = MaterialTheme.colorScheme
    val (iconBackground, iconTint) = when {
        item.isDestructive -> colors.errorContainer to colors.onErrorContainer
        item.isPrimary -> colors.primary to colors.onPrimary
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    Surface(
        onClick = item.onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = iconBackground,
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(item.icon),
                    contentDescription = item.iconContentDescription.ifEmpty { null },
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isDestructive) colors.onErrorContainer else colors.onSurface,
                )
                item.content?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        letterSpacing = 0.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun ActionSelectorBottomSheetPreview() {
    MemoriesTheme {
        ActionSelectorBottomSheet(
            sheetTitle = "Trip to the Hills",
            showLoading = true,
            loadingItemIndex = 0,
            items = listOf(
                MenuItem(
                    title = "Hide",
                    content = "Move this memory to Hidden memories",
                    icon = R.drawable.ic_hidden,
                ),
                MenuItem(
                    title = "Delete",
                    content = "Permanently remove this memory and its media",
                    icon = R.drawable.ic_delete,
                    isDestructive = true,
                ),
            )
        )
    }
}
