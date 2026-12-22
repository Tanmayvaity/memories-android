package com.example.memories.feature.feature_other.presentation.screens.components


import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** One key of the pad: a [digit], or a quiet key with an icon when [iconRes] is set. */
@Composable
fun PinKey(
    modifier: Modifier = Modifier,
    digit: Int = 0,
    onClick: (Int) -> Unit,
    @DrawableRes iconRes: Int? = null,
    contentDescription: String? = null
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = { onClick(digit) },
        shape = RoundedCornerShape(18.dp),
        color = if (iconRes == null) colors.surfaceContainerLow else colors.secondaryContainer,
        contentColor = if (iconRes == null) colors.onSurface else colors.onSecondaryContainer,
        border = if (iconRes == null) BorderStroke(1.dp, colors.outlineVariant) else null,
        modifier = modifier
            .height(58.dp)
            .semantics { role = Role.Button }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (iconRes == null) {
                Text(
                    text = digit.toString(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PinKeyPreview() {
    MemoriesTheme {
        PinKey(
            onClick = {},
            iconRes = R.drawable.ic_backspace,
            contentDescription = "Delete last digit"
        )
    }
}
