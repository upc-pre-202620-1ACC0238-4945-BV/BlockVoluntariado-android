package com.example.blockvoluntariado.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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

/** Controles de tema e idioma visibles sin cambiar ninguna ruta existente. */
@Composable
fun AppearanceControls(modifier: Modifier = Modifier) {
    val appearance = LocalAppearanceState.current
    val activity = LocalContext.current as? Activity

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(13.dp)
        ) {
            TextButton(onClick = { appearance.toggleTheme() }) {
                Text(
                    if (appearance.darkMode) "☀" else "☾",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(13.dp)
        ) {
            TextButton(onClick = { activity?.let(appearance::toggleLanguage) }) {
                Text(
                    if (appearance.language == "es") "EN" else "ES",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
