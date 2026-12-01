package com.example.blockvoluntariado.feature.volunteerProfile

import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.PersonalNameDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.ValueObjects.VolunteerPreferencesDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote.VolunteerDto
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Repositories.toDomain
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Repositories.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class VolunteerMapperTest {

    @Test
    fun volunteerDto_prefersFlatNamesAndRoundTripsRoomEntity() {
        val dto = VolunteerDto(
            id = 5L,
            userId = 20L,
            firstName = "Sebastian",
            lastName = "Tavara",
            name = PersonalNameDto("Fallback", "Name"),
            dniDocument = "71234567",
            universityName = "UPC",
            studentCode = "U202210001",
            phoneNumber = "999888777",
            accumulatedHours = 18,
            preferences = VolunteerPreferencesDto(
                causes = listOf("Educacion", "Salud"),
                availability = "Fines de semana",
                preferredModality = "Presencial"
            )
        )

        val roundTripped = dto.toDomain().toEntity().toDomain()

        assertEquals("Sebastian", roundTripped.name.firstName)
        assertEquals("Tavara", roundTripped.name.lastName)
        assertEquals(18, roundTripped.accumulatedHours)
        assertEquals(listOf("Educacion", "Salud"), roundTripped.preferences.causes)
        assertEquals("Presencial", roundTripped.preferences.preferredModality)
    }

    @Test
    fun volunteerDto_fallsBackToNestedNameWhenFlatNamesBlank() {
        val dto = VolunteerDto(
            id = 6L,
            userId = 21L,
            firstName = "",
            lastName = null,
            name = PersonalNameDto("Diego", "Cabrejos")
        )

        val domain = dto.toDomain()

        assertEquals("Diego", domain.name.firstName)
        assertEquals("Cabrejos", domain.name.lastName)
    }
}
