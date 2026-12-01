package com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories

import com.example.blockvoluntariado.core.local.ConvocatoriaEntity
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.EstadoConvocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.Horario
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.Ubicacion
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.ConvocatoriaDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.EstadoConvocatoriaDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.HorarioDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.UbicacionDto

fun ConvocatoriaDto.toDomain(): Convocatoria {
    return Convocatoria(
        id = this.id,
        organizationId = this.organizationId,
        title = this.title,
        description = this.description,
        causaType = this.causaType ?: "Social",
        totalVacancies = this.totalVacancies ?: "10",
        occupiedVacancies = this.occupiedVacancies ?: "0",
        horario = this.horario?.toDomain() ?: Horario("", "", "", ""),
        ubicacion = this.ubicacion?.toDomain() ?: Ubicacion("Lima", "Lima", null, null),
        status = this.status?.toDomain() ?: EstadoConvocatoria.PUBLICADA
    )
}

fun Convocatoria.toEntity(): ConvocatoriaEntity {
    return ConvocatoriaEntity(
        id = id,
        organizationId = organizationId,
        title = title,
        description = description,
        causaType = causaType,
        totalVacancies = totalVacancies,
        occupiedVacancies = occupiedVacancies,
        startDate = horario.startDate,
        endDate = horario.endDate,
        startTime = horario.startTime,
        endTime = horario.endTime,
        district = ubicacion.district,
        address = ubicacion.address,
        latitude = ubicacion.latitude,
        longitude = ubicacion.longitude,
        status = status.name
    )
}

fun ConvocatoriaEntity.toDomain(): Convocatoria {
    val parsedStatus = runCatching { EstadoConvocatoria.valueOf(status) }
        .getOrDefault(EstadoConvocatoria.PUBLICADA)
    return Convocatoria(
        id = id,
        organizationId = organizationId,
        title = title,
        description = description,
        causaType = causaType,
        totalVacancies = totalVacancies,
        occupiedVacancies = occupiedVacancies,
        horario = Horario(startDate, endDate, startTime, endTime),
        ubicacion = Ubicacion(address, district, latitude, longitude),
        status = parsedStatus
    )
}

fun HorarioDto.toDomain(): Horario {
    return Horario(
        startDate = this.startDate ?: "",
        endDate = this.endDate ?: "",
        startTime = this.startTime ?: "",
        endTime = this.endTime ?: ""
    )
}

fun UbicacionDto.toDomain(): Ubicacion {
    return Ubicacion(
        address = this.address ?: "",
        district = this.district ?: "",
        latitude = this.latitude,
        longitude = this.longitude
    )
}

fun EstadoConvocatoriaDto.toDomain(): EstadoConvocatoria {
    return when (this) {
        EstadoConvocatoriaDto.BORRADOR -> EstadoConvocatoria.BORRADOR
        EstadoConvocatoriaDto.PUBLICADA -> EstadoConvocatoria.PUBLICADA
        EstadoConvocatoriaDto.CERRADA -> EstadoConvocatoria.CERRADA
    }
}
