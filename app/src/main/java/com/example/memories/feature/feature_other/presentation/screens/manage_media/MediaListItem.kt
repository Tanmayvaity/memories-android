package com.example.memories.feature.feature_other.presentation.screens.manage_media

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.util.toYearMonth
import java.time.YearMonth

/** One item of the media grid that is split up by month headers. */
sealed interface MediaListItem {
    val key: String

    data class Entry(val media: MediaModel) : MediaListItem {
        override val key get() = "entry_${media.mediaId}"
    }

    data class MonthHeader(val month: YearMonth) : MediaListItem {
        override val key get() = "header_$month"
    }
}

/** Inserts a [MediaListItem.MonthHeader] above each month's media; the list must be sorted by time. */
fun PagingData<MediaModel>.withMonthHeaders(): PagingData<MediaListItem> =
    map { MediaListItem.Entry(it) }
        .insertSeparators<MediaListItem.Entry, MediaListItem> { before, after ->
            val month = after?.media?.timeStamp?.toYearMonth()
            if (month == null || month == before?.media?.timeStamp?.toYearMonth()) null
            else MediaListItem.MonthHeader(month)
        }
