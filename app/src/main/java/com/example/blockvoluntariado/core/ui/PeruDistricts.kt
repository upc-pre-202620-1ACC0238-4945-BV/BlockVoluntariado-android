package com.example.blockvoluntariado.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.bvText

object PeruDistrictsCatalog {
    val districts: List<String> = listOf(
        // Lima Metropolitana (43 distritos)
        "Ancón",
        "Ate",
        "Barranco",
        "Breña",
        "Carabayllo",
        "Chaclacayo",
        "Chorrillos",
        "Cieneguilla",
        "Comas",
        "El Agustino",
        "Independencia",
        "Jesús María",
        "La Molina",
        "La Victoria",
        "Lima",
        "Lince",
        "Los Olivos",
        "Lurigancho",
        "Lurín",
        "Magdalena del Mar",
        "Miraflores",
        "Pachacámac",
        "Pucusana",
        "Pueblo Libre",
        "Puente Piedra",
        "Punta Hermosa",
        "Punta Negra",
        "Rímac",
        "San Bartolo",
        "San Borja",
        "San Isidro",
        "San Juan de Lurigancho",
        "San Juan de Miraflores",
        "San Luis",
        "San Martín de Porres",
        "San Miguel",
        "Santa Anita",
        "Santa María del Mar",
        "Santa Rosa",
        "Santiago de Surco",
        "Surquillo",
        "Villa El Salvador",
        "Villa María del Triunfo",
        // Callao (7 distritos)
        "Bellavista",
        "Callao",
        "Carmen de la Legua Reynoso",
        "La Perla",
        "La Punta",
        "Mi Perú",
        "Ventanilla",
        // Principales ciudades y capitales regionales del Perú
        "Abancay",
        "Arequipa",
        "Ayacucho",
        "Cajamarca",
        "Cayma (Arequipa)",
        "Cerro Colorado (Arequipa)",
        "Chachapoyas",
        "Chiclayo",
        "Chimbote",
        "Chincha Alta",
        "Cusco",
        "Huacho",
        "Huancavelica",
        "Huancayo",
        "Huánuco",
        "Huaraz",
        "Ica",
        "Ilo",
        "Iquitos",
        "Juliaca",
        "Moquegua",
        "Moyobamba",
        "Piura",
        "Pucallpa",
        "Puerto Maldonado",
        "Puno",
        "San Sebastián (Cusco)",
        "Sullana",
        "Tacna",
        "Tarapoto",
        "Trujillo",
        "Tumbes",
        "Víctor Larco Herrera (Trujillo)",
        "Wanchaq (Cusco)",
        "Yanahuara (Arequipa)"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeruDistrictDropdown(
    selectedDistrict: String,
    onDistrictSelected: (String) -> Unit,
    label: String = "Distrito (Perú)",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember(selectedDistrict) { mutableStateOf(selectedDistrict) }

    val filtered = remember(searchQuery, expanded) {
        if (!expanded || searchQuery.isBlank() || searchQuery == selectedDistrict) {
            PeruDistrictsCatalog.districts
        } else {
            val q = searchQuery.trim().lowercase()
            PeruDistrictsCatalog.districts.filter { it.lowercase().contains(q) }
                .ifEmpty { PeruDistrictsCatalog.districts }
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                expanded = true
            },
            label = { Text(bvText(label)) },
            placeholder = { Text(bvText("Selecciona un distrito del Perú")) },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                if (searchQuery.isNotBlank() && searchQuery != selectedDistrict) {
                    onDistrictSelected(searchQuery.trim())
                }
            }
        ) {
            filtered.forEach { district ->
                DropdownMenuItem(
                    text = { Text(bvText(district)) },
                    onClick = {
                        searchQuery = district
                        onDistrictSelected(district)
                        expanded = false
                    }
                )
            }
        }
    }
}
