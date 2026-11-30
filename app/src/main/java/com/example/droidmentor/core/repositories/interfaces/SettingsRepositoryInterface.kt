package com.example.droidmentor.core.repositories.interfaces

interface SettingsRepositoryInterface {
    fun checkAPIKey(apiKey: String): Boolean

    fun setAPIKey(apiKey: String)
}