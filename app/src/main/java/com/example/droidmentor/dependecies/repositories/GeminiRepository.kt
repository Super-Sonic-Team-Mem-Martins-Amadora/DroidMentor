package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.database.DroidMentorDatabase

class GeminiRepository(
    private val database: DroidMentorDatabase
) {

    private val geminiDao = database.geminiDao()

    suspend fun addInteractionId(msgId: String,interactionId: String) {
        // TODO()
    }

    suspend fun getInteractionId(msgId: String) {
        // TODO()
    }
}