package com.example.droidmentor.ui.screens

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.screens.screensview.AllChatsScreenView
import com.example.droidmentor.ui.viewmodels.AllChatsViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.AllChatsState

@Composable
fun AllChats(
    viewModel: AllChatsViewModel,
    onOpenSidebar: () -> Unit = {},
    onOpenNewChat: () -> Unit = {},
    onOpenChat: (String) -> Unit = {}
){
    val currentState = viewModel.state.collectAsStateWithLifecycle().value

    val errorState = viewModel.alerts.collectAsStateWithLifecycle().value

    val lazyListState = rememberLazyListState()

    when(currentState) {
        is AllChatsState.Error -> ErrorScreen(currentState.error,viewModel::onRetry)
        else -> AllChatsScreenView(
            currentState,
            lazyListState,
            errorState,
            onOpenSidebar,
            onOpenNewChat,
            onOpenChat,
            viewModel::editTitle,
            viewModel::deleteChat,
            viewModel::dismissAlert
        )
    }

}