package com.example.droidmentor.ui.viewmodels.viewmodelstates

sealed class ChatScreenState {

    data object NewChat : ChatScreenState()

    data object LoadingChat : ChatScreenState()

    data object Chatting : ChatScreenState()

    data object Waiting : ChatScreenState()

    data class Error(
        val error: Throwable
    ) : ChatScreenState()
}