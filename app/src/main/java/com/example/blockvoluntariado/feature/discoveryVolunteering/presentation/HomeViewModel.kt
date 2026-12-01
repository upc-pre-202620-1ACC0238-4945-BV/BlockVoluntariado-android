package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.external.NominatimService
import com.example.blockvoluntariado.core.location.DistanceCalculator
import com.example.blockvoluntariado.core.location.LocationHelper
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.discoveryVolunteering.application.GetConvocatoriaByIdUseCase
import com.example.blockvoluntariado.feature.discoveryVolunteering.application.GetConvocatoriaUseCase
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.ConvocatoriasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getConvocatorias: GetConvocatoriaUseCase,
    private val getConvocatoriaById: GetConvocatoriaByIdUseCase,
    private val repository: ConvocatoriasRepository,
    private val nominatimService: NominatimService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadConvocatorias()
        loadSessionRoleAndFavorites()
    }

    private fun loadSessionRoleAndFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            val role = tokenManager.roleFlow.firstOrNull()
            val favs = repository.getFavoriteIds()
            _state.update {
                it.copy(
                    isOrganization = role.equals("ROLE_ORGANIZATION", ignoreCase = true),
                    favoriteIds = favs
                )
            }
        }
    }

    fun refreshLocation(context: Context) {
        val coords = LocationHelper.getBestLastKnownLocation(context)
        _state.update { it.copy(userCoordinates = coords, sortByDistance = true) }
    }

    fun toggleSortByDistance() {
        _state.update { it.copy(sortByDistance = !it.sortByDistance) }
    }

    fun toggleMapView() {
        _state.update { it.copy(showMapView = !it.showMapView) }
    }

    fun toggleFavorite(convocatoriaId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(convocatoriaId)
            val favs = repository.getFavoriteIds()
            _state.update { it.copy(favoriteIds = favs) }
        }
    }

    fun distanceKmFor(convocatoria: Convocatoria): Double? {
        val lat = convocatoria.ubicacion.latitude ?: return null
        val lon = convocatoria.ubicacion.longitude ?: return null
        if (lat == 0.0 && lon == 0.0) return null
        val user = _state.value.userCoordinates
        return DistanceCalculator.haversineKm(user.latitude, user.longitude, lat, lon)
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

    fun createConvocatoria(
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
            _state.update { it.copy(isCreating = true, createErrorMessage = null, errorMessage = null) }
            repository.createAndPublishConvocatoria(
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
                _state.update { it.copy(isCreating = false, showCreateDialog = false, createErrorMessage = null) }
                loadConvocatorias()
            }.onFailure { error ->
                _state.update {
                    it.copy(isCreating = false, createErrorMessage = error.message ?: "No se pudo crear la convocatoria")
                }
            }
        }
    }

    fun loadConvocatorias() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { currentState -> currentState.copy(isLoading = true, errorMessage = null) }
            val resultado = getConvocatorias()
            resultado.fold(
                onSuccess = { convocatorias ->
                    _state.update { currentState ->
                        currentState.copy(convocatorias = convocatorias, isLoading = false)
                    }
                },
                onFailure = { error ->
                    _state.update { currentState ->
                        currentState.copy(errorMessage = error.message, isLoading = false)
                    }
                }
            )
        }
    }

    fun selectConvocatoriaById(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(isDetailLoading = true) }
            val resultado = getConvocatoriaById(id)
            resultado.fold(
                onSuccess = { convocatoria ->
                    _state.update { it.copy(selectedConvocatoria = convocatoria, isDetailLoading = false) }
                },
                onFailure = { error ->
                    _state.update { it.copy(errorMessage = error.message, isDetailLoading = false) }
                }
            )
        }
    }

    fun selectConvocatoriaFromList(id: Int) {
        val encontrada = _state.value.convocatorias.find { it.id == id }
        _state.update { it.copy(selectedConvocatoria = encontrada) }
    }

    fun clearSelection() {
        _state.update { it.copy(selectedConvocatoria = null) }
    }
}
