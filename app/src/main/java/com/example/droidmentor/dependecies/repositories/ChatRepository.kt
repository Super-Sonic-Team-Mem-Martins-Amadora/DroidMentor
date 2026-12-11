package com.example.droidmentor.dependecies.repositories

import androidx.room.withTransaction
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.exceptions.ChatNotFound
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.database.persistingFlow
import com.example.droidmentor.database.persistingSuspend
import com.example.droidmentor.database.toChat
import com.example.droidmentor.database.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class ChatRepository(
    private val database: DroidMentorDatabase
): ChatRepositoryInterface {

    private val chatDao = database.chatDao()

    override fun getChats(nOfChats: Int?): Flow<List<Chat>> =
         chatDao.getChats(nOfChats)
            .map { list -> list.map { entity -> entity.toChat() }}
            .persistingFlow("Error while retrieving the chats")


    override suspend fun addChat(chat: Chat) =
        persistingSuspend("Error Adding the Chat ${chat.id}") {
            chatDao.addChat(chat.toEntity())
        }


    override fun getChatFlow(chatId: String): Flow<Chat> =
         chatDao.getChatFlow(chatId)
            .map { entity -> entity?.toChat() ?: throw ChatNotFound("Chat with $chatId not found") }
            .persistingFlow("Error while retrieving the chat $chatId")


    override suspend fun getChat(chatId: String): Chat =
        persistingSuspend("Error Getting the Chat $chatId") {
            chatDao.getChat(chatId)?.toChat() ?: throw ChatNotFound("Chat with $chatId not found")
        }


    override suspend fun deleteChat(chatId: String) =
        persistingSuspend("Error Deleting Chat $chatId") {
            chatDao.deleteChat(chatId)
        }


    override suspend fun changeTitle(
        chatId: String,
        title: String
    ): Chat
        = persistingSuspend("Error Changing the title of the Chat $chatId") {
            updateAndGet(chatId) { chatDao.changeTitle(chatId,title) }
        }

    override suspend fun updateLastModified(chatId: String) =
        persistingSuspend("Error updating last modified of the Chat $chatId") {
            chatDao.updateLastModified(chatId, LocalDateTime.now())
        }

    override suspend fun changeModel(
        chatId: String,
        model: String
    ): Chat = persistingSuspend("Error Changing the model of the Chat $chatId") {
        updateAndGet(chatId) { chatDao.changeModel(chatId,model) }
    }

    private suspend fun updateAndGet(chatId: String, update: suspend () -> Unit): Chat =
        database.withTransaction {
            update()
            chatDao.getChat(chatId)?.toChat() ?: throw ChatNotFound("Chat with $chatId not found")
        }

}