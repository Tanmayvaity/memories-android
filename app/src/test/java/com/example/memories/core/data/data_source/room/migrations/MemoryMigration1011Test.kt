package com.example.memories.core.data.data_source.room.migrations

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Builds a version 10 database from its exported schema, then lets Room open it as version 11. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class MemoryMigration1011Test {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var database: MemoryDatabase

    @Before
    fun setUp() {
        createVersion10Database()
        database = Room.databaseBuilder(context, MemoryDatabase::class.java, DB_NAME)
            .addMigrations(MEMORY_MIGRATION_10_11)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun millisBecomeTheDateTheyShowedBefore() = runTest {
        val dates = listOf("localMidnight", "clockTime").associateWith { id ->
            database.memoryDao.getMemoryById(id).first()!!.memory.memoryForTimeStamp
        }

        assertEquals(LocalDate.of(2026, 12, 24), dates["localMidnight"])
        assertEquals(LocalDate.of(2026, 12, 24), dates["clockTime"])
    }

    @Test
    fun otherColumnsMediaAndTagsAreKept() = runTest {
        val memory = database.memoryDao.getMemoryById("localMidnight").first()!!

        assertEquals("Title", memory.memory.title)
        assertEquals(CREATED_AT, memory.memory.timeStamp)
        assertEquals("SYNCED", memory.memory.syncStatus.name)
        assertEquals("user-1", memory.memory.owner)
        assertEquals(listOf("media-1"), memory.list.map { it.mediaId })
        assertEquals(listOf("tag-1"), memory.tags.map { it.tagId })
    }

    @Test
    fun deletingAMemoryStillDeletesItsMedia() = runTest {
        val memory = database.memoryDao.getMemoryById("localMidnight").first()!!.memory
        database.memoryDao.deleteMemory(memory)

        database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM MediaEntity").use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
    }

    private fun createVersion10Database() {
        val schema = JSONObject(File(SCHEMA_10).readText()).getJSONObject("database")
        val file = context.getDatabasePath(DB_NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) db.execSQL(setup.getString(i))

            db.insertMemory("localMidnight", "2026-12-24T00:00")
            db.insertMemory("clockTime", "2026-12-24T20:14")
            db.execSQL(
                "INSERT INTO MediaEntity (media_id, memory_id, uri, hidden, favourite, time_stamp, position, type) " +
                    "VALUES ('media-1', 'localMidnight', 'uri', 0, 0, 1, 0, 'image/jpeg')"
            )
            db.execSQL("INSERT INTO TagEntity (tag_id, label) VALUES ('tag-1', 'Trip')")
            db.execSQL("INSERT INTO MemoryTagCrossRef (memory_id, tag_id) VALUES ('localMidnight', 'tag-1')")
            db.version = 10
        }
    }

    private fun SQLiteDatabase.insertMemory(id: String, memoryFor: String) {
        val millis = LocalDateTime.parse(memoryFor).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        execSQL(
            "INSERT INTO MemoryEntity (memory_id, title, content, hidden, favourite, time_stamp, " +
                "memory_for_time_stamp, sync_status, owner) VALUES (?, 'Title', 'Content', 0, 0, ?, ?, 'SYNCED', 'user-1')",
            arrayOf<Any>(id, CREATED_AT, millis)
        )
    }

    private companion object {
        const val DB_NAME = "migration-test"
        const val SCHEMA_10 =
            "schemas/com.example.memories.core.data.data_source.room.database.MemoryDatabase/10.json"
        val CREATED_AT = Instant.parse("2026-12-24T05:12:00Z").toEpochMilli()
    }
}
