package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberColorScheme = darkColorScheme(
    primary = PaisaColors.Cyan,
    secondary = PaisaColors.Amber,
    tertiary = PaisaColors.NeonGreen,
    background = PaisaColors.BackgroundPrimary,
    surface = PaisaColors.BackgroundCard,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFE2E8F0),
    error = PaisaColors.Danger,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    accentColor: String = "Amber",
    content: @Composable () -> Unit
) {
    val primaryColor = when (accentColor) {
        "Cyan" -> PaisaColors.Cyan
        "Purple" -> Color(0xFF8B5CF6)
        "Green" -> PaisaColors.NeonGreen
        else -> PaisaColors.Amber // Default Amber
    }

    val scheme = CyberColorScheme.copy(
        primary = primaryColor
    )

    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}
