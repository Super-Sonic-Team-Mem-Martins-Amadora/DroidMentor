package com.example.droidmentor

import android.content.ClipboardManager
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.CredentialsRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.dependecies.repositories.GeminiRepository

interface DependenciesContainer {

    val chatRepository: ChatRepositoryInterface

    val settingsRepository: SettingsRepositoryInterface

    val msgRepository: MsgRepositoryInterface

    val geminiRepository: GeminiRepository

    val clipboardManager: ClipboardManager

    val aiService : AiServicesInterface

    val credentialsRepository : CredentialsRepositoryInterface
}