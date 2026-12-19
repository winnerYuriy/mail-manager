package io.github.winneryuriy.mailmanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Перемикач «Система / Світла / Темна» (DEC-024). Збереження вибору — разом із налаштуваннями. */
enum class ThemeMode { System, Light, Dark }

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = SurfaceLight,
    primaryContainer = BlueLight,
    onPrimaryContainer = TextLight,
    secondaryContainer = BlueLight,
    background = BackgroundLight,
    onBackground = TextLight,
    surface = SurfaceLight,
    onSurface = TextLight,
)

private val DarkColors = darkColorScheme(
    primary = BlueDark,
    onPrimary = BackgroundDark,
    primaryContainer = ContainerDark,
    onPrimaryContainer = TextDark,
    secondaryContainer = ContainerDark,
    background = BackgroundDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
)

/** Динамічні кольори Material You не використовуються (DEC-002). */
@Composable
fun MailManagerTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
