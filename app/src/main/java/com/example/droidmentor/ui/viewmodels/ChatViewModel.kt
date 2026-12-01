package com.example.droidmentor.ui.viewmodels

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.core.domain.Account
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositories.ChatRepository
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SidebarState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val clipboard: ClipboardManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val chatId: String? = savedStateHandle["chatId"]

    var ball = false
    var click = 0

    private enum class Trigger { Start, Retry }

    private val triggers = MutableSharedFlow<Trigger>(extraBufferCapacity = 1)

    val state: StateFlow<ChatScreenState> = triggers
        .onStart { emit(Trigger.Start) }
        .flatMapLatest { trigger ->
            chatRepository.getChat(chatId)
                .map<List<Chat>, SidebarState> { SidebarState.Content(it) }

                .onStart { if (trigger == Trigger.Retry) emit(SidebarState.Loading) }
                .catch { emit(SidebarState.Error(it))  }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SidebarState.Loading
        )

    /*val state: StateFlow<ChatScreenState> = regionState()
    val state: MutableStateFlow<>*/

    // Flow of triggers that are turned into a flow of states, flow of states changes evrytime a trigger sis added on the flow of triggers
    // state machine is how the flow of states responds to the changes of the flow of triggers

    // Loading

    // Chatting
    // Ai Answering
    // Writing
    // Error

    // Error
    val conversation: Chat = Chat()

    fun sendMessage(message: String) {
        if (ball) eightBall(message, conversation) else {
            TODO()
        }
    }
    fun refresh(messageId: Int) {

    }
    fun canCopyMessage(messageId: Int): Boolean {
        return !conversation.messages[messageId].account.isUser
    }
    fun copyText(name: String, text: String) {
        val clip = ClipData.newPlainText(name, text)
        clipboard.setPrimaryClip(clip)
    }

    fun ballClick() {
        click++
        if (click < 20) return
        if (click == 20) {
            ball = true
        }
        click = 0
    }

    fun onRetry() {
        triggers.tryEmit(Trigger.Retry)
    }

    private fun eightBall(msg: String, chat: Chat) {
        chat.messages.add(
            Msg(msg, Account("sonic", "Sonic", true))
        )
        val aiMSG = listOf("Reply hazy try again.", "Ask again later.", "Better not tell you now.", "Cannot predict now.", "Go for it!", "You will have to wait.", "Ask again later.", "Concentrate and ask again.", "Never going to happen!", "The odds of that happening are pretty slim.", "My reply is no.", "My sources say no.", "Very doubtful.", "No.", "I have no response for that question...", "Why would I tell you?", "Forget about it.", "Don't bet on it.", "Who knows?", "Without a doubt.", "You may rely on it.", "Outlook good.", "Probably.", "Most likely.", "This is not the Bot you're looking for ༼ﾉ۞⌂۞༽ﾉ", "There's a pretty good chance.", "No, don't even think about.", "Yes, in due time.", "It is certain.", "Signs point to yes.", "Yes definitely.", "As I see it, yes.", "Yes.", "Signs point to yes.")
        viewModelScope.launch {
            delay(1500.milliseconds)
            chat.messages.add(Msg(aiMSG.random(), Account("ai", "8Ball", false)))
        }
    }

    companion object {

        fun factory(
            chatRepository: ChatRepository,
            clipboard: ClipboardManager,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ChatViewModel(chatRepository, clipboard, createSavedStateHandle())
                }
            }
    }
}