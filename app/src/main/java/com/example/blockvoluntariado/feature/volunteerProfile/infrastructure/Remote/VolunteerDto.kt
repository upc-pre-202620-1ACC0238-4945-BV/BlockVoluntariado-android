package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote

import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.PersonalNameDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.VolunteerPreferencesDto
import com.google.gson.annotations.SerializedName

data class VolunteerDto(
    @SerializedName("id") val id: Long,
    @SerializedName("userId") val userId: Long,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("name") val name: PersonalNameDto? = null,
    @SerializedName("dniDocument") val dniDocument: String? = "",
    @SerializedName("universityName") val universityName: String? = "UPC",
    @SerializedName("studentCode") val studentCode: String? = "",
    @SerializedName("phoneNumber") val phoneNumber: String? = "",
    @SerializedName("accumulatedHours") val accumulatedHours: Int = 0,
    @SerializedName("preferences") val preferences: VolunteerPreferencesDto? = null
)
