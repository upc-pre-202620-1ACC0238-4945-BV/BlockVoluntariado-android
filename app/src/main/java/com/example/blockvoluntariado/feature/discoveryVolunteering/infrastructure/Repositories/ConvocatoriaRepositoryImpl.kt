package com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories

import com.example.blockvoluntariado.core.local.ConvocatoriaDao
import com.example.blockvoluntariado.core.local.FavoriteConvocatoriaDao
import com.example.blockvoluntariado.core.local.FavoriteConvocatoriaEntity
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.Convocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.ConvocatoriasRepository
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.ConvocatoriaService
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.CreateConvocatoriaRequestDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.HorarioDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.UbicacionDto
import javax.inject.Inject

class ConvocatoriaRepositoryImpl @Inject constructor(
    private val service: ConvocatoriaService,
    private val convocatoriaDao: ConvocatoriaDao,
    private val favoriteDao: FavoriteConvocatoriaDao
) : ConvocatoriasRepository {

    override suspend fun getConvocatorias(): Result<List<Convocatoria>> {
        var remoteError: Throwable? = null
        try {
            val response = service.getConvocatorias()
            if (response.isSuccessful) {
                val remoteList = response.body().orEmpty().map { it.toDomain() }
                convocatoriaDao.replaceAllConvocatorias(remoteList.map { it.toEntity() })
                return Result.success(remoteList)
            } else {
                remoteError = Exception("Error HTTP: ${response.code()}")
            }
        } catch (e: Exception) {
            remoteError = e
        }

        val cached = convocatoriaDao.fetchAllConvocatorias().map { it.toDomain() }
        return if (cached.isNotEmpty()) {
            Result.success(cached)
        } else {
            Result.failure(remoteError ?: Exception("Unable to load opportunities"))
        }
    }

    override suspend fun getConvocatoriasById(id: Int): Result<Convocatoria?> {
        var remoteError: Throwable? = null
        try {
            val response = service.getConvocatoriasById(id)
            if (response.isSuccessful) {
                val domain = response.body()?.toDomain()
                if (domain != null) {
                    convocatoriaDao.upsertConvocatorias(listOf(domain.toEntity()))
                }
                return Result.success(domain)
            } else {
                remoteError = Exception("Error HTTP: ${response.code()}")
            }
        } catch (e: Exception) {
            remoteError = e
        }

        val cached = convocatoriaDao.fetchConvocatoriaById(id)?.toDomain()
        return if (cached != null) {
            Result.success(cached)
        } else {
            Result.failure(remoteError ?: Exception("Opportunity not found"))
        }
    }

    override suspend fun getFavoriteIds(): Set<Int> {
        return favoriteDao.fetchFavoriteIds().toSet()
    }

    override suspend fun toggleFavorite(convocatoriaId: Int): Boolean {
        val current = favoriteDao.fetchFavoriteIds().toSet()
        return if (current.contains(convocatoriaId)) {
            favoriteDao.deleteFavorite(convocatoriaId)
            false
        } else {
            favoriteDao.insertFavorite(FavoriteConvocatoriaEntity(convocatoriaId))
            true
        }
    }

    override suspend fun createAndPublishConvocatoria(
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        addressLine: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        latitude: Double?,
        longitude: Double?
    ): Result<Convocatoria> {
        return try {
            val createResponse = service.createConvocatoria(
                CreateConvocatoriaRequestDto(
                    title = title,
                    description = description,
                    causeType = causeType,
                    totalVacancies = totalVacancies,
                    horario = HorarioDto(startDate, endDate, startTime, endTime),
                    ubicacion = UbicacionDto(addressLine, district, latitude, longitude)
                )
            )
            if (!createResponse.isSuccessful || createResponse.body() == null) {
                return Result.failure(Exception("Error creating opportunity (${createResponse.code()})"))
            }
            val created = createResponse.body()!!
            val publishResponse = service.publishConvocatoria(created.id)
            if (!publishResponse.isSuccessful || publishResponse.body() == null) {
                return Result.failure(Exception("Error publishing opportunity (${publishResponse.code()})"))
            }
            val domain = publishResponse.body()!!.toDomain()
            convocatoriaDao.upsertConvocatorias(listOf(domain.toEntity()))
            Result.success(domain)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getConvocatoriasByOrganization(organizationId: Long): Result<List<Convocatoria>> {
        return try {
            val response = service.getConvocatoriasByOrganization(organizationId)
            if (response.isSuccessful) {
                val list = response.body().orEmpty().map { it.toDomain() }
                if (list.isNotEmpty()) {
                    convocatoriaDao.upsertConvocatorias(list.map { it.toEntity() })
                }
                Result.success(list)
            } else {
                Result.failure(Exception("Error HTTP: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateConvocatoria(
        id: Int,
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        addressLine: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        latitude: Double?,
        longitude: Double?
    ): Result<Convocatoria> {
        return try {
            val response = service.updateConvocatoria(
                id = id,
                request = CreateConvocatoriaRequestDto(
                    title = title,
                    description = description,
                    causeType = causeType,
                    totalVacancies = totalVacancies,
                    horario = HorarioDto(startDate, endDate, startTime, endTime),
                    ubicacion = UbicacionDto(addressLine, district, latitude, longitude)
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val domain = response.body()!!.toDomain()
                convocatoriaDao.upsertConvocatorias(listOf(domain.toEntity()))
                Result.success(domain)
            } else {
                Result.failure(Exception("Error updating opportunity (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun publishConvocatoria(id: Int): Result<Convocatoria> {
        return try {
            val response = service.publishConvocatoria(id)
            if (response.isSuccessful && response.body() != null) {
                val domain = response.body()!!.toDomain()
                convocatoriaDao.upsertConvocatorias(listOf(domain.toEntity()))
                Result.success(domain)
            } else {
                Result.failure(Exception("Error publishing opportunity (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun closeConvocatoria(id: Int): Result<Convocatoria> {
        return try {
            val response = service.closeConvocatoria(id)
            if (response.isSuccessful && response.body() != null) {
                val domain = response.body()!!.toDomain()
                convocatoriaDao.upsertConvocatorias(listOf(domain.toEntity()))
                Result.success(domain)
            } else {
                Result.failure(Exception("Error closing opportunity (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
