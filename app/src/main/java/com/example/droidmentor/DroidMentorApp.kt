package com.example.droidmentor

import android.app.Application
import android.content.ClipboardManager
import androidx.core.content.getSystemService
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.CredentialsRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.datastore.DataStoreCredentialsRepository
import com.example.droidmentor.dependecies.repositories.ChatRepository
import com.example.droidmentor.dependecies.repositories.GeminiRepository
import com.example.droidmentor.dependecies.repositories.MsgRepository
import com.example.droidmentor.dependecies.repositories.SettingsRepository
import com.example.droidmentor.dependecies.services.AiService

class DroidMentorApp: Application(), DependenciesContainer {

    private val credentialsDataStore: DataStore<Preferences> by preferencesDataStore(
        name = "credentials",
        corruptionHandler = DataStoreCredentialsRepository.corruptionHandler
    )

    private val database: DroidMentorDatabase by lazy {
        Room.databaseBuilder(this, DroidMentorDatabase::class.java, DroidMentorDatabase.DBNAME).build()
    }

    override val chatRepository: ChatRepositoryInterface by lazy {
        ChatRepository(database = database)
    }

    override val aiService: AiServicesInterface by lazy {
        AiService(geminiRepository)
    }

    override val clipboardManager: ClipboardManager by lazy {
        getSystemService<ClipboardManager>() as ClipboardManager
    }

    override val settingsRepository: SettingsRepositoryInterface by lazy {
        SettingsRepository(database = database)
    }

    override val msgRepository: MsgRepositoryInterface by lazy {
        MsgRepository(database = database)
    }

    override val geminiRepository: GeminiRepository by lazy {
        GeminiRepository(database = database)
    }

    override val credentialsRepository: CredentialsRepositoryInterface by lazy {
        DataStoreCredentialsRepository(dataStore = credentialsDataStore)
    }
}