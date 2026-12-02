package com.example.droidmentor.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ChatEntity::class,
        MsgEntity::class,
        GeminiEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateTimeConverters::class)
abstract class DroidMentorDatabase: RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun msgDao(): MsgDao
    abstract fun geminiDao(): GeminiDao

    companion object {
        const val DBNAME = "droidmentor.db"
    }
}