package com.example.droidmentor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.dependecies.repositories.SettingsRepository
import com.example.droidmentor.dependecies.services.SettingsService
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SettingsViewModel(
    val settingsRepository: SettingsRepository,
    val settingsService: SettingsService
) : ViewModel() {
    val state = MutableStateFlow<SettingsState>(SettingsState.Content)

    fun sendAPIKey(apikey: String) {
        try {
            state.tryEmit(SettingsState.Loading)
            viewModelScope.launch {
                if (settingsService.checkAPIKey(apikey)) {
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
            state.tryEmit(SettingsState.Error(ex))
        }
    }

    fun onRetry() {
        if (state.value is SettingsState.Error)
            state.tryEmit(SettingsState.Content)
    }

    companion object {
        fun factory (
            settingsRepository: SettingsRepository,
            settingsService: SettingsService
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(settingsRepository, settingsService)
                }
            }
    }
}
