package com.example.droidmentor.dependecies.services

import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.dependecies.repositories.GeminiRepository

class AiService(
    private val aiRepository: GeminiRepository
)  : AiServicesInterface {
    override fun checkAPIKey(apiKey: String): Boolean {
        TODO("Not yet implemented")
    }
}