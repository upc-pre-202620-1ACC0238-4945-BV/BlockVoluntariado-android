
package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import com.example.blockvoluntariado.core.ui.theme.bvText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val PreferenceBlue: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val PreferenceOrange: Color
    @Composable get() = MaterialTheme.colorScheme.secondary
private val PreferenceBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background
private val PreferenceBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val PreferenceText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val PreferenceSecondaryText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val PreferenceSuccess: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary
private val PreferenceError: Color
    @Composable get() = MaterialTheme.colorScheme.error

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailPreference(
    volunteerId: Int,
    viewModel: ProfileHomeViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val preferences = state.preferences ?: state.volunteer?.preferences

    val causeOptions = remember {
        listOf(
            "Environment",
            "Education",
            "Community",
            "Health",
            "Technology",
            "Social Impact",
            "Animal Welfare"
        )
    }
    val availabilityOptions = remember {
        listOf(
            "Fines de semana",
            "Entre semana (mañanas)",
            "Entre semana (tardes)",
            "Noches",
            "Tiempo completo",
            "Horario flexible"
        )
    }
    val modalityOptions = remember {
        listOf("Presencial", "Virtual", "Híbrida")
    }

    var selectedCauses by remember { mutableStateOf<List<String>>(emptyList()) }
    var availability by remember { mutableStateOf("Fines de semana") }
    var modality by remember { mutableStateOf("Presencial") }
    var causesExpanded by remember { mutableStateOf(false) }
    var availabilityExpanded by remember { mutableStateOf(false) }
    var modalityExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(volunteerId) {
        if (state.volunteer == null) {
            viewModel.loadVolunteer(volunteerId)
        }
    }

    LaunchedEffect(preferences) {
        if (preferences != null) {
            selectedCauses = preferences.causes.map { it.trim() }.filter { it.isNotBlank() }
            if (preferences.availability.isNotBlank()) availability = preferences.availability
            if (preferences.preferredModality.isNotBlank()) modality = preferences.preferredModality
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PreferenceBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Encabezado
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = bvText("Mis preferencias"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = PreferenceBlue
            )

            Text(
                text = bvText("Personaliza tu experiencia de voluntariado."),
                style = MaterialTheme.typography.bodyMedium,
                color = PreferenceSecondaryText
            )
        }

        // Formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                PreferenceBorder
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = bvText("Información de preferencias"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PreferenceBlue
                )

                // Causas de interés (desplegable multi-selección)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Causas de interés"),
                        style = MaterialTheme.typography.labelLarge,
                        color = PreferenceText,
                        fontWeight = FontWeight.SemiBold
                    )

                    ExposedDropdownMenuBox(
                        expanded = causesExpanded,
                        onExpandedChange = { causesExpanded = !causesExpanded }
                    ) {
                        OutlinedTextField(
                            value = if (selectedCauses.isEmpty()) "Selecciona causas..." else selectedCauses.joinToString(", "),
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = causesExpanded) },
                            shape = RoundedCornerShape(10.dp),
                            colors = preferenceFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = causesExpanded,
                            onDismissRequest = { causesExpanded = false }
                        ) {
                            causeOptions.forEach { option ->
                                val isChecked = selectedCauses.any { it.equals(option, ignoreCase = true) }
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = isChecked, onCheckedChange = null)
                                            Spacer(Modifier.height(0.dp).padding(horizontal = 4.dp))
                                            Text(bvText(option))
                                        }
                                    },
                                    onClick = {
                                        selectedCauses = if (isChecked) {
                                            selectedCauses.filterNot { it.equals(option, ignoreCase = true) }
                                        } else {
                                            selectedCauses + option
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (selectedCauses.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            selectedCauses.forEach { cause ->
                                InputChip(
                                    selected = true,
                                    onClick = {
                                        selectedCauses = selectedCauses.filterNot { it == cause }
                                    },
                                    label = { Text(bvText(cause)) }
                                )
                            }
                        }
                    }
                }

                // Disponibilidad (desplegable)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Disponibilidad"),
                        style = MaterialTheme.typography.labelLarge,
                        color = PreferenceText,
                        fontWeight = FontWeight.SemiBold
                    )

                    ExposedDropdownMenuBox(
                        expanded = availabilityExpanded,
                        onExpandedChange = { availabilityExpanded = !availabilityExpanded }
                    ) {
                        OutlinedTextField(
                            value = availability,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = availabilityExpanded) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = preferenceFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = availabilityExpanded,
                            onDismissRequest = { availabilityExpanded = false }
                        ) {
                            availabilityOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(bvText(option)) },
                                    onClick = {
                                        availability = option
                                        availabilityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Modalidad preferida (desplegable)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Modalidad preferida"),
                        style = MaterialTheme.typography.labelLarge,
                        color = PreferenceText,
                        fontWeight = FontWeight.SemiBold
                    )

                    ExposedDropdownMenuBox(
                        expanded = modalityExpanded,
                        onExpandedChange = { modalityExpanded = !modalityExpanded }
                    ) {
                        OutlinedTextField(
                            value = modality,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modalityExpanded) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = preferenceFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = modalityExpanded,
                            onDismissRequest = { modalityExpanded = false }
                        ) {
                            modalityOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(bvText(option)) },
                                    onClick = {
                                        modality = option
                                        modalityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mensajes de estado
        state.errorMessage?.let { message ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(14.dp),
                    color = PreferenceError,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        state.successMessage?.let { message ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(14.dp),
                    color = PreferenceSuccess,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Acciones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                enabled = !state.isSaving
            ) {
                Text(
                    text = bvText("Cancelar"),
                    color = PreferenceBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    viewModel.savePreferences(
                        volunteerId,
                        selectedCauses.joinToString(", "),
                        availability,
                        modality
                    )
                },
                modifier = Modifier.weight(1.5f),
                enabled = !state.isSaving,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PreferenceOrange,
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = PreferenceOrange.copy(
                        alpha = 0.5f
                    )
                )
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = bvText("Guardar cambios"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun preferenceFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PreferenceBlue,
        unfocusedBorderColor = PreferenceBorder,
        focusedLabelColor = PreferenceBlue,
        cursorColor = PreferenceBlue,
        focusedTextColor = PreferenceText,
        unfocusedTextColor = PreferenceText,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedPlaceholderColor = PreferenceSecondaryText,
        unfocusedPlaceholderColor = PreferenceSecondaryText
    )
