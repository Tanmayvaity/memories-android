package com.example.memories.core.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class DayHeaderLabelTest {

    private val defaultLocale = Locale.getDefault()
    private val today = LocalDate.of(2026, 11, 25)

    @Before
    fun setUp() = Locale.setDefault(Locale.ENGLISH)

    @After
    fun tearDown() = Locale.setDefault(defaultLocale)

    @Test
    fun labelGrowsWithDistanceFromToday() {
        assertEquals("Wed · Today", LocalDate.of(2026, 11, 25).dayHeaderLabel(today))
        assertEquals("Tue", LocalDate.of(2026, 11, 24).dayHeaderLabel(today))
        assertEquals("Fri · Aug", LocalDate.of(2026, 8, 14).dayHeaderLabel(today))
        assertEquals("Tue · Nov 2025", LocalDate.of(2025, 11, 25).dayHeaderLabel(today))
    }
}
