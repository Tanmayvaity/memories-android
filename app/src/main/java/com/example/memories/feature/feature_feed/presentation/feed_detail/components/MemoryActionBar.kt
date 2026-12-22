package com.example.memories.feature.feature_feed.presentation.feed_detail.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** Floating bar at the bottom of the memory detail screen. */
@Composable
fun MemoryActionBar(
    isFavourite: Boolean,
    isHidden: Boolean,
    onFavouriteClick: () -> Unit,
    onHideClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(modifier = Modifier.padding(6.dp)) {
            ActionBarItem(
                icon = if (isFavourite) R.drawable.ic_favourite_filled else R.drawable.ic_favourite,
                label = "Favourite",
                onClickLabel = if (isFavourite) "Remove from favourites" else "Add to favourites",
                color = if (isFavourite) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                onClick = onFavouriteClick,
            )
            ActionBarItem(
                icon = if (isHidden) R.drawable.ic_not_hidden else R.drawable.ic_hidden,
                label = if (isHidden) "Unhide" else "Hide",
                onClick = onHideClick,
            )
            ActionBarItem(
                icon = R.drawable.ic_delete,
                label = "Delete",
                onClick = onDeleteClick,
            )
            ActionBarItem(
                icon = R.drawable.ic_edit,
                label = "Edit",
                onClick = onEditClick,
            )
        }
    }
}

@Composable
private fun RowScope.ActionBarItem(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    onClickLabel: String? = null,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(21.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun MemoryActionBarPreview() {
    MemoriesTheme {
        MemoryActionBar(
            isFavourite = true,
            isHidden = false,
            onFavouriteClick = {},
            onHideClick = {},
            onDeleteClick = {},
            onEditClick = {},
        )
    }
}
