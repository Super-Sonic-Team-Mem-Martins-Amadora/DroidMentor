package com.example.droidmentor.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.droidmentor.core.domain.Chat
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
    val lastDateModified: LocalDateTime,
    @ColumnInfo(name = "ball")
    val ball: Boolean,
    @ColumnInfo(name = "model")
    val model: String
)

fun ChatEntity.toChat(): Chat = Chat(
    id = id,
    title = title,
    createdDate = createdDate,
    lastDateModified = lastDateModified,
    ball = ball,
    model = model
)

fun Chat.toEntity(): ChatEntity = ChatEntity(
    id = id,
    title = title,
    createdDate = createdDate,
    lastDateModified = lastDateModified,
    ball = ball,
    model = model
)