package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Repositories

import com.example.blockvoluntariado.core.local.VolunteerProfileDao
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Request.UpdateVolunteerPreferenceRequest
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Request.UpdateVolunteerProfileRequest
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Volunteer
import com.example.blockvoluntariado.feature.volunteerProfile.domain.VolunteerRepository
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.VolunteerPreferences
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.Request.UpdateVolunteerProfileRequestDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.VolunteerService
import javax.inject.Inject

class VolunteerRepositoryImpl @Inject constructor(
    private val service: VolunteerService,
    private val profileDao: VolunteerProfileDao
) : VolunteerRepository {

    override suspend fun getVoluntarioProfileById(id: Int): Result<Volunteer?> {
        var remoteError: Throwable? = null
        try {
            val response = service.getVolunteerProfileById(id)
            if (response.isSuccessful && response.body() != null) {
                val volunteer = response.body()!!.toDomain()
                profileDao.upsertProfile(volunteer.toEntity())
                return Result.success(volunteer)
            }
            val meResponse = service.getMyProfile()
            if (meResponse.isSuccessful && meResponse.body() != null) {
                val volunteer = meResponse.body()!!.toDomain()
                profileDao.upsertProfile(volunteer.toEntity())
                return Result.success(volunteer)
            }
            remoteError = Exception("Error HTTP: ${response.code()}")
        } catch (e: Exception) {
            remoteError = e
        }

        val cached = profileDao.fetchById(id.toLong())?.toDomain()
        return if (cached != null) {
            Result.success(cached)
        } else {
            Result.failure(remoteError ?: Exception("Profile not found"))
        }
    }

    override suspend fun getVolunteerPreferencesById(id: Int): Result<VolunteerPreferences?> {
        try {
            val response = service.getVolunteerPreferencesById(id)
            if (response.isSuccessful) {
                return Result.success(response.body()?.toDomain())
            }
        } catch (_: Exception) {
        }
        val cached = profileDao.fetchById(id.toLong())?.toDomain()?.preferences
        return Result.success(cached)
    }

    override suspend fun updateVolunteerPreferences(
        id: Int,
        preferences: UpdateVolunteerPreferenceRequest
    ): Result<VolunteerPreferences?> {
        return try {
            val requestDto = preferences.toDto()
            val response = service.updateVolunteerPreferences(id, requestDto)
            if (response.isSuccessful) {
                val updatedVolunteer = response.body()?.toDomain()
                if (updatedVolunteer != null) {
                    profileDao.upsertProfile(updatedVolunteer.toEntity())
                }
                Result.success(updatedVolunteer?.preferences ?: preferences.preferences)
            } else {
                Result.failure(Exception("Error HTTP: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateVolunteerProfile(
        id: Int,
        profile: UpdateVolunteerProfileRequest
    ): Result<Volunteer?> {
        return try {
            val existing = profileDao.fetchById(id.toLong())?.toDomain()
                ?: service.getVolunteerProfileById(id).body()?.toDomain()
            val requestDto = UpdateVolunteerProfileRequestDto(
                firstName = profile.personalName.firstName,
                lastName = profile.personalName.lastName,
                universityName = profile.universityName?.trim()?.ifBlank { null }
                    ?: existing?.universityName?.ifBlank { "UPC" }
                    ?: "UPC",
                studentCode = profile.studentCode?.trim()?.ifBlank { null }
                    ?: existing?.studentCode?.ifBlank { "U20260000$id" }
                    ?: "U20260000$id",
                phoneNumber = profile.phoneNumber?.trim()?.ifBlank { null }
                    ?: existing?.phoneNumber?.ifBlank { "+51 900000000" }
                    ?: "+51 900000000",
                dniDocument = profile.dniDocument?.trim()?.ifBlank { null }
                    ?: existing?.dniDocument?.ifBlank { null }
            )
            val response = service.updateVolunteerProfile(id, requestDto)
            if (response.isSuccessful && response.body() != null) {
                val volunteer = response.body()!!.toDomain()
                profileDao.upsertProfile(volunteer.toEntity())
                Result.success(volunteer)
            } else {
                Result.failure(Exception("Error HTTP: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
