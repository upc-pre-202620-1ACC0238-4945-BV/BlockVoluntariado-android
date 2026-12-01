package com.example.blockvoluntariado.feature.discoveryVolunteering.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.bvText
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria

/** Búsqueda y filtro reales sobre los registros existentes, sin cambiar API. */
@Composable
fun ConvocatoriaList(convocatorias: List<Convocatoria>, onConvocatoriaClick: (Int) -> Unit) {
    var search by remember { mutableStateOf("") }
    var cause by remember { mutableStateOf("") }
    val causes = remember(convocatorias) { convocatorias.map { it.causaType }.filter { it.isNotBlank() }.distinct().take(6) }
    val filtered = convocatorias.filter { item ->
        (cause.isBlank() || item.causaType == cause) &&
            (search.isBlank() || listOf(item.title, item.causaType, item.description,
                item.ubicacion.district.orEmpty()).any { it.contains(search, ignoreCase = true) })
    }

    LazyColumn {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(bvText("Descubrir Voluntariados"), style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = search, onValueChange = { search = it },
                    label = { Text(bvText("Buscar por causa, ONG o ubicación")) },
                    leadingIcon = { Text(bvText("⌕")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(13.dp)
                )
                Text("${filtered.size} ${bvText("oportunidades disponibles")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (causes.isNotEmpty()) item {
            LazyRow(modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = cause.isBlank(), onClick = { cause = "" }, label = { Text(bvText("Todas")) }) }
                items(causes) { category ->
                    FilterChip(selected = cause == category, onClick = { cause = category }, label = { Text(category) })
                }
            }
        }
        if (filtered.isEmpty()) item {
            Text(bvText("No encontramos convocatorias con esos filtros."),
                modifier = Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(filtered, key = { it.id }) { event ->
            ConvocatoriaCard(event, onClick = { onConvocatoriaClick(event.id) })
        }
    }
}
