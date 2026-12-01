package com.example.droidmentor.dependecies.repositories

import com.example.core.domain.Chat
import com.example.core.repositoriesinterfaces.ChatRepositoryInterface
import kotlinx.coroutines.flow.Flow

class ChatRepository(): ChatRepositoryInterface {

    override fun getChats(nOfChats: Int?): Flow<List<Chat>> {
        TODO("Not yet implemented")
    }

    override fun addChat(chat: Chat) {
        TODO("Not yet implemented")
    }

    override fun getChat(chatId: String): Chat {
        TODO("Not yet implemented")
    }

    override fun deleteChat(chatId: String) {
        TODO("Not yet implemented")
    }

    override fun changeTitle(
        chatId: String,
        title: String
    ): Chat {
        TODO("Not yet implemented")
    }
}