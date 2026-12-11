package com.example.droidmentor.ui.viewmodels

import android.content.ClipData
import android.content.ClipboardManager
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.droidmentor.ChatAlert
import com.example.droidmentor.ChatUser
import com.example.droidmentor.Navigation
import com.example.droidmentor.R
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.exceptions.APIKeyNotFoundException
import com.example.droidmentor.core.exceptions.APIKeyNotValidException
import com.example.droidmentor.core.exceptions.ChatNotFound
import com.example.droidmentor.core.exceptions.DailyRateLimitExceededException
import com.example.droidmentor.core.exceptions.RateLimitExceededException
import com.example.droidmentor.core.repositoriesinterfaces.ChatRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.DataStoreInterface
import com.example.droidmentor.core.repositoriesinterfaces.MsgRepositoryInterface
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import com.example.droidmentor.core.servicesinterface.AiServicesInterface
import com.example.droidmentor.ui.components.PickerOption
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatOptionsState
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

class ChatViewModel(
    private val chatRepository: ChatRepositoryInterface,
    private val msgRepository: MsgRepositoryInterface,
    private val aiService: AiServicesInterface,
    private val dataStoreRepo: DataStoreInterface,
    private val clipboard: ClipboardManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    //private val chatId = savedStateHandle.getStateFlow<String?>(Navigation.CHAT_ID_KEY, null)

    private sealed class Trigger {

        data object StartNew: Trigger()

        data object CreateChat: Trigger()

        data class StartChat(val id: String): Trigger()

        data class Retry(val id: String): Trigger()

        data class Error(val e: Throwable): Trigger()
    }

    private enum class ChattingState { Waiting, Chatting }

    private val triggers = MutableSharedFlow<Trigger>(extraBufferCapacity = 1)

    var currentSendJob: Job? = null
    private val chattingState = MutableStateFlow(if (currentSendJob == null) ChattingState.Chatting else ChattingState.Waiting)
    private val ball = savedStateHandle.getStateFlow(BALL_KEY, false)

    private val textSize: StateFlow<TextSize> =
        dataStoreRepo.chatTextSize
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TextSize.MEDIUM
            )

    private val currentModel = savedStateHandle.getStateFlow<String?>(MODEL_KEY, null)

    init {
        viewModelScope.launch {
            checkAndUpdateRateLimits(dataStoreRepo.modelLimit.first())
        }
    }

    private suspend fun checkAndUpdateRateLimits(models: Map<String, Instant>) {
        models.forEach { (model, endTime) ->
            if (endTime <= Clock.System.now()) {
                dataStoreRepo.deleteModelLimit(model)
            }
        }
    }
    private val models = dataStoreRepo.modelLimit
        .map {
            getModels()
            .mapIndexed { i, m ->
                PickerOption(
                    id = "$m-$i",
                    label = m,
                    disabled = it.containsKey(m)
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = getModels()
                .mapIndexed { i, m ->
                    PickerOption(
                        id = "$m-$i",
                        label = m,
                        disabled = false
                    )
                }
        )

    private val alerts = MutableStateFlow<ChatAlert?>(null)

    val optsState = combine(ball, textSize, currentModel, models, alerts) { bal, tex, cur, mods, alr ->
        ChatOptionsState(
            ball = bal,
            textSize = tex,
            curMod = cur,
            models = mods,
            alert = alr
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatOptionsState(
            ball = ball.value,
            textSize = textSize.value,
            curMod = currentModel.value,
            models = models.value,
            alert = alerts.value
        )
    )

    private fun getModels(): List<String> {
        val selectedModel = (currentModel.value ?: aiService.getDefaultModel())

        return aiService.getModels()
            .filterNot{ it == selectedModel }
            .let { models ->
                listOf(selectedModel) + models
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ChatScreenState> =
        triggers
        .onStart {
            val id = savedStateHandle.get<String>(Navigation.CHAT_ID_KEY)
            emit(id?.let { Trigger.StartChat(it) } ?: Trigger.StartNew)
        }
        .flatMapLatest { trigger ->
            // Comentário do Prof, 04/12/2026
            // Flow of ChattingState
            when (trigger) {
                is Trigger.StartChat -> getChattingFlow(trigger, trigger.id)
                is Trigger.Retry -> getChattingFlow(trigger, trigger.id)
                is Trigger.CreateChat -> flow { emit(ChatScreenState.LoadingChat) }
                is Trigger.StartNew -> flow { emit(ChatScreenState.NewChat) }
                is Trigger.Error -> flow { emit(ChatScreenState.Error(trigger.e)) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = savedStateHandle.get<String>(Navigation.CHAT_ID_KEY)?.let { ChatScreenState.LoadingChat } ?: ChatScreenState.NewChat
        )

    private fun getChattingFlow(trigger: Trigger, chatId: String): Flow<ChatScreenState> =
        combine(
            msgRepository.getMsgs(chatId),
            chatRepository.getChatFlow(chatId),
            chattingState
        ) { msgs, chat, chatting ->
            val rng = Random(chatId.hashCode())
            val authorRoll = rng.nextInt(100)
            val aiRoll = rng.nextInt(100)
            val ballRoll = rng.nextInt(100)

            if (chattingState.value == ChattingState.Waiting) {
                Log.e("ChatViewModel", "Waiting")
            }
            if (chattingState.value == ChattingState.Chatting) {
                Log.e("ChatViewModel", "Chatting")
            }

            ChatScreenState.Chatting(
                chat = chat,
                messages = msgs,
                ai = if (chat.model == BALL_MODEL) {
                    ChatUser(
                        name = "8Ball",
                        resource = if (ballRoll > 50) R.drawable.ball else R.drawable.eight,
                    )
                } else {
                    getUser(aiRoll, ais)
                },
                author = getUser(authorRoll, authors),
                chatting = chatting == ChattingState.Chatting
            ) as ChatScreenState
        }
        .onStart { if (trigger is Trigger.Retry) emit(ChatScreenState.LoadingChat) }
        .catch {
            when (it) {
                is ChatNotFound -> {
                    emit(ChatScreenState.LoadingChat)
                    triggers.emit(Trigger.StartNew)
                }
                else -> emit(ChatScreenState.Error(it))
            }
        }

    fun onValueChangeMessage(message: String) {
        savedStateHandle[MESSAGE_KEY] = message
    }

    fun getUserMessage(): String {
        return savedStateHandle.get<String>(MESSAGE_KEY) ?: ""
    }

    fun openPicker() {
        viewModelScope.launch {
            dataStoreRepo.modelLimit.first().let {
                checkAndUpdateRateLimits(it)
            }
        }
    }

    fun pickModel(id: String) {
        models.value.find { it.id == id }?.label?.let {
            if (it == currentModel.value) {
                return
            }
            savedStateHandle.set<String?>(MODEL_KEY, it)

            val currentState = state.value

            if (currentState is ChatScreenState.Chatting) {
                viewModelScope.launch {
                    chatRepository.changeModel(currentState.chat.id, it)
                }
            }
        }
    }

    fun dismissAlert() {
        alerts.value = null
    }

    suspend fun createChat() {
        triggers.emit(Trigger.CreateChat)
        if (ball.value) savedStateHandle.remove<Boolean>(BALL_KEY)

        val currentTitle = savedStateHandle.get<String>(MESSAGE_KEY) ?: "Untitled"
        val chat = Chat(
            title = currentTitle,
            model = if (ball.value) "8ball" else (currentModel.value ?: aiService.getDefaultModel())
        )
        chatRepository.addChat(chat)

        savedStateHandle[Navigation.CHAT_ID_KEY] = chat.id

        triggers.emit(Trigger.StartChat(chat.id))

        state.first { it is ChatScreenState.Chatting }
    }

    private val replyAi: suspend (Chat, String) -> String = aiService::sendMsg

    private val eightBall: suspend (Chat, String) -> String = { _, _ ->
        delay(1500.milliseconds)
        aiMSG.random()
    }

    fun sendMessage(message: String) {
        currentSendJob?.cancel()
        currentSendJob = viewModelScope.launch {
            sendChatMessage(message)
        }
    }

    private suspend fun sendChatMessage(
        message: String,
        sendToAi: (suspend (Chat, String) -> String) = replyAi,
        addMsg: Boolean = true,
    ) {
        try {
            var createdChat = false

            if (state.value is ChatScreenState.NewChat) {
                createChat()
                createdChat = true
            }

            val current = state.value
            // maybe in the future allow the user to sned messages while waiting idk
            if (current is ChatScreenState.Chatting && current.chatting) {
                chattingState.value = ChattingState.Waiting
                try {
                    val reply = if (current.chat.model == BALL_MODEL) eightBall else sendToAi
                    val aiReply = send(current.chat, message, current.messages.size, reply, addMsg)

                    if (createdChat) {
                        viewModelScope.launch {
                            try {
                                val res = aiService.getAiTitle(message, aiReply)
                                chatRepository.changeTitle(current.chat.id, res)
                            } catch (e: Exception) {
                                Log.e("ChatViewMode", "Error generating title", e)
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("ChatViewModel", "Failed to get reply", e)
                    throw e
                } finally {
                    chattingState.value = ChattingState.Chatting
                }
            } else {
                triggers.emit(Trigger.Error(IllegalStateException("SEND MESSAGE HAPPENED WITHOUT CHATTING OR STATE! ${state.value}")))
            }
        } catch (e: Exception) {
            when (e) {
                is DailyRateLimitExceededException -> {
                    savedStateHandle.get<String>(Navigation.CHAT_ID_KEY)?.let {
                        try {
                            val chat = chatRepository.getChat(it)

                            val pacificTime = TimeZone.of("America/Los_Angeles")
                            val tomorrow = Clock.System
                                .todayIn(pacificTime)
                                .plus(1, DateTimeUnit.DAY)
                                .atStartOfDayIn(pacificTime)

                            dataStoreRepo.saveModelLimit(chat.model to tomorrow)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.e(
                                "ChatViewModel",
                                "Error in getting chat $it after RateLimitExcedded: $e"
                            )
                        }
                    }
                    alerts.emit(ChatAlert("Daily Limit for AI Exceeded", "You've sent too many messages for today!!"))
                }
                is RateLimitExceededException -> {
                    alerts.emit(ChatAlert("Rate Limit for AI Exceeded", "You've sent too many messages in the last minute!"))
                }
                is APIKeyNotFoundException -> {
                    Log.e("HERERERERRERERERE", "Not found api key")
                    alerts.emit(ChatAlert("No API key!", "Make sure to set up an API key in settings!"))
                }
                is APIKeyNotValidException -> {
                    Log.e("HERERERERRERERERE", "Not valid api key")
                    alerts.emit(ChatAlert("API key not valid!", "Make sure the API key for the AI is correct."))
                }
                is CancellationException -> return
                else -> triggers.emit(Trigger.Error(e))
            }
        }
    }

    private suspend fun send(
        chat: Chat,
        message: String,
        nMessages: Int,
        replyFun: suspend (Chat, String) -> String,
        addMsg: Boolean = true,
    ): String {
        if (addMsg) {
            msgRepository.addMsg(
                Msg(
                    content = message,
                    order = nMessages+1,
                    chatId = chat.id,
                    isUser = true
                )
            )

            savedStateHandle.remove<String>(MESSAGE_KEY)
        }
        chatRepository.updateLastModified(chat.id)

        var reply = replyFun(chat, message)

        if (chat.model == BALL_MODEL) {
            msgRepository.addMsg(
                Msg(
                    content = reply,
                    order = nMessages+2,
                    chatId = chat.id,
                    isUser = false
                )
            )

            reply = ""
        }

        return reply
    }


    fun refresh(messageId: String) {
        Log.d("ChatViewModel", "REFRESH $messageId")
        currentSendJob?.cancel()
        chattingState.tryEmit(ChattingState.Chatting)
        val currentState = state.value
        if (currentState is ChatScreenState.Chatting) {
            currentSendJob = viewModelScope.launch {
                val msg = msgRepository.getMsg(messageId)
                val deleteMessages = currentState.messages.filter { it.order > (msg?.order ?: 0) }

                sendChatMessage(
                    "",
                    { _, _ ->
                        aiService.refresh(currentState.chat, messageId, deleteMessages.map { it.id })
                    },
                    false,
                )
            }
        }
    }

    fun copyText(name: String, text: String) {
        val clip = ClipData.newPlainText(name, text)
        clipboard.setPrimaryClip(clip)
    }

    var click = 0
    fun ballClick() {
        Log.d("ChatViewModel", "CLICKICNGGGGGG $click")
        click++
        if (click < 20) return
        if (click == 20) {
            if (state.value is ChatScreenState.NewChat) {
                savedStateHandle[BALL_KEY] = true
            }
        }
        click = 0
    }

    fun onRetry() {
        val curState = state.value
        if (curState is ChatScreenState.Error) {
            if (curState.error is ChatNotFound) {
                savedStateHandle.remove<String?>(Navigation.CHAT_ID_KEY)
            }
            val id = savedStateHandle.get<String>(Navigation.CHAT_ID_KEY)
            triggers.tryEmit(id?.let { Trigger.Retry(it) } ?: Trigger.StartNew)
        }
    }

    private fun getUser(roll: Int, names: List<Pair<ChatUser, Int>>): ChatUser {
        require(names.sumOf { it.second } == 100)
        var cumulative = 0
        return names.first { (_, probability) ->
            cumulative += probability
            roll < cumulative
        }.first
    }

    companion object {
        const val MESSAGE_KEY = "current_message"
        const val BALL_KEY = "ball"

        const val MODEL_KEY = "model"

        const val BALL_MODEL = "8ball"

        private val authors = listOf(
            ChatUser(
                "Sonic",
                R.drawable.sonic,
                Color(0xFF0065AD)
            ) to 50,
            ChatUser(
                "Miles “Tails”",
                R.drawable.tails,
                Color(0xFFFAA61A)
            ) to 30,
            ChatUser(
                "Amy",
                R.drawable.amy,
                Color(0xFFEA94B9)
            ) to 10,
            ChatUser(
                "Knuckles",
                R.drawable.knuckles,
                Color(0xFFED1A3B)
            ) to 10
        )

        private val aiMSG = listOf("Reply hazy try again.", "Ask again later.", "Better not tell you now.", "Cannot predict now.", "Go for it!", "You will have to wait.", "Ask again later.", "Concentrate and ask again.", "Never going to happen!", "The odds of that happening are pretty slim.", "My reply is no.", "My sources say no.", "Very doubtful.", "No.", "I have no response for that question...", "Why would I tell you?", "Forget about it.", "Don't bet on it.", "Who knows?", "Without a doubt.", "You may rely on it.", "Outlook good.", "Probably.", "Most likely.", "This is not the Ai you're looking for\n༼ﾉ۞⌂۞༽ﾉ", "There's a pretty good chance.", "No, don't even think about.", "Yes, in due time.", "It is certain.", "Signs point to yes.", "Yes definitely.", "As I see it, yes.", "Yes.", "Signs point to yes.")

        private val ais = listOf(
            ChatUser(
                "Shadow",
                R.drawable.shadow,
            ) to 50,
            ChatUser(
                "Gemini",
                R.drawable.gemini,
                Color(0xFF3E8EFF),
                outlineColor = Color.Transparent
            ) to 19,
            ChatUser(
                "Claude",
                R.drawable.claude,
                Color(0xFFD97757),
                Color(0xFFD97757)
            ) to 10,
            ChatUser(
                "Metal Sonic",
                R.drawable.metal,
                Color(0xFF005BAA)
            ) to 5,
            ChatUser(
                "Vector",
                R.drawable.vector,
                Color(0xFF0DB14B)
            ) to 5,
            ChatUser(
                "Blaze",
                R.drawable.blaze,
                Color(0xFFB19ACA)
            ) to 5,
            ChatUser(
                "Silver",
                R.drawable.silver,
                Color(0xFFB3CCC8)
            ) to 5,
            ChatUser(
                "SHAI",
                R.drawable.shai,
                iconColor = null
            ) to 1,
        )

        fun factory(
            chatRepository: ChatRepositoryInterface,
            msgRepository: MsgRepositoryInterface,
            aiService: AiServicesInterface,
            dataStoreRepo: DataStoreInterface,
            clipboard: ClipboardManager,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ChatViewModel(
                        chatRepository,
                        msgRepository,
                        aiService,
                        dataStoreRepo,
                        clipboard,
                        createSavedStateHandle()
                    )
                }
            }
    }
}