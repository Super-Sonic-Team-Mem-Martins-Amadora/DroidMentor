package com.example.droidmentor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droidmentor.R
import com.example.droidmentor.ui.components.Dialog
import com.example.droidmentor.ui.components.DroidButton
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.ErrorUI
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.PreviewBox
import com.example.droidmentor.ui.components.headerSize
import com.example.droidmentor.ui.viewmodels.SettingsViewModel
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState

data class SettingButton(
    val label : String,
    val action : () -> Unit,
    val content: @Composable ()-> Unit,
)

@Composable
fun Settings(
    viewModel : SettingsViewModel,
    onBack: () -> Unit = {},
    onEasterEgg: () -> Unit = {},
    onOpenAbout: () -> Unit = {}
) {
    val currentState = viewModel.state.collectAsStateWithLifecycle().value
    var currentLabel by remember { mutableStateOf("") }

    val themeContent = @Composable {

        DroidButton(
            label = "Light",
            onClick = {},
            alignLeft = true,
            icon = {
                DroidIcon(
                    iconFile = R.drawable.sonic,
                    iconSize = 24.dp,
                    tint = Color.Unspecified,
                    iconDesc = "Chat Bubble"
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        DroidButton(
            label = "Dark",
            alignLeft = true,
            onClick = {},
            icon = {
                DroidIcon(
                    iconFile = R.drawable.shadow,
                    iconSize = 24.dp,
                    tint = Color.Unspecified,
                    iconDesc = "Chat Bubble"
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
    val apiKeyContent = @Composable{

        Surface(
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(3.dp, color = MaterialTheme.colorScheme.primary),
        ) {
            Column {
                var chatInput by remember { mutableStateOf("") }
                val isLoading = currentState == SettingsState.Loading
                if (currentState == SettingsState.Content || isLoading) {
                    TextField(
                        placeholder = {
                            Text(
                                text = "Set API Key",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.sendAPIKey(chatInput) }
                        ),
                        trailingIcon = {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        )
                    )
                    DroidButton(
                        label = "Send",
                        onClick = { viewModel.sendAPIKey(chatInput) },
                    )
                }
                if (currentState == SettingsState.APIKeyError) {
                    Text(
                        modifier = Modifier.padding(start = 4.dp),
                        text = "Invalid API key",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }

    val settingsOptions = arrayOf(
        SettingButton(
            label = "Theme",
            action = {
                currentLabel = "Theme"
            },
            content = themeContent
        ),
        SettingButton(
            label = "API Key",
            action = {
                currentLabel = "APIKey"
            },
            content = apiKeyContent
        ),
        SettingButton(
            label = "About",
            action = onOpenAbout,
            content = {}
        ),
    )

    if(currentState is SettingsState.Error){
        ErrorUI(currentState.error,viewModel::onRetry)
    }
    else {
        Scaffold(
            topBar = {
                Column {
                    Header(
                        title = "Settings",
                        button = {
                            IconButton(
                                icon = {
                                    DroidIcon(
                                        iconFile = R.drawable.back,
                                        iconDesc = "Back",
                                        iconSize = headerSize,
                                    )
                                },
                                onClick = onBack,
                                modifier = Modifier.size(headerSize)
                            )
                        },
                        icon = {
                            DroidIcon(
                                iconFile = R.drawable.settings,
                                iconDesc = "Settings",
                                iconSize = headerSize
                            )
                        },
                        modifier = Modifier.padding(20.dp)
                    )
                }

            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null, // no ripple, so it stays invisible
                            onClick = onEasterEgg //Easter egg
                        )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    settingsOptions.forEach { option ->
                        DroidButton(
                            label = option.label,
                            onClick = {
                                currentLabel = option.label
                                option.action()
                            },
                            alignLeft = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (option.label == currentLabel) {
                            Dialog(
                                onDismissRequest = {
                                    currentLabel = ""
                                },
                                confirmButton = {},
                                title = option.label,
                                content = option.content
                            )
                        }
                    }
                }
            }
        }
    }
}