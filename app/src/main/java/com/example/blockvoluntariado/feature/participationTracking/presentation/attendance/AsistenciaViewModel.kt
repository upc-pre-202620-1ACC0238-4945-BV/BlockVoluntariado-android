package com.example.blockvoluntariado.feature.participationTracking.presentation.attendance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.core.ui.calculateScheduleHours
import com.example.blockvoluntariado.feature.application.domain.repository.ApplicationRepository
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.ConvocatoriasRepository
import com.example.blockvoluntariado.feature.participationTracking.domain.model.AsistenciaParticipante
import com.example.blockvoluntariado.feature.participationTracking.domain.model.EstadoActividad
import com.example.blockvoluntariado.feature.participationTracking.domain.usecase.CompleteActividadUseCase
import com.example.blockvoluntariado.feature.participationTracking.domain.usecase.GetActividadDetailUseCase
import com.example.blockvoluntariado.feature.participationTracking.domain.usecase.GetParticipantesActividadUseCase
import com.example.blockvoluntariado.feature.participationTracking.domain.usecase.RecordBulkAttendanceUseCase
import com.example.blockvoluntariado.feature.participationTracking.domain.usecase.StartActividadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AsistenciaViewModel @Inject constructor(
    private val getActividadDetailUseCase: GetActividadDetailUseCase,
    private val getParticipantesActividadUseCase: GetParticipantesActividadUseCase,
    private val recordBulkAttendanceUseCase: RecordBulkAttendanceUseCase,
    private val startActividadUseCase: StartActividadUseCase,
    private val completeActividadUseCase: CompleteActividadUseCase,
    private val applicationRepository: ApplicationRepository,
    private val convocatoriasRepository: ConvocatoriasRepository,
    private val tokenManager: TokenManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val actividadId: Long = savedStateHandle.get<Long>("actividadId") ?: 1L
    private var defaultScheduleHours: Int = 4

    private val _uiState = MutableStateFlow(AsistenciaUiState(isLoading = true))
    val uiState: StateFlow<AsistenciaUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val role = tokenManager.roleFlow.firstOrNull()
            val isOrganization = role.equals("ROLE_ORGANIZATION", ignoreCase = true)
            val volunteerId = tokenManager.volunteerIdFlow.firstOrNull()

            val actResult = getActividadDetailUseCase(actividadId)
            val partsResult = getParticipantesActividadUseCase(actividadId)

            val actividad = actResult.getOrNull()
            if (actividad != null) {
                val conv = convocatoriasRepository.getConvocatoriasById(actividad.convocatoriaId.toInt()).getOrNull()
                if (conv != null) {
                    defaultScheduleHours = calculateScheduleHours(
                        conv.horario.startDate,
                        conv.horario.endDate,
                        conv.horario.startTime,
                        conv.horario.endTime
                    )
                }
            }
            val participants = partsResult.getOrNull() ?: actividad?.asistencias ?: emptyList()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isOrganization = isOrganization,
                    currentVolunteerId = volunteerId,
                    actividad = actividad,
                    participants = participants,
                    isActivityCompleted = actividad?.status == EstadoActividad.COMPLETADA
                )
            }
        }
    }

    fun markSelfAttendance() {
        viewModelScope.launch {
            val volunteerId = _uiState.value.currentVolunteerId ?: tokenManager.volunteerIdFlow.firstOrNull()
            val actividad = _uiState.value.actividad
            if (volunteerId == null || actividad == null) {
                _uiState.update { it.copy(feedbackMessage = "No se pudo identificar tu perfil de voluntario.") }
                return@launch
            }
            if (actividad.status != EstadoActividad.EN_CURSO) {
                _uiState.update { it.copy(feedbackMessage = "La actividad debe estar EN CURSO para registrar asistencia.") }
                return@launch
            }

            _uiState.update { it.copy(isSaving = true) }
            val existing = _uiState.value.participants.find { it.volunteerId == volunteerId }
            val postulacionId = existing?.postulacionId
                ?: applicationRepository.getMyApplications(volunteerId).getOrNull()
                    ?.find { it.convocatoriaId == actividad.convocatoriaId }?.id
                ?: 0L

            val selfEntry = AsistenciaParticipante(
                id = existing?.id ?: 0L,
                actividadId = actividadId,
                postulacionId = postulacionId,
                volunteerId = volunteerId,
                volunteerName = existing?.volunteerName ?: "Mi Asistencia",
                isPresent = true,
                certifiedHours = if ((existing?.certifiedHours ?: 0) > 0) existing!!.certifiedHours else defaultScheduleHours,
                checkInTime = existing?.checkInTime,
                supervisorNotes = existing?.supervisorNotes ?: "Auto check-in del voluntario"
            )

            recordBulkAttendanceUseCase(actividadId, listOf(selfEntry))
                .onSuccess { updatedAct ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actividad = updatedAct,
                            participants = updatedAct.asistencias.ifEmpty { listOf(selfEntry) },
                            feedbackMessage = "¡Tu asistencia fue registrada correctamente!"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            feedbackMessage = "Error al registrar tu asistencia: ${error.message}"
                        )
                    }
                }
        }
    }

    fun toggleAttendance(volunteerId: Long, isPresent: Boolean) {
        _uiState.update { state ->
            val updated = state.participants.map { item ->
                if (item.volunteerId == volunteerId) {
                    val nextHours = if (isPresent && item.certifiedHours <= 0) defaultScheduleHours else item.certifiedHours
                    item.copy(isPresent = isPresent, certifiedHours = nextHours)
                } else item
            }
            state.copy(participants = updated)
        }
    }

    fun updateHours(volunteerId: Long, hours: Int) {
        _uiState.update { state ->
            val updated = state.participants.map { item ->
                if (item.volunteerId == volunteerId) {
                    item.copy(certifiedHours = hours)
                } else item
            }
            state.copy(participants = updated)
        }
    }

    fun updateNotes(volunteerId: Long, notes: String) {
        _uiState.update { state ->
            val updated = state.participants.map { item ->
                if (item.volunteerId == volunteerId) {
                    item.copy(supervisorNotes = notes)
                } else item
            }
            state.copy(participants = updated)
        }
    }

    fun saveAttendance() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val currentList = _uiState.value.participants
            recordBulkAttendanceUseCase(actividadId, currentList)
                .onSuccess { updatedAct ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actividad = updatedAct,
                            participants = updatedAct.asistencias.ifEmpty { currentList },
                            feedbackMessage = "Asistencias registradas correctamente en blockchain/servidor"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            feedbackMessage = "Error al sincronizar: ${error.message}"
                        )
                    }
                }
        }
    }

    fun startActividad() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            startActividadUseCase(actividadId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actividad = updated,
                            feedbackMessage = "Jornada iniciada. Estado: EN CURSO"
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            feedbackMessage = "No se pudo iniciar la actividad"
                        )
                    }
                }
        }
    }

    fun completeActividad() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            completeActividadUseCase(actividadId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actividad = updated,
                            isActivityCompleted = true,
                            feedbackMessage = "¡Actividad finalizada! Horas sociales acreditadas a los participantes."
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            feedbackMessage = "No se pudo finalizar la actividad"
                        )
                    }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
