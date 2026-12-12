package com.example.droidmentor.ui.screens.screensview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.droidmentor.R
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import com.example.droidmentor.ui.components.BigButtonIcon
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
    ApiKey("API Key"),
    FontSize("Font Size")
}



@Composable
fun SettingsScreenView(
    state: SettingsState,
    onBack: () -> Unit = {},
    onEasterEgg: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onSaveApiKey: (String) -> Unit = {},
    onDeleteApiKey: () -> Unit = {},
    onSaveTheme: (String) -> Unit = {},
    selectedTheme: String = "SYSTEM",
    onSaveTextSize: (TextSize) -> Unit = {},
    selectedFont: TextSize = TextSize.MEDIUM,
    clearSaveStatus: () -> Unit = {},
    initialDialog: SettingsDialog? = null,
) {
    var openDialog by remember { mutableStateOf(initialDialog) }

    data class SettingsOption(
        val label: String,
        val onClick: () -> Unit,
        val icon: @Composable () -> Unit
    )

    val settingsOptions = listOf(

        SettingsOption(
            "Theme",
            { openDialog = SettingsDialog.Theme },
            {
                Box(contentAlignment = Alignment.Center) {
                    DroidIcon(
                        iconFile = R.drawable.palette,
                        iconDesc = "Pallete",
                        iconSize = 48.dp,
                    )
                    DroidIcon(
                        iconFile = R.drawable.colors_palette,
                        iconDesc = "Color",
                        iconSize = 48.dp,
                        tint = Color.Unspecified
                    )
                }
            }
        ),
        SettingsOption(
            "API Key",
            { openDialog = SettingsDialog.ApiKey },
            {
                DroidIcon(
                    iconFile = R.drawable.key,
                    iconDesc = "Color",
                    iconSize = 48.dp,
                )
            }
        ),
        SettingsOption(
            "Font size",
            { openDialog = SettingsDialog.FontSize },
            {
                DroidIcon(
                    iconFile = R.drawable.font,
                    iconDesc = "Color",
                    iconSize = 48.dp,
                )
            }
        ),
        SettingsOption(
            "About",
            onOpenAbout,
            {
                DroidIcon(
                    iconFile = R.drawable.info,
                    iconDesc = "Color",
                    iconSize = 48.dp,
                )
            }
        ),
    )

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
                    .height(100.dp)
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
            settingsOptions.forEach {
                BigButtonIcon(
                    label = it.label,
                    onClick = it.onClick,
                    modifier = Modifier.fillMaxWidth(),
                    icon = it.icon,
                )
            }
        }
    }

    openDialog?.let { dialog ->
        Dialog(
            onDismissRequest = {
                openDialog = null
                clearSaveStatus()
            },
            confirmButton = {},
            title = dialog.title,
            content = {
                Spacer(modifier = Modifier.height(10.dp))
                when (dialog) {
                    SettingsDialog.Theme -> ThemeContent(state, selectedTheme, onSaveTheme)
                    SettingsDialog.ApiKey -> ApiKeyContent(state, onSaveApiKey, onDeleteApiKey)
                    SettingsDialog.FontSize -> FontSizeContent(state, selectedFont, onSaveTextSize)
                }
            }
        )
    }
}

private data class ThemeOption(
    val theme: String,
    val label: String,
    val icon: Int
)

private val themeOptions = listOf(
    ThemeOption("SYSTEM", "System", R.drawable.tails),
    ThemeOption("LIGHT", "Light", R.drawable.sonic),
    ThemeOption("DARK", "Dark", R.drawable.shadow),
)

@Composable
private fun ThemeContent(
    state: SettingsState,
    selectedTheme: String,
    onSaveTheme: (String) -> Unit
) {
    val enabled = state !is SettingsState.Loading


    themeOptions.forEach { option ->
        DroidButton(
            label = option.label, onClick = {onSaveTheme(option.theme)},
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            icon = {
                val painter = painterResource(option.icon)
                val d = 0.75.dp
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
                        .forEach { (x, y) ->
                            Icon(painter, null, Modifier
                                .size(24.dp)
                                .offset(d * x, d * y), tint = Color.White)
                        }
                    Icon(
                        painter,
                        contentDescription = option.label,
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                }
            },
            isSelected = selectedTheme == option.theme
        )
    }

    when (state) {
        is SettingsState.SaveSuccess -> StatusMessage(state.message, isError = false)
        is SettingsState.SaveError -> StatusMessage(state.message, isError = true)
        else -> {}
    }
}

@Composable
private fun ApiKeyContent(
    state: SettingsState,
    onSend: (String) -> Unit,
    onDelete: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val isLoading = state is SettingsState.Loading
    val isError = state is SettingsState.SaveError
    val uriHandler = LocalUriHandler.current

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
                keyboardActions = KeyboardActions(onDone = {
                    onSend(input)
                    input = ""
                }),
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
            label = "Get an API Key",
            onClick = {
                uriHandler.openUri("https://aistudio.google.com/docs/api-key")
            },
            enabled = true,
            modifier = Modifier.fillMaxWidth()
        )

        DroidButton(
            label = "Send",
            onClick = {
                onSend(input)
                input = ""
            },
            enabled = !isLoading && input.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )

        DroidButton(
            label = "Delete API key",
            onClick = {
                onDelete()
            },
            color = MaterialTheme.colorScheme.secondary,
            enabled = true,
            modifier = Modifier.fillMaxWidth()
        )

        when (state) {
            is SettingsState.SaveSuccess -> StatusMessage(state.message, isError = false)
            is SettingsState.SaveError -> StatusMessage(state.message, isError = true)
            else -> {}
        }
    }
}

private data class FontSizeOption(
    val size: TextSize,
    val label: String
)

private val fontSizeOptions = listOf(
    FontSizeOption(TextSize.SMALL, "Small"),
    FontSizeOption(TextSize.MEDIUM, "Medium"),
    FontSizeOption(TextSize.LARGE, "Large"),
)

@Composable
private fun FontSizeContent(
    state: SettingsState,
    selectedFont: TextSize,
    onSaveTextSize: (TextSize) -> Unit
) {
    val enabled = state !is SettingsState.Loading

    fontSizeOptions.forEach { option ->
        DroidButton(
            label = option.label, onClick = {onSaveTextSize(option.size)},
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            isSelected = selectedFont == option.size
        )
    }

    when (state) {
        is SettingsState.SaveSuccess -> StatusMessage(state.message, isError = false)
        is SettingsState.SaveError -> StatusMessage(state.message, isError = true)
        else -> {}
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
