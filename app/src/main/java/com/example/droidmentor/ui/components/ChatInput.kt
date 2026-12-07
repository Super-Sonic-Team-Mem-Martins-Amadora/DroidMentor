package com.example.droidmentor.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.droidmentor.R
import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.parser.CancellationToken
import org.intellij.markdown.parser.MarkdownParser

@Composable
fun ChatInput(
    modifier: Modifier = Modifier,
    onSend: (String) -> Unit = {},
    onValueChanged: (String) -> Unit = {},
    initialValue: String = "",
    disabled: Boolean = false,
    placeholder: @Composable (() -> Unit)? = null,
) {
    var chatInput by remember { mutableStateOf(initialValue) }

    val sendAlpha by animateFloatAsState(
        targetValue = if (chatInput.isNotBlank()) 1f else 0f,
        animationSpec = tween(durationMillis = 150, easing = EaseInOutCubic),
        label = "sendFade"
    )

    Surface(
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(3.dp, color = MaterialTheme.colorScheme.primary),
        color = if (disabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val markerColor = MaterialTheme.colorScheme.outline
            val codeBg = MaterialTheme.colorScheme.surfaceVariant
            val linkColor = MaterialTheme.colorScheme.tertiary
            val highlighter = remember(markerColor, codeBg, linkColor) { MarkdownHighlighter(markerColor, codeBg, linkColor) }
            val send = {
                if (chatInput.isNotBlank()) {
                    onSend(chatInput.trim())
                    chatInput = ""
                }
            }

            TextField(
                placeholder = placeholder,
                value = chatInput,
                onValueChange = {
                    chatInput = it
                    onValueChanged(it)
                },
                visualTransformation = highlighter,
                enabled = !disabled,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,

                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.8f)
            )
            if (sendAlpha != 0f) {
                Button(
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .aspectRatio(1f)
                        .weight(0.2f)
                        .graphicsLayer(alpha = sendAlpha),
                    enabled = !disabled,
                    contentPadding = PaddingValues(5.dp),
                    onClick = send
                ) {
                    Icon(
                        painter = painterResource(R.drawable.send),
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// stolen but I get it
class MarkdownHighlighter(
    private val markerColor: Color,
    private val codeBackground: Color,
    private val linkColor: Color
) : VisualTransformation {

    private val parser = MarkdownParser(
        flavour = GFMFlavourDescriptor(),
        cancellationToken = CancellationToken.NonCancellable,
    )

    // each # ## ### thingy
    private val headings = setOf(
        MarkdownElementTypes.ATX_1, MarkdownElementTypes.ATX_2, MarkdownElementTypes.ATX_3,
        MarkdownElementTypes.ATX_4, MarkdownElementTypes.ATX_5, MarkdownElementTypes.ATX_6,
    )

    // normal markdown markers
    private val markers = setOf(
        MarkdownTokenTypes.EMPH,                                    // each * or _ in bold/italic
        MarkdownTokenTypes.BACKTICK,                                // ` around inline code
        MarkdownTokenTypes.ATX_HEADER,                              // #
        MarkdownTokenTypes.CODE_FENCE_START,                        // ```
        MarkdownTokenTypes.CODE_FENCE_END,                          // ```
        GFMTokenTypes.TILDE,                                        // ~~ strikethrough
        MarkdownTokenTypes.LBRACKET, MarkdownTokenTypes.RBRACKET,   // [ ]
        MarkdownTokenTypes.LPAREN, MarkdownTokenTypes.RPAREN,       // ( )
        MarkdownTokenTypes.LT, MarkdownTokenTypes.GT,               // < > around autolinks
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val tree = parser.buildMarkdownTreeFromString(raw as CharSequence)

        val styled = buildAnnotatedString {
            append(raw)
            walk(tree)
        }
        // only styles were added, no characters changed
        return TransformedText(styled, OffsetMapping.Identity)
    }

    private fun AnnotatedString.Builder.walk(node: ASTNode) {
        styleFor(node.type)?.let { addStyle(it, node.startOffset, node.endOffset) }
        node.children.forEach { walk(it) }
    }

    private fun styleFor(type: IElementType): SpanStyle? = when (type) {
        MarkdownElementTypes.STRONG -> SpanStyle(fontWeight = FontWeight.Bold)
        MarkdownElementTypes.EMPH -> SpanStyle(fontStyle = FontStyle.Italic)
        GFMElementTypes.STRIKETHROUGH -> SpanStyle(textDecoration = TextDecoration.LineThrough)
        MarkdownElementTypes.CODE_SPAN,
        MarkdownElementTypes.CODE_FENCE -> SpanStyle(fontFamily = FontFamily.Monospace, background = codeBackground)
        MarkdownElementTypes.LINK_TEXT -> SpanStyle(color = linkColor)
        MarkdownElementTypes.LINK_DESTINATION,
        MarkdownElementTypes.AUTOLINK,
        GFMTokenTypes.GFM_AUTOLINK -> SpanStyle(color = linkColor/*, textDecoration = TextDecoration.Underline*/)
        in headings -> SpanStyle(fontWeight = FontWeight.Bold)
        in markers -> SpanStyle(color = markerColor)
        else -> null
    }
}

@Preview
@Composable
fun ChatInputPreview() {
    PreviewBox {
        ChatInput(
            modifier = Modifier
                .height(90.dp)
                .fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun ChatInputTextPreview() {
    PreviewBox {
        ChatInput(
            modifier = Modifier
                .height(90.dp)
                .fillMaxWidth(),
            initialValue = "Hiiii"
        )
    }
}

@Preview
@Composable
fun ChatInputDisabledPreview() {
    PreviewBox {
        ChatInput(
            modifier = Modifier
                .height(90.dp)
                .fillMaxWidth(),
            disabled = true
        )
    }
}