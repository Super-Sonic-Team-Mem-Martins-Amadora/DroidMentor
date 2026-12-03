package com.example.droidmentor.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.viewmodels.ChatViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState
import java.time.LocalDateTime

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