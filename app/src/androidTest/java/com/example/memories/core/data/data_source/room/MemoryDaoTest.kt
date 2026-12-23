package com.example.memories.core.data.data_source.room

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.memories.core.data.data_source.room.Entity.MemoryEntity
import com.example.memories.core.data.data_source.room.dao.MemoryDao
import com.example.memories.core.data.data_source.room.dao.TagDao
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import com.example.memories.core.domain.model.SyncStatus
import com.example.memories.core.domain.model.Type
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MemoryDaoTest {

    private lateinit var db: MemoryDatabase
    private lateinit var dao: MemoryDao
    private lateinit var tagDao: TagDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MemoryDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        dao = db.memoryDao
        tagDao = db.tagDao
    }

    @After
    fun tearDown() {
        if (::db.isInitialized) db.close()
    }

    @Test
    fun insertMemoryWithMediaAndTag_stampsMemoryIdAndCreatesCrossRefs() = runTest {
        val memory = TestEntities.memory("m1")
        // media supplied with a different memoryId should be re-stamped to the memory's id
        val media = listOf(TestEntities.media("med1", memoryId = "wrong"))
        val tags = listOf(TestEntities.tag("t1", "work"))
        tagDao.insertTags(tags)

        dao.insertMemoryWithMediaAndTag(memory, media, tags)

        val stored = dao.getMemoryById("m1").first()!!
        assertEquals(1, stored.list.size)
        assertEquals("m1", stored.list.first().memoryId)
        assertEquals(listOf("work"), stored.tags.map { it.label })
    }

    @Test
    fun updateMemory_removesMediaNotInIncomingList() = runTest {
        val memory = TestEntities.memory("m1")
        val media = listOf(
            TestEntities.media("med1", "m1", position = 0),
            TestEntities.media("med2", "m1", position = 1),
        )
        dao.insertMemoryWithMediaAndTag(memory, media, emptyList())

        // keep only med1
        dao.updateMemory(memory, listOf(media[0]), emptyList())

        val stored = dao.getMemoryById("m1").first()!!
        assertEquals(listOf("med1"), stored.list.map { it.mediaId })
    }

    @Test
    fun updateMemory_emptyMediaListDeletesAllMedia() = runTest {
        val memory = TestEntities.memory("m1")
        dao.insertMemoryWithMediaAndTag(
            memory,
            listOf(TestEntities.media("med1", "m1")),
            emptyList(),
        )

        dao.updateMemory(memory, emptyList(), emptyList())

        val stored = dao.getMemoryById("m1").first()!!
        assertTrue(stored.list.isEmpty())
    }

    @Test
    fun updateMemory_emptyTagListDeletesAllTags() = runTest {
        val memory = TestEntities.memory("m1")
        val tags = listOf(TestEntities.tag("t1", "work"))
        tagDao.insertTags(tags)
        dao.insertMemoryWithMediaAndTag(memory, emptyList(), tags)

        dao.updateMemory(memory, emptyList(), emptyList())

        val stored = dao.getMemoryById("m1").first()!!
        assertTrue(stored.tags.isEmpty())
    }

    @Test
    fun updateMemory_replacesTagSet() = runTest {
        val memory = TestEntities.memory("m1")
        val work = TestEntities.tag("t1", "work")
        val home = TestEntities.tag("t2", "home")
        tagDao.insertTags(listOf(work, home))
        dao.insertMemoryWithMediaAndTag(memory, emptyList(), listOf(work))

        dao.updateMemory(memory, emptyList(), listOf(home))

        val stored = dao.getMemoryById("m1").first()!!
        assertEquals(listOf("home"), stored.tags.map { it.label })
    }

    @Test
    fun deleteAllHiddenMemories_onlyRemovesHidden() = runTest {
        dao.insertMemory(TestEntities.memory("visible", hidden = false))
        dao.insertMemory(TestEntities.memory("secret", hidden = true))

        dao.deleteAllHiddenMemories()

        assertNull(dao.getMemoryById("secret").first())
        assertTrue(dao.getMemoryById("visible").first() != null)
    }

    @Test
    fun getHiddenMediaUris_onlyReturnsMediaOfHiddenMemories() = runTest {
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("visible", hidden = false),
            listOf(TestEntities.media("v1", "visible")),
            emptyList(),
        )
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("secret", hidden = true),
            listOf(TestEntities.media("s1", "secret"), TestEntities.media("s2", "secret")),
            emptyList(),
        )

        assertEquals(
            setOf("content://media/s1", "content://media/s2"),
            dao.getHiddenMediaUris().toSet(),
        )
    }

    @Test
    fun searchPaged_returnsEitherVisibleOrHiddenMemories() = runTest {
        dao.insertMemory(TestEntities.memory("visible", title = "Trip", hidden = false))
        dao.insertMemory(TestEntities.memory("secret", title = "Secret trip", hidden = true))

        suspend fun search(showHidden: Boolean) =
            dao.getAllMemoriesWithMediaBySearchPaged("trip", showHidden)
                .load(PagingSource.LoadParams.Refresh(null, 10, false))
                .let { it as PagingSource.LoadResult.Page }
                .data.map { it.memory.memoryId }

        assertEquals(listOf("visible"), search(showHidden = false))
        assertEquals(listOf("secret"), search(showHidden = true))
    }

    @Test
    fun unHideAllMemories_clearsHiddenFlag() = runTest {
        dao.insertMemory(TestEntities.memory("secret", hidden = true))

        dao.unHideAllMemories()

        assertFalse(dao.getMemoryById("secret").first()!!.memory.hidden)
    }

    @Test
    fun updateHiddenAndFavourite_flipFlags() = runTest {
        dao.insertMemory(TestEntities.memory("m1"))

        dao.updateHidden("m1", true)
        dao.updateFavourite("m1", true)

        val stored = dao.getMemoryById("m1").first()!!.memory
        assertTrue(stored.hidden)
        assertTrue(stored.favourite)
    }

    @Test
    fun getRecentMemories_honoursLimitHiddenFilterAndDescOrder() = runTest {
        dao.insertMemory(TestEntities.memory("old", timeStamp = 100))
        dao.insertMemory(TestEntities.memory("mid", timeStamp = 200))
        dao.insertMemory(TestEntities.memory("new", timeStamp = 300))
        dao.insertMemory(TestEntities.memory("hidden", timeStamp = 999, hidden = true))

        val recent = dao.getRecentMemories(limit = 2).first()

        assertEquals(listOf("new", "mid"), recent.map { it.memory.memoryId })
    }

    @Test
    fun getEarliestMemoryDate_ignoresHidden() = runTest {
        dao.insertMemory(TestEntities.memory("hidden", hidden = true, memoryForTimeStamp = LocalDate.of(2020, 1, 1)))
        dao.insertMemory(TestEntities.memory("visible", hidden = false, memoryForTimeStamp = LocalDate.of(2024, 1, 1)))

        assertEquals(LocalDate.of(2024, 1, 1), dao.getEarliestMemoryDate())
    }

    @Test
    fun getMemoriesForDates_returnsThoseDaysNewestFirst() = runTest {
        val day = LocalDate.of(2026, 12, 24)
        dao.insertMemory(TestEntities.memory("morning", timeStamp = 100, memoryForTimeStamp = day))
        dao.insertMemory(TestEntities.memory("evening", timeStamp = 200, memoryForTimeStamp = day))
        dao.insertMemory(TestEntities.memory("lastYear", memoryForTimeStamp = day.minusYears(1)))
        dao.insertMemory(TestEntities.memory("otherDay", memoryForTimeStamp = day.plusDays(1)))
        dao.insertMemory(TestEntities.memory("hidden", hidden = true, memoryForTimeStamp = day))

        val memories = dao.getMemoriesForDates(listOf(day, day.minusYears(1))).first()

        assertEquals(listOf("evening", "morning", "lastYear"), memories.map { it.memory.memoryId })
    }

    @Test
    fun getDailyStats_aggregatesCountAndWordCount() = runTest {
        val day = LocalDate.of(2026, 12, 24)
        dao.insertMemory(TestEntities.memory("m1", content = "two words", memoryForTimeStamp = day))
        dao.insertMemory(TestEntities.memory("m2", content = "single", memoryForTimeStamp = day))

        val stats = dao.getDailyStats().first()

        assertEquals(1, stats.size)
        assertEquals("2026-12-24", stats.first().day)
        assertEquals(2, stats.first().count)
        assertEquals(3, stats.first().words) // 2 + 1
    }

    @Test
    fun getDailyStats_treatsEmptyContentAsZeroWords() = runTest {
        dao.insertMemory(TestEntities.memory("m1", content = "   ", memoryForTimeStamp = LocalDate.of(2026, 12, 24)))

        val stats = dao.getDailyStats().first()

        assertEquals(1, stats.size)
        assertEquals(0, stats.first().words)
    }

    @Test
    fun getMediaBreakdown_countsFilesInVisibleMemories() = runTest {
        // text only
        dao.insertMemory(TestEntities.memory("text"))
        // photo only
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("photo"),
            listOf(TestEntities.media("p1", "photo", type = Type.IMAGE_JPG)),
            emptyList(),
        )
        // video only
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("video"),
            listOf(TestEntities.media("v1", "video", type = Type.VIDEO_MP4)),
            emptyList(),
        )
        // mixed -> each file counts
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("mixed"),
            listOf(
                TestEntities.media("p2", "mixed", type = Type.IMAGE_PNG),
                TestEntities.media("v2", "mixed", type = Type.VIDEO_MP4),
            ),
            emptyList(),
        )

        // hidden -> left out
        dao.insertMemoryWithMediaAndTag(
            TestEntities.memory("hidden", hidden = true),
            listOf(TestEntities.media("p3", "hidden", type = Type.IMAGE_JPG)),
            emptyList(),
        )

        val breakdown = dao.getMediaBreakdown().first()

        assertEquals(1, breakdown.textOnly)
        assertEquals(2, breakdown.photo)
        assertEquals(2, breakdown.video)
    }

    @Test
    fun getTotalMemoryCount_excludesHidden() = runTest {
        dao.insertMemory(TestEntities.memory("a"))
        dao.insertMemory(TestEntities.memory("b"))
        dao.insertMemory(TestEntities.memory("c", hidden = true))

        assertEquals(2, dao.getTotalMemoryCount().first())
    }

    @Test
    fun getPendingSyncCount_countsOnlyOwnersUnsyncedMemories() = runTest {
        dao.insertMemory(TestEntities.memory("m1", owner = "uid-a"))
        dao.insertMemory(TestEntities.memory("m2", owner = "uid-a", syncStatus = SyncStatus.SYNC_FAILED))
        dao.insertMemory(TestEntities.memory("m3", owner = "uid-a", syncStatus = SyncStatus.UPDATE_SYNC_PENDING))
        dao.insertMemory(TestEntities.memory("m4", owner = "uid-a", syncStatus = SyncStatus.SYNCED))
        dao.insertMemory(TestEntities.memory("m5", owner = "uid-b"))
        dao.insertMemory(TestEntities.memory("m6"))

        assertEquals(3, dao.getPendingSyncCount("uid-a").first())
        assertEquals(1, dao.getPendingSyncCount("uid-b").first())
        assertEquals(0, dao.getPendingSyncCount("uid-nobody").first())
    }
}
