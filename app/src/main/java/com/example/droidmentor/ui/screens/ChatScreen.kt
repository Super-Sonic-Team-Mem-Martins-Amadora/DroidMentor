package com.example.droidmentor.ui.screens

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.screens.screensview.ChatScreenView
import com.example.droidmentor.ui.viewmodels.ChatViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onOpenSidebar: () -> Unit = {}
){
    val currentChattingState = viewModel.chattingState.collectAsStateWithLifecycle().value
    when (val currentState = viewModel.state.collectAsStateWithLifecycle().value) {
        is ChatScreenState.Error -> ErrorScreen(currentState.error, viewModel::onRetry)
        else -> ChatScreenView(
            state = currentState,
            chattingState = currentChattingState,
            bClick = viewModel::ballClick,
            onSend = viewModel::sendMessage,
            onCopy = viewModel::copyText,
            onValueChangedMessage = viewModel::onValueChangeMessage,
            onRefresh = viewModel::refresh,
            onOpenSidebar = onOpenSidebar
        )
    }

}