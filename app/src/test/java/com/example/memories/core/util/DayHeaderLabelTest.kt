package com.example.memories.core.util

import java.util.Calendar
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DayHeaderLabelTest {

    private val defaultLocale = Locale.getDefault()
    private val now = at(2026, Calendar.NOVEMBER, 25, hour = 18)

    @Before
    fun setUp() = Locale.setDefault(Locale.ENGLISH)

    @After
    fun tearDown() = Locale.setDefault(defaultLocale)

    @Test
    fun labelGrowsWithDistanceFromNow() {
        assertEquals("Wed · Today", at(2026, Calendar.NOVEMBER, 25).dayHeaderLabel(now))
        assertEquals("Tue", at(2026, Calendar.NOVEMBER, 24).dayHeaderLabel(now))
        assertEquals("Fri · Aug", at(2026, Calendar.AUGUST, 14).dayHeaderLabel(now))
        assertEquals("Tue · Nov 2025", at(2025, Calendar.NOVEMBER, 25).dayHeaderLabel(now))
    }

    @Test
    fun isSameDayAs_ignoresTimeButNotYear() {
        assertTrue(at(2026, Calendar.NOVEMBER, 25, hour = 0).isSameDayAs(now))
        assertFalse(at(2026, Calendar.NOVEMBER, 24, hour = 23).isSameDayAs(now))
        assertFalse(at(2025, Calendar.NOVEMBER, 25).isSameDayAs(now))
    }

    private fun at(year: Int, month: Int, day: Int, hour: Int = 9): Long =
        Calendar.getInstance().apply { set(year, month, day, hour, 0, 0) }.timeInMillis
}
