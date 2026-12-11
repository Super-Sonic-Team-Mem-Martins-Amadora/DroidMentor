package com.example.droidmentor.ui.screens.screensview

import android.util.Log
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.droidmentor.ChatUser
import com.example.droidmentor.R
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import com.example.droidmentor.ui.components.ChatAlertDialog
import com.example.droidmentor.ui.components.ChatInput
import com.example.droidmentor.ui.components.Conversation
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.LoadingScreen
import com.example.droidmentor.ui.components.Logo
import com.example.droidmentor.ui.components.Picker
import com.example.droidmentor.ui.components.PickerOption
import com.example.droidmentor.ui.components.headerSize
import com.example.droidmentor.ui.theme.DroidMentorTheme
import com.example.droidmentor.ui.theme.comicSansFamily
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatOptionsState
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ChatScreenView(
    state: ChatScreenState,
    opts: ChatOptionsState,
    dismissAlert: () -> Unit = {},
    openPicker: () -> Unit = {},
    pickModel: (id: String) -> Unit = {},
    bClick: () -> Unit = {},
    onSend: (String) -> Unit = {},
    onCopy: (name: String, content: String) -> Unit = {_, _ -> },
    onValueChangedMessage: (String) -> Unit = {},
    getMessage: () -> String = { "" },
    onRefresh: (String) -> Unit = {},
    onOpenSidebar: () -> Unit = {}
) {
    val chattingDisabled = state is ChatScreenState.Chatting && (!state.chatting || opts.models.any { it.label == state.chat.model && it.disabled })

    val logosAlpha by animateFloatAsState(
        targetValue = if (state is ChatScreenState.NewChat) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = EaseInOutCubic),
        label = "logosFade"
    )

    val typography = when (opts.textSize) {
        TextSize.LARGE -> MaterialTheme.typography.bodyLarge
        TextSize.MEDIUM -> MaterialTheme.typography.bodyMedium
        TextSize.SMALL -> MaterialTheme.typography.bodySmall
    }

    var click by remember { mutableIntStateOf(0) }
    val uriHandler = LocalUriHandler.current
    val logo = @Composable {
        DroidIcon(
            iconFile = R.drawable.logo,
            iconSize = headerSize,
            iconDesc = "DroidMentor",
            tint = Color.Unspecified,
            modifier = Modifier
                .clickable(
                    interactionSource = null,
                    indication = null,
                ) {
                    click++
                    if (click < 15) return@clickable
                    if (click == 15) {
                        val url = "https://youtu.be/szby7ZHLnkA"
                        uriHandler.openUri(url)
                    }
                    click = 0
                }
                .graphicsLayer { alpha = -(logosAlpha - 1f) }
        )
    }

    val inputPlaceholder = @Composable {
        Text(
            text = "Ask anything...",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    val header = @Composable {
        Header(
            button = {
                IconButton(
                    icon = {
                        DroidIcon(
                            iconFile = R.drawable.burger,
                            iconSize = headerSize,
                            iconDesc = "Sidebar"
                        )
                    },
                    onClick = onOpenSidebar
                )
            },
            icon = if (state !is ChatScreenState.NewChat) logo else null,
            modifier = Modifier.padding(top = 20.dp).padding(horizontal = 20.dp)
        )
    }

    Scaffold(
        topBar = header,
        //containerColor = Color.Black,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                is ChatScreenState.LoadingChat -> LoadingScreen()
                is ChatScreenState.NewChat -> Unit
                is ChatScreenState.Error -> Unit
                is ChatScreenState.Chatting -> {
                    val msgs: List<Msg> = if (!state.chatting) {
                        state.messages
                            .toMutableList()
                            .also {
                                it.add(
                                    Msg(
                                        id = "loading",
                                        chatId = state.chat.id,
                                        order = state.messages.size + 1,
                                        content = "...",
                                        isUser = false
                                    )
                                )
                            }
                    } else {
                        state.messages
                    }
                    Conversation(
                        msgs,
                        typography = typography,
                        ai = state.ai,
                        author = state.author,
                        onRefresh = { id ->
                            onRefresh(id)
                        },
                        bottom = {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "DroidMentor can make mistakes. Please double-check responses.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.surfaceDim,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(150.dp))
                            }
                        },
                        onCopy = { text ->
                            onCopy("Message", text)
                        },
                        canCopy = { msg -> msg.content.isNotBlank() },
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }
            }
            if (logosAlpha != 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer { alpha = logosAlpha }
                ) {
                    Column {
                        Spacer(Modifier.height(30.dp))
                        Logo(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = null,
                                    indication = null,
                                    onClick = bClick
                                ),
                            label = {
                                Box {
                                    Text(
                                        text = if (opts.ball) "8Ball" else "DroidMentor",
                                        style = TextStyle(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            fontFamily = comicSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (opts.ball) 100.sp else 52.sp,
                                            lineHeight = 24.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                    )
                                    Text(
                                        text = if (opts.ball) "8Ball" else "DroidMentor",
                                        style = TextStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            drawStyle = Stroke(
                                                width = 7f
                                            ),
                                            fontFamily = comicSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (opts.ball) 100.sp else 52.sp,
                                            lineHeight = 24.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                    )
                                }
                            }
                        )
                    }
                }
            }
            Column(
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.align(Alignment.BottomCenter).padding(15.dp)
            ) {
                val pickerDisabled = (
                    opts.ball ||
                    opts.models.isEmpty() ||
                    (state is ChatScreenState.Chatting && state.chat.model == "8ball")
                )
                
                val pickerLabel = if (state is ChatScreenState.Chatting) {
                    state.chat.model
                } else opts.curMod ?: "Pick a Model"

                if (!pickerDisabled) {
                    Picker(
                        label = pickerLabel,
                        title = "Pick an\nAI Model",
                        options = opts.models,
                        modifier = Modifier,
                        selected = opts.models.find {
                            it.label == pickerLabel
                        },
                        openPicker = openPicker,
                        onPick = pickModel
                    )
                }
                ChatInput(
                    onSend = { msg ->
                        Log.d("CHAT", msg)
                        onSend(msg)
                    },
                    onValueChanged = onValueChangedMessage,
                    placeholder = if (state is ChatScreenState.NewChat) inputPlaceholder else null,
                    initialValue = getMessage(),
                    disabled = chattingDisabled,
                    modifier = Modifier.height(90.dp)
                )
            }
        }
    }
    opts.alert?.let { ChatAlertDialog(it, dismissFunction = dismissAlert) }
}

@Suppress("Unused")
class ChatViewPreviews {
    val messages = listOf(
        "Hello, how are you",
        "I am fine.",
        "Can you wash my dog?",
        "As an LLM I am unable to interact with your doggy, I apologise!",
        "Bro pleaseeee \uD83E\uDD7A I will do anything im soooooo lazy please chat chippidy help me",
        "I'm not ChatGPT so I'm unable to assist you but I will see what I can do, try again later.",
        "ok chat gippidy, thank you chat chippidy",
        "Its not a problem! If you need anything else, dont hesitate to ask!"
    )

    val aiMSG = listOf(
        "I'm sorry, im unable to assist with your request.",
        "Can you please try again?",
        "Try again later.",
        "Service Unavailable",
        "undefined",
        "no",
        "I don't know what you mean, please rephrase.",
        "I'm unable to assist with that."
    )

    fun getPreviewChat() = Chat(
        title = "Preview Chat",
        model = "model"
    )

    fun getPreviewMsgs(chatId: String) = messages.mapIndexed { i, message ->
        Msg(
            chatId = chatId,
            order = i + 1,
            content = message,
            isUser = (i % 2 == 0)
        )
    }

    val chatBall = Chat(
        title = "Preview 8Ball Chat",
        model = "8ball"
    )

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

    private fun getUser(roll: Int, names: List<Pair<ChatUser, Int>>): ChatUser {
        require(names.sumOf { it.second } == 100)
        var cumulative = 0
        return names.first { (_, probability) ->
            cumulative += probability
            roll < cumulative
        }.first
    }

    @Composable
    private fun PreviewOf(state: ChatScreenState, models: List<PickerOption> = listOf()) {
        DroidMentorTheme {
            ChatScreenView(
                state = state,
                opts = ChatOptionsState(
                    ball = false,
                    textSize = TextSize.MEDIUM,
                    curMod = "idk_model",
                    models = models,
                    alert = null
                ),
                onCopy = {name, msg -> Log.d("ChatScreenView", "Copying $msg to $name")},
                onRefresh = { Log.d("ChatScreenView", "refrshing $it")},
                onSend = { Log.d("ChatScreenView", "Sending Message $it")}
            )
        }
    }

    @Preview(showBackground = true, name = "New Chat")
    @Composable
    fun NewChatScreenPreview() = PreviewOf(ChatScreenState.NewChat)

    @Preview(showBackground = true, name = "Loading Chat")
    @Composable
    fun LoadingChatScreenPreview() = PreviewOf(ChatScreenState.LoadingChat)

    @Preview(showBackground = true, name = "Chat")
    @Composable
    fun ChatScreenPreview() {
        val chat = getPreviewChat()
        val rng = Random(chat.id.hashCode())
        return PreviewOf(
            ChatScreenState.Chatting(
                chat = chat,
                messages = getPreviewMsgs(chat.id),
                ai = getUser(rng.nextInt(100), ais),
                author = getUser(rng.nextInt(100), authors),
                chatting = true
            ),
            listOf(
                PickerOption("gemini-4", "gemini-4"),
                PickerOption("gemini-3", "gemini-3")
            )
        )
    }

    @Preview(showBackground = true, name = "Chat")
    @Composable
    fun ChattingWaitingScreenPreview() {
        val chat = getPreviewChat()
        val rng = Random(chat.id.hashCode())
        val msgs = getPreviewMsgs(chat.id)
        return PreviewOf(
            ChatScreenState.Chatting(
                chat = chat,
                messages = msgs.subList(0, msgs.size-1),
                ai = getUser(rng.nextInt(100), ais),
                author = getUser(rng.nextInt(100), authors),
                chatting = false
            )
        )
    }

    @Preview(showBackground = true, name = "Chatting Chat")
    @Composable
    fun ChattingScreenPreview() {
        val aiMSG = listOf("Reply hazy try again.", "Ask again later.", "Better not tell you now.", "Cannot predict now.", "Go for it!", "You will have to wait.", "Ask again later.", "Concentrate and ask again.", "Never going to happen!", "The odds of that happening are pretty slim.", "My reply is no.", "My sources say no.", "Very doubtful.", "No.", "I have no response for that question...", "Why would I tell you?", "Forget about it.", "Don't bet on it.", "Who knows?", "Without a doubt.", "You may rely on it.", "Outlook good.", "Probably.", "Most likely.", "This is not the Bot you're looking for ༼ﾉ۞⌂۞༽ﾉ", "There's a pretty good chance.", "No, don't even think about.", "Yes, in due time.", "It is certain.", "Signs point to yes.", "Yes definitely.", "As I see it, yes.", "Yes.", "Signs point to yes.")

        val msgs = remember { mutableStateListOf<Msg>() }

        val scope = rememberCoroutineScope()

        DroidMentorTheme {
            ChatScreenView(
                state = ChatScreenState.Chatting(
                    chat = chatBall,
                    messages = msgs,
                    ai = ChatUser(
                        name = "8Ball",
                        resource = R.drawable.ball,
                    ),
                    author = ChatUser(
                        name = "User",
                        resource = R.drawable.tails,
                    ),
                    chatting = true
                ),
                opts = ChatOptionsState(
                    ball = false,
                    textSize = TextSize.MEDIUM,
                    curMod = "8ball",
                    models = listOf(PickerOption("8", "8ball")),
                    alert = null
                ),
                onSend = {
                    msgs.add(
                        Msg(
                            content = it,
                            chatId = chatBall.id,
                            isUser = true,
                            order = msgs.size + 1
                        )
                    )
                    scope.launch {
                        delay(1500.milliseconds)
                        msgs.add(
                            Msg(
                                content = aiMSG.random(),
                                chatId = chatBall.id,
                                isUser = false,
                                order = msgs.size + 1
                            )
                        )
                    }

                }
            )
        }
    }
}