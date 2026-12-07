package com.example.droidmentor.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.droidmentor.ChatAlert
import com.example.droidmentor.R

@Composable
fun ChatAlertDialog(
    chatAlert: ChatAlert,
    dismissFunction: () -> Unit = {},
    modifier: Modifier = Modifier,
){

    Dialog(
        onDismissRequest = {
            dismissFunction()
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                DroidButton(
                    label = "Dismiss",
                    onClick = {
                        dismissFunction()
                    }
                )
            }
        },
        modifier = Modifier.border(6.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(20.dp)),
        content = {
            Column(
                modifier = modifier.heightIn(140.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    DroidIcon(
                        iconFile = R.drawable.metal,
                        iconSize = headerSize,
                        iconDesc = "ChatAlert",
                        tint = Color.Unspecified
                    )
                    Text(
                        text = chatAlert.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = chatAlert.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

            }

        }
    )
}


@Preview(showBackground = true)
@Composable
fun ChatAlertPreview(){
    PreviewBox(padding = 20.dp) {
        var openAlertDialog by remember { mutableStateOf(false) }
        DroidButton(
            label = "Click Here",
            onClick = {
                openAlertDialog = true
            }
        )
        if (openAlertDialog){
            ChatAlertDialog(
                ChatAlert("ERRO", "MUITOS ERRINHOS MAUZINHOSugiufviuyfiuyfuiofiufuitgf877ftg87dfctydiufruo8fyudf8777frgiutgfuif7ipuçufuifguiMUITOS ERRINHOS MAUZINHOSugiufviuyfiuyfuiofiufuitgf877ftg87dfctydiufruo8fyudf8777frgiutgfuif7ipuçufuifgui"),
                dismissFunction = {
                    openAlertDialog = false
                }
            )
        }
    }
}