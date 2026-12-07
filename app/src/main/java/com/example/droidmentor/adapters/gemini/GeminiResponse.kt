package com.example.droidmentor.adapters.gemini

import com.example.droidmentor.core.exceptions.NoMessageGenerated
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiResponse(
    @SerialName("id")
    val interactionId: String,
    val status: String,
    val steps: List<GeminiStep> = emptyList()
)

@Serializable
data class GeminiStep(
    val type: String,
    val content: List<GeminiContent> = emptyList()
)

@Serializable
data class GeminiContent(
    val type: String,
    val text: String = ""
)

fun GeminiResponse.getText(): String {
    if( status != "completed")
        throw NoMessageGenerated("Gemini failed to generate a message")

    val text = steps
        .filter { step -> step.type == "model_output" }
        .flatMap { it.content }
        .filter { content -> content.type == "text" }
        .joinToString("\n") { it.text }

    if(text.isBlank()) throw NoMessageGenerated("Gemini failed to generate a message")

    return text
}