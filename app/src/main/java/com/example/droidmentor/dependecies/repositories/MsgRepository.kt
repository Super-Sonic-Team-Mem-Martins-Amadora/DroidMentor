package com.example.droidmentor.dependecies.repositories

import com.example.core.domain.Msg
import com.example.core.repositoriesinterfaces.MsgRepositoryInterface
import kotlinx.coroutines.flow.Flow

class MsgRepository(): MsgRepositoryInterface {
    override fun getMsgs(chatId: String): Flow<List<Msg>> {
        TODO("Not yet implemented")
    }

    override fun addMsg(msg: Msg) {
        TODO("Not yet implemented")
    }

    override fun deleteMsgs(msgIds: List<String>) {
        TODO("Not yet implemented")
    }
}