package com.example.memories.core.data.data_source.room.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Changes memory_for_time_stamp from epoch millis (INTEGER) to a plain date (TEXT, "yyyy-MM-dd").
 * SQLite can't change a column's type, so the table is rebuilt and its rows are copied over.
 */
val MEMORY_MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE MemoryEntity_new (
                memory_id TEXT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                hidden INTEGER NOT NULL,
                favourite INTEGER NOT NULL,
                time_stamp INTEGER NOT NULL,
                longitude INTEGER,
                latitude INTEGER,
                memory_for_time_stamp TEXT NOT NULL,
                sync_status TEXT NOT NULL DEFAULT 'CREATE_SYNC_PENDING',
                owner TEXT NOT NULL DEFAULT 'local',
                PRIMARY KEY(memory_id)
            )
            """.trimIndent()
        )
        // 'localtime' because the old value was midnight in the phone's time zone.
        db.execSQL(
            """
            INSERT INTO MemoryEntity_new (
                memory_id, title, content, hidden, favourite, time_stamp,
                longitude, latitude, memory_for_time_stamp, sync_status, owner
            )
            SELECT memory_id, title, content, hidden, favourite, time_stamp,
                longitude, latitude,
                date(memory_for_time_stamp / 1000, 'unixepoch', 'localtime'),
                sync_status, owner
            FROM MemoryEntity
            """.trimIndent()
        )
        db.execSQL("DROP TABLE MemoryEntity")
        db.execSQL("ALTER TABLE MemoryEntity_new RENAME TO MemoryEntity")
    }
}
