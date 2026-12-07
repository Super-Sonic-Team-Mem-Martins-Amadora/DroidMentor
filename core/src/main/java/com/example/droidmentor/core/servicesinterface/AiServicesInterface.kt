package com.example.droidmentor.core.servicesinterface

import com.example.droidmentor.core.domain.Chat

interface AiServicesInterface {
    suspend fun checkAPIKey(apiKey : String) : Boolean

    suspend fun sendMsg(chat: Chat, input: String): String

    fun getModels(): Set<String>

    fun getDefaultModel(): String

    suspend fun getAiTitle(firstMessage: String): String
}