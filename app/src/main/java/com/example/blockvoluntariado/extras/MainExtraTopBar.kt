package com.example.blockvoluntariado.extras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.AppearanceControls
import com.example.blockvoluntariado.core.ui.theme.bvText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainExtraTopBar(
    showBack: Boolean,
    onBack: () -> Unit,
    isMusicPlaying: Boolean? = null,
    onToggleMusic: (() -> Unit)? = null
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        title = {
            Text(
                text = "BlockVoluntariado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (showBack) {
                TextButton(onClick = onBack) { Text("‹", style = MaterialTheme.typography.titleLarge) }
            }
        },
        actions = {
            if (isMusicPlaying != null && onToggleMusic != null) {
                TextButton(onClick = onToggleMusic) {
                    Text(if (isMusicPlaying) "♫Ⅱ" else "♫", color = MaterialTheme.colorScheme.secondary)
                }
            }
            AppearanceControls()
        }
    )
}
