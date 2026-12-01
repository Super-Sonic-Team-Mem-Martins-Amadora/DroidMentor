package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import kotlinx.coroutines.flow.Flow

class MsgRepository(): MsgRepositoryInterface {
    override fun getMsgs(chatId: String): Flow<List<Msg>> {
        TODO("Not yet implemented")
    }

    override suspend fun addMsg(msg: Msg) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteMsgs(msgIds: List<String>) {
        TODO("Not yet implemented")
    }
}