package com.example.blockvoluntariado.feature.discoveryVolunteering.domain

interface ConvocatoriasRepository {

    suspend fun getConvocatorias(): Result<List<Convocatoria>>

    suspend fun getConvocatoriasById(id: Int): Result<Convocatoria?>

    suspend fun getFavoriteIds(): Set<Int> = emptySet()

    suspend fun toggleFavorite(convocatoriaId: Int): Boolean = false

    suspend fun createAndPublishConvocatoria(
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        addressLine: String,
        startDate: String,
        endDate: String = startDate,
        startTime: String,
        endTime: String,
        latitude: Double?,
        longitude: Double?
    ): Result<Convocatoria> = Result.failure(UnsupportedOperationException("Not implemented"))

    suspend fun getConvocatoriasByOrganization(organizationId: Long): Result<List<Convocatoria>> =
        Result.failure(UnsupportedOperationException("Not implemented"))

    suspend fun updateConvocatoria(
        id: Int,
        title: String,
        description: String,
        causeType: String,
        totalVacancies: Int,
        district: String,
        addressLine: String,
        startDate: String,
        endDate: String = startDate,
        startTime: String,
        endTime: String,
        latitude: Double?,
        longitude: Double?
    ): Result<Convocatoria> = Result.failure(UnsupportedOperationException("Not implemented"))

    suspend fun publishConvocatoria(id: Int): Result<Convocatoria> =
        Result.failure(UnsupportedOperationException("Not implemented"))

    suspend fun closeConvocatoria(id: Int): Result<Convocatoria> =
        Result.failure(UnsupportedOperationException("Not implemented"))
}
