package com.example.droidmentor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DeleteModal(
    chatId: String,
    chatTitle: String,
    onSend: (String) -> Unit,
    dismissFunction: () -> Unit,
    modifier: Modifier = Modifier,
){
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Do you really want to delete chat $chatTitle?")

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DroidButton(
                label = "No",
                onClick = {
                    dismissFunction()
                },
                modifier = Modifier.height(48.dp).width(120.dp)
            )
            DroidButton(
                label = "Yes",
                onClick = {
                    onSend(chatId)
                    dismissFunction()
                },
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.height(48.dp).width(120.dp)
            )
        }


    }

}