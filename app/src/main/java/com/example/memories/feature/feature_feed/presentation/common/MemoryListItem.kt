package com.example.memories.feature.feature_feed.presentation.common

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import java.time.LocalDate
import java.time.YearMonth

/** One row of a memory list that is split up by date headers. */
sealed interface MemoryListItem {
    val key: String

    /** [headerDate] is the date the memory is listed under, or null when the list has no headers. */
    data class Entry(
        val memory: MemoryWithMediaModel,
        val headerDate: LocalDate? = null,
    ) : MemoryListItem {
        override val key get() = "entry_${memory.memory.memoryId}"
    }

    data class DateHeader(val date: LocalDate, val anchorId: String) : MemoryListItem {
        override val key get() = "header_$anchorId"
    }
}

/**
 * Inserts a [MemoryListItem.DateHeader] wherever [isSameGroup] says the date changed.
 * [dateOf] picks the date the list is sorted by; null means no header.
 */
fun PagingData<MemoryWithMediaModel>.withDateHeaders(
    isSameGroup: (LocalDate, LocalDate) -> Boolean = { a, b -> a == b },
    dateOf: (MemoryModel) -> LocalDate?,
): PagingData<MemoryListItem> =
    map { MemoryListItem.Entry(memory = it, headerDate = dateOf(it.memory)) }
        .insertSeparators<MemoryListItem.Entry, MemoryListItem> { before, after ->
            val date = after?.headerDate ?: return@insertSeparators null
            val previousDate = before?.headerDate
            if (previousDate == null || !isSameGroup(previousDate, date)) {
                MemoryListItem.DateHeader(date = date, anchorId = after.memory.memory.memoryId)
            } else {
                null
            }
        }

@RequiresApi(Build.VERSION_CODES.O)
fun MemoryListItem.yearMonth(): YearMonth = YearMonth.from(
    when (this) {
        is MemoryListItem.Entry -> memory.memory.memoryForTimeStamp!!
        is MemoryListItem.DateHeader -> date
    }
)
