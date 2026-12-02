
package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.example.blockvoluntariado.core.ui.PeruDistrictDropdown
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.OrganizationProfileDto
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ProfileHomeScreen(
    volunteerId: Int = 1,
    isOrganization: Boolean = false,
    organizationEmail: String = "",
    onRefreshOrganization: (() -> Unit)? = null,
    viewModel: ProfileHomeViewModel = hiltViewModel(),

    onNavigateToProfileEdit: (Int) -> Unit,
    onNavigateToPreferencesEdit: (Int) -> Unit,

    onNavigateToCertificates: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},

    // Nuevos parámetros para cerrar sesión
    onLogout: () -> Unit,
    isSigningOut: Boolean = false,
    logoutError: String? = null

) {

    // Obtener los datos actuales del voluntario u organización
    val state = viewModel.state.collectAsStateWithLifecycle().value
    var showOrgEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(volunteerId, isOrganization) {
        if (isOrganization) {
            viewModel.loadOrganizationProfile()
        } else {
            viewModel.loadVolunteer(volunteerId)
        }
    }

    // Controlar la ventana de confirmación
    var showLogoutConfirmation by remember {
        mutableStateOf(false)
    }

    // Ventana para confirmar el cierre de sesión
    if (showLogoutConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showLogoutConfirmation = false
            },

            title = {
                Text(bvText("¿Cerrar sesión?"))
            },

            text = {
                Text(
                    bvText("¿Estás seguro de que deseas cerrar tu sesión? ") +
                            "Podrás iniciar sesión nuevamente con otra cuenta."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                        onLogout()
                    }
                ) {
                    Text(bvText("Salir"))
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                    }
                ) {
                    Text(bvText("Cancelar"))
                }
            }
        )
    }

    // Contenedor principal de la pantalla
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = bvText("Perfil"),
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(
                onClick = {
                    if (isOrganization) {
                        viewModel.loadOrganizationProfile()
                        onRefreshOrganization?.invoke()
                    } else {
                        viewModel.loadVolunteer(volunteerId)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = bvText("Actualizar")
                )
            }
        }

        // Contenido original del perfil
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),

            contentAlignment = Alignment.Center
        ) {

            when {

                isOrganization -> {
                    if (state.isLoading && state.organizationProfile == null) {
                        CircularProgressIndicator()
                    } else {
                        val orgProfile = state.organizationProfile
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = orgProfile?.organizationName?.ifBlank { null }
                                            ?: bvText("Cuenta Organización / ONG"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = orgProfile?.email?.ifBlank { null }
                                            ?: organizationEmail.ifBlank { "ONG Registrada" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!orgProfile?.ruc.isNullOrBlank()) {
                                        Text("RUC: ${orgProfile?.ruc}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (!orgProfile?.phoneNumber.isNullOrBlank()) {
                                        Text("Teléfono: ${orgProfile?.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    val locationText = listOfNotNull(
                                        orgProfile?.district?.takeIf { it.isNotBlank() },
                                        orgProfile?.address?.takeIf { it.isNotBlank() }
                                    ).joinToString(" · ")
                                    if (locationText.isNotBlank()) {
                                        Text("Ubicación: $locationText", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (!orgProfile?.website.isNullOrBlank()) {
                                        Text("Web: ${orgProfile?.website}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (!orgProfile?.description.isNullOrBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = orgProfile?.description.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }

                            if (!state.successMessage.isNullOrBlank()) {
                                Text(
                                    text = state.successMessage,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (!state.errorMessage.isNullOrBlank()) {
                                Text(
                                    text = state.errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.clearMessages()
                                    showOrgEditDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(bvText("Editar perfil de ONG"))
                            }

                            OutlinedButton(
                                onClick = onNavigateToNotifications,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(bvText("Centro de Notificaciones"))
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val reviews = state.organizationReviews
                                    val avgText = if (reviews.isNotEmpty()) {
                                        String.format("%.1f★", reviews.map { it.score }.average())
                                    } else {
                                        "Sin calificaciones"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = bvText("Calificaciones de Estudiantes"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$avgText (${reviews.size})",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    if (reviews.isEmpty()) {
                                        Text(
                                            text = bvText("Aún no has recibido evaluaciones de estudiantes."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        reviews.forEach { review ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = review.evaluadorName
                                                                ?: review.evaluadorUsername
                                                                ?: "Voluntario #${review.evaluadorId}",
                                                            fontWeight = FontWeight.SemiBold,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                        Text(
                                                            text = "${review.score}/5 ★ · ${review.fecha}",
                                                            color = MaterialTheme.colorScheme.secondary,
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                    if (!review.evaluadorUsername.isNullOrBlank()) {
                                                        Text(
                                                            text = review.evaluadorUsername,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (!review.feedback.isNullOrBlank()) {
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(
                                                            text = review.feedback,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (showOrgEditDialog) {
                            EditOrganizationProfileDialog(
                                profile = orgProfile,
                                fallbackEmail = organizationEmail,
                                isSaving = state.isSaving,
                                onDismiss = { showOrgEditDialog = false },
                                onSave = { name, ruc, phone, district, address, desc, web ->
                                    showOrgEditDialog = false
                                    viewModel.saveOrganizationProfile(
                                        organizationName = name,
                                        ruc = ruc,
                                        phoneNumber = phone,
                                        district = district,
                                        address = address,
                                        description = desc,
                                        website = web
                                    )
                                }
                            )
                        }
                    }
                }

                // Mostrar indicador mientras cargan los datos
                state.isLoading -> {

                    CircularProgressIndicator()
                }

                // Mostrar información del voluntario
                state.volunteer != null -> {

                    val volunteer = state.volunteer

                    InformationList(
                        volunteer = volunteer,

                        preferences = state.preferences
                            ?: volunteer.preferences,

                        onEditProfile = {
                            onNavigateToProfileEdit(volunteerId)
                        },

                        onEditPreferences = {
                            onNavigateToPreferencesEdit(volunteerId)
                        },

                        onNavigateToCertificates =
                            onNavigateToCertificates,

                        onNavigateToNotifications =
                            onNavigateToNotifications,

                        modifier = Modifier.verticalScroll(
                            rememberScrollState()
                        )
                    )
                }

                // Mostrar error al obtener el perfil
                state.errorMessage != null -> {

                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // No existen datos para mostrar
                else -> {

                    Text(
                        text = bvText("No hay información del voluntario.")
                    )
                }
            }
        }

        // Mostrar error si falla el cierre de sesión
        if (logoutError != null) {

            Text(
                text = logoutError,

                color = MaterialTheme.colorScheme.error,

                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
        }

        // Botón de cerrar sesión
        Button(
            colors = ButtonDefaults.buttonColors(containerColor = BvUi.action, contentColor = BvUi.actionText),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            onClick = {
                showLogoutConfirmation = true
            },

            enabled = !isSigningOut,

            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                )
        ) {

            Text(
                text = bvText(if (isSigningOut) {
                    "Cerrando sesión..."
                } else {
                    "Cerrar sesión"
                })
            )
        }
    }
}

@Composable
private fun EditOrganizationProfileDialog(
    profile: OrganizationProfileDto?,
    fallbackEmail: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    val defaultName = profile?.organizationName?.ifBlank { null }
        ?: fallbackEmail.substringBefore('@').replaceFirstChar { it.uppercase() }
    var organizationName by remember { mutableStateOf(defaultName) }
    var ruc by remember { mutableStateOf(profile?.ruc.orEmpty()) }
    var phone by remember { mutableStateOf(profile?.phoneNumber.orEmpty()) }
    var district by remember { mutableStateOf(profile?.district?.ifBlank { null } ?: "Lima") }
    var address by remember { mutableStateOf(profile?.address.orEmpty()) }
    var description by remember { mutableStateOf(profile?.description.orEmpty()) }
    var website by remember { mutableStateOf(profile?.website.orEmpty()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(bvText("Editar Perfil de ONG"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = organizationName,
                    onValueChange = { organizationName = it },
                    label = { Text(bvText("Nombre de la organización")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ruc,
                    onValueChange = { ruc = it },
                    label = { Text(bvText("RUC")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(bvText("Teléfono")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PeruDistrictDropdown(
                    selectedDistrict = district,
                    onDistrictSelected = { district = it },
                    label = "Distrito (Perú)",
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(bvText("Dirección")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = { Text(bvText("Sitio web")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(bvText("Descripción / Misión")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(bvText("Cancelar"))
                    }
                    Button(
                        onClick = {
                            onSave(organizationName, ruc, phone, district, address, description, website)
                        },
                        enabled = !isSaving && organizationName.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(bvText("Guardar"))
                    }
                }
            }
        }
    }
}
