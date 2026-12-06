package com.example.droidmentor

import android.app.Application
import android.content.ClipboardManager
import androidx.core.content.getSystemService
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.droidmentor.adapters.gemini.GeminiApi
import com.example.droidmentor.adapters.gemini.createGeminiHttpClient
import com.example.droidmentor.adapters.gemini.defaultThrottleRegistry
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.datastore.DataStoreSettingsRepository
import com.example.droidmentor.dependecies.repositories.ChatRepository
import com.example.droidmentor.dependecies.repositories.GeminiRepository
import com.example.droidmentor.dependecies.repositories.MsgRepository
import com.example.droidmentor.dependecies.services.GeminiService
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp


class DroidMentorApp: Application(), DependenciesContainer {

    private val settingsDataStore: DataStore<Preferences> by preferencesDataStore(
        name = "settings",
        corruptionHandler = DataStoreSettingsRepository.corruptionHandler
    )


    private val throttle = defaultThrottleRegistry()

    private val geminiClient: HttpClient by lazy {
        createGeminiHttpClient(
            engine = OkHttp.create()
        )
    }

    private val geminiApi: GeminiApi by lazy {
        GeminiApi(
            client = geminiClient,
            credentials = credentialsDataStore,
            throttle = throttle
        )
    }

    private val credentialsDataStore: DataStore<Preferences> by preferencesDataStore(
        name = "credentials",
        corruptionHandler = DataStoreSettingsRepository.corruptionHandler
    )

    private val database: DroidMentorDatabase by lazy {
        Room.databaseBuilder(this, DroidMentorDatabase::class.java, DroidMentorDatabase.DBNAME).build()
    }

    override val chatRepository: ChatRepositoryInterface by lazy {
        ChatRepository(database = database)
    }

    override val aiService: AiServicesInterface by lazy {
        GeminiService(
            geminiRepository = geminiRepository,
            chatRepository = chatRepository,
            msgRepository = msgRepository,
            api = geminiApi
            )
    }

    override val clipboardManager: ClipboardManager by lazy {
        getSystemService<ClipboardManager>() as ClipboardManager
    }

    override val msgRepository: MsgRepositoryInterface by lazy {
        MsgRepository(database = database)
    }

    override val geminiRepository: GeminiRepository by lazy {
        GeminiRepository(database = database)
    }

    override val settingsRepository: SettingsRepositoryInterface by lazy {
        DataStoreSettingsRepository(dataStore = settingsDataStore)
    }
}