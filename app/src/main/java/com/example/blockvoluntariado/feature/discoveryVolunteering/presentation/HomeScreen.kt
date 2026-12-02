package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.blockvoluntariado.core.location.DistanceCalculator
import com.example.blockvoluntariado.core.ui.theme.bvText

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel(), OnNavigateToDetail: (Int) -> Unit) {
    val context = LocalContext.current
    val state = viewModel.state.collectAsStateWithLifecycle().value

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadConvocatorias()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.refreshLocation(context)
    }

    if (state.showCreateDialog) {
        CreateConvocatoriaDialog(
            isCreating = state.isCreating,
            errorMessage = state.createErrorMessage,
            geocodingStatus = state.geocodingStatus,
            resolvedCoords = state.resolvedCoords,
            onGeocodeAddress = viewModel::geocodeAddress,
            onDismiss = { viewModel.setCreateDialogVisible(false) },
            onCreate = viewModel::createConvocatoria
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            state.errorMessage != null && state.convocatorias.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.loadConvocatorias() }) {
                        Text(bvText("Intentar nuevamente"))
                    }
                }
            }

            else -> {
                val sortedList = if (state.sortByDistance) {
                    state.convocatorias.sortedBy { item ->
                        val lat = item.ubicacion.latitude
                        val lon = item.ubicacion.longitude
                        if (lat != null && lon != null && (lat != 0.0 || lon != 0.0)) {
                            DistanceCalculator.haversineKm(
                                state.userCoordinates.latitude,
                                state.userCoordinates.longitude,
                                lat,
                                lon
                            )
                        } else {
                            Double.MAX_VALUE
                        }
                    }
                } else {
                    state.convocatorias
                }

                ConvocatoriaList(
                    convocatorias = sortedList,
                    favoriteIds = state.favoriteIds,
                    userCoordinates = state.userCoordinates,
                    sortByDistance = state.sortByDistance,
                    showMapView = state.showMapView,
                    isOrganization = state.isOrganization,
                    onToggleNearMe = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                        viewModel.toggleSortByDistance()
                    },
                    onToggleMapView = viewModel::toggleMapView,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onRefresh = viewModel::loadConvocatorias,
                    onOpenCreateDialog = { viewModel.setCreateDialogVisible(true) },
                    onConvocatoriaClick = { id -> OnNavigateToDetail(id) }
                )
            }
        }
    }
}
