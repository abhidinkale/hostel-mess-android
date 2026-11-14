package com.hostel.mess.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkSageAccent,
    onPrimary = Color(0xFF0F241A),
    primaryContainer = ForestGreenPrimaryContainer,
    onPrimaryContainer = Color(0xFFD8F3DC),
    secondary = SageGreenAccent,
    onSecondary = Color(0xFF0F241A),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestGreenPrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = SageGreenAccent,
    onSecondary = Color.White,
    background = WarmSandBackground,
    onBackground = TextDark,
    surface = WarmSandSurface,
    onSurface = TextDark,
    surfaceVariant = WarmSandCard,
    onSurfaceVariant = TextMuted,
    outline = WarmSandBorder
)

@Composable
fun HostelMessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
