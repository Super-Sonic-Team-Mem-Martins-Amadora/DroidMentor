package com.example.droidmentor.core.repositoriesinterfaces

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

enum class TextSize{
    SMALL,
    MEDIUM,
    LARGE,
}

interface SettingsRepositoryInterface {
    val apiKey: Flow<String?>

    val theme: Flow<String>

    val chatTextSize: Flow<TextSize>

    suspend fun saveTheme(theme: String)

    suspend fun saveChatTextSize(size: TextSize)

    suspend fun saveAPIKey(apiKey: String)

    suspend fun deleteAPIKey()

    suspend fun hasAPIKey(): Boolean = apiKey.first() != null
}