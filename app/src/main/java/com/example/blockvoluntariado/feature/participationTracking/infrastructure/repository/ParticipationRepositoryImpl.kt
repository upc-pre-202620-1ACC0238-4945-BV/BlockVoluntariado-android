package com.example.blockvoluntariado.feature.participationTracking.infrastructure.repository

import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.ConvocatoriaService
import com.example.blockvoluntariado.feature.participationTracking.domain.model.Actividad
import com.example.blockvoluntariado.feature.participationTracking.domain.model.AsistenciaParticipante
import com.example.blockvoluntariado.feature.participationTracking.domain.repository.ParticipationRepository
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.remote.ParticipationService
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.remote.dto.CreateActividadRequestDto
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.remote.dto.RecordAttendanceItemDto
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.remote.dto.RecordBulkAttendanceRequestDto
import retrofit2.HttpException
import javax.inject.Inject

class ParticipationRepositoryImpl @Inject constructor(
    private val service: ParticipationService,
    private val convocatoriaService: ConvocatoriaService
) : ParticipationRepository {

    override suspend fun getActividadById(id: Long): Result<Actividad> {
        return try {
            val dto = service.getActividadById(id)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getActividadByConvocatoria(convocatoriaId: Long): Result<Actividad> {
        return try {
            val dto = service.getActividadByConvocatoria(convocatoriaId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrCreateActividadByConvocatoria(
        convocatoriaId: Long,
        titulo: String,
        fechaActividad: String?
    ): Result<Actividad> {
        return try {
            val dto = service.getActividadByConvocatoria(convocatoriaId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            if (e is HttpException && e.code() == 404) {
                try {
                    val created = service.createActividad(
                        CreateActividadRequestDto(
                            convocatoriaId = convocatoriaId,
                            titulo = titulo,
                            fechaActividad = fechaActividad
                        )
                    )
                    Result.success(created.toDomain())
                } catch (createErr: Exception) {
                    Result.failure(createErr)
                }
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getMyScheduledActivities(volunteerId: Long): Result<List<Actividad>> {
        return getMyScheduledActivities(volunteerId, isOrganization = false)
    }

    override suspend fun getMyScheduledActivities(
        userId: Long,
        isOrganization: Boolean
    ): Result<List<Actividad>> {
        return try {
            val response = if (isOrganization) {
                convocatoriaService.getConvocatoriasByOrganization(userId)
            } else {
                convocatoriaService.getConvocatorias()
            }
            if (!response.isSuccessful) {
                return Result.failure(Exception("No se pudieron cargar las actividades (${response.code()})"))
            }
            val convocatorias = response.body().orEmpty()
            val activities = mutableListOf<Actividad>()
            for (conv in convocatorias) {
                try {
                    val act = if (isOrganization) {
                        getOrCreateActividadByConvocatoria(
                            convocatoriaId = conv.id.toLong(),
                            titulo = conv.title,
                            fechaActividad = conv.horario?.startDate
                        ).getOrNull()
                    } else {
                        service.getActividadByConvocatoria(conv.id.toLong()).toDomain()
                    }
                    if (act != null) {
                        activities.add(
                            if (act.lugar == "Lugar asignado en campo" && conv.ubicacion?.district != null) {
                                act.copy(
                                    lugar = listOfNotNull(conv.ubicacion.address, conv.ubicacion.district)
                                        .filter { it.isNotBlank() }
                                        .joinToString(", ")
                                )
                            } else {
                                act
                            }
                        )
                    }
                } catch (_: Exception) {
                    // Convocatoria without an initialized activity yet is skipped cleanly.
                }
            }
            Result.success(activities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getParticipantesByActividad(actividadId: Long): Result<List<AsistenciaParticipante>> {
        return try {
            val dtos = service.getParticipantes(actividadId)
            Result.success(dtos.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recordBulkAttendance(
        actividadId: Long,
        items: List<AsistenciaParticipante>
    ): Result<Actividad> {
        val request = RecordBulkAttendanceRequestDto(
            attendances = items.map {
                RecordAttendanceItemDto(
                    postulacionId = it.postulacionId,
                    volunteerId = it.volunteerId,
                    isPresent = it.isPresent,
                    certifiedHours = it.certifiedHours,
                    supervisorNotes = it.supervisorNotes
                )
            }
        )

        return try {
            val updatedDto = service.recordBulkAttendance(actividadId, request)
            Result.success(updatedDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun startActividad(actividadId: Long): Result<Actividad> {
        return try {
            val dto = service.startActividad(actividadId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun completeActividad(actividadId: Long): Result<Actividad> {
        return try {
            val dto = service.completeActividad(actividadId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
