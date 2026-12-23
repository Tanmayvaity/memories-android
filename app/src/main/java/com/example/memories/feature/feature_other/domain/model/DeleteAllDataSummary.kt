package com.example.memories.feature.feature_other.domain.model

/** What "Delete all data" removes. [memoryCount] includes the hidden memories. */
data class DeleteAllDataSummary(
    val memoryCount: Int,
    val hiddenMemoryCount: Int,
    val mediaCount: Int,
    val tagCount: Int,
    val databaseBytes: Long,
    val mediaBytes: Long
)
