package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.Request

import com.google.gson.annotations.SerializedName

data class UpdateVolunteerProfileRequestDto(
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("universityName") val universityName: String,
    @SerializedName("studentCode") val studentCode: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("dniDocument") val dniDocument: String? = null
)
