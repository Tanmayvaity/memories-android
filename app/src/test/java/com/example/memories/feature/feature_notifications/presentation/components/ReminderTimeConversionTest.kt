package com.example.memories.feature.feature_notifications.presentation.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeConversionTest {

    @Test
    fun midnightAndNoon_showAsTwelve() {
        assertEquals(12, to12Hour(0))
        assertEquals(12, to12Hour(12))
    }

    @Test
    fun everyHour_survivesTheRoundTrip() {
        for (hour in 0..23) {
            assertEquals(hour, to24Hour(to12Hour(hour), isPm = hour >= 12))
        }
    }
}
