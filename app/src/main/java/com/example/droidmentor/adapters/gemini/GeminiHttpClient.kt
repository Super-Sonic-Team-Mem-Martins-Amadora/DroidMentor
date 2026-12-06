package com.example.droidmentor.adapters.gemini

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Maximum retries to complete a request
private const val MAX_RETRIES = 3

private const val CONNECT_TIMEOUT = 10000L

private const val REQUEST_TIMEOUT = 60000L

fun createGeminiHttpClient(
    engine: HttpClientEngine,
): HttpClient = HttpClient(engine) {

    // exceptions disable when receiving a 3xx,4xx,5xx status code
    expectSuccess = false

    // repeats a request when is failed
    install(HttpRequestRetry) {
        // tries 3 more times to do the request if it's between a 500 and 599
        retryIf(MAX_RETRIES) { _, response -> response.status.value in 500..599 }
        // tries 3 more times to do the request when there are exceptions (e.g. network error)
        retryOnExceptionIf(MAX_RETRIES) { _, error ->
                error.isNetworkError()
        }
        /*
        waiting for every try : base ^ try * baseDelayMs +- randomization
        first try -> 2-2.5s
        second try -> 4-4.5s
        third try -> 8-8.5s -> limit 8
        */
        exponentialDelay(baseDelayMs = 1000, maxDelayMs = 8000, randomizationMs = 500)
    }

    // Connection timeout installed after retry so it has priority
    install(HttpTimeout) {
        // max connection time between client and server
        connectTimeoutMillis = CONNECT_TIMEOUT
        // max request time between a request and a response
        requestTimeoutMillis = REQUEST_TIMEOUT
        // max time that no bytes are sent by the server
        socketTimeoutMillis = REQUEST_TIMEOUT
    }

    install(ContentNegotiation) {
        json(
            Json {
                // ignore unknown fields that are not in the data class
                ignoreUnknownKeys = true
                // if a parameter nullable is null then omits from the request
                explicitNulls = false
            }
        )
    }

}

/*
* This function checks if the throwable was a network error or not (most of the
* IOException are network errors). The HttpTimeout plugin does a timeout cancelling the request
* and goes to the HttpRequestRetry plugin as a with the CancellationException wrapper
* so it needs to be unwrapped to check if it's a network error
* */
private fun Throwable.isNetworkError(): Boolean {
    var exception: Throwable = this
    while (exception is CancellationException) {
        exception = exception.cause ?: return false
    }
    return exception is IOException
}