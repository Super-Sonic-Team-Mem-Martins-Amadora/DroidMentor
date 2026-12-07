package com.example.droidmentor.ui.screens

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.screens.screensview.SidebarScreenView
import com.example.droidmentor.ui.viewmodels.SidebarViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SidebarState

@Composable
fun Sidebar(
    viewModel: SidebarViewModel,
    onCloseSidebar: () -> Unit = {},
    onOpenNewChat: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenAllChats: () -> Unit = {},
    onOpenChat: (String) -> Unit = {},
){
    val currentState = viewModel.state.collectAsStateWithLifecycle().value

    val errorState = viewModel.alerts.collectAsStateWithLifecycle().value

    val lazyListState = rememberLazyListState()

    when(currentState) {
        is SidebarState.Error -> ErrorScreen(currentState.error,viewModel::onRetry)
        else -> SidebarScreenView(
            currentState,
            lazyListState,
            errorState,
            onCloseSidebar,
            onOpenNewChat,
            onOpenSettings,
            onOpenAllChats,
            onOpenChat,
            viewModel::editTitle,
            viewModel::deleteChat,
            viewModel::dismissAlert
        )
    }

}