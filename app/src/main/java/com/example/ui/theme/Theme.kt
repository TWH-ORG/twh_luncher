package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun MyApplicationTheme(
    themeType: CyberThemeType = CyberThemeType.RED_HACKER,
    content: @Composable () -> Unit
) {
    val cyberColors = getCyberThemeColors(themeType)
    val colorScheme = darkColorScheme(
        primary = cyberColors.primaryNeon,
        onPrimary = cyberColors.backgroundDark,
        secondary = cyberColors.secondaryNeon,
        onSecondary = cyberColors.backgroundDark,
        tertiary = cyberColors.accentGlow,
        background = cyberColors.backgroundDark,
        onBackground = cyberColors.textPrimary,
        surface = cyberColors.cardSurface,
        onSurface = cyberColors.textPrimary,
        surfaceVariant = cyberColors.cardSurfaceVariant,
        onSurfaceVariant = cyberColors.textSecondary,
        outline = cyberColors.borderNeon
    )

    CompositionLocalProvider(LocalCyberTheme provides cyberColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CyberTypography,
            content = content
        )
    }
}
