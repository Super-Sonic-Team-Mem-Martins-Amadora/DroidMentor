package com.example.droidmentor.adapters.gemini

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.ClientPlugin
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Maximum retries to complete a request
const val MAX_RETRIES = 3

const val CONNECT_TIMEOUT = 10000L

const val REQUEST_TIMEOUT = 15000L

fun createGeminiHttpClient(
    engine: HttpClientEngine,
    throttle: RequestThrottle // DISCUTIR O THROTTLE PARAMETERS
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
    }

    install(throttling(throttle))

}

/*
* Function to create a plugin in ktor to before the request is sent we check if
* the request matches the window and max requests provided for the RequestThrottle, then
* if it's possible proceed to execute the request
* This only works for rate per limit(RPD) and not rate per day(RPD) or tokens per minute (TPM)
* */
private fun throttling(throttle: RequestThrottle): ClientPlugin<Unit> =
    createClientPlugin("GeminiThrottling") {
        on(Send) { request ->
            // no need to check if the request is to gemini since is the only requests that the client will do
            throttle.acquire()
            proceed(request)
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