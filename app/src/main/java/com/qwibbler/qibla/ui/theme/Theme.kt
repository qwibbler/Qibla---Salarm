package com.qwibbler.qibla.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AccentColor(val key: String, val lightPrimary: Color, val darkPrimary: Color) {
    PURPLE("purple", Purple40, Purple80),
    BLUE("blue", Color(0xFF0061A4), Color(0xFF94CCFF)),
    TEAL("teal", Color(0xFF006A6A), Color(0xFF4CD8D8)),
    GREEN("green", Color(0xFF006E1C), Color(0xFF69FD63)),
    AMBER("amber", Color(0xFF7A5900), Color(0xFFF7BD40)),
    ROSE("rose", Color(0xFF9C4146), Color(0xFFFFB3B5))
}

@Composable
fun QiblaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColorKey: String = "purple",
    // Dynamic color can be enabled if desired, but default to false to honor user's explicit accent selection
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val accent = AccentColor.entries.find { it.key == accentColorKey } ?: AccentColor.PURPLE

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> darkColorScheme(
            primary = accent.darkPrimary,
            secondary = PurpleGrey80,
            tertiary = Pink80
        )
        else -> lightColorScheme(
            primary = accent.lightPrimary,
            secondary = PurpleGrey40,
            tertiary = Pink40
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
