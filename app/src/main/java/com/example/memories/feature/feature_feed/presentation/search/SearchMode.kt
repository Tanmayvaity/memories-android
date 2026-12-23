package com.example.memories.feature.feature_feed.presentation.search

import com.example.memories.feature.feature_remote_sync.navigation.IS_REMOTE_SYNC_ENABLED

enum class SearchMode(val label: String, val placeholder: String) {
    WORDS("Words", "Search memories"),
    DESCRIBE("Describe", "Describe a memory"),
    PEOPLE("People", "Search by username");

    companion object {
        /** Modes this flavor offers; base has only [WORDS]. */
        val available: List<SearchMode> = if (IS_REMOTE_SYNC_ENABLED) entries else listOf(WORDS)
    }
}
