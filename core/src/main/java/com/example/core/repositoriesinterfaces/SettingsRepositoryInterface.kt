package com.example.core.repositoriesinterfaces

interface SettingsRepositoryInterface {
    fun checkAPIKey(apiKey: String): Boolean

    fun setAPIKey(apiKey: String)
}