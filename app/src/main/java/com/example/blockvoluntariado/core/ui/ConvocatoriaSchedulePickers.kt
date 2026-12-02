package com.example.blockvoluntariado.core.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.blockvoluntariado.core.ui.theme.bvText
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

val CONVOCATORIA_CAUSES = listOf(
    "Medio Ambiente",
    "Educación",
    "Comunidad",
    "Salud y Bienestar",
    "Tecnología",
    "Animales",
    "Arte y Cultura",
    "Ayuda Humanitaria"
)

fun validateScheduleRange(
    startDate: String,
    endDate: String,
    startTime: String,
    endTime: String
): String? {
    val start = runCatching { LocalDate.parse(startDate.trim()) }.getOrNull()
        ?: return "Selecciona una fecha de inicio válida."
    val end = runCatching { LocalDate.parse(endDate.trim()) }.getOrNull()
        ?: return "Selecciona una fecha de fin válida."
    val sTime = runCatching { LocalTime.parse(startTime.trim()) }.getOrNull()
        ?: return "Selecciona una hora de inicio válida."
    val eTime = runCatching { LocalTime.parse(endTime.trim()) }.getOrNull()
        ?: return "Selecciona una hora de fin válida."

    if (end.isBefore(start)) {
        return "La fecha de fin no puede ser anterior a la fecha de inicio."
    }
    if (end.isEqual(start) && !eTime.isAfter(sTime)) {
        return "La hora de inicio no puede ser mayor ni igual a la hora de fin."
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CauseDropdownField(
    selectedCause: String,
    onCauseSelected: (String) -> Unit,
    label: String = "Causa",
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val options = remember(selectedCause) {
        if (selectedCause.isNotBlank() && CONVOCATORIA_CAUSES.none { it.equals(selectedCause, ignoreCase = true) }) {
            listOf(selectedCause) + CONVOCATORIA_CAUSES
        } else {
            CONVOCATORIA_CAUSES
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedCause,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(bvText(label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onCauseSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PickerDateField(
    value: String,
    onDateSelected: (String) -> Unit,
    label: String,
    minDateIso: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(interactionSource, value, minDateIso) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                val parsed = runCatching { LocalDate.parse(value) }.getOrNull() ?: LocalDate.now().plusDays(1)
                val minLocal = minDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
                val dialog = DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        onDateSelected(LocalDate.of(year, month + 1, dayOfMonth).toString())
                    },
                    parsed.year,
                    parsed.monthValue - 1,
                    parsed.dayOfMonth
                )
                dialog.datePicker.minDate = minLocal.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                dialog.show()
            }
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        interactionSource = interactionSource,
        label = { Text(bvText(label)) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = bvText(label)
            )
        },
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    )
}

@Composable
fun PickerTimeField(
    value: String,
    onTimeSelected: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(interactionSource, value) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                val parsed = runCatching { LocalTime.parse(value) }.getOrNull() ?: LocalTime.of(9, 0)
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        onTimeSelected(String.format(Locale.US, "%02d:%02d", hourOfDay, minute))
                    },
                    parsed.hour,
                    parsed.minute,
                    true
                ).show()
            }
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        interactionSource = interactionSource,
        label = { Text(bvText(label)) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = bvText(label)
            )
        },
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    )
}
