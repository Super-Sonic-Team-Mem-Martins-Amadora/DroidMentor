package com.example.droidmentor

import android.app.Application
import android.content.ClipboardManager
import androidx.core.content.getSystemService
import androidx.room.Room
import com.example.droidmentor.database.DroidMentorDatabase
import com.example.droidmentor.dependecies.repositories.ChatRepository
import com.example.droidmentor.dependecies.repositories.MsgRepository
import com.example.droidmentor.dependecies.repositories.SettingsRepository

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

    override val msgRepository: MsgRepository by lazy {
        MsgRepository()
    }

    private val database: DroidMentorDatabase by lazy {
        Room.databaseBuilder(this, DroidMentorDatabase::class.java, DroidMentorDatabase.DBNAME).build()
    }

}