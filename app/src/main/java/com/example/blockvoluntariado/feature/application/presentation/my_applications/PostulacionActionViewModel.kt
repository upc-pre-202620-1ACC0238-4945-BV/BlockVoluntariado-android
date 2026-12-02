package com.example.blockvoluntariado.feature.application.presentation.my_applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.application.domain.usecase.ApplyToConvocatoriaUseCase
import com.example.blockvoluntariado.feature.application.domain.usecase.GetMyApplicationsUseCase
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.Evaluacion
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.ParticipantRatingSummary
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.repository.GamificationRepository
import com.example.blockvoluntariado.feature.participationTracking.domain.model.EstadoActividad
import com.example.blockvoluntariado.feature.participationTracking.domain.repository.ParticipationRepository
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.OrganizationProfileDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.OrganizationService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostulacionActionViewModel @Inject constructor(
    private val applyToConvocatoriaUseCase: ApplyToConvocatoriaUseCase,
    private val getMyApplicationsUseCase: GetMyApplicationsUseCase,
    private val organizationService: OrganizationService,
    private val gamificationRepository: GamificationRepository,
    private val participationRepository: ParticipationRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _isApplying = MutableStateFlow(false)
    val isApplying = _isApplying.asStateFlow()

    private val _applySuccess = MutableStateFlow<String?>(null)
    val applySuccess = _applySuccess.asStateFlow()

    private val _isOrganization = MutableStateFlow(false)
    val isOrganization = _isOrganization.asStateFlow()

    private val _currentUserId = MutableStateFlow<Long?>(null)
    val currentUserId = _currentUserId.asStateFlow()

    private val _existingStatus = MutableStateFlow<String?>(null)
    val existingStatus = _existingStatus.asStateFlow()

    private val _organizationProfile = MutableStateFlow<OrganizationProfileDto?>(null)
    val organizationProfile = _organizationProfile.asStateFlow()

    private val _organizationReviews = MutableStateFlow<List<Evaluacion>>(emptyList())
    val organizationReviews = _organizationReviews.asStateFlow()

    private val _participantRatings = MutableStateFlow<List<ParticipantRatingSummary>>(emptyList())
    val participantRatings = _participantRatings.asStateFlow()

    private val _isActivityCompleted = MutableStateFlow(false)
    val isActivityCompleted = _isActivityCompleted.asStateFlow()

    private val _reviewFeedback = MutableStateFlow<String?>(null)
    val reviewFeedback = _reviewFeedback.asStateFlow()

    fun loadContext(convocatoriaId: Long, organizationId: Long? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val role = tokenManager.roleFlow.firstOrNull()
            val userId = tokenManager.userIdFlow.firstOrNull()
            val isOrg = role.equals("ROLE_ORGANIZATION", ignoreCase = true)
            _isOrganization.value = isOrg
            _currentUserId.value = userId
            _organizationProfile.value = null
            _organizationReviews.value = emptyList()
            _participantRatings.value = emptyList()
            _isActivityCompleted.value = false

            if (organizationId != null && organizationId > 0L) {
                runCatching { organizationService.getOrganizationProfileByUserId(organizationId) }
                    .onSuccess { resp ->
                        if (resp.isSuccessful && resp.body() != null) {
                            _organizationProfile.value = resp.body()
                        }
                    }
                val canViewReviews = !isOrg || (userId != null && userId == organizationId)
                if (canViewReviews) {
                    gamificationRepository.getReviewsByTarget(organizationId)
                        .onSuccess { _organizationReviews.value = it }
                }
            }

            if (isOrg) {
                _existingStatus.value = null
                val isOwnProject = userId != null && organizationId != null && userId == organizationId
                if (isOwnProject) {
                    gamificationRepository.getParticipantRatingsByConvocatoria(convocatoriaId)
                        .onSuccess { _participantRatings.value = it }
                    participationRepository.getActividadByConvocatoria(convocatoriaId)
                        .onSuccess { act ->
                            _isActivityCompleted.value = act.status == EstadoActividad.COMPLETADA
                        }
                }
                return@launch
            }

            val volunteerId = tokenManager.volunteerIdFlow.firstOrNull()
            if (volunteerId != null && volunteerId > 0L) {
                getMyApplicationsUseCase(volunteerId).onSuccess { list ->
                    val existing = list.find { it.convocatoriaId == convocatoriaId }
                    _existingStatus.value = existing?.status?.displayName
                }
            }
        }
    }

    fun submitVolunteerReview(volunteerId: Long, score: Int, feedback: String?, convocatoriaId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val orgUserId = _currentUserId.value ?: tokenManager.userIdFlow.firstOrNull() ?: return@launch
            gamificationRepository.submitReviewVolunteer(volunteerId, orgUserId, score, feedback)
                .onSuccess {
                    _reviewFeedback.value = "Calificación de $score★ registrada para el voluntario."
                    gamificationRepository.getParticipantRatingsByConvocatoria(convocatoriaId)
                        .onSuccess { _participantRatings.value = it }
                }
                .onFailure { err ->
                    _reviewFeedback.value = err.message ?: "No se pudo enviar la calificación."
                }
        }
    }

    fun clearReviewFeedback() {
        _reviewFeedback.value = null
    }

    fun apply(
        convocatoriaId: Long,
        motivation: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isApplying.value = true
            val volunteerId = tokenManager.volunteerIdFlow.firstOrNull()
            if (volunteerId == null || volunteerId <= 0L) {
                _isApplying.value = false
                onError("Solo los estudiantes voluntarios pueden postular.")
                return@launch
            }
            val result = applyToConvocatoriaUseCase(convocatoriaId, volunteerId, motivation)
            _isApplying.value = false
            result.onSuccess { post ->
                _existingStatus.value = post.status.displayName
                _applySuccess.value = "¡Postulación registrada con éxito!"
                onSuccess()
            }.onFailure { err ->
                val msg = err.message.orEmpty()
                if (msg.contains("409") || msg.contains("ya cuenta", ignoreCase = true)) {
                    _existingStatus.value = "Pendiente"
                    onError("Ya te encuentras postulado a esta convocatoria.")
                } else {
                    onError(msg.ifBlank { "No se pudo registrar la postulación." })
                }
            }
        }
    }
}
