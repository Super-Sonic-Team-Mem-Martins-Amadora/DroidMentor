package com.example.droidmentor.core.repositoriesinterfaces

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface CredentialsRepositoryInterface {
    val apiKey: Flow<String?>

    suspend fun saveAPIKey(apiKey: String)

    suspend fun hasAPIKey(): Boolean = apiKey.first() != null
}