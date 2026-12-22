package com.example.memories.feature.feature_feed.presentation.common

import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.feature.feature_feed.domain.model.SortType

/** The day a memory is listed under, or null when the list isn't sorted by date. */
fun MemoryModel.groupDay(sortType: SortType): Long? = when (sortType) {
    SortType.DateAdded -> timeStamp
    SortType.CreatedForDate -> memoryForTimeStamp
    SortType.Title -> null
}
