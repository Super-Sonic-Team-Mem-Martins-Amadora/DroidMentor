package com.example.droidmentor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.exceptions.UnrecoverablePersistenceException
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SettingsViewModel(
    val settingsRepository: SettingsRepositoryInterface,
    val aiService: AiServicesInterface
) : ViewModel() {
    val state = MutableStateFlow<SettingsState>(SettingsState.Content)

    fun saveAPIKey(apiKey: String) {
        val fail = SettingsState.SaveError("Couldn't save API Key")

        viewModelScope.launch {
            state.value = SettingsState.Loading

            val result = try {
                if (aiService.checkAPIKey(apiKey)) {
                    settingsRepository.saveAPIKey(apiKey)
                    SettingsState.SaveSuccess("Saved API Key")
                } else {
                    fail
                }
            } catch (ex: UnrecoverablePersistenceException) {
                fail
            } catch (ex: Exception) {
                SettingsState.Error(ex)
            }

            state.value = result

            if (result !is SettingsState.Error) {
                delay(3000.milliseconds)
                state.value = SettingsState.Content
            }
        }
    }


    fun saveTheme(theme: String) {
        viewModelScope.launch {
            state.value = SettingsState.Loading

            val result = try {
                settingsRepository.saveTheme(theme)
                SettingsState.SaveSuccess("Saved Theme")
            } catch (ex: UnrecoverablePersistenceException) {
                SettingsState.SaveError("Couldn't save Theme")
            } catch (ex: Exception) {
                SettingsState.Error(ex)
            }

            state.value = result

            if (result !is SettingsState.Error) {
                delay(3000.milliseconds)
                state.value = SettingsState.Content
            }
        }
    }

    fun onRetry() {
        if (state.value is SettingsState.Error)
            state.tryEmit(SettingsState.Content)
    }

    companion object {
        fun factory (
            settingsRepository: SettingsRepositoryInterface,
            aiService: AiServicesInterface
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    SettingsViewModel(settingsRepository, aiService)
                }
            }
    }
}
