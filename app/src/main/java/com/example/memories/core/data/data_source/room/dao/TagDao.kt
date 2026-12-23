package com.example.memories.core.data.data_source.room.dao

import com.example.memories.core.domain.model.LOCAL_OWNER
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.memories.core.data.data_source.room.Entity.MediaEntity
import com.example.memories.core.data.data_source.room.Entity.MemoryWithMedia
import com.example.memories.core.data.data_source.room.Entity.TagEntity
import com.example.memories.core.data.data_source.room.Entity.TagWithMemoryCount
import com.example.memories.core.data.data_source.room.Entity.TagsWithMemory
import com.example.memories.feature.feature_feed.domain.model.TagWithMemoryCountModel
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM TagEntity")
    fun getAllTags(): Flow<List<TagEntity>>

    @Query("SELECT COUNT(*) FROM TagEntity")
    suspend fun getTagCount(): Int

    @Query(
        """
        SELECT COUNT(*) FROM TagEntity WHERE tag_id NOT IN (
            SELECT mt.tag_id FROM MemoryTagCrossRef mt
            JOIN MemoryEntity m ON m.memory_id = mt.memory_id
            WHERE m.hidden = 1
        )
        """
    )
    suspend fun getTagCountWithoutHiddenMemories(): Int

    @Query("DELETE FROM TagEntity WHERE tag_id NOT IN (SELECT tag_id FROM MemoryTagCrossRef)")
    suspend fun deleteUnusedTags()

    @Transaction
    @Query("SELECT * FROM TagEntity WHERE label LIKE '%' || :label || '%'")
    fun getAllTagsByLabel(label : String): Flow<List<TagEntity>>

    @Query("SELECT * FROM TagEntity WHERE label = :label COLLATE NOCASE LIMIT 1")
    suspend fun getTagByLabel(label : String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTags(tags: List<TagEntity>)


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag : TagEntity)


    @Query("UPDATE TagEntity SET label = :label, color = :color WHERE tag_id = :id")
    suspend fun updateTag(id : String, label : String, color : String)


    @Transaction
    @Query("SELECT * FROM TagEntity where tag_id = :id")
    fun getMemoryByTag(id : String): Flow<TagsWithMemory?>


    @Transaction
    @Query("DELETE FROM TagEntity WHERE tag_id = :id")
    suspend fun deleteTag(id : String)

    @Transaction
    @Query(
        """
SELECT 
    t.tag_id,
    t.label,
    t.color,
    COUNT(m.memory_id) AS memory_count
FROM tagentity t
LEFT JOIN MemoryTagCrossRef mt 
    ON t.tag_id = mt.tag_id
LEFT JOIN MemoryEntity m 
    ON mt.memory_id = m.memory_id
    and hidden = 0
GROUP BY t.tag_id, t.label
ORDER BY memory_count DESC
        """
    )
    fun getTagsWithMemoryCount() : Flow<List<TagWithMemoryCount>>


    @Transaction
    @Query(
        """
SELECT 
    t.tag_id,
    t.label,
    t.color,
    COUNT(m.memory_id) AS memory_count
FROM tagentity t
LEFT JOIN MemoryTagCrossRef mt 
    ON t.tag_id = mt.tag_id
LEFT JOIN MemoryEntity m 
    ON mt.memory_id = m.memory_id
    and hidden = 0
GROUP BY t.tag_id, t.label
ORDER BY label DESC
        """
    )
    fun getTagsWithMemoryCountByLabel() : Flow<List<TagWithMemoryCount>>



    @Transaction
    @Query(
        """
SELECT 
    t.tag_id,
    t.label,
    t.color,
    COUNT(m.memory_id) AS memory_count
FROM tagentity t
LEFT JOIN MemoryTagCrossRef mt 
    ON t.tag_id = mt.tag_id
LEFT JOIN MemoryEntity m 
    ON mt.memory_id = m.memory_id
    and hidden = 0
GROUP BY t.tag_id, t.label
ORDER BY memory_count ASC
        """
    )
    fun getTagsWithMemoryCountAscending() : Flow<List<TagWithMemoryCount>>


    @Transaction
    @Query(
        """
SELECT 
    t.tag_id,
    t.label,
    t.color,
    COUNT(m.memory_id) AS memory_count
FROM tagentity t
LEFT JOIN MemoryTagCrossRef mt 
    ON t.tag_id = mt.tag_id
LEFT JOIN MemoryEntity m 
    ON mt.memory_id = m.memory_id
    and hidden = 0
GROUP BY t.tag_id, t.label
ORDER BY label ASC
        """
    )
    fun getTagsWithMemoryCountByLabelAscending() : Flow<List<TagWithMemoryCount>>


    @Transaction
    @Query(
        """
    SELECT 
        t.tag_id,
        t.label,
        t.color,
        COUNT(m.memory_id) AS memory_count
    FROM tagentity t
    LEFT JOIN MemoryTagCrossRef mt 
        ON t.tag_id = mt.tag_id
    LEFT JOIN MemoryEntity m 
        ON mt.memory_id = m.memory_id
        and hidden = 0
    WHERE t.label LIKE '%' || :query || '%' 
    GROUP BY t.tag_id, t.label
    ORDER BY memory_count DESC
    """
    )
    fun getTagsWithMemoryCountBySearch(query: String): Flow<List<TagWithMemoryCount>>

    /** Number of the tag's visible memories. */
    @Query(
        """
        SELECT COUNT(*)
        FROM MemoryTagCrossRef mt
        JOIN MemoryEntity m ON m.memory_id = mt.memory_id
        WHERE mt.tag_id = :id AND m.hidden = 0
        """
    )
    fun getTagMemoryCount(id: String): Flow<Int>

    /** Claims rows not yet owned by any account; rows owned by another user are left untouched. */
    @Query("UPDATE TagEntity SET owner = :ownerId WHERE owner = '$LOCAL_OWNER'")
    suspend fun updateOwner(ownerId: String)

}