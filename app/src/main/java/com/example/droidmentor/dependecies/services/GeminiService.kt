package com.example.droidmentor.dependecies.services

import com.example.droidmentor.adapters.gemini.GeminiApi
import com.example.droidmentor.adapters.gemini.GeminiRequest
import com.example.droidmentor.adapters.gemini.getText
import com.example.droidmentor.adapters.gemini.rpmByModel
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Gemini
import com.example.droidmentor.core.domain.Msg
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


    override suspend fun sendMsg(chat: Chat, input: String): String {
        val lastMsgAi = msgRepository.getLastMsgAi(chat.id)
        val interaction = geminiRepository.getInteractionId(lastMsgAi.id)
        val requestBody = GeminiRequest(
            model = chat.model,
            input = input,
            previousInteractionId = interaction?.interactionId
        )
        val response = api.sendMsg(requestBody)
        val text = response.getText()
        val lastMsgUser = msgRepository.getLastMsg(chat.id)
        val currentMsg = Msg(
            chatId = lastMsgUser.chatId,
            order = lastMsgUser.order + 1,
            content = text,
            isUser = false
        )
        msgRepository.addMsg(currentMsg)
        geminiRepository.addInteractionId(
            Gemini(
                currentMsg.id,
                response.interactionId
            )
        )
        return text
    }

    override fun getModels(): Set<String> =
        rpmByModel.keys

    override fun getDefaultModel(): String {
        return "gemini-3.5-flash-lite"
    }

}