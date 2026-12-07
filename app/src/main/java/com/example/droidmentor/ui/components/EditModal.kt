package com.example.droidmentor.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun EditModal(
    chatId: String,
    chatTitle: String,
    onSend: (String, String) -> Unit,
    dismissFunction: () -> Unit,
    modifier: Modifier = Modifier,
){

    var input by remember { mutableStateOf(chatTitle) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(3.dp,MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                placeholder = { Text("Type title here...", style = MaterialTheme.typography.bodyMedium) },
                value = input,
                onValueChange = { input = it },
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSend(input, chatId) }),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        DroidButton(
            label = "Send",
            onClick = {
                onSend(input, chatId)
                dismissFunction()
            },
            enabled = input.isNotBlank() && input != chatTitle,
            modifier = Modifier.fillMaxWidth()
        )
    }
}