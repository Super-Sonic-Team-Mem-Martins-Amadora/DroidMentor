package com.example.droidmentor.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.ChatAlert
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.exceptions.PersistenceException
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.ui.viewmodels.viewmodelstates.AllChatsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalCoroutinesApi::class)
class AllChatsViewModel(
    private val chatRepository: ChatRepositoryInterface
): ViewModel() {

    private enum class Trigger { Start, Retry }

    private val triggers = MutableSharedFlow<Trigger>(extraBufferCapacity = 1)

    private val _alerts = MutableStateFlow<ChatAlert?>(null)

    val alerts = _alerts.asStateFlow()

    val state: StateFlow<AllChatsState> = triggers
        .onStart { emit(Trigger.Start) }
        .flatMapLatest { trigger ->
            chatRepository.getChats()
                .map<List<Chat>, AllChatsState> { AllChatsState.Content(it) }

                .onStart { if (trigger == Trigger.Retry) emit(AllChatsState.Loading) }
                .catch { emit(AllChatsState.Error(it))  }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AllChatsState.Loading
        )

    fun onRetry() {
        if (state.value is AllChatsState.Error)
            triggers.tryEmit(Trigger.Retry)
    }

    fun editTitle(title:String, chatId: String) {
        viewModelScope.launch {
            try {
                chatRepository.changeTitle(chatId,title)
            } catch (e: PersistenceException) {
                _alerts.emit(ChatAlert("Error while Saving the Title!", "An error occurred when trying to save change the Title"))
            } catch (e: CancellationException) {
                throw e
            }

        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            try {
                chatRepository.deleteChat(chatId)
            } catch (e: PersistenceException) {
                _alerts.emit(ChatAlert("Error while Deleting the Chat!", "An error occurred when trying to delete the Chat"))
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun dismissAlert() {
        _alerts.value = null
    }


    companion object {
        fun factory (
            chatRepository: ChatRepositoryInterface
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    AllChatsViewModel(chatRepository)
                }
            }
    }
}