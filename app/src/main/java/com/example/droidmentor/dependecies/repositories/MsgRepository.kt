package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase
import kotlinx.coroutines.flow.Flow

class MsgRepository(
    private val database: DroidMentorDatabase
): MsgRepositoryInterface {

    private val msgDao = database.msgDao()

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