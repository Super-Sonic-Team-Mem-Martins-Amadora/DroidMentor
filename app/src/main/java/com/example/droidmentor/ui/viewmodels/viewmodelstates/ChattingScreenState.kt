package com.example.droidmentor.ui.viewmodels.viewmodelstates

sealed class ChattingScreenState {
        data object Chatting : ChattingScreenState()

        data object Waiting : ChattingScreenState()
}

sealed class ChattingModeState {
    data object Ai : ChattingModeState()

    data object Ball : ChattingModeState()
}