package com.example.memories.core.data.data_source.room.converters

import androidx.room.TypeConverter
import java.time.LocalDate

/** Stores a date as "yyyy-MM-dd" text, which also sorts in date order. */
class LocalDateConverter {

    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)
}
