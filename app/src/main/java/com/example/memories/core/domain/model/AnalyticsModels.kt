package com.example.memories.core.domain.model

/**
 * Per-day aggregate of journaling activity (one row per active day). [day] is a local
 * "yyyy-MM-dd" string produced by the DB; [words] is an approximate, space-based word count.
 */
data class DailyStat(
    val day: String,
    val count: Int,
    val words: Int,
)

/**
 * [photo] and [video] count files, so one memory can add several. [textOnly] counts memories
 * without any media.
 */
data class MediaBreakdown(
    val textOnly: Int,
    val photo: Int,
    val video: Int,
)
