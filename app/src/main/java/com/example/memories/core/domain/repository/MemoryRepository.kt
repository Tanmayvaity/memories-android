package com.example.memories.core.domain.repository

import android.net.Uri
import androidx.paging.PagingData
import com.example.memories.core.domain.model.DailyStat
import com.example.memories.core.domain.model.MediaBreakdown
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MemoryModel
import com.example.memories.core.domain.model.MemoryTagCrossRefModel
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.TagModel
import com.example.memories.feature.feature_feed.domain.model.FetchType
import com.example.memories.feature.feature_feed.domain.model.SortOrder
import com.example.memories.feature.feature_feed.domain.model.SortType
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface MemoryRepository {

    suspend fun saveToInternalStorage(uriList: List<Uri>): Result<List<Uri>>

    suspend fun insertMemory(memory: MemoryModel)
    suspend fun updateMemory(
        memory: MemoryModel,
        mediaList: List<MediaModel>,
        tagList: List<TagModel>
    )

    suspend fun insertMedia(mediaList: List<MediaModel>)

    suspend fun insertMemoryWithMediaAndTag(
        memory: MemoryModel,
        mediaList: List<MediaModel>,
        tagList: List<TagModel>
    )

    suspend fun insertMemoryTagCrossRef(refs: List<MemoryTagCrossRefModel>)

    fun getMemories(
        type: FetchType,
        sortType: SortType,
        orderByType: SortOrder
    ): Flow<PagingData<MemoryWithMediaModel>>

    fun getHiddenMemories(query: String): Flow<PagingData<MemoryWithMediaModel>>

    suspend fun deleteInternalMedia(uriList: List<Uri>): Result<String>

    suspend fun getMediaUrisToDelete(memoryId: String, incomingMediaIds: List<String>): List<String>

    suspend fun updateFavouriteState(id: String, isFavourite: Boolean)

    suspend fun updateHiddenState(id: String, isHidden: Boolean)


    fun getMemoryById(id: String): Flow<MemoryWithMediaModel?>

    suspend fun delete(memory: MemoryModel): Int

    suspend fun getMemoryByTitle(query: String): Flow<List<MemoryWithMediaModel>>

    fun searchMemories(query: String, showHidden: Boolean): Flow<PagingData<MemoryWithMediaModel>>

    /** Media of either the hidden or the visible memories, newest first. */
    fun getMediaPaged(hidden: Boolean): Flow<PagingData<MediaModel>>

    /** Total bytes of the same media, for each month it was added in. */
    fun getMediaSizeByMonth(hidden: Boolean): Flow<Map<YearMonth, Long>>

    suspend fun updateMediaFavouriteState(mediaId: String, isFavourite: Boolean)


    fun getMemoryByTag(id: String): Flow<PagingData<MemoryWithMediaModel>>

    suspend fun getEarliestMemoryTimeStamp(): Long?

    suspend fun getMemoriesWithinRange(
        min: Long,
        max: Long,
    ): Flow<List<MemoryWithMediaModel>>

    fun getRecentMemories(limit: Int): Flow<List<MemoryWithMediaModel>>

    suspend fun getHiddenMediaUris(): List<String>

    suspend fun deleteAllHiddenMemories()

    suspend fun unHideAllHiddenMemories()

    fun getMemoriesByIds(ids: List<String>): Flow<List<MemoryWithMediaModel>>

    // Analytics aggregates
    fun getDailyStats(): Flow<List<DailyStat>>
    fun getMediaBreakdown(): Flow<MediaBreakdown>
    fun getTotalMemoryCount(): Flow<Int>

    fun getHiddenMemoryCount(): Flow<Int>

    suspend fun updateOwner(ownerId: String)

    fun getPendingSyncCount(ownerId: String): Flow<Int>
}