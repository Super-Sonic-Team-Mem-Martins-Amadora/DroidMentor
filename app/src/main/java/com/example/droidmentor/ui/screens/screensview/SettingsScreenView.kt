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
import androidx.compose.ui.text.style.TextAlign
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
    onSaveApiKey: (String) -> Unit = {},
    onSaveTheme: (String) -> Unit = {},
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
                    SettingsDialog.Theme -> ThemeContent(state, onSaveTheme)
                    SettingsDialog.ApiKey -> ApiKeyContent(state, onSaveApiKey)
                }
            }
        )
    }
}

@Composable
private fun ThemeContent(
    state: SettingsState,
    onSaveTheme: (String) -> Unit
) {
    val enabled = state !is SettingsState.Loading

    DroidButton(
        label = "System", onClick = { onSaveTheme("SYSTEM") },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        icon = { DroidIcon(iconFile = R.drawable.tails, iconSize = 24.dp, tint = Color.Unspecified, iconDesc = "system") },

    )
    DroidButton(
        label = "Light", onClick = { onSaveTheme("LIGHT") },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        icon = { DroidIcon(iconFile = R.drawable.sonic, iconSize = 24.dp, tint = Color.Unspecified, iconDesc = "Light") },

    )
    DroidButton(
        label = "Dark", onClick = { onSaveTheme("DARK") },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        icon = { DroidIcon(iconFile = R.drawable.shadow, iconSize = 24.dp, tint = Color.Unspecified, iconDesc = "Dark") },
    )

    when (state) {
        is SettingsState.SaveSuccess -> StatusMessage(state.message, isError = false)
        is SettingsState.SaveError -> StatusMessage(state.message, isError = true)
        else -> {}
    }
}

@Composable
private fun ApiKeyContent(
    state: SettingsState,
    onSend: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val isLoading = state is SettingsState.Loading
    val isError = state is SettingsState.SaveError

    /*
        val borderColor by animateColorAsState(
            if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            label = "apiKeyBorder"
        )
    */

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(3.dp, if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                placeholder = { Text("Set API Key", style = MaterialTheme.typography.bodyMedium) },
                value = input,
                onValueChange = { input = it },
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true,
                enabled = !isLoading,
                isError = isError,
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
                onSend(input)
                input = ""
            },
            enabled = !isLoading && input.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )

        when (state) {
            is SettingsState.SaveSuccess -> StatusMessage(state.message, isError = false)
            is SettingsState.SaveError -> StatusMessage(state.message, isError = true)
            else -> {}
        }
    }
}


@Composable
private fun StatusMessage(message: String, isError: Boolean) {
    Text(
        text = message,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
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
        SettingsScreenView(
            state = SettingsState.SaveError("Invalid API key"),
            initialDialog = SettingsDialog.ApiKey
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsThemeErrorPreview() {
    DroidMentorTheme(darkTheme = true) {
        SettingsScreenView(
            state = SettingsState.SaveError("Invalid Theme"),
            initialDialog = SettingsDialog.Theme
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsApiKeySuccessPreview() {
    DroidMentorTheme(darkTheme = true) {
        SettingsScreenView(
            state = SettingsState.SaveSuccess("API key saved"),
            initialDialog = SettingsDialog.ApiKey
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsThemeSuccessPreview() {
    DroidMentorTheme(darkTheme = true) {
        SettingsScreenView(
            state = SettingsState.SaveSuccess("Theme updated"),
            initialDialog = SettingsDialog.Theme
        )
    }
}
