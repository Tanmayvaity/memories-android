package com.example.memories.feature.feature_other.domain.model

/** What "Delete all data" removes; the hidden memories only count if [includesHidden]. */
data class DeleteAllDataSummary(
    val includesHidden: Boolean,
    val memoryCount: Int,
    val hiddenMemoryCount: Int,
    val mediaCount: Int,
    val tagCount: Int,
    /** Null when the database keeps the hidden memories, so its size isn't freed. */
    val databaseBytes: Long?,
    val mediaBytes: Long,
    val isReloading: Boolean = false
) {
    val keepsHidden: Boolean get() = !includesHidden && hiddenMemoryCount > 0
    val deletesHidden: Boolean get() = includesHidden && hiddenMemoryCount > 0
}
