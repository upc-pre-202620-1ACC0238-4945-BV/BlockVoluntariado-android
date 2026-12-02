
package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import com.example.blockvoluntariado.core.ui.theme.bvText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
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

private val ProfileBlue: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val ProfileOrange: Color
    @Composable get() = MaterialTheme.colorScheme.secondary
private val ProfileBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background
private val ProfileBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val ProfileText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val ProfileSecondaryText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val ProfileSuccess: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary
private val ProfileError: Color
    @Composable get() = MaterialTheme.colorScheme.error

@Composable
fun DetailProfile(
    volunteerId: Int,
    viewModel: ProfileHomeViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dniDocument by remember { mutableStateOf("") }
    var universityName by remember { mutableStateOf("UPC") }
    var studentCode by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    LaunchedEffect(volunteerId) {
        if (state.volunteer == null) {
            viewModel.loadVolunteer(volunteerId)
        }
    }

    LaunchedEffect(state.volunteer) {
        state.volunteer?.let { v ->
            firstName = v.name.firstName
            lastName = v.name.lastName
            dniDocument = v.dniDocument
            universityName = v.universityName.ifBlank { "UPC" }
            studentCode = v.studentCode
            phoneNumber = v.phoneNumber
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Encabezado
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = bvText("Editar perfil"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ProfileBlue
            )

            Text(
                text = bvText("Mantén tus datos personales actualizados."),
                style = MaterialTheme.typography.bodyMedium,
                color = ProfileSecondaryText
            )
        }

        // Tarjeta del formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                width = 1.dp,
                color = ProfileBorder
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
                    text = bvText("Información personal"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ProfileBlue,
                    fontWeight = FontWeight.Bold
                )

                // Nombre
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = bvText("Nombre"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(bvText("Ingresa tu nombre"))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }

                // Apellidos
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = bvText("Apellidos"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(bvText("Ingresa tus apellidos"))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }

                // DNI
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("DNI"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = dniDocument,
                        onValueChange = { dniDocument = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(bvText("Ej. 71234567")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }

                // Universidad
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Universidad"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = universityName,
                        onValueChange = { universityName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(bvText("Ej. UPC")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }

                // Código de estudiante
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Código de estudiante"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = studentCode,
                        onValueChange = { studentCode = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(bvText("Ej. U202412345")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }

                // Teléfono
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = bvText("Teléfono"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ProfileText,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(bvText("Ej. +51 999888777")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = profileFieldColors()
                    )
                }
            }
        }

        // Mensaje de error
        state.errorMessage?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(14.dp),
                    color = ProfileError,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Mensaje de éxito
        state.successMessage?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(14.dp),
                    color = ProfileSuccess,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Botones de acción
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
                    color = ProfileBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    viewModel.saveProfile(
                        id = volunteerId,
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        dniDocument = dniDocument.trim(),
                        universityName = universityName.trim(),
                        studentCode = studentCode.trim(),
                        phoneNumber = phoneNumber.trim()
                    )
                },
                modifier = Modifier.weight(1.5f),
                enabled = !state.isSaving &&
                        firstName.isNotBlank() &&
                        lastName.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfileOrange,
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = ProfileOrange.copy(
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
private fun profileFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ProfileBlue,
        unfocusedBorderColor = ProfileBorder,
        focusedLabelColor = ProfileBlue,
        cursorColor = ProfileBlue,
        focusedTextColor = ProfileText,
        unfocusedTextColor = ProfileText,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedPlaceholderColor = ProfileSecondaryText,
        unfocusedPlaceholderColor = ProfileSecondaryText
    )
