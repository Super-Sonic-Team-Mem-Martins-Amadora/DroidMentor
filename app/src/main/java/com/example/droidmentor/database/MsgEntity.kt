package com.example.droidmentor.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.droidmentor.core.domain.Msg

@Entity(
    tableName = "msg",
    indices = [
        Index(value = ["chatId"]),
        Index(value = ["chatId", "chat_order"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MsgEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "chatId")
    val chatId: String,
    @ColumnInfo(name = "chat_order")
    val order: Int,
    @ColumnInfo(name = "content")
    val content: String,
    @ColumnInfo(name = "isUser")
    val isUser: Boolean
)

fun MsgEntity.toMsg(): Msg = Msg(
    id = id,
    chatId = chatId,
    order = order,
    content = content,
    isUser = isUser
)

fun Msg.toEntity(): MsgEntity = MsgEntity(
    id = id,
    chatId = chatId,
    order = order,
    content = content,
    isUser = isUser
)