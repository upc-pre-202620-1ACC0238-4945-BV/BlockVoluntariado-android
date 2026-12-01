package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.Request

import com.google.gson.annotations.SerializedName

data class UpdateVolunteerPreferencesRequestDto(
    @SerializedName("causes") val causes: List<String>,
    @SerializedName("availability") val availability: String,
    @SerializedName("preferredModality") val preferredModality: String
)
