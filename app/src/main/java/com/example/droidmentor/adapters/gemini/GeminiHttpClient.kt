package com.example.droidmentor.adapters.gemini

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Maximum retries to complete a request
const val MAX_RETRIES = 3

fun createGeminiHttpClient(
    engine: HttpClientEngine
): HttpClient = HttpClient(engine) {

    // exceptions enable when receiving a 3xx,4xx,5xx status code
    expectSuccess = false

    // repeats a request when is failed
    install(HttpRequestRetry) {
        // tries 3 more times to do the request if it's between a 500 and 599 or 429
        retryIf(MAX_RETRIES) { _, response ->
            response.status.value in 500..599 || response.status == HttpStatusCode.TooManyRequests // 429
        }
        // tries 3 more times to do the request when there are exceptions (e.g. network error)
        retryOnExceptionIf(MAX_RETRIES) { requestBuilder, error ->
                error.isNetworkError()
        }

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