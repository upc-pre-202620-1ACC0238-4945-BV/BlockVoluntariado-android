package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.blockvoluntariado.core.location.Coordinates
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Interactive OpenStreetMap view displaying volunteering opportunities with GPS coordinates.
 */
@Composable
fun OsmConvocatoriaMap(
    convocatorias: List<Convocatoria>,
    userCoordinates: Coordinates,
    onMarkerClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(340.dp),
                factory = { context ->
                    Configuration.getInstance().load(
                        context,
                        context.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
                    )
                    Configuration.getInstance().userAgentValue = context.packageName
                    MapView(context).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(12.5)
                        controller.setCenter(
                            GeoPoint(userCoordinates.latitude, userCoordinates.longitude)
                        )
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()
                    val userMarker = Marker(mapView).apply {
                        position = GeoPoint(userCoordinates.latitude, userCoordinates.longitude)
                        title = "Your location"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(userMarker)

                    convocatorias.forEach { item ->
                        val lat = item.ubicacion.latitude
                        val lon = item.ubicacion.longitude
                        if (lat != null && lon != null && (lat != 0.0 || lon != 0.0)) {
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(lat, lon)
                                title = item.title
                                snippet = item.ubicacion.district ?: item.causaType
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    onMarkerClick(item.id)
                                    true
                                }
                            }
                            mapView.overlays.add(marker)
                        }
                    }
                    mapView.invalidate()
                }
            )
        }
    }
}
