package com.example.droidmentor.ui.components

import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.droidmentor.R
import com.example.droidmentor.core.domain.Chat
import java.time.LocalDateTime

@Composable
fun ChatList(
    chatList: List<Chat>,
    modifier: Modifier = Modifier,
    editFunction: (String, String) -> Unit = {_,_ -> },
    deleteFunction: (String) -> Unit = {},
    lazyListState: LazyListState = rememberLazyListState(),
    withTimestamp: Boolean = false,
    topFade: Boolean = false,
    bottomFade: Boolean = false,
    bottom: (@Composable ()-> Unit)? = null,
    onOpenChat: (String) -> Unit = {}
){

    var openDialog by remember { mutableStateOf("") }
    var currentChat by remember { mutableStateOf<Chat?>(null) }

    // Backwards -> Top
    // Forwards -> Bottom
    val topAlpha by animateFloatAsState(if (lazyListState.canScrollBackward) 1f else 0f, label = "topFade")
    val bottomAlpha by animateFloatAsState(if (lazyListState.canScrollForward) 1f else 0f, label = "bottomFade")

    Box(
        modifier = modifier
    ) {
        LazyColumn(
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
        ) {
            items(
                items = chatList,
                key = {it.id}
            ) { chat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f)
                    ) {
                        ChatButton(
                            chatTitle = chat.title,
                            onClick = {
                                onOpenChat(chat.id)
                            },
                            icon = {
                                DroidIcon(
                                    iconFile = R.drawable.chat,
                                    iconSize = 32.dp
                                )
                            },
                            lastDateModified = if (withTimestamp) chat.lastDateModified else null
                        )
                    }
                    Row(
                    ) {
                        IconButton(
                            modifier = Modifier.size(40.dp),
                            icon = {
                                DroidIcon(
                                    iconFile = R.drawable.edit,
                                    iconSize = 30.dp,
                                    iconDesc = "Edit"
                                )
                            },
                            onClick = {
                                openDialog = "Edit"
                                currentChat = chat
                            }
                        )
                        IconButton(
                            modifier = Modifier.size(40.dp),
                            icon = {
                                DroidIcon(
                                    iconFile = R.drawable.trash,
                                    iconSize = 30.dp,
                                    iconDesc = "Trash",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            },
                            onClick = {
                                openDialog = "Delete"
                                currentChat = chat
                            }
                        )
                    }

                }

            }
            if (bottom != null) {
                item {
                    bottom()
                }
            }
        }
        if (topFade) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .height(50.dp)
                    .graphicsLayer {
                        Log.d("topAlpha","$topAlpha")
                        alpha = topAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(MaterialTheme.colorScheme.background, Color.Transparent)
                        )
                    )
            )
        }
        if (bottomFade) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(50.dp)
                    .graphicsLayer {
                        Log.d("bottomAlpha","$bottomAlpha")
                        alpha = bottomAlpha }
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

    if (openDialog != "" && currentChat != null) {
        val dismiss = {
            openDialog = ""
            currentChat = null
        }

        Dialog(
            onDismissRequest = dismiss,
            confirmButton = {},
            title = "$openDialog chat",
            content = {
                currentChat?.let {
                    if (openDialog == "Edit") {
                        EditModal(
                            it.id,
                            it.title,
                            editFunction,
                            dismiss
                        )
                    }

                    if (openDialog == "Delete") {
                        DeleteModal(
                            it.id,
                            it.title,
                            deleteFunction,
                            dismiss
                        )
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChatListPreviewWithoutTimeStamp(){

    val chats = buildList {
        var i = 0
        while (i < 15) {
            add(Chat(
                id = "$i",
                title = "Chat $i",
                lastDateModified = LocalDateTime.now(),
                model = "model"
            ))
            i++
        }
    }
    PreviewBox {
        ChatList(
            chatList = chats,
            editFunction = {_,_ -> },
            deleteFunction = {},
            withTimestamp = true,
            topFade = true,
            bottomFade = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChatListPreviewWithTimeStamp(){

    val chats = buildList {
            var i = 0
            while (i < 15) {
                    add(Chat(
                        id = "$i",
                        title = "Chat $i",
                        lastDateModified = LocalDateTime.now(),
                        model = "model"
                    ))
                i++
            }
        }

    PreviewBox {
        ChatList(
            chatList = chats,
            editFunction = {_,_ -> },
            deleteFunction = {},
            withTimestamp = false,
            topFade = true,
            bottomFade = true
        )
    }
}