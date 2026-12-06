package com.example.droidmentor.adapters.gemini

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiRequest(
    val model: String,
    val input: String,
    @SerialName("previous_interaction_id")
    val previousInteractionId: String? = null
)