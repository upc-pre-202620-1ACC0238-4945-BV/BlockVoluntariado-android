package com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.repository

import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.DigitalCertificate
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.Evaluacion
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.GamificationProfile
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.ParticipantRatingSummary
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.model.VolunteerHistoryItem
import com.example.blockvoluntariado.feature.gamificationFeedback.domain.repository.GamificationRepository
import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.remote.GamificationService
import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.remote.dto.CreateEvaluacionRequestDto
import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.remote.dto.IssueCertificateRequestDto
import javax.inject.Inject

class GamificationRepositoryImpl @Inject constructor(
    private val service: GamificationService
) : GamificationRepository {

    override suspend fun getCertificatesByVolunteer(volunteerId: Long): Result<List<DigitalCertificate>> {
        return try {
            val dtoList = service.getCertificatesByVolunteer(volunteerId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyCertificate(hash: String): Result<DigitalCertificate> {
        return try {
            val dto = service.verifyCertificate(hash)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getGamificationProfile(volunteerId: Long): Result<GamificationProfile> {
        return try {
            val dto = service.getGamificationProfile(volunteerId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVolunteerHistory(volunteerId: Long): Result<List<VolunteerHistoryItem>> {
        return try {
            val dtoList = service.getVolunteerHistory(volunteerId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitReviewVolunteer(
        volunteerId: Long,
        orgId: Long,
        score: Int,
        feedback: String?
    ): Result<Evaluacion> {
        val request = CreateEvaluacionRequestDto(
            evaluadorId = orgId,
            score = score,
            feedback = feedback
        )
        return try {
            val dto = service.reviewVolunteer(volunteerId, request)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitReviewOrganization(
        ongId: Long,
        volunteerId: Long,
        score: Int,
        feedback: String?
    ): Result<Evaluacion> {
        val request = CreateEvaluacionRequestDto(
            evaluadorId = volunteerId,
            score = score,
            feedback = feedback
        )
        return try {
            val dto = service.reviewOrganization(ongId, request)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReviewsByTarget(targetId: Long): Result<List<Evaluacion>> {
        return try {
            val dtoList = service.getReviewsByTarget(targetId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getParticipantRatingsByConvocatoria(convocatoriaId: Long): Result<List<ParticipantRatingSummary>> {
        return try {
            val dtoList = service.getParticipantRatingsByConvocatoria(convocatoriaId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun issueCertificate(
        volunteerId: Long,
        convocatoriaId: Long,
        accreditedHours: Int
    ): Result<DigitalCertificate> {
        return try {
            val dto = service.issueCertificate(
                volunteerId = volunteerId,
                request = IssueCertificateRequestDto(
                    convocatoriaId = convocatoriaId,
                    accreditedHours = accreditedHours
                )
            )
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
