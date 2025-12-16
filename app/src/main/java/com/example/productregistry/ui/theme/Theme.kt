package com.example.productregistry.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Egységes, bevásárlásra hangolt zöld paletta

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),           // mély zöld
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),  // halvány zöld
    onPrimaryContainer = Color(0xFF08310F),

    secondary = Color(0xFF00897B),         // teal
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFF00332E),

    tertiary = Color(0xFFFFB300),          // sárgás kiemelés
    onTertiary = Color(0xFF3D2F00),
    tertiaryContainer = Color(0xFFFFF3C5),
    onTertiaryContainer = Color(0xFF3D2F00),

    error = Color(0xFFB3261E),
    onError = Color.White,

    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1B1B1B),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1B1B),

    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF424242),

    outline = Color(0xFF9E9E9E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),

    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFB2DFDB),

    tertiary = Color(0xFFFFCA28),
    onTertiary = Color(0xFF3D2F00),
    tertiaryContainer = Color(0xFF5F4300),
    onTertiaryContainer = Color(0xFFFFF3C5),

    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),

    background = Color(0xFF121212),
    onBackground = Color(0xFFE0E0E0),

    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE0E0E0),

    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFBDBDBD),

    outline = Color(0xFF757575)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content
    )
}
