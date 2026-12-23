package com.example.memories.core.data.data_source.room

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.memories.core.data.data_source.room.database.DatabaseCleaner
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseCleanerTest {

    private lateinit var db: MemoryDatabase
    private lateinit var cleaner: DatabaseCleaner

    @Before
    fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MemoryDatabase::class.java
        ).build()
        cleaner = DatabaseCleaner(db)

        val shared = TestEntities.tag("shared", "family")
        val visibleOnly = TestEntities.tag("visibleOnly", "work")
        val unused = TestEntities.tag("unused", "later")
        db.tagDao.insertTags(listOf(shared, visibleOnly, unused))
        db.memoryDao.insertMemoryWithMediaAndTag(
            TestEntities.memory("visible", hidden = false),
            listOf(TestEntities.media("v1", "visible")),
            listOf(shared, visibleOnly),
        )
        db.memoryDao.insertMemoryWithMediaAndTag(
            TestEntities.memory("secret", hidden = true),
            listOf(TestEntities.media("s1", "secret")),
            listOf(shared),
        )
        db.searchDao.insertSearch(TestEntities.search("secret", timeStamp = 1L))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun deleteAllExceptHidden_removesWhatTheSummaryCountsAndKeepsTheRest() = runTest {
        assertEquals(listOf("v1"), db.mediaDao.getAllVisibleMedia().map { it.mediaId })
        assertEquals(2, db.tagDao.getTagCountWithoutHiddenMemories())

        cleaner.deleteAllExceptHidden()

        assertEquals(0, db.memoryDao.getTotalMemoryCount().first())
        val kept = db.memoryDao.getMemoryById("secret").first()!!
        assertEquals(listOf("shared"), kept.tags.map { it.tagId })
        assertEquals(listOf("s1"), db.mediaDao.getAllMedia().map { it.mediaId })
        assertEquals(listOf("shared"), db.tagDao.getAllTags().first().map { it.tagId })
        assertTrue(db.searchDao.fetchRecentSearch().first().isEmpty())
    }

    @Test
    fun deleteEverything_removesHiddenMemoriesToo() = runTest {
        withContext(Dispatchers.IO) { cleaner.deleteEverything() }

        assertEquals(0, db.memoryDao.getHiddenMemoryCount().first())
        assertTrue(db.mediaDao.getAllMedia().isEmpty())
        assertEquals(0, db.tagDao.getTagCount())
        assertTrue(db.searchDao.fetchRecentSearch().first().isEmpty())
    }
}
