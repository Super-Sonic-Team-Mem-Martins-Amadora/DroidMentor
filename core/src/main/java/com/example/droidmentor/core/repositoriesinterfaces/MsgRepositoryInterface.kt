package com.example.droidmentor.core.repositoriesinterfaces

import com.example.droidmentor.core.domain.Msg
import kotlinx.coroutines.flow.Flow

interface MsgRepositoryInterface {

    fun getMsgs(chatId: String): Flow<List<Msg>>

    suspend fun addMsg(msg: Msg)

    suspend fun getMsg(msgId: String): Msg?

    suspend fun getLastMsg(chatId: String): Msg

    suspend fun getLastMsgAi(chatId: String): Msg?

    suspend fun deleteMsgs(msgIds: List<String>)

}