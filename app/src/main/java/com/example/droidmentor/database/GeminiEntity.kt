package com.example.droidmentor.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gemini",
    indices = [
        Index(value = ["interactionId"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = MsgEntity::class,
            parentColumns = ["id"],
            childColumns = ["msgId"],
            onDelete = ForeignKey.CASCADE
    )]
)
data class GeminiEntity(
    @PrimaryKey
    @ColumnInfo(name = "msgId")
    val msgId: String,
    @ColumnInfo(name = "interactionId")
    val interactionId: String
)