package com.example.memories.core.presentation.components

import android.R.attr.dialogTitle
import android.R.attr.text
import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.feature.feature_feed.presentation.feed.FeedEvents
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme

@Composable
fun GeneralAlertDialog(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
    title: String = "",
    text: String = "",
    onDismiss: () -> Unit = {},
    onConfirm: () -> Unit = {},
    confirmButton: @Composable () -> Unit = {},
    dismissButton: @Composable () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    AlertDialog(
        icon = {
            icon()
        },
        title = {
            Text(text = title)
        },
        text = {
            Text(text = text)
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            confirmButton()
        },
        dismissButton = {
            dismissButton()
        }
    )
}


/** Asks to confirm a deletion, or another action if not [isDestructive]; [extraContent] goes above the buttons. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralAlertSheet(
    modifier: Modifier = Modifier,
    title: String = "",
    content: String = "",
    onDismiss: () -> Unit = {},
    onConfirm: () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    state: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    ),
    isLoading: Boolean = false,
    @DrawableRes icon: Int = R.drawable.ic_delete,
    confirmText: String = "Delete",
    isDestructive: Boolean = true,
    confirmEnabled: Boolean = true,
    extraContent: @Composable () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        sheetState = state,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = containerColor,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (isDestructive) colors.errorContainer else colors.secondaryContainer,
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = if (isDestructive) colors.onErrorContainer else colors.onSecondaryContainer,
                    modifier = Modifier.size(21.dp),
                )
            }
            Text(
                text = title,
                fontFamily = Fraunces,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = content,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            extraContent()
            SheetButtons(
                confirmText = confirmText,
                loadingText = "Deleting…",
                onCancel = onDismiss,
                onConfirm = onConfirm,
                confirmEnabled = confirmEnabled,
                cancelEnabled = !isLoading,
                isLoading = isLoading,
                confirmColors = if (isDestructive) ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError,
                    disabledContainerColor = colors.error.copy(alpha = if (isLoading) 0.75f else 0.38f),
                    disabledContentColor = colors.onError,
                ) else ButtonDefaults.buttonColors(),
                modifier = Modifier.padding(top = 22.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryDeleteBottomSheet(
    memoryTitle: String,
    mediaCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isLoading: Boolean = false,
    state : SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val shortTitle = if (memoryTitle.length > 60) memoryTitle.take(60).trimEnd() + "…" else memoryTitle
    val media = when (mediaCount) {
        0 -> ""
        1 -> " and its media file"
        else -> " and its $mediaCount media files"
    }
    GeneralAlertSheet(
        title = "Delete this memory?",
        content = "\"$shortTitle\"$media will be removed. This cannot be undone.",
        state = state,
        isLoading = isLoading,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagDeleteBottomSheet(
    tagLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    state : SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    GeneralAlertSheet(
        title = "Delete \"$tagLabel\"?",
        content = "Only the tag is removed. The memories that use it stay.",
        state = state,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@PreviewLightDark
@Preview
@Composable
fun GeneralAlertDialogPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        GeneralAlertDialog(
            title = "Delete Memory Alert",
            text = "Are you sure you want to delete this memory",
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    ),
                    onClick = {
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {

                    }

                ) {
                    Text(
                        text = stringResource(R.string.dismiss),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun GeneralAlertBottomSheetPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        GeneralAlertSheet(
            title = "Delete this memory?",
            content = "\"Trip to the Hills\" and its 4 media files will be removed. This cannot be undone.",
            state = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            isLoading = true
        )
    }
}



