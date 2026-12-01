package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.BvBadge
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria

/** Figma 08: tarjeta ONG, etiqueta de causa y botón naranja. No inventa una foto del evento. */
@Composable
fun ConvocatoriaCard(convocatoria: Convocatoria, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    shape = RoundedCornerShape(13.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(modifier = Modifier.size(74.dp), contentAlignment = Alignment.Center) {
                        Text(when {
                            convocatoria.causaType.contains("ambient", true) -> "🌱"
                            convocatoria.causaType.contains("educ", true) -> "📚"
                            convocatoria.causaType.contains("salud", true) -> "❤"
                            convocatoria.causaType.contains("animal", true) -> "🐾"
                            else -> "🤝"
                        }, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ONG · ${bvText("Oportunidad de voluntariado")}",
                        color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold)
                    Text(convocatoria.title, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    BvBadge(convocatoria.causaType.ifBlank { bvText("Voluntariado") }, isBlue = true)
                }
            }
            Text(convocatoria.description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("📍 ${convocatoria.ubicacion.district ?: bvText("Ubicación no especificada")}",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            val fecha = listOfNotNull(convocatoria.horario.startDate?.toString(), convocatoria.horario.startTime).joinToString(" · ")
            Text("▦ ${fecha.ifBlank { bvText("Fecha no especificada") }}",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${bvText("Vacantes")}: ${convocatoria.occupiedVacancies}/${convocatoria.totalVacancies}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                Button(onClick = onClick, shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BvUi.action, contentColor = BvUi.actionText)) {
                    Text(bvText("Ver detalle"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
