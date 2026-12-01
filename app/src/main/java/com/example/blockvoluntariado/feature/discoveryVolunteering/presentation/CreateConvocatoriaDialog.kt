package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText
import java.time.LocalDate

@Composable
fun CreateConvocatoriaDialog(
    isCreating: Boolean,
    errorMessage: String? = null,
    geocodingStatus: String?,
    resolvedCoords: Pair<Double, Double>?,
    onGeocodeAddress: (String) -> Unit,
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        description: String,
        causeType: String,
        vacancies: Int,
        district: String,
        address: String,
        startDate: String,
        startTime: String,
        endTime: String,
        lat: Double?,
        lon: Double?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var causeType by remember { mutableStateOf("Environment") }
    var vacancies by remember { mutableStateOf("15") }
    var district by remember { mutableStateOf("Miraflores") }
    var address by remember { mutableStateOf("Av. Larco 400, Lima") }
    val defaultDate = remember { LocalDate.now().plusDays(7).toString() }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = bvText("Nueva Convocatoria"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(bvText("Titulo")) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(bvText("Descripcion")) },
                    minLines = 2,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = causeType,
                        onValueChange = { causeType = it },
                        label = { Text(bvText("Causa")) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = vacancies,
                        onValueChange = { vacancies = it },
                        label = { Text(bvText("Vacantes")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text(bvText("Distrito")) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(bvText("Direccion")) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { onGeocodeAddress("$address, $district, Peru") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(bvText("Validar ubicacion (OpenStreetMap)"))
                }

                if (geocodingStatus != null) {
                    Text(
                        text = geocodingStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(bvText("Cancelar"))
                    }
                    Button(
                        onClick = {
                            val vacCount = vacancies.toIntOrNull()?.coerceAtLeast(1) ?: 10
                            onCreate(
                                title.trim(),
                                description.trim(),
                                causeType.trim(),
                                vacCount,
                                district.trim(),
                                address.trim(),
                                defaultDate,
                                "09:00",
                                "13:00",
                                resolvedCoords?.first ?: -12.1157,
                                resolvedCoords?.second ?: -77.0469
                            )
                        },
                        enabled = !isCreating && title.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BvUi.action,
                            contentColor = BvUi.actionText
                        )
                    ) {
                        if (isCreating) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                        } else {
                            Text(bvText("Publicar"))
                        }
                    }
                }
            }
        }
    }
}
