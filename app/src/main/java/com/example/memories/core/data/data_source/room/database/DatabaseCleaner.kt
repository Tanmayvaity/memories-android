package com.example.memories.core.data.data_source.room.database

import androidx.room.withTransaction
import javax.inject.Inject

/** Clears the tables for "Delete all data". */
class DatabaseCleaner @Inject constructor(private val db: MemoryDatabase) {

    fun deleteEverything() = db.clearAllTables()

    /** Leaves only the hidden memories with their media and tags. */
    suspend fun deleteAllExceptHidden() = db.withTransaction {
        db.searchDao.deleteAllSearch()
        db.memoryDao.deleteAllVisibleMemories()
        // Has to come last: only the tags of hidden memories are still used by then.
        db.tagDao.deleteUnusedTags()
    }
}
