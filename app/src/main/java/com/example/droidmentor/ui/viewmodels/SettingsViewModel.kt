package com.example.droidmentor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.repositoriesinterfaces.CredentialsRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SettingsViewModel(
    val credentialsRepository: CredentialsRepositoryInterface,
    val aiService: AiServicesInterface
) : ViewModel() {
    val state = MutableStateFlow<SettingsState>(SettingsState.Content)

    fun sendAPIKey(apikey: String) {
        try {
            state.tryEmit(SettingsState.Loading)
            viewModelScope.launch {
                if (aiService.checkAPIKey(apikey)) {
                    credentialsRepository.saveAPIKey(apikey)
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
            credentialsRepository: CredentialsRepositoryInterface,
            aiService: AiServicesInterface
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(credentialsRepository, aiService)
                }
            }
    }
}
