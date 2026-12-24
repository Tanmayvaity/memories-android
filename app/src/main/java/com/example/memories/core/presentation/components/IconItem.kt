package com.example.memories.core.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.memories.ui.theme.MemoriesTheme

/** Icon button with its own background, 40dp unless [modifier] sets a size. Fades when it is disabled. */
@Composable
fun IconItem(
    modifier : Modifier = Modifier,
    painter: Painter,
    contentDescription: String,
    // color of the icon
    color: Color = Color.White,
    shape : Shape = CircleShape,
    iconSize : Dp = 24.dp,
    backgroundColor : Color = Color.LightGray,
    alpha : Float = 1f,
    onClick: () -> Unit = {},
    onSelectedIconColorToggleColor : Color = color,
    enabled : Boolean = true,
) {
    var selected by remember { mutableStateOf(false) }
    val iconColor = if (selected && color != Color.LightGray) onSelectedIconColorToggleColor else color
    val background = backgroundColor.copy(alpha = backgroundColor.alpha * alpha)
    IconButton(
        enabled = enabled,
        onClick = {
            selected = !selected
            onClick()
        },
        shape = shape,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = background,
            contentColor = iconColor,
            disabledContainerColor = background.copy(alpha = background.alpha * 0.5f),
            disabledContentColor = iconColor.copy(alpha = 0.38f),
        ),
        modifier = modifier
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun IconItem(
    modifier : Modifier = Modifier,
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    // color of the icon
    color: Color = Color.White,
    shape : Shape = CircleShape,
    iconSize : Dp = 24.dp,
    backgroundColor : Color = Color.LightGray,
    alpha : Float = 1f,
    onClick: () -> Unit = {},
    onSelectedIconColorToggleColor : Color = color,
    enabled : Boolean = true,
) {
    IconItem(
        modifier = modifier,
        painter = painterResource(drawableRes),
        contentDescription = contentDescription,
        color = color,
        shape = shape,
        iconSize = iconSize,
        backgroundColor = backgroundColor,
        alpha = alpha,
        onClick = onClick,
        onSelectedIconColorToggleColor = onSelectedIconColorToggleColor,
        enabled = enabled,
    )
}

/**
 * A composable that displays an icon within a shaped, clickable background.
 * The icon's color can be toggled upon selection.
 * This overload accepts an [ImageVector] for the icon.
 *
 * @param modifier The modifier to be applied to the IconButton.
 * @param imageVector The [ImageVector] to be displayed inside the button.
 * @param contentDescription Text used by accessibility services to describe what this icon represents.
 * @param color The default tint color for the icon.
 * @param shape The shape of the background. Defaults to [CircleShape].
 * @param iconSize The size of the icon itself. Defaults to 24.dp.
 * @param backgroundColor The color of the background.
 * @param alpha The alpha to be applied to the background color.
 * @param onClick A lambda to be invoked when the icon is clicked.
 * @param onSelectedIconColorToggleColor The color the icon's tint will change to when it is selected. Defaults to the value of [color].
 */
@Composable
fun IconItem(
    modifier : Modifier = Modifier,
    imageVector: ImageVector,
    contentDescription: String,
    // color of the icon
    color: Color = Color.White,
    shape : Shape = CircleShape,
    iconSize : Dp = 24.dp,
    backgroundColor : Color = Color.LightGray,
    alpha : Float = 1f,
    onClick: () -> Unit = {},
    onSelectedIconColorToggleColor : Color = color,
    enabled : Boolean = true,
) {
    IconItem(
        modifier = modifier,
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        color = color,
        shape = shape,
        iconSize = iconSize,
        backgroundColor = backgroundColor,
        alpha = alpha,
        onClick = onClick,
        onSelectedIconColorToggleColor = onSelectedIconColorToggleColor,
        enabled = enabled,
    )
}

@Preview
@Composable
fun IconItemPreview(modifier: Modifier = Modifier) {
    MemoriesTheme {
        IconItem(
            imageVector = Icons.Default.Build,
            contentDescription = "",
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            color = MaterialTheme.colorScheme.primary
        )
    }
}