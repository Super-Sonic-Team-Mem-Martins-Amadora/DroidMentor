package com.example.droidmentor.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MsgDao {

    @Query("SELECT * FROM msg WHERE chatId = :chatId")
    fun getMsgs(chatId: String): Flow<List<MsgEntity>>

    @Query("SELECT * FROM msg WHERE id = :msgId")
    suspend fun getMsg(msgId: String): MsgEntity?

    @Insert
    suspend fun addMsg(msg: MsgEntity)

    @Query("DELETE FROM msg WHERE id IN (:msgIds)")
    suspend fun deleteMsgs(msgIds: List<String>)

    @Query("SELECT * FROM msg WHERE chatId = :chatId ORDER BY chat_order DESC LIMIT 1")
    suspend fun getLastMsg(chatId: String): MsgEntity

    @Query("SELECT * FROM msg WHERE chatId = :chatId AND isUser = 0 ORDER BY chat_order DESC LIMIT 1")
    suspend fun getLastMsgAi(chatId: String): MsgEntity?
}