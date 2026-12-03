package com.example.droidmentor.ui.viewmodels.viewmodelstates

import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import kotlinx.coroutines.flow.StateFlow

sealed class ChatScreenState {

    data object NewChat : ChatScreenState()

    data object LoadingChat : ChatScreenState()

    data class Chatting(
        val chat: Chat,
        val messages: List<Msg>,
        val ai: String,
        val author: String
        //val chattingState: ChattingScreenState
    ) : ChatScreenState()

    data class Error(
        val error: Throwable
    ) : ChatScreenState()
}