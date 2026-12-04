package com.example.droidmentor.adapters.gemini

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class RequestThrottle(
    private val maxRequests: Int,
    private val window: Duration,
    private val timeSource: TimeSource = TimeSource.Monotonic
) {
    init {
        require(maxRequests > 0) { "The maximum number of requests must be positive" }
        require(window.isPositive()) { "The window must be positive" }
    }

    // Guards the start times. Its queue is fair, so the waiting requests start in arrival order.
    private val mutex = Mutex()

    /**
     * When the most recent requests started, the oldest first (at most [maxRequests]).
     */
    private val startTimes = ArrayDeque<TimeMark>()

    /**
     * Suspends until a request may start, according to the rate limit, and records its start.
     * Meant to be called immediately before sending the request.
     */
    suspend fun acquire() {
        mutex.withLock {
            if (startTimes.size == maxRequests) {
                // Waits, if needed, for the oldest one to leave the window (delay ignores
                // non-positive durations)
                delay(window - startTimes.first().elapsedNow())
                startTimes.removeFirst()
            }
            startTimes.addLast(timeSource.markNow())
        }
    }
}