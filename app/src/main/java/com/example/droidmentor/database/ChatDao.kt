package com.example.droidmentor.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface ChatDao {

    @Query("SELECT * FROM chat ORDER BY lastDateModified DESC LIMIT COALESCE(:limit,-1)")
    fun getChats(limit: Int? = null): Flow<List<ChatEntity>>

    @Insert
    suspend fun addChat(chat: ChatEntity)

    @Query("SELECT * FROM chat WHERE id = :chatId")
    fun getChatFlow(chatId: String): Flow<ChatEntity?>

    @Query("SELECT * FROM chat WHERE id = :chatId")
    suspend fun getChat(chatId: String): ChatEntity?

    @Query("DELETE FROM chat WHERE id = :chatId")
    suspend fun deleteChat(chatId: String)

    @Query("UPDATE chat SET title = :title WHERE id = :chatId")
    suspend fun changeTitle(chatId: String, title: String)

    @Query("UPDATE chat SET lastDateModified = :lastDateModified WHERE id = :chatId")
    suspend fun updateLastModified(chatId: String, lastDateModified: LocalDateTime)

    @Query("UPDATE chat SET model = :model WHERE id = :chatId")
    suspend fun changeModel(chatId: String, model: String)
}