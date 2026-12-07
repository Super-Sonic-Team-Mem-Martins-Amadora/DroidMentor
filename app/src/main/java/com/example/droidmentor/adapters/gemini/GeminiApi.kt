package com.example.droidmentor.adapters.gemini

import com.example.droidmentor.core.exceptions.APIKeyNotFoundException
import com.example.droidmentor.core.exceptions.APIKeyNotValidException
import com.example.droidmentor.core.exceptions.AiServiceException
import com.example.droidmentor.core.exceptions.DailyRateLimitExceededException
import com.example.droidmentor.core.exceptions.GeminiUnavailableException
import com.example.droidmentor.core.exceptions.NoConnectivityException
import com.example.droidmentor.core.exceptions.PersistenceException
import com.example.droidmentor.core.exceptions.RateLimitExceededException
import com.example.droidmentor.core.exceptions.UnexpectedServiceException
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.datastore.DataStoreSettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import java.io.IOException

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com"

const val CREATE_INTERACTION = "v1/interactions"

const val CHECK_API_KEY = "v1/models"

class GeminiApi(
    private val client: HttpClient,
    private val credentials: SettingsRepositoryInterface,
    private val throttle: ThrottleRegistry
) {
    // No SSE
    suspend fun sendMsg(body: GeminiRequest, endpoint: String = CREATE_INTERACTION): GeminiResponse {
        try {
            val apiKey = credentials.apiKey.first()
                ?: throw APIKeyNotFoundException("API Key is not set")
            throttle.searchModel(body.model).acquire()
            val response = client.post("$GEMINI_BASE_URL/$endpoint") {
                header("x-goog-api-key",apiKey)
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            if (!response.status.isSuccess())
                throw response.toAiServiceException(response.bodyAsText())
            return response.body<GeminiResponse>()
        } catch (e: IOException) {
            throw NoConnectivityException("Gemini could not be reached", e)
        } catch (e: PersistenceException) {
            throw UnexpectedServiceException("The credentials could not be accessed", e)
        } catch (e: SerializationException) {
            throw UnexpectedServiceException("Unexpected response from Gemini", e)
        } catch (e: ContentConvertException) {
            throw UnexpectedServiceException("Unexpected object response from Gemini", e)
        }
    }

    suspend fun checkAPIkey(apiKey: String): Boolean {
        try {
            val response = client.get("$GEMINI_BASE_URL/$CHECK_API_KEY?pageSize=1") {
                header("x-goog-api-key",apiKey)
            }
            if (response.status.isSuccess()) return true
            val error = response.toAiServiceException(response.bodyAsText())
            if (error is APIKeyNotValidException) return false
            throw error
        } catch (e: IOException) {
            throw NoConnectivityException("Gemini could not be reached", e)
        }
    }


}

private fun HttpResponse.toAiServiceException(body: String): AiServiceException {
    val message = "Gemini request failed ($status, $body)"
    return when {
        status == HttpStatusCode.Unauthorized ||
                status == HttpStatusCode.Forbidden -> APIKeyNotValidException("API Key is not valid ($status, $body)")
        status == HttpStatusCode.BadRequest && body.contains("API_KEY_INVALID") -> APIKeyNotValidException("API Key is not valid ($status, $body)")
        status == HttpStatusCode.TooManyRequests -> if (isDailyRateLimitExceeded(body)) {
            DailyRateLimitExceededException("Daily Limit exceeded for this model ($status, $body)")
        } else {
            RateLimitExceededException("Rate Limit for this model ($status, $body)")
        }
        status.value in 500..599 -> GeminiUnavailableException(message)
        else -> UnexpectedServiceException(message)
    }
}