package com.example.droidmentor.core.repositoriesinterfaces

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.time.Instant

enum class TextSize{
    SMALL,
    MEDIUM,
    LARGE,
}

interface DataStoreInterface {
    val apiKey: Flow<String?>

    val theme: Flow<String>

    val chatTextSize: Flow<TextSize>

    val modelLimit: Flow<Map<String, Instant>>

    suspend fun saveTheme(theme: String)

    suspend fun saveChatTextSize(size: TextSize)

    suspend fun saveAPIKey(apiKey: String)

    suspend fun deleteAPIKey()

    suspend fun saveModelLimit(limit: Pair<String, Instant>)

    suspend fun deleteModelLimit(model: String)

    suspend fun hasAPIKey(): Boolean = apiKey.first() != null
}