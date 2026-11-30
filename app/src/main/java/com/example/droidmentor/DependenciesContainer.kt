package com.example.droidmentor

import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.core.repositories.SettingsRepository

interface DependenciesContainer {

    val chatRepository: ChatRepository

    val settingsRepository: SettingsRepository
}