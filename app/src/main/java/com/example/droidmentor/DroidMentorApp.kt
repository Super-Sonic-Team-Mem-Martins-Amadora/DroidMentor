package com.example.droidmentor

import android.app.Application
import android.content.ClipboardManager
import androidx.core.content.getSystemService
import androidx.room.Room
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.dependecies.repositories.ChatRepository
import com.example.droidmentor.dependecies.repositories.GeminiRepository
import com.example.droidmentor.dependecies.repositories.MsgRepository
import com.example.droidmentor.dependecies.repositories.SettingsRepository

class DroidMentorApp: Application(), DependenciesContainer {

    private val database: DroidMentorDatabase by lazy {
        Room.databaseBuilder(this, DroidMentorDatabase::class.java, DroidMentorDatabase.DBNAME).build()
    }

    override val chatRepository: ChatRepositoryInterface by lazy {
        ChatRepository(database = database)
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



}