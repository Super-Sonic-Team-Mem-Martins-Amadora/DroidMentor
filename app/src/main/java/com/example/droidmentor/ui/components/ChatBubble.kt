package com.example.droidmentor.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.droidmentor.ChatUser
import com.example.droidmentor.R
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography


private val ChatBubbleShapeAI = RoundedCornerShape(0.dp, 20.dp, 20.dp, 20.dp)
private val ChatBubbleShapeMe = RoundedCornerShape(20.dp, 0.dp, 20.dp, 20.dp)


@Composable
fun Loading() {
    Row(
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        DroidIcon(
            iconFile = R.drawable.loading,
            iconSize = 16.dp,
            tint = MaterialTheme.colorScheme.tertiary
        )
        Text(
            modifier = Modifier.padding(start = 4.dp),
            text = "Loading...",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
fun ChatBubble(
    content: String,
    isUser: Boolean,
    modifier: Modifier = Modifier,
    textSize: TextUnit = TextUnit.Unspecified,
    canCopy: Boolean = !isUser,
    isLoading: Boolean = false,
    author: ChatUser? = null,
    onRefresh: () -> Unit = {},
    onCopy: () -> Unit = {},
){
    val backgroundBubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val borderBubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    val textBubbleColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        Color.White
    }
    val bubbleShape = if (isUser) ChatBubbleShapeMe else ChatBubbleShapeAI

    Column(
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
        modifier = modifier,
    ) {
        val hasText = content.isNotBlank()
        author?.let {
            Spacer(Modifier.height(4.81.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = if (isLoading) Modifier.alpha(0.4f) else Modifier
            ) {
                val painter = painterResource(it.resource)
                val d = 0.19.dp
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    if (it.iconColor == Color.Unspecified) {
                        listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
                        .forEach { (x, y) ->
                            Icon(painter, null, Modifier.size(20.dp).offset(d * x, d * y), tint = it.outlineColor)
                        }
                    }
                    Icon(
                        painter,
                        contentDescription = it.name,
                        modifier = Modifier.size(20.dp),
                        tint = it.iconColor ?: MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 15.sp,
                    color = it.color ?: MaterialTheme.colorScheme.surfaceDim
                )
            }
            Spacer(Modifier.height(3.dp))
        } ?: Spacer(Modifier.height(23.19.dp))
        Surface(
            color = backgroundBubbleColor,
            shape = bubbleShape,
            border = BorderStroke(3.dp, borderBubbleColor),
            modifier = if (isLoading) Modifier.alpha(0.4f) else Modifier
        ) {
            Box(
                modifier = Modifier.padding(14.dp)
            ) {
                if (hasText) {
                    val style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSize)
                    SelectionContainer {
                        Markdown(
                            content = content,
                            modifier = Modifier.wrapContentSize(),
                            typography = markdownTypography(
                                text = style,
                                paragraph = style,
                                textLink = TextLinkStyles(
                                    style = style.toSpanStyle().copy(
                                        textDecoration = TextDecoration.Underline,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                )
                            ),
                            colors = markdownColor(text = textBubbleColor),
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier.height(43.dp)
        ) {
            if (isLoading) {
                Loading()
                Spacer(Modifier.height(23.dp))
                return
            }
            if (canCopy) {
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    Spacer(Modifier.width(3.dp))
                    IconButton(
                        icon = {
                            DroidIcon(
                                iconFile = R.drawable.copy,
                                iconSize = 25.dp,
                                iconDesc = "Copy"
                            )
                        },
                        onClick = onCopy,
                        modifier = Modifier.size(35.dp)
                    )
                    if (isUser) {
                        IconButton(
                            icon = {
                                DroidIcon(
                                    iconFile = R.drawable.refresh,
                                    iconSize = 25.dp,
                                    iconDesc = "Refresh"
                                )
                            },
                            onClick = onRefresh,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun UserChatBubblePreview() {
    PreviewBox(dark = true) {
        ChatBubble(
            content = "This is a preview User chat message!",
            isUser = true,
            author = ChatUser(
                name = "User",
                resource = R.drawable.sonic,
            ),
        )
    }
}

@Preview
@Composable
fun NoAuthorChatBubblePreview() {
    PreviewBox(dark = true) {
        ChatBubble(
            content = "This is a preview No Author message!",
            isUser = true,
        )
    }
}

@Preview
@Composable
fun LoadingChatBubblePreview() {
    PreviewBox(dark = true) {
        ChatBubble(
            content = "...",
            isUser = false,
            author = ChatUser(
                name = "Ai",
                resource = R.drawable.shadow,
            ),
            isLoading = true
        )
    }
}

@Preview
@Composable
fun AIDarkChatBubblePreview() {
    PreviewBox(dark = true) {
        ChatBubble(
            content = "This is a preview AI chat message!",
            isUser = false,
            author = ChatUser(
                name = "Ai",
                resource = R.drawable.shadow,
            ),
        )
    }
}

@Preview
@Composable
fun AIChatBubblePreview() {
    PreviewBox {
        ChatBubble(
            content = "This is a preview AI chat message!",
            isUser = false,
            author = ChatUser(
                name = "Ai",
                resource = R.drawable.shadow,
            ),
        )
    }
}

@Preview
@Composable
fun ChatBubbleLongPreview() {
    PreviewBox {
        ChatBubble(
            content = "This is a long preview chat message! Lorem ipsum dolor sit amet, consectetur adipiscing elit. Pellentesque tristique nisl non dolor cursus, ac blandit sem vehicula. Praesent in orci ac eros vulputate scelerisque at vel urna. Nullam dolor arcu, tempus vel posuere sed, dictum in arcu. Aliquam in dui vehicula, tristique lorem sit amet, volutpat tortor. Etiam auctor non nunc et imperdiet. Suspendisse potenti. Etiam laoreet mi nec libero facilisis, eget rutrum nisi tincidunt. Maecenas tristique sapien vel felis porta viverra. Maecenas auctor lorem nibh, sed vestibulum orci euismod vitae. Nullam auctor dolor vitae euismod fringilla. Quisque enim odio, rutrum in mi at, sodales tristique turpis. Mauris vestibulum arcu vel velit dapibus, eu congue odio maximus. Quisque molestie venenatis euismod.",
            isUser = false,
            author = ChatUser(
                name = "Ai",
                resource = R.drawable.shadow,
            ),
        )
    }
}