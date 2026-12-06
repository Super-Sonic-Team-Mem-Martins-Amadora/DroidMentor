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
    val details: List<GeminiDetail> = emptyList()
)

@Serializable
private data class GeminiDetail(
    val violations: List<GeminiQuotas> = emptyList()
)

@Serializable
private data class GeminiQuotas(
    val quotaId: String? = null
)

private val jsonDecode = Json { ignoreUnknownKeys = true}

// Function to check if it's a daily rate Limit for that model
fun isDailyRateLimitExceeded(body: String): Boolean =
    try {
        jsonDecode.decodeFromString<GeminiDailyRateError>(body).error?.details.orEmpty()
            .any { detail -> detail.violations.any { it.quotaId?.contains("PerDay") == true  } }
    } catch (_: SerializationException){
        false
    }
