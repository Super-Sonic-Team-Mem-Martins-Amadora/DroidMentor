package com.example.droidmentor

import android.app.Application
import android.content.ClipboardManager
import androidx.core.content.getSystemService
import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.core.repositories.SettingsRepository

class DroidMentorApp: Application(), DependenciesContainer {

    override val chatRepository: ChatRepository by lazy {
        ChatRepository()
    }
    override val clipboardManager: ClipboardManager by lazy {
        getSystemService<ClipboardManager>() as ClipboardManager
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository()
    }
}