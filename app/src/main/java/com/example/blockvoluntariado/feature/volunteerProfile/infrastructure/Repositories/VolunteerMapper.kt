package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Repositories

import com.example.blockvoluntariado.core.local.VolunteerProfileEntity
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Request.UpdateVolunteerPreferenceRequest
import com.example.blockvoluntariado.feature.volunteerProfile.domain.Volunteer
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.PersonalName
import com.example.blockvoluntariado.feature.volunteerProfile.domain.valueObjects.VolunteerPreferences
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.Request.UpdateVolunteerPreferencesRequestDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.PersonalNameDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.VolunteerPreferencesDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.VolunteerDto

fun VolunteerDto.toDomain(): Volunteer {
    val resolvedFirst = this.firstName?.takeIf { it.isNotBlank() } ?: this.name?.firstName.orEmpty()
    val resolvedLast = this.lastName?.takeIf { it.isNotBlank() } ?: this.name?.lastName.orEmpty()
    return Volunteer(
        id = this.id,
        userId = this.userId,
        name = PersonalName(resolvedFirst, resolvedLast),
        dniDocument = this.dniDocument.orEmpty(),
        universityName = this.universityName.orEmpty(),
        studentCode = this.studentCode.orEmpty(),
        phoneNumber = this.phoneNumber.orEmpty(),
        accumulatedHours = this.accumulatedHours,
        preferences = this.preferences?.toDomain() ?: VolunteerPreferences(emptyList(), "", "")
    )
}

fun Volunteer.toEntity(): VolunteerProfileEntity {
    return VolunteerProfileEntity(
        id = id,
        userId = userId,
        firstName = name.firstName,
        lastName = name.lastName,
        dniDocument = dniDocument,
        universityName = universityName,
        studentCode = studentCode,
        phoneNumber = phoneNumber,
        accumulatedHours = accumulatedHours,
        causesCsv = preferences.causes.joinToString("|"),
        availability = preferences.availability,
        preferredModality = preferences.preferredModality
    )
}

fun VolunteerProfileEntity.toDomain(): Volunteer {
    val causes = causesCsv.split("|").map { it.trim() }.filter { it.isNotBlank() }
    return Volunteer(
        id = id,
        userId = userId,
        name = PersonalName(firstName, lastName),
        dniDocument = dniDocument,
        universityName = universityName,
        studentCode = studentCode,
        phoneNumber = phoneNumber,
        accumulatedHours = accumulatedHours,
        preferences = VolunteerPreferences(causes, availability, preferredModality)
    )
}

fun PersonalNameDto.toDomain(): PersonalName {
    return PersonalName(firstName = this.firstName, lastName = this.lastName)
}

fun VolunteerPreferencesDto.toDomain(): VolunteerPreferences {
    return VolunteerPreferences(
        causes = this.causes,
        availability = this.availability,
        preferredModality = this.preferredModality
    )
}

fun VolunteerPreferences.toDto(): VolunteerPreferencesDto {
    return VolunteerPreferencesDto(
        causes = causes,
        availability = availability,
        preferredModality = preferredModality
    )
}

fun UpdateVolunteerPreferenceRequest.toDto(): UpdateVolunteerPreferencesRequestDto {
    return UpdateVolunteerPreferencesRequestDto(
        causes = preferences.causes,
        availability = preferences.availability,
        preferredModality = preferences.preferredModality
    )
}
