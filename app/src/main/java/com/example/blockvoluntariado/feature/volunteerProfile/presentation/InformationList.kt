package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import com.example.blockvoluntariado.core.ui.theme.bvText

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.bvText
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
        Text(bvText("Mi información"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        InformationCard(title = bvText("Información del perfil"), onEdit = onEditProfile) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InformationRow(bvText("Nombre"), "${volunteer.name.firstName} ${volunteer.name.lastName}")
                InformationRow("DNI", volunteer.dniDocument)
                InformationRow(bvText("Universidad"), volunteer.universityName)
                InformationRow(bvText("Código de estudiante"), volunteer.studentCode)
                InformationRow(bvText("Teléfono"), volunteer.phoneNumber)
            }
        }

        InformationCard(title = bvText("Preferencias de voluntariado"), onEdit = onEditPreferences) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InformationRow(bvText("Causas"), preferences.causes.ifEmpty { listOf(bvText("Sin preferencias")) }.joinToString(", "))
                InformationRow(bvText("Disponibilidad"), preferences.availability.ifBlank { bvText("No especificada") })
                InformationRow(bvText("Modalidad"), preferences.preferredModality.ifBlank { bvText("No especificada") })
            }
        }

        InformationCard(title = bvText("Mi experiencia y Logros")) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InformationRow(bvText("Horas acumuladas"), "${volunteer.accumulatedHours} horas")
                androidx.compose.material3.Button(
                    onClick = onNavigateToCertificates,
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(bvText("Ver Diplomas y Logros Blockchain"))
                }
            }
        }

        InformationCard(title = bvText("Comunicaciones y Notificaciones")) {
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
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
