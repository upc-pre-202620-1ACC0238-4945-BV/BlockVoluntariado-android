package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BVLightColors = lightColorScheme(
    primary = BVOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5D6),
    onPrimaryContainer = Color(0xFF642806),
    secondary = BVElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE9FF),
    onSecondaryContainer = Color(0xFF063A88),
    tertiary = Color(0xFF008DAD),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5F5FC),
    onTertiaryContainer = Color(0xFF004452),
    background = BVLightBackground,
    onBackground = BVLightText,
    surface = BVLightSurface,
    onSurface = BVLightText,
    surfaceVariant = Color(0xFFEDF3FC),
    onSurfaceVariant = Color(0xFF56657D),
    surfaceContainer = Color(0xFFF1F6FF),
    surfaceContainerLow = Color(0xFFF8FAFF),
    outline = Color(0xFF7788A0),
    outlineVariant = Color(0xFFD8E2F1),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFE8E7),
    onErrorContainer = Color(0xFF8C1712)
)

// En oscuro se invierte la jerarquía de marca: azul principal y naranja secundario.
private val BVNightColors = darkColorScheme(
    primary = Color(0xFF6BAEFF),
    onPrimary = Color(0xFF051B3C),
    primaryContainer = Color(0xFF173E76),
    onPrimaryContainer = Color(0xFFD8E8FF),
    secondary = Color(0xFFFFA268),
    onSecondary = Color(0xFF4B2108),
    secondaryContainer = Color(0xFF60371F),
    onSecondaryContainer = Color(0xFFFFE6D6),
    tertiary = Color(0xFF73D7E8),
    onTertiary = Color(0xFF003A43),
    tertiaryContainer = Color(0xFF14515A),
    onTertiaryContainer = Color(0xFFD4FAFF),
    background = BVNightBackground,
    onBackground = BVNightText,
    surface = BVNightSurface,
    onSurface = BVNightText,
    surfaceVariant = Color(0xFF26334A),
    onSurfaceVariant = Color(0xFFBBCBE1),
    surfaceContainer = Color(0xFF1C293C),
    surfaceContainerLow = Color(0xFF101929),
    outline = Color(0xFF9DAFC9),
    outlineVariant = Color(0xFF36465F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF8C1D24),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun BlockVoluntariadoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // No usamos Dynamic Color, para conservar los colores del logo incluso en Android 12+.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) BVNightColors else BVLightColors,
        typography = Typography,
        content = content
    )
}
