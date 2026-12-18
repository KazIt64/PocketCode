package com.pocketcode.native.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.isSystemInDarkTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object AppThemes {
    object Darcula {
        val dark = true
        val background = 0xFF2B2B2B.toInt()
        val surface = 0xFF3C3F41.toInt()
        val primary = 0xFF569CD6.toInt()
        val onPrimary = 0xFF000000.toInt()
        val error = 0xFFCF6679.toInt()
        val onError = 0xFF000000.toInt()
    }

    object IntelliJLight {
        val dark = false
        val background = 0xFFFFFFFF.toInt()
        val surface = 0xFFF0F0F0.toInt()
        val primary = 0xFF0000FF.toInt()
        val onPrimary = 0xFFFFFFFF.toInt()
        val error = 0xFFB3261E.toInt()
        val onError = 0xFFFFFFFF.toInt()
    }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK, DARCULA, INTELLIJ_LIGHT }

@Composable
fun PocketCodeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> darkTheme
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.DARCULA -> true
        ThemeMode.INTELLIJ_LIGHT -> false
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = 0xFFBB86FC.toInt(),
            secondary = 0xFF03DAC6.toInt(),
            background = 0xFF121212.toInt(),
            surface = 0xFF121212.toInt(),
            error = 0xFFCF6679.toInt(),
            onPrimary = 0xFF000000.toInt(),
            onSecondary = 0xFF000000.toInt(),
            onBackground = 0xFFCFE8FF.toInt(),
            onSurface = 0xFFCFE8FF.toInt(),
            onError = 0xFF000000.toInt(),
        )
    } else {
        lightColorScheme(
            primary = 0xFF6750A4.toInt(),
            secondary = 0xFF625B71.toInt(),
            background = 0xFFFFFBFE.toInt(),
            surface = 0xFFFFFBFE.toInt(),
            error = 0xFFB3261E.toInt(),
            onPrimary = 0xFFFFFFFF.toInt(),
            onSecondary = 0xFFFFFFFF.toInt(),
            onBackground = 0xFF1C1B1F.toInt(),
            onSurface = 0xFF1C1B1F.toInt(),
            onError = 0xFFFFFFFF.toInt(),
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}
