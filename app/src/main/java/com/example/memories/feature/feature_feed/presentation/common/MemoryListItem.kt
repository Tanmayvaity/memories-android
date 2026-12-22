package com.example.memories.feature.feature_feed.presentation.common

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.util.isSameDayAs
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** One row of a memory list that is split up by date headers. */
sealed interface MemoryListItem {
    val key: String

    /** [headerDate] is the date the memory is listed under, or null when the list has no headers. */
    data class Entry(
        val memory: MemoryWithMediaModel,
        val headerDate: Long? = null,
    ) : MemoryListItem {
        override val key get() = "entry_${memory.memory.memoryId}"
    }

    data class DateHeader(val timestamp: Long, val anchorId: String) : MemoryListItem {
        override val key get() = "header_$anchorId"
    }
}

/**
 * Inserts a [MemoryListItem.DateHeader] wherever [isSameGroup] says the date changed.
 * [dateOf] picks the date the list is sorted by; null means no header.
 */
fun PagingData<MemoryWithMediaModel>.withDateHeaders(
    isSameGroup: (Long, Long) -> Boolean = Long::isSameDayAs,
    dateOf: (MemoryModel) -> Long?,
): PagingData<MemoryListItem> =
    map { MemoryListItem.Entry(memory = it, headerDate = dateOf(it.memory)) }
        .insertSeparators<MemoryListItem.Entry, MemoryListItem> { before, after ->
            val date = after?.headerDate ?: return@insertSeparators null
            val previousDate = before?.headerDate
            if (previousDate == null || !isSameGroup(previousDate, date)) {
                MemoryListItem.DateHeader(timestamp = date, anchorId = after.memory.memory.memoryId)
            } else {
                null
            }
        }

@RequiresApi(Build.VERSION_CODES.O)
fun MemoryListItem.yearMonth(zone: ZoneId = ZoneId.systemDefault()): YearMonth {
    val timestamp = when (this) {
        is MemoryListItem.Entry -> memory.memory.memoryForTimeStamp!!
        is MemoryListItem.DateHeader -> timestamp
    }
    return YearMonth.from(Instant.ofEpochMilli(timestamp).atZone(zone))
}
