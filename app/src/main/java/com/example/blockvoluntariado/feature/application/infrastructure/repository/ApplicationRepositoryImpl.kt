package com.example.blockvoluntariado.feature.application.infrastructure.repository

import com.example.blockvoluntariado.feature.application.domain.model.Postulacion
import com.example.blockvoluntariado.feature.application.domain.repository.ApplicationRepository
import com.example.blockvoluntariado.feature.application.infrastructure.remote.ApplicationService
import com.example.blockvoluntariado.feature.application.infrastructure.remote.dto.CreatePostulacionRequestDto
import com.example.blockvoluntariado.feature.application.infrastructure.remote.dto.RejectPostulacionRequestDto
import javax.inject.Inject

class ApplicationRepositoryImpl @Inject constructor(
    private val service: ApplicationService
) : ApplicationRepository {

    override suspend fun applyToConvocatoria(
        convocatoriaId: Long,
        volunteerId: Long,
        motivation: String?
    ): Result<Postulacion> {
        return try {
            val response = service.applyToConvocatoria(
                convocatoriaId = convocatoriaId,
                request = CreatePostulacionRequestDto(
                    volunteerId = volunteerId,
                    motivationMessage = motivation?.trim()?.ifBlank { null }
                )
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.toDomain())
            } else {
                Result.failure(Exception("No se pudo registrar la postulación (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMyApplications(volunteerId: Long): Result<List<Postulacion>> {
        return try {
            val response = service.getPostulacionesByVolunteer(volunteerId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.map { it.toDomain() })
            } else {
                Result.failure(Exception("No se pudieron cargar las postulaciones (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getApplicantsByConvocatoria(convocatoriaId: Long): Result<List<Postulacion>> {
        return try {
            val response = service.getPostulantesByConvocatoria(convocatoriaId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.map { it.toDomain() })
            } else {
                Result.failure(Exception("No se pudieron cargar los postulantes (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptApplication(postulacionId: Long): Result<Postulacion> {
        return try {
            val response = service.acceptPostulacion(postulacionId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.toDomain())
            } else {
                Result.failure(Exception("No se pudo aceptar la postulación (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun rejectApplication(postulacionId: Long, reason: String?): Result<Postulacion> {
        return try {
            val response = service.rejectPostulacion(
                postulacionId = postulacionId,
                request = RejectPostulacionRequestDto(reason = reason)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.toDomain())
            } else {
                Result.failure(Exception("No se pudo rechazar la postulación (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelApplication(postulacionId: Long): Result<Postulacion> {
        return try {
            val response = service.cancelPostulacion(postulacionId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.toDomain())
            } else {
                Result.failure(Exception("No se pudo cancelar la postulación (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
