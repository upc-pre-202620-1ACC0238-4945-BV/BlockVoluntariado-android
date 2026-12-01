package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object BvUi {
    val header: Color @Composable get() = if (LocalAppearanceState.current.darkMode) BVOrange else BVBlue
    val headerText: Color @Composable get() = if (LocalAppearanceState.current.darkMode) Color(0xFF291307) else Color.White
    val action: Color @Composable get() = if (LocalAppearanceState.current.darkMode) BVElectricBlue else BVOrange
    val actionText: Color @Composable get() = Color.White
}

@Composable
fun BvBadge(text: String, modifier: Modifier = Modifier, isBlue: Boolean = false) {
    val bg = if (isBlue) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val fg = if (isBlue) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
    Box(
        modifier = modifier.background(bg, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
