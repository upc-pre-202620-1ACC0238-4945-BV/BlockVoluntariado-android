package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AppearanceControls(modifier: Modifier = Modifier, onDarkHeader: Boolean = false) {
    val appearance = LocalAppearanceState.current
    val activity = LocalContext.current.findActivity()
    val fg = if (onDarkHeader) BvUi.headerText else MaterialTheme.colorScheme.onSurface
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Surface(shape = RoundedCornerShape(12.dp), color = if (onDarkHeader) BvUi.headerText.copy(alpha = .13f) else MaterialTheme.colorScheme.surfaceVariant) {
            TextButton(onClick = appearance::toggleTheme) {
                Text(if (appearance.darkMode) "☀" else "☾", color = fg, fontWeight = FontWeight.Bold)
            }
        }
        Surface(shape = RoundedCornerShape(12.dp), color = if (onDarkHeader) BvUi.headerText.copy(alpha = .13f) else MaterialTheme.colorScheme.surfaceVariant) {
            TextButton(onClick = { activity?.let(appearance::toggleLanguage) }) {
                Text(if (appearance.language == "es") "EN" else "ES", color = fg, fontWeight = FontWeight.Bold)
            }
        }
    }
}
