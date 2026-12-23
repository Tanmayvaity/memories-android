package com.example.memories.core.data.data_source.room

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.memories.core.data.data_source.room.dao.MediaDao
import com.example.memories.core.data.data_source.room.dao.MemoryDao
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MediaDaoTest {

    private lateinit var db: MemoryDatabase
    private lateinit var memoryDao: MemoryDao
    private lateinit var mediaDao: MediaDao

    @Before
    fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MemoryDatabase::class.java
        ).allowMainThreadQueries().build()
        memoryDao = db.memoryDao
        mediaDao = db.mediaDao

        memoryDao.insertMemory(TestEntities.memory("visible"))
        memoryDao.insertMemory(TestEntities.memory("hidden", hidden = true))
        memoryDao.insertAllMedia(
            listOf(
                TestEntities.media("old", "visible", timeStamp = 1_000L),
                TestEntities.media("new", "visible", timeStamp = 2_000L),
                TestEntities.media("secret", "hidden", timeStamp = 3_000L),
            )
        )
    }

    @After
    fun tearDown() {
        if (::db.isInitialized) db.close()
    }

    @Test
    fun getMediaPaged_visible_leavesOutHiddenMemories_newestFirst() = runTest {
        assertEquals(listOf("new", "old"), pagedIds(hidden = false))
    }

    @Test
    fun getMediaPaged_hidden_returnsOnlyHiddenMemories() = runTest {
        assertEquals(listOf("secret"), pagedIds(hidden = true))
    }

    @Test
    fun observeMedia_returnsTheSameMediaAsThePagedQuery() = runTest {
        assertEquals(setOf("new", "old"), mediaDao.observeMedia(false).first().map { it.mediaId }.toSet())
        assertEquals(setOf("secret"), mediaDao.observeMedia(true).first().map { it.mediaId }.toSet())
    }

    private suspend fun pagedIds(hidden: Boolean): List<String> {
        val page = mediaDao.getMediaPaged(hidden).load(
            PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)
        ) as PagingSource.LoadResult.Page
        return page.data.map { it.mediaId }
    }
}
