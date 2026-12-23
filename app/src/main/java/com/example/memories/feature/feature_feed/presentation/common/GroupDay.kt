package com.example.memories.feature.feature_feed.presentation.common

import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.util.toLocalDate
import com.example.memories.feature.feature_feed.domain.model.SortType
import java.time.LocalDate

/** The day a memory is listed under, or null when the list isn't sorted by date. */
fun MemoryModel.groupDay(sortType: SortType): LocalDate? = when (sortType) {
    SortType.DateAdded -> timeStamp.toLocalDate()
    SortType.CreatedForDate -> memoryForTimeStamp
    SortType.Title -> null
}
