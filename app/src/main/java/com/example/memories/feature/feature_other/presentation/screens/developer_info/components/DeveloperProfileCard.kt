package com.example.memories.feature.feature_other.presentation.screens.developer_info.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.feature.feature_other.domain.model.GithubUserInfo
import com.example.memories.ui.theme.Fraunces
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/** Photo, handle, bio, location and join date from GitHub. */
@Composable
fun DeveloperProfileCard(user: GithubUserInfo, modifier: Modifier = Modifier) {
    val joined = user.createdAt?.let(::formatJoinDate)
    ProfileSurface(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                SubcomposeAsyncImage(
                    model = user.avatarUrl,
                    contentDescription = "Profile photo",
                    loading = { InitialAvatar(name = user.login) },
                    error = { InitialAvatar(name = user.login) },
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "@${user.login}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    user.bio?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (user.location != null || joined != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    user.location?.let {
                        ProfileFact(value = it, label = "Based in", modifier = Modifier.weight(1f))
                    }
                    if (user.location != null && joined != null) {
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    joined?.let {
                        ProfileFact(
                            value = it,
                            label = "On GitHub since",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** What to show when GitHub could not be reached: the [error] and the handle the app already knows. */
@Composable
fun OfflineProfile(error: String, name: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(15.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cloud_off),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "The live profile couldn't be loaded from GitHub. The links below still work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        ProfileSurface(elevation = 0.dp) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                InitialAvatar(
                    name = name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(21.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "@$GITHUB_HANDLE",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Live profile not loaded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** The rounded card that sits over the dark header. */
@Composable
internal fun ProfileSurface(
    modifier: Modifier = Modifier,
    elevation: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        // In dark the header already uses the card color, so this card goes one step lighter.
        color = if (LocalTheme.current) colors.surfaceContainerHigh else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = elevation,
        modifier = modifier.fillMaxWidth(),
        content = content
    )
}

@Composable
private fun InitialAvatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileFact(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Turns GitHub's "2023-10-05T10:00:00Z" into "Oct 2023"; null when it can't be read. */
internal fun formatJoinDate(createdAt: String): String? = try {
    SimpleDateFormat("yyyy-MM", Locale.US).parse(createdAt)
        ?.let { SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(it) }
} catch (_: ParseException) {
    null
}
