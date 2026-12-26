package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class CyberThemeType(val displayName: String, val description: String) {
    RED_HACKER("RED HACKER", "Black background, glowing red neon borders and tactical HUD"),
    BLUE_CYBER("BLUE CYBER", "Dark navy, electric cyan and cybernetic blue energy"),
    GREEN_MATRIX("GREEN MATRIX", "Deep terminal black and matrix phosphor green glow"),
    PURPLE_QUANTUM("PURPLE QUANTUM", "Quantum dark violet and neon ultraviolet beams"),
    GOLD_PREMIUM("GOLD PREMIUM", "Luxury cyber gold, amber circuitry and executive prestige")
}

data class CyberThemeColors(
    val type: CyberThemeType,
    val primaryNeon: Color,
    val secondaryNeon: Color,
    val accentGlow: Color,
    val backgroundDark: Color,
    val cardSurface: Color,
    val cardSurfaceVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderNeon: Color,
    val radarSweepColor: Color,
    val terminalGreen: Color,
    val successColor: Color,
    val warningColor: Color,
    val alertRed: Color
)

val RedHackerColors = CyberThemeColors(
    type = CyberThemeType.RED_HACKER,
    primaryNeon = Color(0xFFFF003C),
    secondaryNeon = Color(0xFFFF3366),
    accentGlow = Color(0xFFFF1744),
    backgroundDark = Color(0xFF070204),
    cardSurface = Color(0xFF140509),
    cardSurfaceVariant = Color(0xFF220810),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFFF8599),
    borderNeon = Color(0xFFFF003C),
    radarSweepColor = Color(0xFFFF1E44),
    terminalGreen = Color(0xFF00FF66),
    successColor = Color(0xFF00FF66),
    warningColor = Color(0xFFFFB703),
    alertRed = Color(0xFFFF003C)
)

val BlueCyberColors = CyberThemeColors(
    type = CyberThemeType.BLUE_CYBER,
    primaryNeon = Color(0xFF00E5FF),
    secondaryNeon = Color(0xFF0077FE),
    accentGlow = Color(0xFF00B4D8),
    backgroundDark = Color(0xFF030914),
    cardSurface = Color(0xFF061426),
    cardSurfaceVariant = Color(0xFF0A2242),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF80DEEA),
    borderNeon = Color(0xFF00E5FF),
    radarSweepColor = Color(0xFF00E5FF),
    terminalGreen = Color(0xFF00E5FF),
    successColor = Color(0xFF00FFCC),
    warningColor = Color(0xFFFFC107),
    alertRed = Color(0xFFFF3860)
)

val GreenMatrixColors = CyberThemeColors(
    type = CyberThemeType.GREEN_MATRIX,
    primaryNeon = Color(0xFF00FF66),
    secondaryNeon = Color(0xFF00CC44),
    accentGlow = Color(0xFF39FF14),
    backgroundDark = Color(0xFF020904),
    cardSurface = Color(0xFF05170B),
    cardSurfaceVariant = Color(0xFF0A2814),
    textPrimary = Color(0xFFE8F5E9),
    textSecondary = Color(0xFF81C784),
    borderNeon = Color(0xFF00FF66),
    radarSweepColor = Color(0xFF00FF66),
    terminalGreen = Color(0xFF00FF66),
    successColor = Color(0xFF00FF66),
    warningColor = Color(0xFFFFD600),
    alertRed = Color(0xFFFF3860)
)

val PurpleQuantumColors = CyberThemeColors(
    type = CyberThemeType.PURPLE_QUANTUM,
    primaryNeon = Color(0xFFBD00FF),
    secondaryNeon = Color(0xFF8A2BE2),
    accentGlow = Color(0xFFE056FD),
    backgroundDark = Color(0xFF090212),
    cardSurface = Color(0xFF140525),
    cardSurfaceVariant = Color(0xFF220A3E),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFCE93D8),
    borderNeon = Color(0xFFBD00FF),
    radarSweepColor = Color(0xFFBD00FF),
    terminalGreen = Color(0xFFBD00FF),
    successColor = Color(0xFF00FFC6),
    warningColor = Color(0xFFFFB300),
    alertRed = Color(0xFFFF2A6D)
)

val GoldPremiumColors = CyberThemeColors(
    type = CyberThemeType.GOLD_PREMIUM,
    primaryNeon = Color(0xFFFFD700),
    secondaryNeon = Color(0xFFFF9E00),
    accentGlow = Color(0xFFFFE14C),
    backgroundDark = Color(0xFF0A0802),
    cardSurface = Color(0xFF171305),
    cardSurfaceVariant = Color(0xFF282009),
    textPrimary = Color(0xFFFFF9E6),
    textSecondary = Color(0xFFFFE082),
    borderNeon = Color(0xFFFFD700),
    radarSweepColor = Color(0xFFFFD700),
    terminalGreen = Color(0xFFFFD700),
    successColor = Color(0xFF00FF88),
    warningColor = Color(0xFFFF9100),
    alertRed = Color(0xFFFF3860)
)

fun getCyberThemeColors(type: CyberThemeType): CyberThemeColors {
    return when (type) {
        CyberThemeType.RED_HACKER -> RedHackerColors
        CyberThemeType.BLUE_CYBER -> BlueCyberColors
        CyberThemeType.GREEN_MATRIX -> GreenMatrixColors
        CyberThemeType.PURPLE_QUANTUM -> PurpleQuantumColors
        CyberThemeType.GOLD_PREMIUM -> GoldPremiumColors
    }
}

val LocalCyberTheme = staticCompositionLocalOf { RedHackerColors }

@Composable
fun CyberLauncherTheme(
    themeType: CyberThemeType = CyberThemeType.RED_HACKER,
    content: @Composable () -> Unit
) {
    val cyberColors = getCyberThemeColors(themeType)
    CompositionLocalProvider(LocalCyberTheme provides cyberColors) {
        content()
    }
}
