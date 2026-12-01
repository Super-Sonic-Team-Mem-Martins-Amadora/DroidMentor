package com.example.droidmentor

import android.app.Application
import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.core.repositories.SettingsRepository

class DroidMentorApp: Application(), DependenciesContainer {

    override val chatRepository: ChatRepository by lazy {
        ChatRepository()
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository()
    }
}