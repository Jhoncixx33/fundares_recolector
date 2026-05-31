package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MintGreenAccent,
    onPrimary = ForestGreen,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = MintGreenAccent,
    secondary = MintGreenAccent,
    onSecondary = ForestGreen,
    background = OnSurfaceMain,
    surface = OnSurfaceMain,
    onBackground = NeutralBackground,
    onSurface = NeutralBackground,
    outline = OutlineMain,
    outlineVariant = OutlineVar
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = NeutralSurfaceLowest,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = MintGreenAccent,
    secondary = ForestGreenContainer,
    onSecondary = NeutralSurfaceLowest,
    background = NeutralBackground,
    surface = NeutralSurfaceLowest,
    onBackground = OnSurfaceMain,
    onSurface = OnSurfaceMain,
    onSurfaceVariant = OnSurfaceSecondary,
    outline = OutlineMain,
    outlineVariant = OutlineVar,
    error = RedError,
    errorContainer = RedErrorContainer,
    onError = NeutralSurfaceLowest,
    onErrorContainer = OnRedErrorContainer,
    secondaryContainer = MintGreenLight,
    onSecondaryContainer = OnSurfaceSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce branded colors
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
