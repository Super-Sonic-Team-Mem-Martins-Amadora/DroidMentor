package com.example.droidmentor.ui.screens.screensview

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
import com.example.droidmentor.R
import com.example.droidmentor.ui.components.Dialog
import com.example.droidmentor.ui.components.DroidButton
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.headerSize
import com.example.droidmentor.ui.theme.DroidMentorTheme
import com.example.droidmentor.ui.viewmodels.viewmodelstates.SettingsState

enum class SettingsDialog(val title: String) {
    Theme("Theme"),
    ApiKey("API Key")
}

@Composable
fun SettingsScreenView(
    state: SettingsState,
    onBack: () -> Unit = {},
    onEasterEgg: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onSendApiKey: (String) -> Unit = {},
    initialDialog: SettingsDialog? = null,
) {
    var openDialog by remember { mutableStateOf(initialDialog) }

    Scaffold(
        topBar = {
            Header(
                title = "Settings",
                button = {
                    IconButton(
                        icon = { DroidIcon(iconFile = R.drawable.back, iconDesc = "Back", iconSize = headerSize) },
                        onClick = onBack,
                        modifier = Modifier.size(headerSize)
                    )
                },
                icon = { DroidIcon(iconFile = R.drawable.settings, iconDesc = "Settings", iconSize = headerSize) },
                modifier = Modifier.padding(20.dp)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onEasterEgg
                    )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DroidButton(
                label = "Theme",
                onClick = { openDialog = SettingsDialog.Theme },
                alignLeft = true,
                modifier = Modifier.fillMaxWidth()
            )
            DroidButton(
                label = "API Key",
                onClick = { openDialog = SettingsDialog.ApiKey },
                alignLeft = true,
                modifier = Modifier.fillMaxWidth()
            )
            DroidButton(
                label = "About",
                onClick = onOpenAbout,
                alignLeft = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    openDialog?.let { dialog ->
        Dialog(
            onDismissRequest = { openDialog = null },
            confirmButton = {},
            title = dialog.title,
            content = {
                when (dialog) {
                    SettingsDialog.Theme -> ThemeContent()
                    SettingsDialog.ApiKey -> ApiKeyContent(state, onSendApiKey)
                }
            }
        )
    }
}

@Composable
private fun ThemeContent() {
    DroidButton(
        label = "Light", onClick = {}, alignLeft = true,
        icon = { DroidIcon(iconFile = R.drawable.sonic, iconSize = 24.dp, tint = Color.Unspecified, iconDesc = "Light") },
        modifier = Modifier.fillMaxWidth()
    )
    DroidButton(
        label = "Dark", onClick = {}, alignLeft = true,
        icon = { DroidIcon(iconFile = R.drawable.shadow, iconSize = 24.dp, tint = Color.Unspecified, iconDesc = "Dark") },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ApiKeyContent(
    state: SettingsState,
    onSend: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
    ) {
        Column {
            var input by remember { mutableStateOf("") }
            val isLoading = state == SettingsState.Loading

            if (state == SettingsState.Content || isLoading) {
                TextField(
                    placeholder = { Text("Set API Key", style = MaterialTheme.typography.bodyMedium) },
                    value = input,
                    onValueChange = { input = it },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSend(input) }),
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
                DroidButton(label = "Send", onClick = { onSend(input) })
            }
            if (state == SettingsState.APIKeyError) {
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

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    DroidMentorTheme(darkTheme = true) { SettingsScreenView(SettingsState.Content) }
}

@Preview(showBackground = true)
@Composable
fun SettingsApiKeyLoadingPreview() {
    DroidMentorTheme(darkTheme = true) {
        SettingsScreenView(SettingsState.Loading, initialDialog = SettingsDialog.ApiKey)
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsApiKeyErrorPreview() {
    DroidMentorTheme(darkTheme = true) {
        SettingsScreenView(SettingsState.APIKeyError, initialDialog = SettingsDialog.ApiKey)
    }
}