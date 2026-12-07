package com.example.droidmentor.ui.viewmodels

import android.content.res.Resources
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.exceptions.UnrecoverablePersistenceException
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SettingsViewModel(
    val settingsRepository: SettingsRepositoryInterface,
    val aiService: AiServicesInterface
) : ViewModel() {
    val state = MutableStateFlow<SettingsState>(SettingsState.Content)

    var currentJob : Job? = null

    fun clearSaveStatus() {
        if (state.value is SettingsState.SaveSuccess || state.value is SettingsState.SaveError) {
            currentJob?.cancel()
            state.value = SettingsState.Content
        }
    }

    private fun saveData(
        onFailMessage: String,
        save: suspend () -> SettingsState,
    ){

        if (state.value is SettingsState.SaveSuccess || state.value is SettingsState.SaveError) {
            currentJob?.cancel()
        }
        else {
            state.value = SettingsState.Loading
        }
        currentJob = viewModelScope.launch {
            val result = try {
                save()
            } catch (ex: UnrecoverablePersistenceException) {
                SettingsState.SaveError(onFailMessage)
            } catch (ex: Exception) {
                SettingsState.Error(ex)
            }

            state.value = result

            if (result !is SettingsState.Error ) {
                delay(3000.milliseconds)
                state.value = SettingsState.Content
            }
        }
    }

    fun saveAPIKey(apiKey: String) {
        val fail = "Couldn't save API Key"

        saveData(fail) {
            if (aiService.checkAPIKey(apiKey)) {
                settingsRepository.saveAPIKey(apiKey)
                SettingsState.SaveSuccess("Saved API Key")
            } else {
                SettingsState.SaveError("invalid api key")
            }
        }
    }

    fun deleteAPIKey(){
        val fail = "Couldn't delete API Key"

        saveData(fail) {
            settingsRepository.deleteAPIKey()
            SettingsState.SaveSuccess("Deleted API Key")
        }
    }

    val theme: StateFlow<String> = settingsRepository.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "SYSTEM")

    fun saveTheme(theme: String) {
        saveData("Couldn't save Theme"){
            settingsRepository.saveTheme(theme)
            SettingsState.SaveSuccess("Saved Theme")
        }
    }

    val chatTextSize: StateFlow<TextSize> = settingsRepository.chatTextSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TextSize.MEDIUM)

    fun saveTextSize(size: TextSize) {
        saveData("Couldn't save text size"){
            settingsRepository.saveChatTextSize(size)
            SettingsState.SaveSuccess("Saved text size")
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
