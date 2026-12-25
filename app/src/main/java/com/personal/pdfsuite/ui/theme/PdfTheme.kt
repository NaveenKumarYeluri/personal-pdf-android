package com.personal.pdfsuite.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.personal.pdfsuite.model.AccentPreset
import com.personal.pdfsuite.model.ThemeMode

@Composable
fun PdfSuiteTheme(
    themeMode: ThemeMode,
    accentPreset: AccentPreset,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val primary = Color(accentPreset.colorArgb)
    val onPrimary = if (accentPreset == AccentPreset.AMBER) Color(0xFF0F172A) else Color.White
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.24f),
            onPrimaryContainer = Color(0xFFF8FAFC),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            background = Color(0xFF0F1117),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF161922),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF222634),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF3B4254),
            outlineVariant = Color(0xFF282D3B),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.14f),
            onPrimaryContainer = Color(0xFF111827),
            secondary = Color(0xFF475569),
            onSecondary = Color.White,
            background = Color(0xFFF3F4F6),
            onBackground = Color(0xFF111827),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111827),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = Color(0xFFDC2626),
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
