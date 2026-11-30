package com.example.droidmentor

import android.app.Application
import com.example.droidmentor.core.repositories.ChatRepository

class DroidMentorApp: Application(), DependenciesContainer {

    override val chatRepository: ChatRepository by lazy {
        ChatRepository()
    }
}