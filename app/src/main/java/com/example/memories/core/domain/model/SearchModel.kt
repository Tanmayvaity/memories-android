package com.example.memories.core.domain.model

/** The word search returns at most this many memories, newest first. */
const val SEARCH_RESULT_LIMIT = 10

data class SearchModel (
    val memoryId : String,
    val timeStamp : Long? = null
)