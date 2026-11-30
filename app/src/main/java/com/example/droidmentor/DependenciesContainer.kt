package com.example.droidmentor

import com.example.droidmentor.core.repositories.ChatRepository

interface DependenciesContainer {

    val chatRepository: ChatRepository
}