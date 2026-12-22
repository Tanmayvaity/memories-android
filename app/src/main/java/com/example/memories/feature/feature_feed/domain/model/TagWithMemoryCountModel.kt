package com.example.memories.feature.feature_feed.domain.model

import com.example.memories.core.domain.model.DEFAULT_TAG_COLOR

data class TagWithMemoryCountModel(
    val tagId: String,
    val tagLabel: String,
    val memoryCount: Int,
    val color: String = DEFAULT_TAG_COLOR
)