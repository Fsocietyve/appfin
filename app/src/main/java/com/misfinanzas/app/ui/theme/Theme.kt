package com.misfinanzas.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF006C51),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF8CF8CC),
    onPrimaryContainer = Color(0xFF002116),
    secondaryContainer = Color(0xFFCEE9DB),
    onSecondaryContainer = Color(0xFF092017)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FDBB1),
    onPrimary = Color(0xFF003828),
    primaryContainer = Color(0xFF00513C),
    onPrimaryContainer = Color(0xFF8CF8CC),
    secondaryContainer = Color(0xFF344C41),
    onSecondaryContainer = Color(0xFFCEE9DB)
)

val WarningColor = Color(0xFFF59E0B)
val IncomeColor = Color(0xFF2E9E6B)

@Composable
fun FinanzasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
