package com.example.memories.core.data.data_source.room.dao

import com.example.memories.core.domain.model.LOCAL_OWNER
import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.memories.core.data.data_source.room.Entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Query("SELECT * FROM MediaEntity")
    suspend fun getAllMedia(): List<MediaEntity>

    /** Media of the memories that aren't hidden. */
    @Query("SELECT * FROM MediaEntity WHERE memory_id IN (SELECT memory_id FROM MemoryEntity WHERE hidden = 0)")
    suspend fun getAllVisibleMedia(): List<MediaEntity>

    @Query("SELECT * FROM MediaEntity WHERE favourite = 1")
    suspend fun getAllFavouriteMedia(): List<MediaEntity>

    @Query("SELECT * FROM MediaEntity WHERE hidden = 1")
    suspend fun getAllHiddenMedia(): List<MediaEntity>

    /** Media of either the hidden or the visible memories, newest first. */
    @Query("""
        SELECT media.* FROM MediaEntity AS media
        INNER JOIN MemoryEntity AS memory ON media.memory_id = memory.memory_id
        WHERE memory.hidden = :hidden
        ORDER BY media.time_stamp DESC
    """)
    fun getMediaPaged(hidden: Boolean): PagingSource<Int, MediaEntity>

    /** The same media as [getMediaPaged], all at once. */
    @Query("SELECT * FROM MediaEntity WHERE memory_id IN (SELECT memory_id FROM MemoryEntity WHERE hidden = :hidden)")
    fun observeMedia(hidden: Boolean): Flow<List<MediaEntity>>

    @Query("UPDATE MediaEntity SET favourite = :favourite WHERE media_id = :mediaId")
    suspend fun updateMediaFavourite(mediaId: String, favourite: Boolean)

    /** Claims rows not yet owned by any account; rows owned by another user are left untouched. */
    @Query("UPDATE MediaEntity SET owner = :ownerId WHERE owner = '$LOCAL_OWNER'")
    suspend fun updateOwner(ownerId: String)

//    @Insert
//    suspend fun insertAllMedia(mediaList: List<MediaEntity>)

}