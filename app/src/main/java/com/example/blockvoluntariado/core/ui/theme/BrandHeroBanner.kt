package com.example.blockvoluntariado.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BrandHeroBanner(title: String, subtitle: String, modifier: Modifier = Modifier) {
    val dark = LocalAppearanceState.current.darkMode
    val foreground = if (dark) Color(0xFFF5F9FF) else Color.White
    val gradient = if (dark) {
        listOf(Color(0xFF0756B9), Color(0xFF17437A), Color(0xFF572B18))
    } else {
        listOf(Color(0xFFFF7A29), Color(0xFFF95F20), Color(0xFF0868F7))
    }
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(gradient))
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(19.dp),
            color = Color.White.copy(alpha = 0.17f)
        ) {
            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Text("BV", color = foreground, fontSize = 26.sp, fontWeight = FontWeight.Black)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = foreground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = foreground.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
        }
    }
}
