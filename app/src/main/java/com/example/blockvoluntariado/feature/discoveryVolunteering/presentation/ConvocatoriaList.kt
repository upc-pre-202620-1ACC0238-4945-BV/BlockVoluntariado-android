package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.location.Coordinates
import com.example.blockvoluntariado.core.location.DistanceCalculator
import com.example.blockvoluntariado.core.location.LocationHelper
import com.example.blockvoluntariado.core.ui.theme.BvUi
import com.example.blockvoluntariado.core.ui.theme.bvText
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria

@Composable
fun ConvocatoriaList(
    convocatorias: List<Convocatoria>,
    favoriteIds: Set<Int> = emptySet(),
    userCoordinates: Coordinates = LocationHelper.DEFAULT_LIMA,
    sortByDistance: Boolean = false,
    showMapView: Boolean = false,
    isOrganization: Boolean = false,
    onToggleNearMe: () -> Unit = {},
    onToggleMapView: () -> Unit = {},
    onToggleFavorite: (Int) -> Unit = {},
    onRefresh: () -> Unit = {},
    onOpenCreateDialog: () -> Unit = {},
    onConvocatoriaClick: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var cause by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }

    val causes = remember(convocatorias) {
        convocatorias.map { it.causaType }.filter { it.isNotBlank() }.distinct().take(6)
    }

    val filtered = convocatorias.filter { item ->
        (!onlyFavorites || favoriteIds.contains(item.id)) &&
            (cause.isBlank() || item.causaType == cause) &&
            (search.isBlank() || listOf(
                item.title,
                item.causaType,
                item.description,
                item.ubicacion.district.orEmpty()
            ).any { it.contains(search, ignoreCase = true) })
    }

    LazyColumn {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bvText("Descubrir Voluntariados"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = bvText("Actualizar")
                        )
                    }
                    if (isOrganization) {
                        Button(
                            onClick = onOpenCreateDialog,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BvUi.action,
                                contentColor = BvUi.actionText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = bvText("Crear convocatoria"),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(bvText("Publicar"), modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(bvText("Buscar por causa, ONG o ubicación")) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = bvText("Buscar")
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleNearMe,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = bvText("Cerca de mi"),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = bvText(if (sortByDistance) "Ordenado por GPS" else "Cerca de mi (GPS)"),
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleMapView,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = bvText("Mapa"),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = bvText(if (showMapView) "Ver lista" else "Ver mapa"),
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }

                Text(
                    text = "${filtered.size} ${bvText("oportunidades disponibles")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (showMapView) {
            item {
                OsmConvocatoriaMap(
                    convocatorias = filtered,
                    userCoordinates = userCoordinates,
                    onMarkerClick = onConvocatoriaClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        item {
            LazyRow(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = cause.isBlank() && !onlyFavorites,
                        onClick = {
                            cause = ""
                            onlyFavorites = false
                        },
                        label = { Text(bvText("Todas")) }
                    )
                }
                item {
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("${bvText("Guardadas")} (${favoriteIds.size})") }
                    )
                }
                items(causes) { category ->
                    FilterChip(
                        selected = cause == category,
                        onClick = { cause = if (cause == category) "" else category },
                        label = { Text(category) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = bvText("No encontramos convocatorias con esos filtros."),
                    modifier = Modifier.padding(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(filtered, key = { it.id }) { event ->
            val distKm = run {
                val lat = event.ubicacion.latitude
                val lon = event.ubicacion.longitude
                if (lat != null && lon != null && (lat != 0.0 || lon != 0.0)) {
                    DistanceCalculator.haversineKm(
                        userCoordinates.latitude,
                        userCoordinates.longitude,
                        lat,
                        lon
                    )
                } else {
                    null
                }
            }
            ConvocatoriaCard(
                convocatoria = event,
                isFavorite = favoriteIds.contains(event.id),
                distanceKm = distKm,
                onToggleFavorite = { onToggleFavorite(event.id) },
                onClick = { onConvocatoriaClick(event.id) }
            )
        }
    }
}
