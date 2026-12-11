package com.example.droidmentor.core.repositoriesinterfaces

import com.example.droidmentor.core.domain.Chat
import kotlinx.coroutines.flow.Flow

interface ChatRepositoryInterface {

    fun getChats(nOfChats: Int? = null): Flow<List<Chat>>

    suspend fun addChat(chat: Chat)

    fun getChatFlow(chatId: String): Flow<Chat>

    suspend fun getChat(chatId: String): Chat

    suspend fun deleteChat(chatId: String)

    suspend fun changeTitle(chatId: String,title: String): Chat

    suspend fun updateLastModified(chatId: String)

    suspend fun changeModel(chatId: String,model: String): Chat

}