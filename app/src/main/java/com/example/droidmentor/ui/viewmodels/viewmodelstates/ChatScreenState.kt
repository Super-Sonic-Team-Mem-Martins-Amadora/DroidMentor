package com.example.droidmentor.ui.viewmodels.viewmodelstates

import com.example.droidmentor.core.domain.Chat
import kotlinx.coroutines.flow.StateFlow

sealed class ChatScreenState {

    data object NewChat : ChatScreenState()

    data object LoadingChat : ChatScreenState()

    data object Chatting : ChatScreenState()

    data object Waiting : ChatScreenState()

    data class Error(
        val error: Throwable
    ) : ChatScreenState()
}