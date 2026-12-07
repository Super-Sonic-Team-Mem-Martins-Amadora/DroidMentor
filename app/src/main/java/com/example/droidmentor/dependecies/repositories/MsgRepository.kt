package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.database.persistingFlow
import com.example.droidmentor.database.persistingSuspend
import com.example.droidmentor.database.toEntity
import com.example.droidmentor.database.toMsg
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MsgRepository(
    private val database: DroidMentorDatabase
): MsgRepositoryInterface {

    private val msgDao = database.msgDao()

    override fun getMsgs(chatId: String): Flow<List<Msg>> =
         msgDao.getMsgs(chatId)
            .map { list -> list.map { msg -> msg.toMsg() } }
            .persistingFlow("Error while retrieving the messages")


    override suspend fun addMsg(msg: Msg) =
         persistingSuspend("Error adding message ${msg.id}") {
            msgDao.addMsg(msg.toEntity())
        }

    override suspend fun getMsg(msgId: String): Msg? =
        persistingSuspend("Error retrieving message $msgId") {
            msgDao.getMsg(msgId)?.toMsg()
        }

    override suspend fun getLastMsg(chatId: String): Msg =
        persistingSuspend("Error retrieving message from chat $chatId") {
            msgDao.getLastMsg(chatId).toMsg()
        }

    override suspend fun getLastMsgAi(chatId: String): Msg? =
        persistingSuspend("Error retrieving message from chat $chatId") {
            msgDao.getLastMsgAi(chatId)?.toMsg()
        }

    override suspend fun deleteMsgs(msgIds: List<String>) =
         persistingSuspend("Error while deleting messages") {
            msgDao.deleteMsgs(msgIds)
        }

}