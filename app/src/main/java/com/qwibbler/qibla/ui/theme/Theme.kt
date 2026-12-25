package com.qwibbler.qibla.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.qwibbler.qibla.R

enum class AccentColor(
    val key: String,
    val primaryRes: Int,
    val primaryContainerRes: Int,
    val onPrimaryRes: Int,
    val onPrimaryContainerRes: Int,
    val secondaryRes: Int,
    val secondaryContainerRes: Int,
    val tertiaryRes: Int,
    val backgroundRes: Int,
    val surfaceRes: Int
) {
    DARK_GREEN(
        "darkGreen",
        R.color.darkGreenColorPrimary,
        R.color.darkGreenPrimaryContainer,
        R.color.darkGreenOnPrimary,
        R.color.darkGreenOnPrimaryContainer,
        R.color.darkGreenColorSecondary,
        R.color.darkGreenSecondaryContainer,
        R.color.darkGreenColorTertiary,
        R.color.darkGreenColorBackground,
        R.color.darkGreenColorSurface
    ),
    PURPLE(
        "purple",
        R.color.purpleColorPrimary,
        R.color.purplePrimaryContainer,
        R.color.purpleOnPrimary,
        R.color.purpleOnPrimaryContainer,
        R.color.purpleColorSecondary,
        R.color.purpleSecondaryContainer,
        R.color.purpleColorTertiary,
        R.color.purpleColorBackground,
        R.color.purpleColorSurface
    ),
    BLUE(
        "blue",
        R.color.blueColorPrimary,
        R.color.bluePrimaryContainer,
        R.color.blueOnPrimary,
        R.color.blueOnPrimaryContainer,
        R.color.blueColorSecondary,
        R.color.blueSecondaryContainer,
        R.color.blueColorTertiary,
        R.color.blueColorBackground,
        R.color.blueColorSurface
    ),
    BLUE_GRAY(
        "blueGray",
        R.color.blueGrayColorPrimary,
        R.color.blueGrayPrimaryContainer,
        R.color.blueGrayOnPrimary,
        R.color.blueGrayOnPrimaryContainer,
        R.color.blueGrayColorSecondary,
        R.color.blueGraySecondaryContainer,
        R.color.blueGrayColorTertiary,
        R.color.blueGrayColorBackground,
        R.color.blueGrayColorSurface
    ),
    BROWN(
        "brown",
        R.color.brownColorPrimary,
        R.color.brownPrimaryContainer,
        R.color.brownOnPrimary,
        R.color.brownOnPrimaryContainer,
        R.color.brownColorSecondary,
        R.color.brownSecondaryContainer,
        R.color.brownColorTertiary,
        R.color.brownColorBackground,
        R.color.brownColorSurface
    ),
    GREEN(
        "green",
        R.color.greenColorPrimary,
        R.color.greenPrimaryContainer,
        R.color.greenOnPrimary,
        R.color.greenOnPrimaryContainer,
        R.color.greenColorSecondary,
        R.color.greenSecondaryContainer,
        R.color.greenColorTertiary,
        R.color.greenColorBackground,
        R.color.greenColorSurface
    ),
    INDIGO(
        "indigo",
        R.color.indigoColorPrimary,
        R.color.indigoPrimaryContainer,
        R.color.indigoOnPrimary,
        R.color.indigoOnPrimaryContainer,
        R.color.indigoColorSecondary,
        R.color.indigoSecondaryContainer,
        R.color.indigoColorTertiary,
        R.color.indigoColorBackground,
        R.color.indigoColorSurface
    ),
    ORANGE(
        "orange",
        R.color.orangeColorPrimary,
        R.color.orangePrimaryContainer,
        R.color.orangeOnPrimary,
        R.color.orangeOnPrimaryContainer,
        R.color.orangeColorSecondary,
        R.color.orangeSecondaryContainer,
        R.color.orangeColorTertiary,
        R.color.orangeColorBackground,
        R.color.orangeColorSurface
    ),
    PINK(
        "pink",
        R.color.pinkColorPrimary,
        R.color.pinkPrimaryContainer,
        R.color.pinkOnPrimary,
        R.color.pinkOnPrimaryContainer,
        R.color.pinkColorSecondary,
        R.color.pinkSecondaryContainer,
        R.color.pinkColorTertiary,
        R.color.pinkColorBackground,
        R.color.pinkColorSurface
    ),
    RED(
        "red",
        R.color.redColorPrimary,
        R.color.redPrimaryContainer,
        R.color.redOnPrimary,
        R.color.redOnPrimaryContainer,
        R.color.redColorSecondary,
        R.color.redSecondaryContainer,
        R.color.redColorTertiary,
        R.color.redColorBackground,
        R.color.redColorSurface
    ),
    YELLOW(
        "yellow",
        R.color.yellowColorPrimary,
        R.color.yellowPrimaryContainer,
        R.color.yellowOnPrimary,
        R.color.yellowOnPrimaryContainer,
        R.color.yellowColorSecondary,
        R.color.yellowSecondaryContainer,
        R.color.yellowColorTertiary,
        R.color.yellowColorBackground,
        R.color.yellowColorSurface
    ),
    BLACK(
        "black",
        R.color.blackColorPrimary,
        R.color.blackColorSecondary,
        R.color.blackColorSecondary,
        R.color.blackColorAccent,
        R.color.blackColorSecondary,
        R.color.blackColorTertiary,
        R.color.blackColorTertiary,
        R.color.blackColorBackground,
        R.color.blackColorSurface
    ),
    AMBER(
        "amber",
        R.color.yellowColorPrimary,
        R.color.yellowPrimaryContainer,
        R.color.yellowOnPrimary,
        R.color.yellowOnPrimaryContainer,
        R.color.yellowColorSecondary,
        R.color.yellowSecondaryContainer,
        R.color.yellowColorTertiary,
        R.color.yellowColorBackground,
        R.color.yellowColorSurface
    ),
    ROSE(
        "rose",
        R.color.pinkColorPrimary,
        R.color.pinkPrimaryContainer,
        R.color.pinkOnPrimary,
        R.color.pinkOnPrimaryContainer,
        R.color.pinkColorSecondary,
        R.color.pinkSecondaryContainer,
        R.color.pinkColorTertiary,
        R.color.pinkColorBackground,
        R.color.pinkColorSurface
    )
}

@Composable
fun QiblaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColorKey: String = "darkGreen",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> {
            val accent = AccentColor.entries.find { it.key == accentColorKey } ?: AccentColor.DARK_GREEN
            val primary = colorResource(id = accent.primaryRes)
            val primaryContainer = colorResource(id = accent.primaryContainerRes)
            val onPrimary = colorResource(id = accent.onPrimaryRes)
            val onPrimaryContainer = colorResource(id = accent.onPrimaryContainerRes)
            val secondary = colorResource(id = accent.secondaryRes)
            val secondaryContainer = colorResource(id = accent.secondaryContainerRes)
            val onSecondary = colorResource(id = R.color.md_theme_onSecondary)
            val onSecondaryContainer = colorResource(id = R.color.md_theme_onSecondaryContainer)
            val tertiary = colorResource(id = accent.tertiaryRes)
            val background = colorResource(id = accent.backgroundRes)
            val surface = colorResource(id = accent.surfaceRes)
            val onBackground = colorResource(id = R.color.md_theme_onBackground)
            val onSurface = colorResource(id = R.color.md_theme_onSurface)
            val surfaceVariant = colorResource(id = R.color.md_theme_surfaceVariant)
            val onSurfaceVariant = colorResource(id = R.color.md_theme_onSurfaceVariant)
            val error = colorResource(id = R.color.md_theme_error)
            val onError = colorResource(id = R.color.md_theme_onError)
            val errorContainer = colorResource(id = R.color.md_theme_errorContainer)
            val onErrorContainer = colorResource(id = R.color.md_theme_onErrorContainer)

            if (darkTheme) {
                darkColorScheme(
                    primary = primary,
                    primaryContainer = primaryContainer,
                    onPrimary = onPrimary,
                    onPrimaryContainer = onPrimaryContainer,
                    secondary = secondary,
                    secondaryContainer = secondaryContainer,
                    onSecondary = onSecondary,
                    onSecondaryContainer = onSecondaryContainer,
                    tertiary = tertiary,
                    background = background,
                    surface = surface,
                    onBackground = onBackground,
                    onSurface = onSurface,
                    surfaceVariant = surfaceVariant,
                    onSurfaceVariant = onSurfaceVariant,
                    error = error,
                    onError = onError,
                    errorContainer = errorContainer,
                    onErrorContainer = onErrorContainer
                )
            } else {
                lightColorScheme(
                    primary = primary,
                    primaryContainer = primaryContainer,
                    onPrimary = onPrimary,
                    onPrimaryContainer = onPrimaryContainer,
                    secondary = secondary,
                    secondaryContainer = secondaryContainer,
                    onSecondary = onSecondary,
                    onSecondaryContainer = onSecondaryContainer,
                    tertiary = tertiary,
                    background = background,
                    surface = surface,
                    onBackground = onBackground,
                    onSurface = onSurface,
                    surfaceVariant = surfaceVariant,
                    onSurfaceVariant = onSurfaceVariant,
                    error = error,
                    onError = onError,
                    errorContainer = errorContainer,
                    onErrorContainer = onErrorContainer
                )
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
