package com.example.droidmentor.ui.screens.screensview

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.droidmentor.ChatAlert
import com.example.droidmentor.R
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.ui.components.ChatAlertDialog
import com.example.droidmentor.ui.components.ChatList
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.SearchInput
import com.example.droidmentor.ui.components.headerSize
import com.example.droidmentor.ui.theme.DroidMentorTheme
import com.example.droidmentor.ui.viewmodels.viewmodelstates.AllChatsState
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDateTime

@Composable
fun AllChatsScreenView(
    state: AllChatsState,
    lazyListState: LazyListState,
    errorState: ChatAlert? = null,
    onOpenSidebar: () -> Unit = {},
    onOpenNewChat: () -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    editFunction: (String, String) -> Unit = {_,_ -> },
    deleteFunction: (String) -> Unit = {},
    dismissFunction: () -> Unit = {}
){
    when (state) {
        is AllChatsState.Content -> {

            val chatList = state.chatList

            var filteredList by remember { mutableStateOf(chatList) }

            AllChatsScreenViewLayout(
                lazyListState,
                onOpenSidebar,
                onOpenNewChat,
                { input ->
                    filteredList = chatList.filter { chat ->
                        chat.title.contains(input, ignoreCase = true)
                    }
                },
                errorState,
                dismissFunction,
                {
                    ChatList(
                        chatList = filteredList,
                        editFunction = editFunction,
                        deleteFunction = deleteFunction,
                        lazyListState = lazyListState,
                        modifier = Modifier.fillMaxWidth(),
                        withTimestamp = true,
                        topFade = true,
                        bottomFade = true,
                        bottom = {
                            Spacer(
                                modifier = Modifier.size(10.dp)
                            )
                        },
                        onOpenChat = onOpenChat
                    )
                }

            )

        }
        is AllChatsState.Loading -> {

            AllChatsScreenViewLayout(
                lazyListState,
                onOpenSidebar,
                onOpenNewChat,
                null,
                null
            )

        }
        is AllChatsState.Error -> Unit
    }


}

@Composable
fun AllChatsScreenViewLayout(
    lazyListState: LazyListState,
    onOpenSidebar: () -> Unit,
    onOpenNewChat: () -> Unit,
    onHandler: ((String) -> Unit)? = null,
    errorState: ChatAlert? = null,
    dismissFunction: () -> Unit = {},
    content: (@Composable () -> Unit)? = null
) {

    // firstVisibleItemIndex -> first visible item
    // firstVisibleItemScrollOffset -> pixels quantity that past the first item
    // derivedStateOf -> only recomposes when the calculate state changes the state
    val expanded by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex == 0 &&
                    lazyListState.firstVisibleItemScrollOffset == 0

        }
    }

    val header = @Composable {
        Header(
            title = "AllChats",
            button = {
                IconButton(
                    icon = {
                        DroidIcon(
                            iconFile = R.drawable.burger,
                            iconDesc = "Sidebar",
                            iconSize = headerSize
                        )
                    },
                    onClick = onOpenSidebar,
                    modifier = Modifier.size(headerSize)
                )
            },
            icon = {
                DroidIcon(
                    iconFile = R.drawable.chat_bubble,
                    iconDesc = "Chat Bubble",
                    iconSize = headerSize
                )
            },
            modifier = Modifier.padding(20.dp)
        )
    }

    Scaffold(
        topBar = header,
        floatingActionButton = {
            /*
            ExtendedFloatingActionButton because has the expanded property that allows
            to shrink to just an icon naturally
            */
            ExtendedFloatingActionButton(
                onClick = onOpenNewChat,
                expanded = expanded,
                icon = {
                    DroidIcon(
                        iconFile = R.drawable.add,
                        iconDesc = "New Chat",
                        iconSize = 24.dp
                    )
                },
                text = {
                    Text("New Chat")
                },
                contentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.border(
                    width = 2.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        modifier = Modifier.fillMaxSize().imePadding()
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            SearchInput(
                onHandler = onHandler ?: {},
                modifier = Modifier.fillMaxWidth()
            )
            content?.invoke()
        }
        errorState?.let {
            ChatAlertDialog(
                dismissFunction = dismissFunction,
                chatAlert = errorState
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AllChatsContentPreview(){

    val chats = buildList {
        var i = 0
        while (i < 15) {
            add(Chat(
                id = "$i",
                title = "Chat $i",
                lastDateModified = LocalDateTime.now(),
                model = "GEMINI-ULTRA-TRON"
            ))
            i++
        }
    }
    DroidMentorTheme(darkTheme = true) {
        AllChatsScreenView(
            AllChatsState.Content(chats),
            rememberLazyListState()
        )
    }


}

@Preview(showBackground = true)
@Composable
fun AllChatsLoadingPreview(){

    DroidMentorTheme(darkTheme = true) {
        AllChatsScreenView(
            AllChatsState.Loading,
            rememberLazyListState()
        )
    }


}