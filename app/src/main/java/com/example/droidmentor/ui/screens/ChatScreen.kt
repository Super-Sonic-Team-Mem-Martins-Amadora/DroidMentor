package com.example.droidmentor.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.core.domain.Account
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.ui.components.ErrorScreen
import com.example.droidmentor.ui.viewmodels.ChatViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState
import java.time.LocalDateTime

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onOpenSidebar: () -> Unit = {}
){
    val currentState = viewModel.state.collectAsStateWithLifecycle().value

    val messages by remember {
        derivedStateOf {
            viewModel.conversation.messages
        }
    }

    when (currentState) {
        is ChatScreenState.Error -> ErrorScreen(currentState.error, viewModel::onRetry)
        else -> ChatScreenView(
            state = currentState,
            bClick = viewModel::ballClick,
            onSend = viewModel::sendMessage,
            onRefresh = viewModel::refresh,
            onOpenSidebar = onOpenSidebar
        )
    }

}

@Preview
@Composable
fun ChatScreenPreview() {

    val ai = Account(
        "ai",
        "AI",
        false,
    )

    val user = Account(
        "man",
        "Human Man",
        true
    )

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

    val msgs = remember { mutableStateListOf<Msg>() }

    messages.forEachIndexed { i, msg ->
        msgs.add(Msg(msg, if (i % 2 == 0) user else ai))
    }

    val chat = Chat(
        title = "Chat Screen Example",
        messages = msgs,
        createdDate = LocalDateTime.now(),
        lastDateModified = LocalDateTime.now()
    )

    val scope = rememberCoroutineScope()

    /*DroidMentorTheme {
        ChatScreen(
            {
                chat.messages.add(
                    Msg(it, user)
                )
                scope.launch {
                    delay(1500.milliseconds)
                    chat.messages.add(Msg(aiMSG.random(), ai))
                }

            },
            conversation = chat
        )
    }*/
}

@Preview
@Composable
fun NoChatScreenPreview() {

    val ai = Account(
        "ai",
        "AI",
        false,
    )

    val user = Account(
        "man",
        "Human Man",
        true
    )

    val aiMSG = listOf("Reply hazy try again.", "Ask again later.", "Better not tell you now.", "Cannot predict now.", "Go for it!", "You will have to wait.", "Ask again later.", "Concentrate and ask again.", "Never going to happen!", "The odds of that happening are pretty slim.", "My reply is no.", "My sources say no.", "Very doubtful.", "No.", "I have no response for that question...", "Why would I tell you?", "Forget about it.", "Don't bet on it.", "Who knows?", "Without a doubt.", "You may rely on it.", "Outlook good.", "Probably.", "Most likely.", "This is not the Bot you're looking for ༼ﾉ۞⌂۞༽ﾉ", "There's a pretty good chance.", "No, don't even think about.", "Yes, in due time.", "It is certain.", "Signs point to yes.", "Yes definitely.", "As I see it, yes.", "Yes.", "Signs point to yes.")

    val msgs = remember { mutableStateListOf<Msg>() }

    val chat = Chat(
        title = "Chat Screen Example",
        messages = msgs,
        createdDate = LocalDateTime.now(),
        lastDateModified = LocalDateTime.now()
    )

    val scope = rememberCoroutineScope()

    /*DroidMentorTheme {
        ChatScreen(
            {
                chat.messages.add(
                    Msg(it, user)
                )
                scope.launch {
                    delay(1500.milliseconds)
                    chat.messages.add(Msg(aiMSG.random(), ai))
                }

            },
            conversation = chat
        )
    }*/
}