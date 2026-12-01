package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import com.example.blockvoluntariado.core.ui.theme.BvBadge
import com.example.blockvoluntariado.core.ui.theme.bvText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Volunteer
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.VolunteerPreferences

@Composable
fun InformationList(
    volunteer: Volunteer,
    preferences: VolunteerPreferences,
    onEditProfile: () -> Unit,
    onEditPreferences: () -> Unit,
    onNavigateToCertificates: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Figma 04: resumen del perfil con avatar e insignia (Flat UI).
        Surface(shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    androidx.compose.foundation.layout.Box(Modifier.size(65.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = bvText("Foto de perfil"),
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
                Column {
                    Text(bvText("${volunteer.name.firstName} ${volunteer.name.lastName}"),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    BvBadge(bvText("Voluntario activo"), isBlue = true)
                }
            }
        }

        InformationCard(title = "Información del perfil", onEdit = onEditProfile) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InformationRow("Nombre", "${volunteer.name.firstName} ${volunteer.name.lastName}")
                InformationRow("DNI", volunteer.dniDocument)
                InformationRow("Universidad", volunteer.universityName)
                InformationRow("Código de estudiante", volunteer.studentCode)
                InformationRow("Teléfono", volunteer.phoneNumber)
            }
        }

        InformationCard(title = "Preferencias de voluntariado", onEdit = onEditPreferences) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InformationRow("Causas", preferences.causes.ifEmpty { listOf("Sin preferencias") }.joinToString(", "))
                InformationRow("Disponibilidad", preferences.availability.ifBlank { "No especificada" })
                InformationRow("Modalidad", preferences.preferredModality.ifBlank { "No especificada" })
            }
        }

        InformationCard(title = "Mi experiencia y Logros") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InformationRow("Horas acumuladas", "${volunteer.accumulatedHours} horas")
                androidx.compose.material3.Button(
                    onClick = onNavigateToCertificates,
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(bvText("Ver Diplomas y Logros"))
                }
            }
        }

        InformationCard(title = "Comunicaciones y Notificaciones") {
            androidx.compose.material3.OutlinedButton(
                onClick = onNavigateToNotifications,
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text(bvText("Bandeja de Notificaciones y Alertas"))
            }
        }
    }
}

@Composable
private fun InformationRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(bvText(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
