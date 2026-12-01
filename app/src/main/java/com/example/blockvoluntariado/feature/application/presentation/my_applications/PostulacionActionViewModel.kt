package com.example.blockvoluntariado.feature.application.presentation.my_applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.application.domain.usecase.ApplyToConvocatoriaUseCase
import com.example.blockvoluntariado.feature.application.domain.usecase.GetMyApplicationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostulacionActionViewModel @Inject constructor(
    private val applyToConvocatoriaUseCase: ApplyToConvocatoriaUseCase,
    private val getMyApplicationsUseCase: GetMyApplicationsUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _isApplying = MutableStateFlow(false)
    val isApplying = _isApplying.asStateFlow()

    private val _applySuccess = MutableStateFlow<String?>(null)
    val applySuccess = _applySuccess.asStateFlow()

    private val _isOrganization = MutableStateFlow(false)
    val isOrganization = _isOrganization.asStateFlow()

    private val _existingStatus = MutableStateFlow<String?>(null)
    val existingStatus = _existingStatus.asStateFlow()

    fun loadContext(convocatoriaId: Long) {
        viewModelScope.launch {
            val role = tokenManager.roleFlow.firstOrNull()
            val isOrg = role.equals("ROLE_ORGANIZATION", ignoreCase = true)
            _isOrganization.value = isOrg
            if (isOrg) {
                _existingStatus.value = null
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
