package com.example.blockvoluntariado.feature.volunteerProfile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.feature.volunteerProfile.application.GetVoluntarioProfileByIdUseCase
import com.example.blockvoluntariado.feature.volunteerProfile.application.GetVolunteerPreferencesByIdUseCase
import com.example.blockvoluntariado.feature.volunteerProfile.application.UpdateVolunteerPreferencesUseCase
import com.example.blockvoluntariado.feature.volunteerProfile.application.UpdateVolunteerProfileUseCase
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Request.UpdateVolunteerPreferenceRequest
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Request.UpdateVolunteerProfileRequest
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.PersonalName
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.VolunteerPreferences
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.OrganizationService
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.UpdateOrganizationProfileRequestDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileHomeViewModel @Inject constructor(
    private val getVolunteerProfile: GetVoluntarioProfileByIdUseCase,
    private val getVolunteerPreferences: GetVolunteerPreferencesByIdUseCase,
    private val updateVolunteerProfile: UpdateVolunteerProfileUseCase,
    private val updateVolunteerPreferences: UpdateVolunteerPreferencesUseCase,
    private val organizationService: OrganizationService
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileHomeUiState())
    val state = _state.asStateFlow()

    fun loadVolunteer(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            val profileResult = getVolunteerProfile(id)
            val preferencesResult = getVolunteerPreferences(id)

            profileResult.fold(
                onSuccess = { volunteer ->
                    preferencesResult.fold(
                        onSuccess = { preferences ->
                            _state.update {
                                it.copy(
                                    volunteer = volunteer,
                                    preferences = preferences ?: volunteer?.preferences,
                                    isLoading = false,
                                    errorMessage = if (volunteer == null) "No se encontró el perfil del voluntario." else null
                                )
                            }
                        },
                        onFailure = { error ->
                            _state.update {
                                it.copy(
                                    volunteer = volunteer,
                                    preferences = volunteer?.preferences,
                                    isLoading = false,
                                    errorMessage = error.message ?: "No se pudieron cargar las preferencias."
                                )
                            }
                        }
                    )
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "No se pudo cargar el perfil.")
                    }
                }
            )
        }
    }

    fun saveProfile(id: Int, firstName: String, lastName: String) {
        if (firstName.isBlank() || lastName.isBlank()) {
            _state.update { it.copy(errorMessage = "Completa el nombre y los apellidos.", successMessage = null) }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            updateVolunteerProfile(id, UpdateVolunteerProfileRequest(PersonalName(firstName.trim(), lastName.trim())))
                .fold(
                    onSuccess = { updated ->
                        _state.update {
                            it.copy(
                                volunteer = updated ?: it.volunteer?.copy(name = PersonalName(firstName.trim(), lastName.trim())),
                                isSaving = false,
                                successMessage = "Perfil actualizado correctamente."
                            )
                        }
                    },
                    onFailure = { error ->
                        _state.update { it.copy(isSaving = false, errorMessage = error.message ?: "No se pudo actualizar el perfil.") }
                    }
                )
        }
    }

    fun savePreferences(id: Int, causesText: String, availability: String, modality: String) {
        if (availability.isBlank() || modality.isBlank()) {
            _state.update { it.copy(errorMessage = "Completa la disponibilidad y la modalidad.", successMessage = null) }
            return
        }

        val preferences = VolunteerPreferences(
            causes = causesText.split(",").map { it.trim() }.filter { it.isNotBlank() },
            availability = availability.trim(),
            preferredModality = modality.trim()
        )

        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            updateVolunteerPreferences(id, UpdateVolunteerPreferenceRequest(preferences)).fold(
                onSuccess = { updated ->
                    _state.update {
                        it.copy(
                            preferences = updated ?: preferences,
                            volunteer = it.volunteer?.copy(preferences = updated ?: preferences),
                            isSaving = false,
                            successMessage = "Preferencias actualizadas correctamente."
                        )
                    }
                },
                onFailure = { error ->
                    _state.update { it.copy(isSaving = false, errorMessage = error.message ?: "No se pudieron actualizar las preferencias.") }
                }
            )
        }
    }

    fun loadOrganizationProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { organizationService.getMyOrganizationProfile() }
                .onSuccess { resp ->
                    if (resp.isSuccessful && resp.body() != null) {
                        _state.update { it.copy(isLoading = false, organizationProfile = resp.body()) }
                    } else {
                        _state.update { it.copy(isLoading = false, errorMessage = "No se pudo cargar el perfil de la ONG (${resp.code()})") }
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "No se pudo cargar el perfil de la ONG") }
                }
        }
    }

    fun saveOrganizationProfile(
        organizationName: String,
        ruc: String,
        phoneNumber: String,
        district: String,
        address: String,
        description: String,
        website: String
    ) {
        if (organizationName.isBlank()) {
            _state.update { it.copy(errorMessage = "El nombre de la organización es obligatorio.", successMessage = null) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            runCatching {
                organizationService.updateMyOrganizationProfile(
                    UpdateOrganizationProfileRequestDto(
                        organizationName = organizationName.trim(),
                        ruc = ruc.trim(),
                        phoneNumber = phoneNumber.trim(),
                        district = district.trim(),
                        address = address.trim(),
                        description = description.trim(),
                        website = website.trim()
                    )
                )
            }.onSuccess { resp ->
                if (resp.isSuccessful && resp.body() != null) {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            organizationProfile = resp.body(),
                            successMessage = "Perfil de organización actualizado correctamente."
                        )
                    }
                } else {
                    _state.update {
                        it.copy(isSaving = false, errorMessage = "No se pudo guardar el perfil (${resp.code()}).")
                    }
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(isSaving = false, errorMessage = err.message ?: "Error al actualizar perfil de ONG.")
                }
            }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
