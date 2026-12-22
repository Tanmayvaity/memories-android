package com.example.memories.feature.feature_other

import com.example.memories.core.domain.model.DailyStat
import com.example.memories.core.domain.model.MediaBreakdown
import com.example.memories.feature.feature_other.domain.AnalyticsCalculator
import com.example.memories.feature.feature_other.domain.model.AnalyticsData
import com.example.memories.feature.feature_other.domain.model.AnalyticsPeriod
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class AnalyticsCalculatorTest {

    private val defaultLocale = Locale.getDefault()
    private val stats = listOf(
        DailyStat(day = "2023-01-02", count = 1, words = 20),
        DailyStat(day = "2026-11-24", count = 3, words = 100),
        DailyStat(day = "2026-11-25", count = 2, words = 5)
    )

    @Before
    fun useEnglishMonthNames() = Locale.setDefault(Locale.ENGLISH)

    @After
    fun restoreLocale() = Locale.setDefault(defaultLocale)

    private fun compute(
        period: AnalyticsPeriod = AnalyticsPeriod.WEEK,
        dailyStats: List<DailyStat> = stats
    ): AnalyticsData = AnalyticsCalculator.compute(
        dailyStats = dailyStats,
        media = MediaBreakdown(0, 0, 0),
        topTags = emptyList(),
        total = dailyStats.sumOf { it.count },
        period = period,
        today = LocalDate.of(2026, 11, 25)
    )

    @Test
    fun sinceIsTheOldestDayAndWordsAreSummedOverAllDays() {
        val data = compute()

        assertEquals(LocalDate.of(2023, 1, 2), data.since)
        assertEquals(125, data.totalWords)
    }

    @Test
    fun noStatsMeansNoSinceDate() {
        assertNull(compute(dailyStats = emptyList()).since)
    }

    @Test
    fun weeklyBucketsAreNamedOnlyWhereTheMonthChanges() {
        val weeks = compute().perPeriod

        assertEquals(listOf("Oct", "", "", "", "Nov", "", "", ""), weeks.map { it.label })
        assertEquals(5, weeks.last().count)
    }

    @Test
    fun everySecondMonthIsNamedEndingWithTheCurrentOne() {
        val months = compute(AnalyticsPeriod.MONTH).perPeriod

        assertEquals(
            listOf("", "Jan", "", "Mar", "", "May", "", "Jul", "", "Sep", "", "Nov"),
            months.map { it.label }
        )
        assertEquals(5, months.last().count)
    }
}
