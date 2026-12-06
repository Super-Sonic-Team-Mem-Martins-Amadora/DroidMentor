package com.example.droidmentor.adapters.gemini

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiResponse(
    @SerialName("id")
    val interactionId: String,
    val steps: List<GeminiStep>
)

@Serializable
data class GeminiStep(
    val content: List<GeminiContent>
)

@Serializable
data class GeminiContent(
    val text: String
)