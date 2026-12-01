package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import com.example.blockvoluntariado.core.location.Coordinates
import com.example.blockvoluntariado.core.location.LocationHelper
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria

data class HomeUiState(
    val convocatorias: List<Convocatoria> = emptyList(),
    val selectedConvocatoria: Convocatoria? = null,
    val isDetailLoading: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val favoriteIds: Set<Int> = emptySet(),
    val userCoordinates: Coordinates = LocationHelper.DEFAULT_LIMA,
    val sortByDistance: Boolean = false,
    val showMapView: Boolean = false,
    val isOrganization: Boolean = false,
    val showCreateDialog: Boolean = false,
    val isCreating: Boolean = false,
    val createErrorMessage: String? = null,
    val geocodingStatus: String? = null,
    val resolvedCoords: Pair<Double, Double>? = null
)
