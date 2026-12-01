package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AppearanceControls(modifier: Modifier = Modifier, onDarkHeader: Boolean = false) {
    val appearance = LocalAppearanceState.current
    val activity = LocalContext.current.findActivity()
    val fg = if (onDarkHeader) BvUi.headerText else MaterialTheme.colorScheme.onSurface
    val containerColor = if (onDarkHeader) BvUi.headerText.copy(alpha = .12f) else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (onDarkHeader) BvUi.headerText.copy(alpha = .24f) else MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            IconButton(
                onClick = appearance::toggleTheme,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (appearance.darkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = bvText("Cambiar apariencia"),
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            TextButton(onClick = { activity?.let(appearance::toggleLanguage) }) {
                Text(
                    text = if (appearance.language == "es") "EN" else "ES",
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
