package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark

/** The card at the top of the screen. It is dark in both themes. */
@Composable
fun AccountCardSurface(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isDark = LocalTheme.current
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isDark) colors.surfaceContainerHigh else colors.inverseSurface,
        contentColor = if (isDark) colors.onSurface else colors.inverseOnSurface,
        border = if (isDark) BorderStroke(1.dp, colors.outlineVariant) else null,
        modifier = Modifier.fillMaxWidth(),
        content = content
    )
}

/** Who is signed in. [canSetUsername] offers to pick a username when there is none yet. */
@Composable
fun AccountCard(
    user: RemoteUserData,
    canSetUsername: Boolean,
    onUsernameClick: () -> Unit,
) {
    val username = user.username
    val displayName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }
    val title = displayName ?: user.email.orEmpty()
    AccountCardSurface {
        Column {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                AvatarTile {
                    Text(
                        text = title.firstOrNull()?.uppercase() ?: "?",
                        fontFamily = Fraunces,
                        fontSize = 22.sp,
                        letterSpacing = 0.sp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    CardTitle(text = title)
                    username?.let { CardText(text = "@$it") }
                    if (displayName != null) user.email?.let { CardText(text = it) }
                    SignedInPill(modifier = Modifier.padding(top = 9.dp))
                }
                if (username != null) {
                    Surface(
                        onClick = onUsernameClick,
                        shape = RoundedCornerShape(13.dp),
                        color = LocalContentColor.current.copy(alpha = 0.12f),
                        contentColor = LocalContentColor.current,
                        modifier = Modifier.align(Alignment.Top)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = "Edit username",
                            modifier = Modifier
                                .padding(11.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
            if (canSetUsername) {
                HorizontalDivider(
                    color = LocalContentColor.current.copy(alpha = 0.14f),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onUsernameClick)
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                LocalContentColor.current.copy(alpha = 0.12f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_at),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set username",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "So other people can find you",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalContentColor.current.copy(alpha = 0.7f)
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_right),
                        contentDescription = null,
                        tint = LocalContentColor.current.copy(alpha = 0.7f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AvatarTile(content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(54.dp)
            .background(LocalContentColor.current.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
    ) {
        content()
    }
}

@Composable
fun CardTitle(text: String) {
    Text(
        text = text,
        fontFamily = Fraunces,
        fontSize = 18.sp,
        letterSpacing = 0.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun CardText(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        color = LocalContentColor.current.copy(alpha = 0.7f)
    )
}

@Composable
private fun SignedInPill(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(SageDark.copy(alpha = 0.18f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(SageDark, CircleShape)
        )
        Text(
            text = "Signed in",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = SageDark
        )
    }
}

/** The suggested display name: the current one, else the capitalised part of the email before '@'. */
fun RemoteUserData.displayTitle(): String {
    displayName?.trim()?.takeIf { it.isNotBlank() }?.let { return it }
    val localPart = email?.substringBefore("@").orEmpty()
    if (localPart.isNotBlank()) {
        return localPart.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }
    }
    return email.orEmpty()
}

private val previewUser = RemoteUserData(
    uid = "preview-user-123",
    email = "tanmay@example.com",
    displayName = "Tanmay Vaity",
    username = "tanmay.v",
)

@PreviewLightDark
@Composable
private fun AccountCardWithoutUsernamePreview() {
    MemoriesTheme {
        AccountCard(
            user = previewUser.copy(displayName = null, username = null),
            canSetUsername = true,
            onUsernameClick = {}
        )
    }
}

@Preview
@Composable
private fun AccountCardLightPreview() {
    MemoriesTheme(darkTheme = false) {
        CompositionLocalProvider(LocalTheme provides false) {
            AccountCard(user = previewUser, canSetUsername = false, onUsernameClick = {})
        }
    }
}

@Preview
@Composable
private fun AccountCardDarkPreview() {
    MemoriesTheme(darkTheme = true) {
        CompositionLocalProvider(LocalTheme provides true) {
            AccountCard(user = previewUser, canSetUsername = false, onUsernameClick = {})
        }
    }
}
