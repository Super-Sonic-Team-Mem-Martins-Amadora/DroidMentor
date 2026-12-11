package com.example.droidmentor.adapters.gemini

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json


@Serializable
private data class GeminiDailyRateError(
    val error: GeminiError? = null
)

@Serializable
private data class GeminiError(
    val message: String? = null
)


private val jsonDecode = Json { ignoreUnknownKeys = true}

// Function to check if it's a daily rate Limit for that model
fun isDailyRateLimitExceeded(body: String): Boolean =
    try {
        jsonDecode.decodeFromString<GeminiDailyRateError>(body).error?.message?.contains("per day") ?: false
    } catch (_: SerializationException){
        false
    }
