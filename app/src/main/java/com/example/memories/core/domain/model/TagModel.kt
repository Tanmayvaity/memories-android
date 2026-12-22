package com.example.memories.core.domain.model

import java.util.UUID

/** Color of tags that were never given one: old tags and tags created without the color picker. */
const val DEFAULT_TAG_COLOR = "#5C564C"

data class TagModel(
    val tagId: String = UUID.randomUUID().toString(),
    val label: String,
    /** "#RRGGBB", the same format the backend stores. */
    val color: String = DEFAULT_TAG_COLOR,
)