package com.example.droidmentor.ui.viewmodels.viewmodelstates

import com.example.droidmentor.ChatUser
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg

sealed class ChatScreenState {

    data object NewChat : ChatScreenState()

    data object LoadingChat : ChatScreenState()

    data class Chatting(
        val chat: Chat,
        val messages: List<Msg>,
        val ai: ChatUser,
        val author: ChatUser,
        val chatting: Boolean
    ) : ChatScreenState()

    data class Error(
        val error: Throwable
    ) : ChatScreenState()
}