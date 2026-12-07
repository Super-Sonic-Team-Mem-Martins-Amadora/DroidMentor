package com.example.droidmentor.core.servicesinterface

import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg

interface AiServicesInterface {
    suspend fun checkAPIKey(apiKey : String) : Boolean

    suspend fun sendMsg(chat: Chat, input: String): String

    fun getModels(): Set<String>

    fun getDefaultModel(): String

    suspend fun getAiTitle(firstUserMessage: String, firstAIReply: String, model: String? = null): String

    suspend fun refresh(chat: Chat, messageId: String, delete: List<String>): String
}