package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.blockvoluntariado.core.ui.CauseDropdownField
import com.example.blockvoluntariado.core.ui.PeruDistrictDropdown
import com.example.blockvoluntariado.core.ui.PickerDateField
import com.example.blockvoluntariado.core.ui.PickerTimeField
import com.example.blockvoluntariado.core.ui.calculateScheduleHours
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText
import com.example.blockvoluntariado.core.ui.validateScheduleRange
import com.example.blockvoluntariado.core.ui.west
import com.example.blockvoluntariado.feature.application.domain.model.EstadoPostulacion
import com.example.blockvoluntariado.feature.application.domain.model.Postulacion
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.EstadoConvocatoria
import com.example.blockvoluntariado.feature.participationTracking.domain.model.EstadoActividad
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProjectScreen(
    convocatoriaId: Int,
    viewModel: MyProjectsViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToAttendance: (Long) -> Unit
) {
    LaunchedEffect(convocatoriaId) {
        viewModel.loadManagedProject(convocatoriaId)
    }

    val state = viewModel.state.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditDialog by remember { mutableStateOf(false) }
    var applicantToReject by remember { mutableStateOf<Postulacion?>(null) }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val project = state.managedProject

    if (showEditDialog && project != null) {
        EditProjectDialog(
            project = project,
            isSaving = state.isMutating,
            onDismiss = { showEditDialog = false },
            onSave = { title, desc, cause, vacancies, district, address, startDate, endDate, startTime, endTime ->
                showEditDialog = false
                viewModel.updateProject(
                    convocatoriaId = project.id,
                    title = title,
                    description = desc,
                    causeType = cause,
                    totalVacancies = vacancies,
                    district = district,
                    addressLine = address,
                    startDate = startDate,
                    endDate = endDate,
                    startTime = startTime,
                    endTime = endTime,
                    lat = project.ubicacion.latitude,
                    lon = project.ubicacion.longitude
                )
            }
        )
    }

    if (applicantToReject != null && project != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { applicantToReject = null },
            title = { Text(bvText("Rechazar postulación")) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(bvText("Motivo (opcional)")) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = applicantToReject!!
                        applicantToReject = null
                        viewModel.rejectApplicant(
                            postulacionId = target.id,
                            reason = reason.trim().ifBlank { null },
                            convocatoriaId = project.id
                        )
                    }
                ) {
                    Text(bvText("Rechazar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { applicantToReject = null }) {
                    Text(bvText("Cancelar"))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bvText("Gestionar Proyecto"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = west, contentDescription = bvText("Volver"))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadManagedProject(convocatoriaId) }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = bvText("Actualizar")
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (state.isManagingLoading && project == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (project == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = state.errorMessage ?: bvText("No se pudo cargar el proyecto."),
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.loadManagedProject(convocatoriaId) }) {
                    Text(bvText("Reintentar"))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = project.status.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = project.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${project.ubicacion.district.orEmpty()} · ${project.ubicacion.address.orEmpty()} · ${project.horario.startDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (project.status != EstadoConvocatoria.CERRADA) {
                                    OutlinedButton(
                                        onClick = { showEditDialog = true },
                                        enabled = !state.isMutating,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(bvText("Editar"))
                                    }
                                }
                                when (project.status) {
                                    EstadoConvocatoria.BORRADOR -> {
                                        Button(
                                            onClick = { viewModel.publishProject(project.id) },
                                            enabled = !state.isMutating,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = BvUi.action)
                                        ) {
                                            Text(bvText("Publicar"))
                                        }
                                    }
                                    EstadoConvocatoria.PUBLICADA -> {
                                        OutlinedButton(
                                            onClick = { viewModel.closeProject(project.id) },
                                            enabled = !state.isMutating,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                bvText("Cerrar"),
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    EstadoConvocatoria.CERRADA -> Unit
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.openAttendanceForProject(
                                        project = project,
                                        onNavigateToAttendance = onNavigateToAttendance
                                    )
                                },
                                enabled = !state.isMutating,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BvUi.action,
                                    contentColor = BvUi.actionText
                                )
                            ) {
                                Text(bvText("Gestionar Actividad y Asistencia"))
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = bvText("Postulantes (${state.applicants.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (state.applicants.isEmpty()) {
                    item {
                        Text(
                            text = bvText("Aún no hay postulantes registrados para este proyecto."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(state.applicants, key = { it.id }) { app ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.volunteerName,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!app.volunteerUsername.isNullOrBlank()) {
                                            Text(
                                                text = app.volunteerUsername,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = app.status.displayName,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = "Postuló: ${app.appliedAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (!app.motivationMessage.isNullOrBlank()) {
                                        "Motivo: ${app.motivationMessage}"
                                    } else {
                                        "Motivo: Sin especificar"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                if (app.status == EstadoPostulacion.PENDIENTE) {
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { applicantToReject = app },
                                            enabled = !state.isMutating,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(bvText("Rechazar"))
                                        }
                                        Button(
                                            onClick = { viewModel.acceptApplicant(app.id, project.id) },
                                            enabled = !state.isMutating,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(bvText("Aceptar"))
                                        }
                                    }
                                } else if (app.status == EstadoPostulacion.ACEPTADA) {
                                    Spacer(Modifier.height(10.dp))
                                    val attendanceRecord = state.managedActivity?.asistencias
                                        ?.find { it.volunteerId == app.volunteerId }
                                    val activityCompleted = state.managedActivity?.status == EstadoActividad.COMPLETADA
                                    val isPresent = attendanceRecord?.isPresent == true
                                    val scheduleHours = calculateScheduleHours(
                                        project.horario.startDate,
                                        project.horario.endDate,
                                        project.horario.startTime,
                                        project.horario.endTime
                                    )
                                    val certHours = attendanceRecord?.certifiedHours?.takeIf { it > 0 } ?: scheduleHours
                                    val canIssue = activityCompleted && isPresent

                                    if (canIssue) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.issueCertificate(
                                                    volunteerId = app.volunteerId,
                                                    convocatoriaId = project.id.toLong(),
                                                    hours = certHours
                                                )
                                            },
                                            enabled = !state.isMutating,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(bvText("Emitir Certificado (${certHours}h)"))
                                        }
                                    } else {
                                        Text(
                                            text = bvText(
                                                if (!activityCompleted) {
                                                    "Certificado disponible al finalizar la actividad y marcar asistencia."
                                                } else {
                                                    "El voluntario debe tener asistencia marcada como presente para emitir su certificado."
                                                }
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProjectDialog(
    project: Convocatoria,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String, String, String, String, String, String) -> Unit
) {
    val defaultDate = remember { LocalDate.now().plusDays(7).toString() }
    var title by remember { mutableStateOf(project.title) }
    var description by remember { mutableStateOf(project.description) }
    var cause by remember { mutableStateOf(project.causaType) }
    var vacancies by remember { mutableStateOf(project.totalVacancies) }
    var district by remember { mutableStateOf(project.ubicacion.district.orEmpty()) }
    var address by remember { mutableStateOf(project.ubicacion.address.orEmpty()) }
    var startDate by remember { mutableStateOf(project.horario.startDate?.ifBlank { defaultDate } ?: defaultDate) }
    var endDate by remember { mutableStateOf(project.horario.endDate?.ifBlank { startDate } ?: startDate) }
    var startTime by remember { mutableStateOf(project.horario.startTime?.ifBlank { "09:00" } ?: "09:00") }
    var endTime by remember { mutableStateOf(project.horario.endTime?.ifBlank { "13:00" } ?: "13:00") }
    var scheduleError by remember { mutableStateOf<String?>(null) }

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
                Text(bvText("Editar Proyecto"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(bvText("Título")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(bvText("Descripción")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                CauseDropdownField(
                    selectedCause = cause,
                    onCauseSelected = { cause = it },
                    label = "Causa",
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vacancies,
                    onValueChange = { vacancies = it },
                    label = { Text(bvText("Vacantes")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PeruDistrictDropdown(
                    selectedDistrict = district,
                    onDistrictSelected = { district = it },
                    label = "Distrito (Perú)",
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(bvText("Dirección")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PickerDateField(
                        value = startDate,
                        onDateSelected = { picked ->
                            startDate = picked
                            if (endDate < picked) endDate = picked
                            scheduleError = null
                        },
                        label = "Fecha inicio",
                        modifier = Modifier.weight(1f)
                    )
                    PickerDateField(
                        value = endDate,
                        onDateSelected = { picked ->
                            endDate = picked
                            scheduleError = null
                        },
                        label = "Fecha fin",
                        minDateIso = startDate,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PickerTimeField(
                        value = startTime,
                        onTimeSelected = { picked ->
                            startTime = picked
                            scheduleError = null
                        },
                        label = "Hora inicio",
                        modifier = Modifier.weight(1f)
                    )
                    PickerTimeField(
                        value = endTime,
                        onTimeSelected = { picked ->
                            endTime = picked
                            scheduleError = null
                        },
                        label = "Hora fin",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (scheduleError != null) {
                    Text(
                        text = scheduleError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(bvText("Cancelar"))
                    }
                    Button(
                        onClick = {
                            val sDate = startDate.trim().ifBlank { defaultDate }
                            val eDate = endDate.trim().ifBlank { sDate }
                            val sTime = startTime.trim().ifBlank { "09:00" }
                            val eTime = endTime.trim().ifBlank { "13:00" }
                            val validationError = validateScheduleRange(sDate, eDate, sTime, eTime)
                            if (validationError != null) {
                                scheduleError = validationError
                                return@Button
                            }
                            scheduleError = null
                            onSave(
                                title.trim(),
                                description.trim(),
                                cause.trim(),
                                vacancies.toIntOrNull()?.coerceAtLeast(1) ?: 10,
                                district.trim(),
                                address.trim(),
                                sDate,
                                eDate,
                                sTime,
                                eTime
                            )
                        },
                        enabled = !isSaving && title.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(bvText("Guardar"))
                    }
                }
            }
        }
    }
}
