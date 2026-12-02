package com.example.droidmentor.database

import androidx.room.TypeConverter
import java.time.LocalDateTime

class DateTimeConverters {

    @TypeConverter
    fun fromLocalDateTime(date: LocalDateTime): String = date.toString()

    @TypeConverter
    fun toLocalDateTime(iso: String): LocalDateTime = LocalDateTime.parse(iso)
}