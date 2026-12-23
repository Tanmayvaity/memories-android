package com.example.memories.core.data.data_source.room.dao

import com.example.memories.core.domain.model.SEARCH_RESULT_LIMIT
import com.example.memories.core.domain.model.LOCAL_OWNER
import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.memories.core.data.data_source.room.Entity.MediaEntity
import com.example.memories.core.data.data_source.room.Entity.MemoryEntity
import com.example.memories.core.data.data_source.room.Entity.MemoryTagCrossRef
import com.example.memories.core.data.data_source.room.Entity.MemoryWithMedia
import com.example.memories.core.data.data_source.room.Entity.TagEntity
import com.example.memories.core.domain.model.DailyStat
import com.example.memories.core.domain.model.MediaBreakdown
import com.example.memories.core.domain.model.MemoryWithMediaModel
import kotlinx.coroutines.flow.Flow


@Dao
interface MemoryDao {

    @Upsert
    suspend fun insertMemory(memory: MemoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedia(mediaList: List<MediaEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMemoryTagCrossRef(memoryTagCrossRef: List<MemoryTagCrossRef>)

    @Query("SELECT uri FROM MediaEntity WHERE memory_id IN (SELECT memory_id FROM MemoryEntity WHERE hidden = 1)")
    suspend fun getHiddenMediaUris(): List<String>

    @Query("DELETE FROM MemoryEntity where hidden = 1")
    suspend fun deleteAllHiddenMemories()

    @Query("DELETE FROM MemoryEntity WHERE hidden = 0")
    suspend fun deleteAllVisibleMemories()

    @Query("UPDATE MemoryEntity SET hidden = 0 WHERE hidden = 1")
    suspend fun unHideAllMemories()

    @Transaction
    suspend fun insertMemoryWithMediaAndTag(
        memory: MemoryEntity,
        mediaList: List<MediaEntity>,
        tagList: List<TagEntity>
    ) {
        insertMemory(memory)
        mediaList.map { it.copy(memoryId = memory.memoryId) }.also { insertAllMedia(it) }
        tagList.map { tag -> MemoryTagCrossRef(memory.memoryId, tag.tagId) }
            .also { insertMemoryTagCrossRef(it) }
    }

    @Transaction
    suspend fun updateMemory(
        memory: MemoryEntity,
        mediaList: List<MediaEntity>,
        tags: List<TagEntity>
    ) {
        insertMemory(memory)

        // media logic

        val incomingMediaIds = mediaList.map { it.mediaId }
        if (incomingMediaIds.isEmpty()) {
            deleteAllMediaForMemory(memory.memoryId)

        } else {
            val mediaIdsToDelete = getMediaIdsToDelete(
                memoryId = memory.memoryId,
                incomingMediaIds = incomingMediaIds
            )
            if (mediaIdsToDelete.isNotEmpty()) {
                deleteMediaByIds(mediaIdsToDelete)
            }
        }
        insertAllMedia(mediaList.map { it.copy(memoryId = memory.memoryId) })
        // tag logic
        val incomingTagsIds = tags.map { it.tagId }
        if (incomingTagsIds.isEmpty()) {
            deleteAllTagsForMemory(memory.memoryId)
            return
        }
        val tagsToRemove = getTagIdsToRemove(memory.memoryId, incomingTagsIds)
        if (tagsToRemove.isNotEmpty()) {
            deleteCrossRefs(memory.memoryId, tagsToRemove)
        }
        incomingTagsIds.map { MemoryTagCrossRef(memory.memoryId, it) }
            .also { insertMemoryTagCrossRef(it) }
    }

    @Query("DELETE FROM MediaEntity WHERE memory_id = :memoryId")
    suspend fun deleteAllMediaForMemory(memoryId: String)

    @Query("DELETE FROM MediaEntity WHERE media_id IN (:mediaIds)")
    suspend fun deleteMediaByIds(mediaIds: List<String>)

    @Query(
        """
        SELECT media_id FROM MediaEntity
        WHERE memory_id = :memoryId AND media_id NOT IN (:incomingMediaIds)
    """
    )
    suspend fun getMediaIdsToDelete(memoryId: String, incomingMediaIds: List<String>): List<String>

    @Query(
        """
        SELECT uri FROM MediaEntity
        WHERE memory_id = :memoryId AND media_id NOT IN (:incomingMediaIds)
    """
    )
    suspend fun getMediaUrisToDelete(memoryId: String, incomingMediaIds: List<String>): List<String>


    @Query(
        """
        SELECT tag_id FROM MemoryTagCrossRef
        WHERE memory_id = :memoryId AND tag_id NOT IN (:incomingTagIds)
    """
    )
    suspend fun getTagIdsToRemove(memoryId: String, incomingTagIds: List<String>): List<String>

    @Query("DELETE FROM MemoryTagCrossRef WHERE memory_id = :memoryId AND tag_id IN (:tagIds)")
    suspend fun deleteCrossRefs(memoryId: String, tagIds: List<String>)

    @Query("DELETE FROM MemoryTagCrossRef WHERE memory_id = :memoryId")
    suspend fun deleteAllTagsForMemory(memoryId: String)

    // ==================== PAGED QUERIES - ALL MEMORIES ====================

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY time_stamp DESC limit :limit")
    fun getRecentMemories(limit: Int): Flow<List<MemoryWithMedia>>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY time_stamp DESC")
    fun getAllMemoriesWithMedia(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY time_stamp ASC")
    fun getAllMemoriesWithMediaAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY memory_for_time_stamp DESC")
    fun getAllMemoriesWithMediaByMemoryForTimeStamp(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY memory_for_time_stamp ASC")
    fun getAllMemoriesWithMediaByMemoryForTimeStampAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY title COLLATE NOCASE DESC")
    fun getAllMemoriesWithMediaByTitle(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 ORDER BY title COLLATE NOCASE ASC")
    fun getAllMemoriesWithMediaByTitleAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE memory_id IN (:memoryIds) AND hidden = 0 ORDER BY memory_for_time_stamp DESC")
    fun getAllMemoriesWithMediaByTag(memoryIds: List<String>): PagingSource<Int, MemoryWithMedia>

    // ==================== PAGED QUERIES - FAVOURITES ====================

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY time_stamp DESC")
    fun getAllFavouriteMemoriesWithMedia(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY time_stamp ASC")
    fun getAllFavouriteMemoriesWithMediaAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY memory_for_time_stamp DESC")
    fun getAllFavouriteMemoriesWithMediaByMemoryForTimeStamp(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY memory_for_time_stamp ASC")
    fun getAllFavouriteMemoriesWithMediaByMemoryForTimeStampAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY title COLLATE NOCASE DESC")
    fun getAllFavouriteMemoriesWithMediaByTitle(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE favourite = 1 AND hidden = 0 ORDER BY title COLLATE NOCASE ASC")
    fun getAllFavouriteMemoriesWithMediaByTitleAscending(): PagingSource<Int, MemoryWithMedia>

    // ==================== PAGED QUERIES - HIDDEN ====================

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY time_stamp DESC")
    fun getAllHiddenMemoriesWithMedia(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY time_stamp ASC")
    fun getAllHiddenMemoriesWithMediaAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY memory_for_time_stamp DESC")
    fun getAllHiddenMemoriesWithMediaByMemoryForTimeStamp(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY memory_for_time_stamp ASC")
    fun getAllHiddenMemoriesWithMediaByMemoryForTimeStampAscending(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY title COLLATE NOCASE DESC")
    fun getAllHiddenMemoriesWithMediaByTitle(): PagingSource<Int, MemoryWithMedia>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 1 ORDER BY title COLLATE NOCASE ASC")
    fun getAllHiddenMemoriesWithMediaByTitleAscending(): PagingSource<Int, MemoryWithMedia>

    // ==================== PAGED QUERY - SEARCH ====================

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 and title LIKE '%' || :query || '%'ORDER BY time_stamp DESC LIMIT $SEARCH_RESULT_LIMIT ")
    fun getAllMemoriesWithMediaBySearch(query: String): Flow<List<MemoryWithMedia>>

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE hidden = :showHidden AND title LIKE '%' || :query || '%' ORDER BY time_stamp DESC")
    fun getAllMemoriesWithMediaBySearchPaged(query: String, showHidden: Boolean): PagingSource<Int, MemoryWithMedia>

    // hidden
    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE title LIKE '%' || :query || '%' and hidden = 1 ORDER BY time_stamp DESC")
    fun getAllHiddenMemoriesWithMediaBySearch(query: String): PagingSource<Int, MemoryWithMedia>

    // ==================== NON-PAGED QUERIES ====================

    @Transaction
    @Query("SELECT * FROM MemoryEntity WHERE memory_id = :id")
    fun getMemoryById(id: String): Flow<MemoryWithMedia?>

    @Query("UPDATE MemoryEntity SET hidden = :isHidden WHERE memory_id = :id")
    suspend fun updateHidden(id: String, isHidden: Boolean)

    @Query("UPDATE MemoryEntity SET favourite = :isFavourite WHERE memory_id = :id")
    suspend fun updateFavourite(id: String, isFavourite: Boolean)

    @Delete
    suspend fun deleteMemory(memory: MemoryEntity): Int

    @Query("SELECT MIN(memory_for_time_stamp) FROM MemoryEntity WHERE hidden = 0")
    suspend fun getEarliestMemoryTimestamp(): Long?

    @Transaction
    @Query(
        """
        SELECT * FROM MemoryEntity 
        WHERE hidden = 0 
        AND memory_for_time_stamp >= :startTimestamp 
        AND memory_for_time_stamp < :endTimestamp
        ORDER BY memory_for_time_stamp DESC
    """
    )
    fun getMemoriesBetweenTimestamps(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<List<MemoryWithMedia>>

    @Query("SELECT * FROM MemoryEntity WHERE hidden = 0 and memory_id IN (:ids)")
    fun getMemoriesByIds(ids: List<String>): Flow<List<MemoryWithMedia>>

    // ==================== ANALYTICS AGGREGATES ====================

    /** One row per active local day: memory count + approximate (space-based) word count. */
    @Query(
        """
        SELECT strftime('%Y-%m-%d', memory_for_time_stamp / 1000, 'unixepoch', 'localtime') AS day,
               COUNT(*) AS count,
               SUM(
                 CASE WHEN TRIM(content) = '' THEN 0
                      ELSE LENGTH(TRIM(content)) - LENGTH(REPLACE(TRIM(content), ' ', '')) + 1 END
               ) AS words
        FROM MemoryEntity
        WHERE hidden = 0
        GROUP BY day
        ORDER BY day
        """
    )
    fun getDailyStats(): Flow<List<DailyStat>>

    /** Photo and video files in visible memories, plus the visible memories that have no media. */
    @Query(
        """
        SELECT
          (SELECT COUNT(*) FROM MemoryEntity m WHERE m.hidden = 0
             AND NOT EXISTS (SELECT 1 FROM MediaEntity md WHERE md.memory_id = m.memory_id)) AS textOnly,
          (SELECT COUNT(*) FROM MediaEntity md JOIN MemoryEntity m ON m.memory_id = md.memory_id
             WHERE m.hidden = 0 AND md.type LIKE 'image/%') AS photo,
          (SELECT COUNT(*) FROM MediaEntity md JOIN MemoryEntity m ON m.memory_id = md.memory_id
             WHERE m.hidden = 0 AND md.type LIKE 'video/%') AS video
        """
    )
    fun getMediaBreakdown(): Flow<MediaBreakdown>

    @Query("SELECT COUNT(*) FROM MemoryEntity WHERE hidden = 0")
    fun getTotalMemoryCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM MemoryEntity WHERE hidden = 1")
    fun getHiddenMemoryCount(): Flow<Int>

    /** Claims rows not yet owned by any account; rows owned by another user are left untouched. */
    @Query("UPDATE MemoryEntity SET owner = :ownerId WHERE owner = '$LOCAL_OWNER'")
    suspend fun updateOwner(ownerId: String)

    /** Memories owned by [ownerId] that still have something to push (anything but SYNCED). */
    @Query("SELECT COUNT(*) FROM MemoryEntity WHERE owner = :ownerId AND sync_status != 'SYNCED'")
    fun getPendingSyncCount(ownerId: String): Flow<Int>
}