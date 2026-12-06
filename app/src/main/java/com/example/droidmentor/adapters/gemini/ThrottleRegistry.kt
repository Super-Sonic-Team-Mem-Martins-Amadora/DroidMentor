package com.example.droidmentor.adapters.gemini

import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.milliseconds

class ThrottleRegistry(private val createThrottle: (model: String) -> RequestThrottle) {
    // ConcurrentHashMap secure between threads
    private val throttles = ConcurrentHashMap<String, RequestThrottle>()

    /*
    * If for a specific model there is no throttle created then it creates a new one
    * add to the map tied to that specific model and returns it, if not returns the
    * throttle that already exists on the map
    * */
    fun searchModel(model: String): RequestThrottle =
        throttles.computeIfAbsent(model) { createThrottle(it) }
}

// Map of each model supported and it's maximum requests
val rpmByModel = mapOf(
    "gemini-4-hydrogen" to 5,
    "gemini-3.8-flash" to 5,
    "gemini-3.6-flash" to 5,
    "gemini-3.5-flash-lite" to 15,
    "gemini-3.1-flash-lite" to 15,
    "gemini-2.5-flash-lite" to 10,
    "gemini-3-flash" to 5
)

// Default is 5 because is the lowest registration
private const val DEFAULT_RPM = 5

/*
* Creates the instance of the ThrottleRegistry and pass the function with the default RPM parameters or if provided
* the rpm parameters for that model
*/
fun defaultThrottleRegistry() = ThrottleRegistry { model ->
    RequestThrottle(maxRequests = rpmByModel[model] ?: DEFAULT_RPM, window = 61000.milliseconds)
}