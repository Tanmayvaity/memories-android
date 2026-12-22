package com.example.memories.feature.feature_other.domain.model


data class StorageStats(
    val appBytes : Long,
    val dataBytes : Long,
    val cacheBytes : Long,
    val total : Long
) {
    /** Everything the user saved: the app's data without its cache. */
    val userBytes: Long get() = (dataBytes - cacheBytes).coerceAtLeast(0L)
}
