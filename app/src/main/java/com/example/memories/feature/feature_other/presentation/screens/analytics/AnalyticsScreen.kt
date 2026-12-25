package com.example.memories.feature.feature_other.presentation.screens.analytics

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.LocalTheme
import com.example.memories.core.domain.model.DailyStat
import com.example.memories.core.domain.model.MediaBreakdown
import com.example.memories.core.presentation.components.AppTopBar
import com.example.memories.core.presentation.components.AnimatedSegmentedRow
import com.example.memories.core.presentation.components.shimmerWhile
import com.example.memories.feature.feature_other.domain.AnalyticsCalculator
import com.example.memories.feature.feature_other.domain.model.AnalyticsData
import com.example.memories.feature.feature_other.domain.model.AnalyticsPeriod
import com.example.memories.feature.feature_other.domain.model.StreakInfo
import com.example.memories.feature.feature_other.domain.model.TagCount
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.CalendarHeatmap
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.MediaBreakdownBar
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.MemoriesBarChart
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.TopTagChips
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.TotalMemoriesCard
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.WordTrendChart
import com.example.memories.feature.feature_other.presentation.screens.analytics.components.grouped
import com.example.memories.feature.feature_other.presentation.viewmodels.AnalyticsState
import com.example.memories.feature.feature_other.presentation.viewmodels.AnalyticsViewModel
import com.example.memories.navigation.AppScreen
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AnalyticsRoot(
    onBack: () -> Unit,
    onNavigateToTagWithMemory: (AppScreen.TagWithMemories) -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    AnalyticsScreen(
        state = state,
        period = period,
        onPeriodChange = viewModel::setPeriod,
        onNavigateToTagWithMemory = onNavigateToTagWithMemory,
        onBack = onBack
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    state: AnalyticsState,
    period: AnalyticsPeriod,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    onNavigateToTagWithMemory: (AppScreen.TagWithMemories) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                showDivider = false,
                showNavigationIcon = true,
                onNavigationIconClick = onBack,
                title = {
                    Text(
                        text = "Insights",
                        fontFamily = Fraunces,
                        fontSize = 25.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }
    ) { innerPadding ->
        when (state) {
            is AnalyticsState.Loading -> AnalyticsContent(
                modifier = Modifier.padding(innerPadding),
                data = remember(period) { placeholderAnalytics(period) },
                period = period,
                onPeriodChange = onPeriodChange,
                onTagClick = {},
                isLoading = true
            )

            is AnalyticsState.Empty -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add some memories to see your insights",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is AnalyticsState.Data -> AnalyticsContent(
                modifier = Modifier.padding(innerPadding),
                data = state.analytics,
                period = period,
                onPeriodChange = onPeriodChange,
                onTagClick = { tag ->
                    onNavigateToTagWithMemory(
                        AppScreen.TagWithMemories(id = tag.id, tagLabel = tag.label)
                    )
                }
            )
        }
    }
}

/** Never seen: only gives the shimmer blocks the size of the real numbers and charts. */
@RequiresApi(Build.VERSION_CODES.O)
private fun placeholderAnalytics(period: AnalyticsPeriod) = AnalyticsCalculator.compute(
    dailyStats = emptyList(),
    media = MediaBreakdown(0, 0, 0),
    topTags = emptyList(),
    total = 1000,
    period = period
).copy(since = LocalDate.now(), streak = StreakInfo(100, 100))

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun AnalyticsContent(
    data: AnalyticsData,
    period: AnalyticsPeriod,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    onTagClick: (TagCount) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TotalMemoriesCard(
            total = data.total,
            since = data.since,
            totalWords = data.totalWords,
            isLoading = isLoading
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StreakCard("Current streak", data.streak.current, isLoading, Modifier.weight(1f))
            StreakCard("Longest streak", data.streak.longest, isLoading, Modifier.weight(1f))
        }

        ChartCard(
            title = if (period == AnalyticsPeriod.WEEK) "Memories per week" else "Memories per month",
            isLoading = isLoading,
            action = { PeriodToggle(period = period, onChange = onPeriodChange) }
        ) {
            MemoriesBarChart(data = data.perPeriod)
        }

        ChartCard(title = "Media breakdown", isLoading = isLoading) {
            MediaBreakdownBar(media = data.media)
        }

        TopTagChips(
            tags = data.topTags,
            onTagClick = onTagClick,
            modifier = Modifier.padding(top = 4.dp),
            isLoading = isLoading
        )

        ChartCard(title = "Activity", isLoading = isLoading) {
            CalendarHeatmap(days = data.heatmap)
        }

        ChartCard(title = "Words written", isLoading = isLoading) {
            WordTrendChart(data = data.wordTrend)
        }
    }
}

@Composable
private fun InsightCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

@Composable
private fun ChartCard(
    title: String,
    isLoading: Boolean,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    InsightCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                action?.invoke()
            }
            Box(modifier = Modifier.shimmerWhile(isLoading)) { content() }
        }
    }
}

@Composable
private fun PeriodToggle(
    period: AnalyticsPeriod,
    onChange: (AnalyticsPeriod) -> Unit,
) {
    val periods = AnalyticsPeriod.entries
    val position by animateFloatAsState(targetValue = period.ordinal.toFloat())
    AnimatedSegmentedRow(
        selectedIndex = period.ordinal,
        options = periods.map { if (it == AnalyticsPeriod.WEEK) "Weekly" else "Monthly" },
        onSelect = { onChange(periods[it]) },
        pagerPosition = position,
        modifier = Modifier
            .width(148.dp)
            .height(34.dp),
        fontSize = 11.sp
    )
}

@Composable
private fun StreakCard(
    label: String,
    days: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    InsightCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .semantics(mergeDescendants = true) {}
        ) {
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = mutedColor
            )
            Text(
                text = days.grouped(),
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .shimmerWhile(isLoading)
            )
            Text(
                text = if (days == 1) "day" else "days",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = mutedColor
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun AnalyticsScreenSample(
    darkTheme: Boolean,
    period: AnalyticsPeriod = AnalyticsPeriod.WEEK
) {
    val today = LocalDate.of(2026, 11, 29)
    val analytics = AnalyticsCalculator.compute(
        dailyStats = (0L..400L).filter { it % 9 !in 6L..7L }.map { daysAgo ->
            DailyStat(
                day = today.minusDays(daysAgo).toString(),
                count = 1 + (daysAgo * daysAgo % 5).toInt(),
                words = 40 + (daysAgo * 37 % 220).toInt()
            )
        },
        media = MediaBreakdown(textOnly = 572, photo = 1842, video = 764),
        topTags = listOf(
            TagCount("1", "travel", 124),
            TagCount("2", "family", 98),
            TagCount("3", "monsoon", 41),
            TagCount("4", "evening", 35)
        ),
        total = 1204,
        period = period,
        today = today
    )
    CompositionLocalProvider(LocalTheme provides darkTheme) {
        MemoriesTheme(darkTheme = darkTheme) {
            AnalyticsScreen(
                state = AnalyticsState.Data(analytics),
                period = period,
                onPeriodChange = {},
                onNavigateToTagWithMemory = {},
                onBack = {}
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(heightDp = 1400)
@Composable
private fun AnalyticsScreenLightPreview() {
    AnalyticsScreenSample(darkTheme = false)
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(heightDp = 1400)
@Composable
private fun AnalyticsScreenDarkPreview() {
    AnalyticsScreenSample(darkTheme = true)
}
