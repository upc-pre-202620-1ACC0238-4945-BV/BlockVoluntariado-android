package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BVBlue, onPrimary = BVWhite,
    primaryContainer = Color(0xFFE1EEFC), onPrimaryContainer = Color(0xFF08355B),
    secondary = BVOrange, onSecondary = BVWhite,
    secondaryContainer = Color(0xFFFFE8D8), onSecondaryContainer = Color(0xFF693009),
    tertiary = Color(0xFF18866B), onTertiary = BVWhite,
    tertiaryContainer = Color(0xFFDCF7EA), onTertiaryContainer = Color(0xFF145A43),
    surface = BVWhite, onSurface = BVInk,
    background = BVCanvas, onBackground = BVInk,
    surfaceVariant = Color(0xFFEAF0F8), onSurfaceVariant = Color(0xFF50647A),
    outline = Color(0xFF72899E), outlineVariant = Color(0xFFD9E4F0),
    error = Color(0xFFBE2530), onError = BVWhite,
    errorContainer = Color(0xFFFFE5E8), onErrorContainer = Color(0xFF831721)
)

// Inversión solicitada: azul → naranja, naranja → azul y blanco → negro.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFA46E), onPrimary = Color(0xFF442007),
    primaryContainer = Color(0xFF65341B), onPrimaryContainer = Color(0xFFFFE7D9),
    secondary = Color(0xFF73AEFF), onSecondary = Color(0xFF052952),
    secondaryContainer = Color(0xFF163F72), onSecondaryContainer = Color(0xFFD6E9FF),
    tertiary = Color(0xFF83DAB8), onTertiary = Color(0xFF083D2F),
    tertiaryContainer = Color(0xFF174638), onTertiaryContainer = Color(0xFFCAF8E7),
    surface = BVDarkCard, onSurface = Color(0xFFF4F8FF),
    background = BVDark, onBackground = Color(0xFFF4F8FF),
    surfaceVariant = Color(0xFF26354B), onSurfaceVariant = Color(0xFFC0CEE0),
    outline = Color(0xFF8FA5BE), outlineVariant = Color(0xFF364B62),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF86212C), onErrorContainer = Color(0xFFFFD9DE)
)

@Composable
fun BlockVoluntariadoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
