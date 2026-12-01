package com.example.blockvoluntariado.feature.discoveryVolunteering

import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.EstadoConvocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.ConvocatoriaDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.EstadoConvocatoriaDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.HorarioDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.UbicacionDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories.toDomain
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvocatoriaMapperTest {

    @Test
    fun convocatoriaDtoAndRoomEntityRoundTrip_preservesLocationAndSchedule() {
        val dto = ConvocatoriaDto(
            id = 12,
            organizationId = 3,
            title = "Reforestacion Surco",
            description = "Plantacion de arboles urbanos",
            causaType = "Medio Ambiente",
            totalVacancies = "30",
            occupiedVacancies = "14",
            horario = HorarioDto("2026-11-15", "2026-11-15", "09:00", "13:00"),
            ubicacion = UbicacionDto("Av. Caminos del Inca 450", "Santiago de Surco", -12.115, -76.991),
            status = EstadoConvocatoriaDto.PUBLICADA
        )

        val domain = dto.toDomain()
        val roundTripped = domain.toEntity().toDomain()

        assertEquals(12, roundTripped.id)
        assertEquals("Reforestacion Surco", roundTripped.title)
        assertEquals("Santiago de Surco", roundTripped.ubicacion.district)
        assertEquals(-12.115, roundTripped.ubicacion.latitude!!, 0.0001)
        assertEquals(-76.991, roundTripped.ubicacion.longitude!!, 0.0001)
        assertEquals(EstadoConvocatoria.PUBLICADA, roundTripped.status)
    }

    @Test
    fun convocatoriaDto_appliesSafeDefaultsWhenOptionalFieldsAreNull() {
        val dto = ConvocatoriaDto(id = 7, title = "Tutoria Escolar", description = "Refuerzo")
        val domain = dto.toDomain()

        assertEquals("Social", domain.causaType)
        assertEquals("10", domain.totalVacancies)
        assertEquals("0", domain.occupiedVacancies)
        assertEquals("Lima", domain.ubicacion.district)
        assertEquals(EstadoConvocatoria.PUBLICADA, domain.status)
    }
}
