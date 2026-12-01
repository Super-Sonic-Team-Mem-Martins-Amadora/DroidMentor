package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import kotlinx.coroutines.flow.Flow

class ChatRepository(): ChatRepositoryInterface {

    override fun getChats(nOfChats: Int?): Flow<List<Chat>> {
        TODO("Not yet implemented")
    }

    override suspend fun addChat(chat: Chat) {
        TODO("Not yet implemented")
    }

    override suspend fun getChat(chatId: String): Chat {
        TODO("Not yet implemented")
    }

    override suspend fun deleteChat(chatId: String) {
        TODO("Not yet implemented")
    }

    override suspend fun changeTitle(
        chatId: String,
        title: String
    ): Chat {
        TODO("Not yet implemented")
    }
}