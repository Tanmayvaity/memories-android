package com.example.memories.feature.feature_media_edit.presentatiion.media_edit.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.components.MediaImage
import com.example.memories.feature.feature_media_edit.domain.model.AdjustType
import com.example.memories.feature.feature_media_edit.domain.model.FilterType
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private val CROP_RATIOS = listOf("Free", "1:1", "4:5", "3:4", "16:9")

/** A small preview of [photo] for each filter. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun FilterPanel(
    photo: UriType,
    filterShaders: Map<FilterType, String>,
    selectedFilter: FilterType,
    onSelect: (FilterType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(photo.uri, selectedFilter) {
        // Keeps the filter before it in view too, like the thumbnails above.
        listState.animateScrollToItem((selectedFilter.ordinal - 1).coerceAtLeast(0))
    }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        items(FilterType.entries) { filter ->
            FilterPreview(
                photo = photo,
                name = filter.displayName,
                shaderCode = filterShaders[filter],
                isSelected = filter == selectedFilter,
                onClick = { onSelect(filter) },
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun FilterPreview(
    photo: UriType,
    name: String,
    shaderCode: String?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .semantics { selected = isSelected }
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = if (isSelected) colors.tertiary else Color.Transparent,
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(4.dp)
                .size(68.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.secondaryContainer),
        ) {
            MediaImage(
                item = photo,
                contentDescription = null,
                modifier = Modifier.shader(shaderCode),
            )
        }
        PanelLabel(text = name, isSelected = isSelected, modifier = Modifier.padding(top = 5.dp))
    }
}

/** One slider for the selected adjustment, with the other adjustments below it. */
@Composable
fun AdjustPanel(
    selectedType: AdjustType,
    valueOf: (AdjustType) -> Float,
    onSelect: (AdjustType) -> Unit,
    onValueChange: (Float) -> Unit,
    onResetSelected: () -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedType) {
        listState.animateScrollToItem((selectedType.ordinal - 1).coerceAtLeast(0))
    }
    val value = valueOf(selectedType)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Text(
                text = selectedType.adjustTypeName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(10.dp))
            ValueBadge(value = value.roundToInt(), onClick = onResetSelected)
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onResetAll,
                enabled = AdjustType.entries.any { valueOf(it) != it.defaultValue },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.tertiary
                ),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(text = "Reset all", fontWeight = FontWeight.SemiBold)
            }
        }
        AdjustSlider(
            type = selectedType,
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(AdjustType.entries) { type ->
                AdjustItem(
                    type = type,
                    isSelected = type == selectedType,
                    isChanged = valueOf(type) != type.defaultValue,
                    onClick = { onSelect(type) },
                )
            }
        }
    }
}

@Composable
private fun ValueBadge(value: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = if (value > 0) "+$value" else "$value",
        style = MaterialTheme.typography.labelLarge,
        color = colors.onSurface,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(colors.secondaryContainer)
            .clickable(onClickLabel = "Reset", onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdjustSlider(
    type: AdjustType,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = type.min..type.max,
        modifier = modifier.semantics { contentDescription = type.adjustTypeName },
        thumb = {
            Box(
                Modifier
                    .size(20.dp)
                    .background(colors.tertiary, CircleShape)
            )
        },
        track = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .drawBehind {
                        val corner = CornerRadius(size.height / 2)
                        fun xOf(v: Float): Float {
                            val x = (v - type.min) / (type.max - type.min) * size.width
                            return if (isRtl) size.width - x else x
                        }
                        drawRoundRect(color = colors.outline, cornerRadius = corner)
                        // Filled from the default value, which is the middle for most types.
                        val start = xOf(type.defaultValue)
                        val end = xOf(value)
                        drawRoundRect(
                            color = colors.tertiary,
                            topLeft = Offset(min(start, end), 0f),
                            size = Size(abs(end - start), size.height),
                            cornerRadius = corner,
                        )
                    }
            )
        },
    )
}

@Composable
private fun AdjustItem(
    type: AdjustType,
    isSelected: Boolean,
    isChanged: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics { selected = isSelected }
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(50.dp)
                .background(
                    color = if (isSelected) colors.primary else colors.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                ),
        ) {
            Icon(
                painter = painterResource(type.icon),
                contentDescription = null,
                tint = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        PanelLabel(
            text = type.adjustTypeName,
            isSelected = isSelected,
            modifier = Modifier.padding(top = 5.dp),
        )
        Box(
            Modifier
                .padding(top = 2.dp)
                .size(5.dp)
                .background(if (isChanged) colors.tertiary else Color.Transparent, CircleShape)
        )
    }
}

/** Only rotating works; the crop ratios are shown but can't be used yet. */
@Composable
fun CropPanel(
    onRotateLeft: () -> Unit,
    onRotateRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.alpha(0.4f),
        ) {
            CROP_RATIOS.forEach { ratio ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .background(colors.secondaryContainer, RoundedCornerShape(14.dp))
                        .semantics(mergeDescendants = true) { disabled() },
                ) {
                    Text(
                        text = ratio,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RotateButton(
                text = "Rotate left",
                icon = R.drawable.ic_rotate_clockwise_left,
                onClick = onRotateLeft,
                modifier = Modifier.weight(1f),
            )
            RotateButton(
                text = "Rotate right",
                icon = R.drawable.ic_rotate_clockwise_right,
                onClick = onRotateRight,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RotateButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        modifier = modifier.height(48.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 9.dp),
        )
    }
}

/** Shown in place of the tools on a video. */
@Composable
fun VideoNotice(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Text(
        text = "Filters and adjustments aren't available for videos",
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLow, shape)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(16.dp),
    )
}

@Composable
private fun PanelLabel(text: String, isSelected: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = text,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
        modifier = modifier,
    )
}
