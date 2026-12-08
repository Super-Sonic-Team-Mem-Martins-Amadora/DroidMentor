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
    when (val currentState = viewModel.state.collectAsStateWithLifecycle().value) {
        is ChatScreenState.Error -> ErrorScreen(currentState.error, viewModel::onRetry)
        else -> ChatScreenView(
            state = currentState,
            bClick = viewModel::ballClick,
            onSend = viewModel::sendMessage,
            onCopy = viewModel::copyText,
            getMessage = viewModel::getUserMessage,
            onValueChangedMessage = viewModel::onValueChangeMessage,
            textSize = viewModel.textSize.collectAsStateWithLifecycle().value,
            ball = viewModel.ball.collectAsStateWithLifecycle().value,
            curMod = viewModel.currentModel.collectAsStateWithLifecycle().value,
            models = viewModel.models.collectAsStateWithLifecycle().value,
            alert = viewModel.alerts.collectAsStateWithLifecycle().value,
            dismissAlert = viewModel::dismissAlert,
            pickModel = viewModel::pickModel,
            onRefresh = viewModel::refresh,
            onOpenSidebar = onOpenSidebar
        )
    }

}