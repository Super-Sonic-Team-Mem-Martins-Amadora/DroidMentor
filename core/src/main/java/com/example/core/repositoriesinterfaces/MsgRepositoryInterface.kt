package com.example.core.repositoriesinterfaces

import com.example.core.domain.Msg
import kotlinx.coroutines.flow.Flow

interface MsgRepositoryInterface {

    fun getMsgs(chatId: String): Flow<List<Msg>>

    fun addMsg(msg: Msg)

    fun deleteMsgs(msgIds: List<String>)

}