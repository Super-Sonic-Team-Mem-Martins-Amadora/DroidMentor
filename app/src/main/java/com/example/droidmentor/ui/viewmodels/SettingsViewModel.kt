package com.example.droidmentor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.core.repositories.SettingsRepository
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModel(
    val settingsRepository: SettingsRepository
) : ViewModel() {
    private val state = MutableStateFlow<SettingsState>(SettingsState.Content)

    suspend fun sendAPIKey(apikey: String) {
        try {
            state.emit(SettingsState.Loading)
            viewModelScope.launch {
                if (settingsRepository.checkAPIKey(apikey)) {
                    settingsRepository.setAPIKey(apikey)
                    state.emit(SettingsState.Content)
                }
                else {
                    state.emit(SettingsState.APIKeyError)
                    delay(3000.milliseconds)
                    state.emit(SettingsState.Content)
                }
            }
        }
        catch (ex: Exception){
            state.emit(SettingsState.Error(ex))
        }
    }

    fun onRetry() {
        if (state.value is SettingsState.Error)
            state.tryEmit(SettingsState.Content)
    }

    companion object {
        fun factory (
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(settingsRepository)
                }
            }
    }
}
