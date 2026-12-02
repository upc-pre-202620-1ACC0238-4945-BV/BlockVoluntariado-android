package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.external.NominatimService
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.application.domain.model.Postulacion
import com.example.blockvoluntariado.feature.application.domain.repository.ApplicationRepository
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.ConvocatoriasRepository
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.repository.GamificationRepository
import com.example.blockvoluntariado.feature.participationTracking.domain.model.Actividad
import com.example.blockvoluntariado.feature.participationTracking.domain.repository.ParticipationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyProjectsUiState(
    val projects: List<Convocatoria> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showCreateDialog: Boolean = false,
    val isCreating: Boolean = false,
    val createErrorMessage: String? = null,
    val geocodingStatus: String? = null,
    val resolvedCoords: Pair<Double, Double>? = null,
    val managedProject: Convocatoria? = null,
    val managedActivity: Actividad? = null,
    val applicants: List<Postulacion> = emptyList(),
    val isManagingLoading: Boolean = false,
    val isMutating: Boolean = false,
    val feedbackMessage: String? = null
)

@HiltViewModel
class MyProjectsViewModel @Inject constructor(
    private val convocatoriasRepository: ConvocatoriasRepository,
    private val applicationRepository: ApplicationRepository,
    private val participationRepository: ParticipationRepository,
    private val gamificationRepository: GamificationRepository,
    private val nominatimService: NominatimService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(MyProjectsUiState())
    val state: StateFlow<MyProjectsUiState> = _state.asStateFlow()

    init {
        loadMyProjects()
    }

    fun loadMyProjects() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val userId = tokenManager.userIdFlow.firstOrNull()
            if (userId == null || userId <= 0L) {
                _state.update { it.copy(isLoading = false, projects = emptyList()) }
                return@launch
            }
            convocatoriasRepository.getConvocatoriasByOrganization(userId)
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, projects = list) }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "No se pudieron cargar tus proyectos"
                        )
                    }
                }
        }
    }

    fun setCreateDialogVisible(visible: Boolean) {
        _state.update {
            it.copy(
                showCreateDialog = visible,
                createErrorMessage = null,
                geocodingStatus = null,
                resolvedCoords = null
            )
        }
    }

    fun geocodeAddress(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(geocodingStatus = "Searching OpenStreetMap...") }
            runCatching { nominatimService.searchAddress(query) }
                .onSuccess { response ->
                    val place = response.body()?.firstOrNull()
                    val lat = place?.lat?.toDoubleOrNull()
                    val lon = place?.lon?.toDoubleOrNull()
                    if (lat != null && lon != null) {
                        _state.update {
                            it.copy(
                                resolvedCoords = lat to lon,
                                geocodingStatus = "Located: ${String.format("%.4f", lat)}, ${String.format("%.4f", lon)}"
                            )
                        }
                    } else {
                        _state.update { it.copy(geocodingStatus = "No coordinates matched; default Lima coords will be used") }
                    }
                }
                .onFailure {
                    _state.update { it.copy(geocodingStatus = "Geocoding unavailable offline") }
                }
        }
    }

    fun createProject(
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        address: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        lat: Double?,
        lon: Double?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isCreating = true, createErrorMessage = null) }
            convocatoriasRepository.createAndPublishConvocatoria(
                title = title,
                description = description,
                causeType = causeType,
                totalVacancies = totalVacancies,
                district = district,
                addressLine = address,
                startDate = startDate,
                endDate = endDate,
                startTime = startTime,
                endTime = endTime,
                latitude = lat,
                longitude = lon
            ).onSuccess {
                _state.update {
                    it.copy(
                        isCreating = false,
                        showCreateDialog = false,
                        createErrorMessage = null,
                        feedbackMessage = "Proyecto publicado correctamente"
                    )
                }
                loadMyProjects()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isCreating = false,
                        createErrorMessage = err.message ?: "No se pudo crear el proyecto"
                    )
                }
            }
        }
    }

    fun loadManagedProject(convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isManagingLoading = true, errorMessage = null) }
            val projRes = convocatoriasRepository.getConvocatoriasById(convocatoriaId)
            val appRes = applicationRepository.getApplicantsByConvocatoria(convocatoriaId.toLong())
            val actRes = participationRepository.getActividadByConvocatoria(convocatoriaId.toLong())

            _state.update {
                it.copy(
                    isManagingLoading = false,
                    managedProject = projRes.getOrNull() ?: it.managedProject,
                    managedActivity = actRes.getOrNull(),
                    applicants = appRes.getOrDefault(emptyList()),
                    errorMessage = projRes.exceptionOrNull()?.message ?: appRes.exceptionOrNull()?.message
                )
            }
        }
    }

    fun updateProject(
        convocatoriaId: Int,
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        addressLine: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        lat: Double?,
        lon: Double?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            convocatoriasRepository.updateConvocatoria(
                id = convocatoriaId,
                title = title,
                description = description,
                causeType = causeType,
                totalVacancies = totalVacancies,
                district = district,
                addressLine = addressLine,
                startDate = startDate,
                endDate = endDate,
                startTime = startTime,
                endTime = endTime,
                latitude = lat,
                longitude = lon
            ).onSuccess { updated ->
                _state.update {
                    it.copy(
                        isMutating = false,
                        managedProject = updated,
                        feedbackMessage = "Proyecto actualizado"
                    )
                }
                loadMyProjects()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isMutating = false,
                        feedbackMessage = err.message ?: "Error al actualizar"
                    )
                }
            }
        }
    }

    fun publishProject(convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            convocatoriasRepository.publishConvocatoria(convocatoriaId)
                .onSuccess { updated ->
                    _state.update {
                        it.copy(
                            isMutating = false,
                            managedProject = updated,
                            feedbackMessage = "Convocatoria publicada"
                        )
                    }
                    loadMyProjects()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(isMutating = false, feedbackMessage = err.message ?: "No se pudo publicar")
                    }
                }
        }
    }

    fun closeProject(convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            convocatoriasRepository.closeConvocatoria(convocatoriaId)
                .onSuccess { updated ->
                    _state.update {
                        it.copy(
                            isMutating = false,
                            managedProject = updated,
                            feedbackMessage = "Convocatoria cerrada"
                        )
                    }
                    loadMyProjects()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(isMutating = false, feedbackMessage = err.message ?: "No se pudo cerrar")
                    }
                }
        }
    }

    fun acceptApplicant(postulacionId: Long, convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            applicationRepository.acceptApplication(postulacionId)
                .onSuccess {
                    _state.update { it.copy(isMutating = false, feedbackMessage = "Postulante aceptado") }
                    loadManagedProject(convocatoriaId)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(isMutating = false, feedbackMessage = err.message ?: "No se pudo aceptar")
                    }
                }
        }
    }

    fun rejectApplicant(postulacionId: Long, reason: String?, convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            applicationRepository.rejectApplication(postulacionId, reason)
                .onSuccess {
                    _state.update { it.copy(isMutating = false, feedbackMessage = "Postulante rechazado") }
                    loadManagedProject(convocatoriaId)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(isMutating = false, feedbackMessage = err.message ?: "No se pudo rechazar")
                    }
                }
        }
    }

    fun openAttendanceForProject(
        project: Convocatoria,
        onNavigateToAttendance: (Long) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            participationRepository.getOrCreateActividadByConvocatoria(
                convocatoriaId = project.id.toLong(),
                titulo = project.title,
                fechaActividad = project.horario.startDate?.ifBlank { null }
            ).onSuccess { actividad ->
                _state.update { it.copy(isMutating = false) }
                launch(Dispatchers.Main) {
                    onNavigateToAttendance(actividad.id)
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isMutating = false,
                        feedbackMessage = err.message ?: "No se pudo abrir asistencia"
                    )
                }
            }
        }
    }

    fun issueCertificate(volunteerId: Long, convocatoriaId: Long, hours: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isMutating = true) }
            gamificationRepository.issueCertificate(volunteerId, convocatoriaId, hours)
                .onSuccess { cert ->
                    _state.update {
                        it.copy(
                            isMutating = false,
                            feedbackMessage = "Certificado emitido (${cert.accreditedHours} h)"
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isMutating = false,
                            feedbackMessage = err.message ?: "No se pudo emitir certificado"
                        )
                    }
                }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(feedbackMessage = null) }
    }
}
