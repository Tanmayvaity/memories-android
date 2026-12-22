package com.example.memories.feature.feature_other.presentation.screens.analytics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.MediaBreakdown
import com.example.memories.feature.feature_other.domain.model.PeriodCount
import com.example.memories.feature.feature_other.domain.model.WordPoint
import com.example.memories.ui.theme.ChartBlue
import com.example.memories.ui.theme.ChartBlueDark
import com.example.memories.ui.theme.ChartOlive
import com.example.memories.ui.theme.ChartOliveDark
import com.example.memories.ui.theme.Clay
import com.example.memories.ui.theme.OnClayTintDark
import java.text.NumberFormat

private val ChartHeight = 96.dp
private val BarGap = 6.dp

/** 1204 as "1,204", in the phone's locale. */
internal fun Int.grouped(): String = NumberFormat.getIntegerInstance().format(this)

/** Vertical bars, one per period. The highest one is darker and shows its count. */
@Composable
fun MemoriesBarChart(
    data: List<PeriodCount>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val max = data.maxOfOrNull { it.count } ?: 0
    val peakIndex = if (max > 0) data.indexOfLast { it.count == max } else -1

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Highest: ${max.grouped()}" }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(BarGap)) {
            data.forEachIndexed { index, point ->
                val isPeak = index == peakIndex
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isPeak) point.count.grouped() else "",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        softWrap = false,
                        overflow = TextOverflow.Visible
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ChartHeight),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(point.count / max.coerceAtLeast(1).toFloat())
                                .background(
                                    color = if (isPeak) colors.primary else colors.secondary,
                                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )
                    }
                }
            }
        }
        ChartAxis(labels = data.map { it.label })
    }
}

/** Line chart of the words written per period. */
@Composable
fun WordTrendChart(
    data: List<WordPoint>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    val max = data.maxOfOrNull { it.words } ?: 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Highest: ${max.grouped()} words" }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(ChartHeight)
        ) {
            if (data.size < 2) return@Canvas
            // Each point sits above the middle of its slot, in line with the bars and labels.
            val gap = BarGap.toPx()
            val slot = (size.width - gap * (data.size - 1)) / data.size
            val dotRadius = 3.dp.toPx()
            val plotHeight = size.height - dotRadius
            val points = data.mapIndexed { index, point ->
                Offset(
                    x = index * (slot + gap) + slot / 2,
                    y = size.height - plotHeight * (point.words / max.coerceAtLeast(1).toFloat())
                )
            }
            val line = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val fill = Path().apply {
                addPath(line)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }
            drawPath(fill, color = lineColor.copy(alpha = 0.08f))
            drawPath(line, color = lineColor, style = Stroke(width = 2.dp.toPx()))
            points.forEach { drawCircle(lineColor, radius = dotRadius, center = it) }
        }
        ChartAxis(labels = data.map { it.label })
    }
}

/** The baseline and one label slot per bucket. */
@Composable
private fun ChartAxis(labels: List<String>) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    Row(
        modifier = Modifier.padding(top = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(BarGap)
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
        }
    }
}

/** Stacked horizontal bar with a legend for photos, videos and text-only memories. */
@Composable
fun MediaBreakdownBar(
    media: MediaBreakdown,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalTheme.current
    val series = listOf(
        Triple("Photos", media.photo, if (isDark) OnClayTintDark else Clay),
        Triple("Videos", media.video, if (isDark) ChartBlueDark else ChartBlue),
        Triple("Text only", media.textOnly, if (isDark) ChartOliveDark else ChartOlive)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            series.filter { (_, count, _) -> count > 0 }.forEach { (_, count, color) ->
                Box(
                    modifier = Modifier
                        .weight(count.toFloat())
                        .fillMaxHeight()
                        .background(color, RoundedCornerShape(2.dp))
                )
            }
        }
        Column(
            modifier = Modifier.padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            series.forEach { (label, count, color) -> LegendRow(color, label, count) }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, count: Int) {
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = count.grouped(),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
