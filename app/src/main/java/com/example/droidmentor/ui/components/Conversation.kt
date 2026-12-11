package com.example.droidmentor.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.droidmentor.ChatUser
import com.example.droidmentor.R
import com.example.droidmentor.core.domain.Msg

@Composable
fun Conversation(
    messages: List<Msg>,
    modifier: Modifier = Modifier,
    typography: TextStyle = MaterialTheme.typography.bodyMedium,
    ai: ChatUser? = null,
    author: ChatUser? = null,
    onRefresh: (String) -> Unit = {},
    onCopy: (String) -> Unit = {},
    canCopy: (Msg) -> Boolean = { !it.isUser },
    bottom: (@Composable () -> Unit)? = null,
) {
    val lazylistState = rememberLazyListState()

    val topAlpha by animateFloatAsState(if (lazylistState.canScrollForward) 1f else 0f, label = "topFade")
    val bottomAlpha by animateFloatAsState(if (lazylistState.canScrollBackward) 1f else 0f, label = "bottomFade")
    Box(
        modifier = modifier
    ) {
        LazyColumn(
            reverseLayout = true,
            state = lazylistState
        ) {
            if (messages.isNotEmpty()) {
                item {
                    bottom?.invoke()
                }
            }
            items(
                items = messages.reversed(),
                key = { it.id }
            ) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ChatBubble(
                        msg.content,
                        msg.isUser,
                        typography = typography,
                        canCopy = canCopy(msg),
                        author = if (msg.isUser) author else ai,
                        onRefresh = {
                            onRefresh(msg.id)
                        },
                        onCopy = {
                            onCopy(msg.content)
                        },
                        isLoading = msg.id == "loading",
                        modifier = Modifier.align(if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart)
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .height(50.dp)
                .graphicsLayer { alpha = topAlpha }
                .background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.background, Color.Transparent)
                    )
                )
        )
        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(50.dp)
                .graphicsLayer { alpha = bottomAlpha }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.background, Color.Transparent),
                        startY = Float.POSITIVE_INFINITY,
                        endY = 0.0f,
                    )
                )
        )
    }
}

@Preview
@Composable
fun ConversationPreview() {

    val messages = listOf(
        "Hello, how are you",
        "I am fine.",
        "Can you wash my dog?",
        "As an LLM I am unable to interact with your doggy, I apologise!",
        "Bro pleaseeee \uD83E\uDD7A I will do anything im soooooo lazy please chat chippidy help me",
        "I'm not ChatGPT so I'm unable to assist you but I will see what I can do, try again later."
    )

    PreviewBox {
        Conversation(
            buildList {
                messages.forEachIndexed { i, msg ->
                    add(Msg(
                        order = i + 1,
                        content = msg,
                        isUser = (i % 2 == 0),
                        chatId = "chatId"
                    ))
                }
            } as MutableList<Msg>,
            ai = ChatUser(
                name = "Ai",
                resource = R.drawable.shadow,
            ),
            author = ChatUser(
                name = "User",
                resource = R.drawable.sonic,
            ),
        )
    }
}

@Preview
@Composable
fun LongConversationPreview() {

    val messages = listOf(
        "Hello, how are you",
        "I am fine.",
        "Can you wash my dog?",
        "As an LLM I am unable to interact with your doggy, I apologise!",
        "Bro pleaseeee \uD83E\uDD7A I will do anything im soooooo lazy please chat chippidy help me",
        "I'm not ChatGPT so I'm unable to assist you but I will see what I can do, try again later."
    )

    PreviewBox {
        Conversation(
            buildList {
                var i = 0
                while (i < 5) {
                    messages.forEachIndexed { i, msg ->
                        add(Msg(
                            order = i + 1,
                            content = msg,
                            isUser = (i % 2 == 0),
                            chatId = "ChatId"
                        ))
                    }
                    i++
                }
            } as MutableList<Msg>
        )
    }
}