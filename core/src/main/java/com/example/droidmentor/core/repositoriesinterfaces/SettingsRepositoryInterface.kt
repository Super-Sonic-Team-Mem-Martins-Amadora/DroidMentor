package com.example.droidmentor.core.repositoriesinterfaces

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first



interface SettingsRepositoryInterface {
    val apiKey: Flow<String?>

    val theme: Flow<String?>

    val chatSize: Flow<Int?>

    suspend fun saveTheme(theme: String)

    suspend fun saveChatSize(size: Int)

    suspend fun saveAPIKey(apiKey: String)

    suspend fun hasAPIKey(): Boolean = apiKey.first() != null
}