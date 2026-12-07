package com.example.droidmentor.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GeminiDao {

    @Insert
    suspend fun addInteractionId(geminiEntity: GeminiEntity)

    @Query("SELECT * FROM gemini WHERE msgId = :msgId")
    suspend fun getInteractionId(msgId: String): GeminiEntity?
}