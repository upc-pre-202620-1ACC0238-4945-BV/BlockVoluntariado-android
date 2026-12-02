
package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import com.example.blockvoluntariado.core.ui.theme.bvText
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.blockvoluntariado.core.ui.calendar_today
import com.example.blockvoluntariado.core.ui.location_on
import com.example.blockvoluntariado.core.ui.person
import com.example.blockvoluntariado.core.ui.west
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.EstadoConvocatoria

private val DetailBlue: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val DetailOrange: Color
    @Composable get() = MaterialTheme.colorScheme.secondary
private val DetailBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background
private val DetailText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val DetailSecondary: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val DetailBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val DetailGreen: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary
private val DetailRed: Color
    @Composable get() = MaterialTheme.colorScheme.error

@Composable
fun ConvocatoriaDetailScreen(
    convocatoriaId: Int,
    onBack: (() -> Unit)? = null,
    postActionViewModel: com.example.blockvoluntariado.feature.application.presentation.my_applications.PostulacionActionViewModel = hiltViewModel(),
    onPostular: ((convocatoriaId: Int, motivation: String, onDone: () -> Unit, onError: (String) -> Unit) -> Unit)? = null,
    onNavigateToApplications: (() -> Unit)? = null,
    viewModel: HomeViewModel = hiltViewModel()
) {
    LaunchedEffect(convocatoriaId) {
        viewModel.selectConvocatoriaById(convocatoriaId)
        postActionViewModel.loadContext(convocatoriaId.toLong())
    }

    val state = viewModel.state.collectAsStateWithLifecycle().value
    val isOrganization by postActionViewModel.isOrganization.collectAsStateWithLifecycle()
    val currentUserId by postActionViewModel.currentUserId.collectAsStateWithLifecycle()
    val existingStatus by postActionViewModel.existingStatus.collectAsStateWithLifecycle()
    val organizationProfile by postActionViewModel.organizationProfile.collectAsStateWithLifecycle()
    val organizationReviews by postActionViewModel.organizationReviews.collectAsStateWithLifecycle()
    val participantRatings by postActionViewModel.participantRatings.collectAsStateWithLifecycle()
    val isActivityCompleted by postActionViewModel.isActivityCompleted.collectAsStateWithLifecycle()
    val reviewFeedback by postActionViewModel.reviewFeedback.collectAsStateWithLifecycle()

    val selectedOrgId = state.selectedConvocatoria?.organizationId?.toLong()
    LaunchedEffect(convocatoriaId, selectedOrgId) {
        if (selectedOrgId != null && selectedOrgId > 0L) {
            postActionViewModel.loadContext(convocatoriaId.toLong(), selectedOrgId)
        }
    }

    var showApplyDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var isApplying by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var hasApplied by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var applyError by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var volunteerToReview by androidx.compose.runtime.remember { mutableStateOf<Pair<Long, String>?>(null) }

    Scaffold(
        containerColor = DetailBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Encabezado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onBack?.invoke() },
                    enabled = onBack != null,
                    shape = CircleShape,
                    color = DetailBackground
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = west,
                            contentDescription = "Volver",
                            tint = DetailBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bvText("DETALLES"),
                        color = DetailOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = bvText("Convocatoria"),
                        color = DetailBlue,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = {
                    viewModel.selectConvocatoriaById(convocatoriaId)
                    postActionViewModel.loadContext(convocatoriaId.toLong(), selectedOrgId)
                }) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = bvText("Actualizar"),
                        tint = DetailBlue
                    )
                }
            }

            when {
                state.isDetailLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = DetailOrange
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = bvText("Cargando convocatoria..."),
                                color = DetailSecondary
                            )
                        }
                    }
                }

                state.selectedConvocatoria != null -> {
                    val convocatoria = state.selectedConvocatoria

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tarjeta principal
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                StatusLabel(convocatoria.status)

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    text = convocatoria.title,
                                    color = DetailBlue,
                                    fontSize = 25.sp,
                                    lineHeight = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = convocatoria.description.ifBlank {
                                        "No hay una descripción disponible."
                                    },
                                    color = DetailSecondary,
                                    fontSize = 15.sp,
                                    lineHeight = 24.sp
                                )

                                Spacer(Modifier.height(20.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DetailBlue.copy(alpha = 0.06f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = person,
                                            contentDescription = "Vacantes",
                                            tint = DetailOrange,
                                            modifier = Modifier.size(25.dp)
                                        )

                                        Spacer(Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = bvText("Participación voluntaria"),
                                                color = DetailBlue,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = bvText("Contribuye y genera un impacto positivo"),
                                                color = DetailSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }


                        DetailSection(title = "Ubicación") {
                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        imageVector = location_on,
                                        contentDescription = null,
                                        tint = DetailOrange,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                title = "Distrito",
                                value = convocatoria.ubicacion.district
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "No especificado"
                            )

                            DetailDivider()

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        imageVector = location_on,
                                        contentDescription = null,
                                        tint = DetailBlue,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                title = "Dirección",
                                value = convocatoria.ubicacion.address
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "No especificada"
                            )
                        }

                        // Fecha y horario
                        DetailSection(title = "Fecha y horario") {
                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        imageVector = calendar_today,
                                        contentDescription = null,
                                        tint = DetailOrange,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                title = "Fecha de inicio",
                                value = convocatoria.horario.startDate
                                    ?.toString() ?: "No especificada"
                            )

                            DetailDivider()

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        imageVector = calendar_today,
                                        contentDescription = null,
                                        tint = DetailBlue,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                title = "Fecha de finalización",
                                value = convocatoria.horario.endDate
                                    ?.toString() ?: "No especificada"
                            )

                            DetailDivider()

                            DetailInfoRow(
                                icon = {
                                    Icon(
                                        imageVector = calendar_today,
                                        contentDescription = null,
                                        tint = DetailOrange,
                                        modifier = Modifier.size(23.dp)
                                    )
                                },
                                title = "Horario",
                                value = listOfNotNull(
                                    convocatoria.horario.startTime,
                                    convocatoria.horario.endTime
                                )
                                    .filter { it.isNotBlank() }
                                    .joinToString(" - ")
                                    .ifBlank { "No especificado" }
                            )
                        }


                        DetailSection(title = "Vacantes disponibles") {
                            val total = convocatoria.totalVacancies
                                .toIntOrNull() ?: 0
                            val ocupadas = convocatoria.occupiedVacancies
                                .toIntOrNull() ?: 0
                            val disponibles = (total - ocupadas).coerceAtLeast(0)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {
                                VacancyCard(
                                    modifier = Modifier.weight(1f),
                                    number = total.toString(),
                                    label = "Total",
                                    color = DetailBlue
                                )

                                VacancyCard(
                                    modifier = Modifier.weight(1f),
                                    number = ocupadas.toString(),
                                    label = "Ocupadas",
                                    color = DetailOrange
                                )

                                VacancyCard(
                                    modifier = Modifier.weight(1f),
                                    number = disponibles.toString(),
                                    label = "Disponibles",
                                    color = DetailGreen
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = bvText("Las vacantes disponibles se calculan restando las ocupadas del total."),
                                color = DetailSecondary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }

                        // Perfil de la ONG anfitriona y calificaciones de estudiantes
                        val isOwnProject = currentUserId != null &&
                            currentUserId == convocatoria.organizationId.toLong()
                        DetailSection(title = "Organización Anfitriona") {
                            Text(
                                text = organizationProfile?.organizationName?.ifBlank { null }
                                    ?: "Organización #${convocatoria.organizationId}",
                                fontWeight = FontWeight.Bold,
                                color = DetailBlue,
                                fontSize = 16.sp
                            )
                            if (!organizationProfile?.email.isNullOrBlank()) {
                                Text(
                                    text = organizationProfile!!.email,
                                    fontSize = 12.sp,
                                    color = DetailSecondary
                                )
                            }
                            if (!organizationProfile?.ruc.isNullOrBlank()) {
                                Text("RUC: ${organizationProfile!!.ruc}", fontSize = 12.sp, color = DetailSecondary)
                            }
                            if (!organizationProfile?.district.isNullOrBlank()) {
                                Text("Distrito: ${organizationProfile!!.district}", fontSize = 12.sp, color = DetailSecondary)
                            }
                            if (!organizationProfile?.phoneNumber.isNullOrBlank()) {
                                Text("Teléfono: ${organizationProfile!!.phoneNumber}", fontSize = 12.sp, color = DetailSecondary)
                            }
                            if (!organizationProfile?.website.isNullOrBlank()) {
                                Text("Web: ${organizationProfile!!.website}", fontSize = 12.sp, color = DetailSecondary)
                            }
                            if (!organizationProfile?.description.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = organizationProfile!!.description.orEmpty(),
                                    fontSize = 13.sp,
                                    color = DetailText
                                )
                            }

                            if (!isOrganization || isOwnProject) {
                                Spacer(Modifier.height(10.dp))
                                val avgOrg = if (organizationReviews.isNotEmpty()) {
                                    String.format("%.1f★", organizationReviews.map { it.score }.average())
                                } else {
                                    "Sin calificaciones"
                                }
                                Text(
                                    text = bvText("Calificaciones de estudiantes: $avgOrg (${organizationReviews.size})"),
                                    fontWeight = FontWeight.SemiBold,
                                    color = DetailOrange,
                                    fontSize = 13.sp
                                )
                                if (organizationReviews.isEmpty()) {
                                    Text(
                                        text = bvText("Aún no hay reseñas para esta organización."),
                                        fontSize = 12.sp,
                                        color = DetailSecondary
                                    )
                                } else {
                                    organizationReviews.take(5).forEach { rev ->
                                        Spacer(Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = DetailBackground,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = rev.evaluadorName
                                                            ?.takeIf { it.isNotBlank() }
                                                            ?: rev.evaluadorUsername?.takeIf { it.isNotBlank() }
                                                            ?: "Voluntario #${rev.evaluadorId}",
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp
                                                    )
                                                    Text(
                                                        text = "${rev.score}/5 ★ · ${rev.fecha}",
                                                        color = DetailOrange,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                if (!rev.evaluadorUsername.isNullOrBlank()) {
                                                    Text(
                                                        text = "@${rev.evaluadorUsername}",
                                                        fontSize = 11.sp,
                                                        color = DetailSecondary
                                                    )
                                                }
                                                if (!rev.feedback.isNullOrBlank()) {
                                                    Text(
                                                        text = rev.feedback,
                                                        fontSize = 12.sp,
                                                        color = DetailText,
                                                        modifier = Modifier.padding(top = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = bvText("Los comentarios y calificaciones detalladas solo son visibles para los proyectos de tu propia ONG."),
                                    fontSize = 12.sp,
                                    color = DetailSecondary
                                )
                            }
                        }

                        // Participantes y calificaciones (solo visible para la ONG dueña del proyecto)
                        if (isOrganization && isOwnProject) {
                            DetailSection(title = "Participantes y Calificaciones (${participantRatings.size})") {
                                if (!reviewFeedback.isNullOrBlank()) {
                                    Text(
                                        text = reviewFeedback!!,
                                        color = DetailGreen,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                if (participantRatings.isEmpty()) {
                                    Text(
                                        text = bvText("Aún no hay participantes aceptados en este voluntariado."),
                                        fontSize = 12.sp,
                                        color = DetailSecondary
                                    )
                                } else {
                                    participantRatings.forEach { p ->
                                        Spacer(Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = DetailBackground,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = p.volunteerName,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp
                                                        )
                                                        if (!p.volunteerUsername.isNullOrBlank()) {
                                                            Text(
                                                                text = p.volunteerUsername,
                                                                fontSize = 11.sp,
                                                                color = DetailBlue
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = if (p.totalReviews > 0) {
                                                            "${p.averageScore}★ (${p.totalReviews})"
                                                        } else {
                                                            "Sin calificaciones"
                                                        },
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp,
                                                        color = DetailOrange
                                                    )
                                                }
                                                p.reviews.take(2).forEach { rev ->
                                                    if (!rev.feedback.isNullOrBlank()) {
                                                        Text(
                                                            text = "• ${rev.score}★ (${rev.evaluadorName ?: "ONG"}): ${rev.feedback}",
                                                            fontSize = 11.sp,
                                                            color = DetailSecondary,
                                                            modifier = Modifier.padding(top = 3.dp)
                                                        )
                                                    }
                                                }
                                                if (isOwnProject && isActivityCompleted) {
                                                    Spacer(Modifier.height(6.dp))
                                                    TextButton(
                                                        onClick = {
                                                            volunteerToReview = p.volunteerId to p.volunteerName
                                                        }
                                                    ) {
                                                        Text(bvText("Calificar participante"))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        if (isOrganization) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DetailBlue.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = bvText("Vista de organización (solo lectura). Gestiona tus proyectos en la pestaña Mis Proyectos."),
                                    color = DetailBlue,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else if (hasApplied || existingStatus != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DetailGreen.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = DetailGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = bvText(
                                                if (existingStatus != null) "¡Ya te has postulado! ($existingStatus)"
                                                else "¡Ya te has postulado a esta convocatoria!"
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = DetailGreen,
                                            fontSize = 15.sp
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    if (onNavigateToApplications != null) {
                                        Button(
                                            onClick = onNavigateToApplications,
                                            colors = ButtonDefaults.buttonColors(containerColor = DetailGreen),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(bvText("Ver Mis Postulaciones"))
                                        }
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = { showApplyDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DetailGreen
                                )
                            ) {
                                Text(
                                    text = bvText("Postularme a esta convocatoria"),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        if (!applyError.isNullOrBlank()) {
                            Text(
                                text = applyError!!,
                                color = DetailRed,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        if (volunteerToReview != null) {
                            com.example.blockvoluntariado.feature.gamificationFeedback.presentation.recognition.EvaluacionDialog(
                                targetName = volunteerToReview!!.second,
                                onDismiss = { volunteerToReview = null },
                                onSubmit = { score, feedback ->
                                    val targetId = volunteerToReview!!.first
                                    volunteerToReview = null
                                    postActionViewModel.submitVolunteerReview(
                                        volunteerId = targetId,
                                        score = score,
                                        feedback = feedback,
                                        convocatoriaId = convocatoriaId.toLong()
                                    )
                                }
                            )
                        }

                        if (showApplyDialog) {
                            com.example.blockvoluntariado.feature.application.presentation.dialog.PostulacionDialog(
                                convocatoriaTitle = convocatoria.title,
                                isLoading = isApplying,
                                onDismissRequest = { showApplyDialog = false },
                                onConfirm = { motivation ->
                                    isApplying = true
                                    applyError = null
                                    if (onPostular != null) {
                                        onPostular(
                                            convocatoriaId,
                                            motivation,
                                            {
                                                isApplying = false
                                                showApplyDialog = false
                                                hasApplied = true
                                                viewModel.selectConvocatoriaById(convocatoriaId)
                                                viewModel.loadConvocatorias()
                                            },
                                            { err ->
                                                isApplying = false
                                                showApplyDialog = false
                                                applyError = err
                                            }
                                        )
                                    } else {
                                        isApplying = false
                                        showApplyDialog = false
                                        hasApplied = true
                                    }
                                }
                            )
                        }
                    }
                }

                state.errorMessage != null -> {
                    MessageState(
                        title = "No se pudo cargar",
                        message = state.errorMessage,
                        onRetry = {
                            viewModel.selectConvocatoriaById(convocatoriaId)
                        }
                    )
                }

                else -> {
                    MessageState(
                        title = "Convocatoria no encontrada",
                        message = "No encontramos información para esta convocatoria.",
                        onRetry = {
                            viewModel.selectConvocatoriaById(convocatoriaId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLabel(status: EstadoConvocatoria) {
    val (label, color) = when (status) {
        EstadoConvocatoria.PUBLICADA -> "PUBLICADA" to DetailGreen
        EstadoConvocatoria.CERRADA -> "CERRADA" to DetailRed
        EstadoConvocatoria.BORRADOR -> "BORRADOR" to DetailSecondary
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.10f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            ),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                color = DetailBlue,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: @Composable () -> Unit,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DetailBackground,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        ) {
            Text(
                text = title,
                color = DetailSecondary,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                color = DetailText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun DetailDivider() {
    Spacer(Modifier.height(14.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DetailBorder)
    )
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun VacancyCard(
    modifier: Modifier = Modifier,
    number: String,
    label: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 6.dp,
                vertical = 16.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number,
                color = color,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = label,
                color = DetailSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MessageState(
    title: String,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = DetailBlue,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = message,
            color = DetailSecondary,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = DetailOrange
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(bvText("Intentar nuevamente"))
        }
    }
}
