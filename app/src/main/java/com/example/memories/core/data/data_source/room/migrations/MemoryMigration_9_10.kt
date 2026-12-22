package com.example.memories.core.data.data_source.room.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MEMORY_MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Existing tags have no color yet, so they all start with the default one.
        db.execSQL("ALTER TABLE TagEntity ADD COLUMN color TEXT NOT NULL DEFAULT '#5C564C'")
    }
}
