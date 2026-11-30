package com.example.droidmentor

import android.app.Application
import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.dependecies.SidebarDependecies

class DroidMentorApp: Application(), SidebarDependecies {

    override val chatRepository: ChatRepository by lazy {
        ChatRepository()
    }
}