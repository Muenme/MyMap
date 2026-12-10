package com.example.presentation.ui.theme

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

private val LightColors =
    lightColorScheme(
        primary = Primary,
        onPrimary = Color.White,
        primaryContainer = PrimaryLight,
        onPrimaryContainer = PrimaryDark,
        secondary = Secondary,
        onSecondary = Color.White,
        secondaryContainer = SecondaryLight,
        onSecondaryContainer = SecondaryDark,
        error = StatusError,
        onError = Color.White,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightTextSecondary,
        outline = LightDisabled,
        outlineVariant = LightDivider,
    )

private val DarkColors =
    darkColorScheme(
        primary = DarkPrimary,
        onPrimary = DarkBackground,
        primaryContainer = PrimaryDark,
        onPrimaryContainer = Color.White,
        secondary = SecondaryLight,
        onSecondary = DarkBackground,
        secondaryContainer = SecondaryDark,
        onSecondaryContainer = Color.White,
        error = StatusError,
        onError = Color.White,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkTextSecondary,
        outline = DarkDisabled,
        outlineVariant = DarkDivider,
    )

/**
 * Тема приложения.
 * [dynamicColor] - Material You. По умолчанию выключен, чтобы цвета совпадали с макетом.
 */
@Composable
fun MyMapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColors
            else -> LightColors
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
