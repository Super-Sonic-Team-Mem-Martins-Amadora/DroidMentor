package com.example.droidmentor.dependecies.services

import com.example.droidmentor.adapters.gemini.GeminiApi
import com.example.droidmentor.adapters.gemini.rpmByModel
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.dependecies.repositories.GeminiRepository

class GeminiService(
    private val geminiRepository: GeminiRepository,
    private val chatRepository: ChatRepositoryInterface,
    private val msgRepository: MsgRepositoryInterface,
    private val api: GeminiApi
) : AiServicesInterface {
    override suspend fun checkAPIKey(apiKey: String): Boolean =
        api.checkAPIkey(apiKey)


    override suspend fun sendMsg(chat: String, input: String): String {
        TODO("Not yet implemented")
    }

    override fun getModels(): Set<String> =
        return rpmByModel.keys

}