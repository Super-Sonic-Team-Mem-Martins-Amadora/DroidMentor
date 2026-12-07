package com.example.droidmentor.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.screens.screensview.SettingsScreenView
import com.example.droidmentor.ui.viewmodels.SettingsViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState

@Composable
fun Settings(
    viewModel: SettingsViewModel,
    onBack: () -> Unit = {},
    onEasterEgg: () -> Unit = {},
    onOpenAbout: () -> Unit = {}
) {
    val currentState by viewModel.state.collectAsStateWithLifecycle()
    val currentTheme by viewModel.theme.collectAsStateWithLifecycle()
    val currentFont by viewModel.chatTextSize.collectAsStateWithLifecycle()

    when (val state = currentState) {
        is SettingsState.Error -> ErrorScreen(state.error, viewModel::onRetry)
        else -> SettingsScreenView(
            state = state,
            onBack = onBack,
            onEasterEgg = onEasterEgg,
            onOpenAbout = onOpenAbout,
            onSaveApiKey = viewModel::saveAPIKey,
            onSaveTheme = viewModel::saveTheme,
            selectedTheme = currentTheme,
            onSaveTextSize = viewModel::saveTextSize,
            selectedFont = currentFont,
            onDeleteApiKey = viewModel::deleteAPIKey,
            clearSaveStatus = viewModel::clearSaveStatus
        )
    }
}