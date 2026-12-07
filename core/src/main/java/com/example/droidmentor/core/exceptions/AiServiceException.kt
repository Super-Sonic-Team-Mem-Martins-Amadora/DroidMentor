package com.example.droidmentor.core.exceptions

/**
 * Base class for exceptions thrown by Gemini services.
 */
sealed class AiServiceException(message: String? = null, cause: Throwable? = null) :
    Exception(message, cause)

/**
 * Thrown when the API key is not found.
 */
class APIKeyNotFoundException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the API key is not valid.
 */
class APIKeyNotValidException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the Gemini is unavailable (e.g. server error).
 */
class GeminiUnavailableException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the Gemini could not be reached (e.g. no internet connection).
 */
class NoConnectivityException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the Gemini rate limit has been exceeded.
 */
class RateLimitExceededException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when an unexpected error occurs in the Gemini.
 */
class UnexpectedServiceException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the Gemini rate limit has been exceeded.
 */
class DailyRateLimitExceededException(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)

/**
 * Thrown when the Gemini did not answer properly
 */
class NoMessageGenerated(message: String? = null, cause: Throwable? = null) :
    AiServiceException(message, cause)