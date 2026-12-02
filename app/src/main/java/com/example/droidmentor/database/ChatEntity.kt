package com.example.droidmentor.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "chat"
)
data class ChatEntity (
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "createdDate")
    val createdDate: LocalDateTime,
    @ColumnInfo(name = "lastDateModified")
    val lastDateModified: LocalDateTime
)