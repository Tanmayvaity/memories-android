package com.example.memories.core.domain.repository

import com.example.memories.core.domain.model.TagModel
import com.example.memories.feature.feature_feed.domain.model.SortOrder
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import com.example.memories.feature.feature_feed.presentation.tags.SortBy
import kotlinx.coroutines.flow.Flow

interface TagRepository {
    suspend fun insertTag(tag: TagModel)
    fun fetchTags(): Flow<List<TagModel>>

    suspend fun fetchTagsByLabel(label: String): Flow<List<TagModel>>

    suspend fun getTagByLabel(label: String): TagModel?

    suspend fun updateTag(id: String, label: String, color: String)

    suspend fun deleteTag(id: String)

    fun getTagsWithMemoryCount(
        sortOrder: SortOrder,
        sortBy: SortBy,
        query: String
    ): Flow<List<TagWithMemoryCountModel>>


    fun getTagsWithMemoryCountBySearch(
        query: String
    ): Flow<List<TagWithMemoryCountModel>>

    fun getTagMemoryCount(id: String): Flow<Int>

    suspend fun updateOwner(ownerId: String)
}