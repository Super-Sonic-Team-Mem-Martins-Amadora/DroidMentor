package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.domain.Gemini
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.database.persistingSuspend
import com.example.droidmentor.database.toEntity
import com.example.droidmentor.database.toGemini

class GeminiRepository(
    private val database: DroidMentorDatabase
) {

    private val geminiDao = database.geminiDao()

    suspend fun addInteractionId(gemini: Gemini) =
        persistingSuspend("Error Adding the Gemini with interaction ${gemini.interactionId} for msg ${gemini.msgId}") {
            geminiDao.addInteractionId(gemini.toEntity())
        }


    suspend fun getInteractionId(msgId: String): Gemini? =
        persistingSuspend("Error Getting the Gemini with  msg $msgId") {
            geminiDao.getInteractionId(msgId)?.toGemini()
        }

}