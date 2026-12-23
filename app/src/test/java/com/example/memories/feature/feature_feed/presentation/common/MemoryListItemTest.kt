package com.example.memories.feature.feature_feed.presentation.common

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.isSameMonthAs
import com.example.memories.core.util.toLocalDate
import com.example.memories.feature.feature_feed.domain.model.SortType
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.time.LocalDate

class MemoryListItemTest {

    private fun time(month: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance().apply {
            clear()
            set(2026, month, day, hour, 0)
        }.timeInMillis

    private fun memory(id: String, added: Long, createdFor: LocalDate = added.toLocalDate()) = MemoryWithMediaModel(
        memory = MemoryModel(
            memoryId = id,
            title = id,
            content = "",
            timeStamp = added,
            memoryForTimeStamp = createdFor,
        )
    )

    private val memories = listOf(
        memory("a", time(Calendar.DECEMBER, 22, hour = 20)),
        memory("b", time(Calendar.DECEMBER, 22, hour = 8), createdFor = LocalDate.of(2026, 12, 1)),
        memory("c", time(Calendar.DECEMBER, 21)),
        memory("d", time(Calendar.NOVEMBER, 21)),
    )

    private suspend fun keysOf(paged: PagingData<MemoryListItem>) =
        flowOf(paged).asSnapshot().map { it.key }

    @Test
    fun `each day gets one header above its first memory`() = runTest {
        val keys = keysOf(
            PagingData.from(memories).withDateHeaders { it.groupDay(SortType.DateAdded) }
        )

        assertEquals(
            listOf("header_a", "entry_a", "entry_b", "header_c", "entry_c", "header_d", "entry_d"),
            keys,
        )
    }

    @Test
    fun `sorting by title has no headers`() = runTest {
        val keys = keysOf(
            PagingData.from(memories).withDateHeaders { it.groupDay(SortType.Title) }
        )

        assertEquals(listOf("entry_a", "entry_b", "entry_c", "entry_d"), keys)
    }

    @Test
    fun `months get one header each`() = runTest {
        val keys = keysOf(
            PagingData.from(memories).withDateHeaders(LocalDate::isSameMonthAs) { it.memoryForTimeStamp }
        )

        assertEquals(
            listOf("header_a", "entry_a", "entry_b", "entry_c", "header_d", "entry_d"),
            keys,
        )
    }

    @Test
    fun `an empty list has no headers`() = runTest {
        val keys = keysOf(
            PagingData.from(emptyList<MemoryWithMediaModel>()).withDateHeaders { it.memoryForTimeStamp }
        )

        assertEquals(emptyList<String>(), keys)
    }
}
