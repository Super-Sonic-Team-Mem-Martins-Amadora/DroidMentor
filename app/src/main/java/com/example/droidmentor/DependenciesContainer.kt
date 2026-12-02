package com.example.droidmentor

import android.content.ClipboardManager
import com.example.droidmentor.dependecies.repositories.ChatRepository
import com.example.droidmentor.dependecies.repositories.MsgRepository
import com.example.droidmentor.dependecies.repositories.SettingsRepository

interface DependenciesContainer {

    val chatRepository: ChatRepository

    val settingsRepository: SettingsRepository

    val msgRepository: MsgRepository

    val clipboardManager: ClipboardManager
}