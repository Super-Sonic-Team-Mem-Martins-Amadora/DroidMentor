package com.example.droidmentor.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.exceptions.PersistenceException
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.ui.viewmodels.viewmodelstates.AllChatsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
                Log.e("AllChatsViewModel","Error in DB",e)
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
                Log.e("AllChatsViewModel","Error in DB",e)
            } catch (e: CancellationException) {
                throw e
            }
        }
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