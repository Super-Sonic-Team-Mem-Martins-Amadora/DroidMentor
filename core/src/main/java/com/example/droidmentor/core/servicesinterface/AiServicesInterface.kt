package com.example.droidmentor.core.servicesinterface

interface AiServicesInterface {
    suspend fun checkAPIKey(apiKey : String) : Boolean

    suspend fun sendMsg(chat: String, input: String): String

    fun getModels(): Set<String>
}