package com.example.droidmentor.ui.screens

import android.util.Log
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.droidmentor.R
import com.example.droidmentor.ui.components.ChatInput
import com.example.droidmentor.ui.components.Conversation
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.LoadingScreen
import com.example.droidmentor.ui.components.Logo
import com.example.droidmentor.ui.components.headerSize
import com.example.droidmentor.ui.theme.comicSansFamily
import com.example.droidmentor.ui.viewmodels.viewmodelstates.ChatScreenState

@Composable
fun ChatScreenView(
    state: ChatScreenState,
    bClick: () -> Unit = {},
    onSend: (String) -> Unit = {},
    onRefresh: (Int) -> Unit = {},
    onOpenSidebar: () -> Unit = {}
) {

    val logosAlpha by animateFloatAsState(
        targetValue = if (state == ChatScreenState.NewChat) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = EaseInOutCubic),
        label = "logosFade"
    )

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
            icon = if (-(logosAlpha - 1f) != 0f) logo else null,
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
            }
            if (!newChat) {
                Conversation(
                    viewModel.conversation,
                    onRefresh = { i ->
                        viewModel.refresh(i)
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
                            Spacer(modifier = Modifier.height(110.dp))
                        }
                    },
                    onCopy = { text ->
                        viewModel.copyText("Message", text)
                    },
                    canCopy = { i -> viewModel.canCopyMessage(i) },
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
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
                                    onClick = viewModel::ballClick
                                ),
                            label = {
                                Box {
                                    Text(
                                        text = if (!viewModel.ball) "DroidMentor" else "8Ball",
                                        style = TextStyle(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            fontFamily = comicSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 52.sp,
                                            lineHeight = 24.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                    )
                                    Text(
                                        text = if (!ball) "DroidMentor" else "8Ball",
                                        style = TextStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            drawStyle = Stroke(
                                                width = 7f
                                            ),
                                            fontFamily = comicSansFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 52.sp,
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
            ChatInput(
                onSend = { msg ->
                    Log.d("CHAT", msg)
                    //viewModel.onSend(msg)
                },
                placeholder = if (newChat) inputPlaceholder else null,
                modifier = Modifier
                    .padding(15.dp)
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}