package com.example.memories.core.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

class MemoryDateTest {

    private val originalZone = TimeZone.getDefault()

    @After
    fun tearDown() = TimeZone.setDefault(originalZone)

    @Test
    fun datePickerMillis_giveThePickedDayInAnyZone() {
        val picked = Instant.parse("2026-09-20T00:00:00Z").toEpochMilli()

        for (zone in listOf("Asia/Kolkata", "America/New_York", "Pacific/Auckland", "UTC")) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone))

            assertEquals(zone, LocalDate.of(2026, 9, 20), picked.datePickerMillisToLocalDate())
        }
    }

    @Test
    fun toLocalDate_usesTheGivenZone() {
        val moment = Instant.parse("2026-12-23T20:00:00Z").toEpochMilli()

        assertEquals(LocalDate.of(2026, 12, 24), moment.toLocalDate(ZoneId.of("Asia/Kolkata")))
        assertEquals(LocalDate.of(2026, 12, 23), moment.toLocalDate(ZoneId.of("America/New_York")))
    }
}
