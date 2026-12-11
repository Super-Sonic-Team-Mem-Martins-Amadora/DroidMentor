package com.example.droidmentor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.droidmentor.core.repositoriesinterfaces.DataStoreInterface
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val LightColorScheme = lightColorScheme(
    primary = Blue,
    onPrimary = Black,
    onSecondary = White,
    primaryContainer = White,
    secondary = DarkRed,
    secondaryContainer = Black,
    background = LightGray,
    tertiary = MetalGold,
    surfaceDim = Gray,
    outline = Blue,
    outlineVariant = Black,
    tertiaryContainer = Blue
)

private val DarkColorScheme = darkColorScheme(
    primary = LightGray,
    onPrimary = White,
    onSecondary = Black,
    primaryContainer = Blue,
    secondary = DarkRed,
    secondaryContainer = Black,
    background = DarkGray,
    tertiary = Gold,
    surfaceDim = LightGray,
    outline = LightGray,
    outlineVariant = LightGray,
    tertiaryContainer = DarkishGray
)

@Composable
fun DroidMentorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun DroidMentorTheme(
    initialTheme: String,
    settingsRepo: DataStoreInterface,
    content: @Composable () -> Unit
) {
    val theme by settingsRepo.theme.collectAsState(initial = initialTheme)

    val colorScheme = when (theme) {
        "LIGHT" -> LightColorScheme
        "DARK" -> DarkColorScheme
        else -> if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}