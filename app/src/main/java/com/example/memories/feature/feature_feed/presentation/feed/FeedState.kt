package com.example.memories.feature.feature_feed.presentation.feed

import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.SyncSummary
import com.example.memories.feature.feature_feed.domain.model.FetchType
import com.example.memories.feature.feature_feed.domain.model.SortOrder
import com.example.memories.feature.feature_feed.domain.model.SortType

data class FeedState(
    val type : FetchType = FetchType.ALL,
    val sortType : SortType = SortType.DateAdded,
    // The sort the list is actually using; sortType changes while the filter sheet is still open.
    val appliedSortType : SortType = SortType.DateAdded,
    val orderByType: SortOrder = SortOrder.Descending,
    val isDeleting : Boolean = false,
    // null while signed out; the card is also hidden once dismissed for this process
    val syncSummary : SyncSummary? = null,
    val isSyncCardDismissed : Boolean = false,
)
