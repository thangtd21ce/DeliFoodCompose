package com.example.delifoodcompose.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeliOrange = Color(0xFFE65100)
val DeliOrangeLight = Color(0xFFFFF3E0)
val DeliBackground = Color(0xFFFAF8F5)
val DeliSurface = Color(0xFFFFFFFF)
val DeliTextPrimary = Color(0xFF1A1A1A)
val DeliTextSecondary = Color(0xFF666666)

private val DeliLightColorScheme = lightColorScheme(
    primary = DeliOrange,
    onPrimary = Color.White,
    primaryContainer = DeliOrangeLight,
    onPrimaryContainer = DeliOrange,
    background = DeliBackground,
    onBackground = DeliTextPrimary,
    surface = DeliSurface,
    onSurface = DeliTextPrimary,
    surfaceVariant = Color(0xFFF3EFEA),
    onSurfaceVariant = DeliTextSecondary
)

@Composable
fun DeliFoodComposeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DeliLightColorScheme,
        content = content
    )
}