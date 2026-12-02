package com.example.blockvoluntariado.feature.volunteerProfile.domain.Request

import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.PersonalName

data class UpdateVolunteerProfileRequest(
    val personalName: PersonalName,
    val dniDocument: String? = null,
    val universityName: String? = null,
    val studentCode: String? = null,
    val phoneNumber: String? = null
)
