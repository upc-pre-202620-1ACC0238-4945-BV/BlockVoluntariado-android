package com.example.blockvoluntariado.core.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "convocatorias")
data class ConvocatoriaEntity(
    @PrimaryKey val id: Int,
    val organizationId: Int,
    val title: String,
    val description: String,
    val causaType: String,
    val totalVacancies: String,
    val occupiedVacancies: String,
    val startDate: String?,
    val endDate: String?,
    val startTime: String?,
    val endTime: String?,
    val district: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val status: String
)

@Entity(tableName = "favorite_convocatorias")
data class FavoriteConvocatoriaEntity(
    @PrimaryKey val convocatoriaId: Int
)

@Entity(tableName = "volunteer_profiles")
data class VolunteerProfileEntity(
    @PrimaryKey val id: Long,
    val userId: Long,
    val firstName: String,
    val lastName: String,
    val dniDocument: String,
    val universityName: String,
    val studentCode: String,
    val phoneNumber: String,
    val accumulatedHours: Int,
    val causesCsv: String,
    val availability: String,
    val preferredModality: String
)
