package com.example.memories.feature.feature_other

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.feature.feature_other.presentation.screens.manage_media.MediaListItem
import com.example.memories.feature.feature_other.presentation.screens.manage_media.withMonthHeaders
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class MediaListItemTest {

    @Test
    fun eachMonthGetsOneHeaderAboveItsMedia() = runTest {
        val december = media("a", LocalDate.of(2026, 12, 3))
        val november = media("b", LocalDate.of(2026, 11, 30))
        val sameMonth = media("c", LocalDate.of(2026, 11, 1))
        val yearBefore = media("d", LocalDate.of(2025, 11, 1))

        val items = flowOf(
            PagingData.from(listOf(december, november, sameMonth, yearBefore)).withMonthHeaders()
        ).asSnapshot()

        assertEquals(
            listOf(
                MediaListItem.MonthHeader(YearMonth.of(2026, 12)),
                MediaListItem.Entry(december),
                MediaListItem.MonthHeader(YearMonth.of(2026, 11)),
                MediaListItem.Entry(november),
                MediaListItem.Entry(sameMonth),
                MediaListItem.MonthHeader(YearMonth.of(2025, 11)),
                MediaListItem.Entry(yearBefore),
            ),
            items
        )
    }

    private fun media(id: String, date: LocalDate) = MediaModel(
        mediaId = id,
        memoryId = "m",
        uri = "file:///$id",
        timeStamp = date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
}
