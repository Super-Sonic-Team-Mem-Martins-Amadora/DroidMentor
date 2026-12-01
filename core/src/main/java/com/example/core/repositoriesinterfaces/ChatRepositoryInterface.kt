package com.example.core.repositoriesinterfaces

import com.example.core.domain.Chat
import kotlinx.coroutines.flow.Flow

interface ChatRepositoryInterface {

    fun getChats(nOfChats: Int? = null): Flow<List<Chat>>

    fun addChat(chat: Chat)

    fun getChat(chatId: String): Chat

    fun deleteChat(chatId: String)

    fun changeTitle(chatId: String,title: String): Chat

}