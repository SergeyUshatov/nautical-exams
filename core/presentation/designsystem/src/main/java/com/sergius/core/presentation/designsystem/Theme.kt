package com.sergius.core.presentation.designsystem

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val DarkColorScheme = darkColorScheme(
    primary = NauticalExamsBlue,
    background = NauticalExamsBlack,
    surface = NauticalExamsDarkGray,
    secondary = NauticalExamsWhite,
    tertiary = NauticalExamsWhite,
    primaryContainer = NauticalExamsBlue30,
    onPrimary = NauticalExamsBlack,
    onBackground = NauticalExamsWhite,
    onSurface = NauticalExamsWhite,
    onSurfaceVariant = NauticalExamsGray,
    error = NauticalExamsDarkRed,
    tertiaryContainer = NauticalExamsGray40
)

@Composable
fun NauticalExamsTheme(content: @Composable () -> Unit) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}