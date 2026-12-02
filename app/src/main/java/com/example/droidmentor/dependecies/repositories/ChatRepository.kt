package com.example.droidmentor.dependecies.repositories

import androidx.room.withTransaction
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.database.persisting
import com.example.droidmentor.database.toChat
import com.example.droidmentor.database.toEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val database: DroidMentorDatabase
): ChatRepositoryInterface {

    private val chatDao = database.chatDao()

    override fun getChats(nOfChats: Int?): Flow<List<Chat>> {
        TODO("Not yet implemented")
    }

    override suspend fun addChat(chat: Chat) {
        persisting("Error Adding the Chat ${chat.id}") {
            chatDao.addChat(chat.toEntity())
        }
    }

    override fun getChatFlow(chatId: String): Flow<Chat> {
        TODO("Not yet implemented")
    }

    override suspend fun getChat(chatId: String): Chat {
        return persisting("Error Getting the Chat $chatId") {
            chatDao.getChat(chatId).toChat()
        }
    }

    override suspend fun deleteChat(chatId: String) {
        persisting("Error Deleting Chat $chatId") {
            chatDao.deleteChat(chatId)
        }
    }

    override suspend fun changeTitle(
        chatId: String,
        title: String
    ): Chat {
        return persisting("Error Changing the title of the Chat $chatId") {
            database.withTransaction {
                chatDao.changeTitle(chatId,title)
                chatDao.getChat(chatId).toChat()
            }
        }
    }
}