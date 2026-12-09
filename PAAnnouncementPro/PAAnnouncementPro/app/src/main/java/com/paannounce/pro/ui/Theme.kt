package com.paannounce.pro.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmergencyRed = Color(0xFFD32F2F)
val GoGreen = Color(0xFF2E7D32)
val SlateGrey = Color(0xFF546E7A)
val Amber = Color(0xFFFFB300)

private val DarkColors = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF1A1200),
    secondary = Color(0xFF4FC3F7),
    onSecondary = Color.Black,
    background = Color(0xFF0E1116),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF171C24),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF232A35),
    onSurfaceVariant = Color(0xFFB8C0CC),
    error = EmergencyRed
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF8A5A00),
    secondary = Color(0xFF01579B),
    error = EmergencyRed
)

@Composable
fun PaTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
