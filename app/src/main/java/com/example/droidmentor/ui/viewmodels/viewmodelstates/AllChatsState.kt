package com.example.droidmentor.ui.viewmodels.viewmodelstates

import com.example.droidmentor.core.domain.Chat

sealed class AllChatsState {

    data object Loading : AllChatsState()

    data class Content(
        val chatList: List<Chat>
    ) : AllChatsState()

    data class Error(
        val error: Throwable
    ) : AllChatsState()
}