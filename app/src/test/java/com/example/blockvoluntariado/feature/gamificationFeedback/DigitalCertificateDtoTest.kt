package com.example.blockvoluntariado.feature.gamificationFeedback

import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.remote.dto.DigitalCertificateDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DigitalCertificateDtoTest {

    @Test
    fun toDomain_preservesSignatureAndIntegrityFlag() {
        val dto = DigitalCertificateDto(
            id = 10L,
            volunteerId = 4L,
            convocatoriaId = 9L,
            verificationHash = "f".repeat(64),
            issuerSignature = "hmac-sig-123",
            integrityVerified = true,
            verificationMethod = "SHA-256 + Server HMAC-SHA256",
            accreditedHours = 12,
            issuedAt = "2026-11-20"
        )

        val domain = dto.toDomain()

        assertTrue(domain.isBlockchainVerified)
        assertEquals("hmac-sig-123", domain.issuerSignature)
        assertEquals(12, domain.accreditedHours)
        assertEquals("2026-11-20", domain.issuedAt)
    }

    @Test
    fun toDomain_marksBlankHashOrTamperedCertificateUnverified() {
        val tampered = DigitalCertificateDto(
            id = 11L,
            volunteerId = 4L,
            convocatoriaId = 9L,
            verificationHash = "",
            integrityVerified = false,
            accreditedHours = 8
        )

        val domain = tampered.toDomain()

        assertFalse(domain.isBlockchainVerified)
        assertEquals("SHA-256 + Server HMAC-SHA256", domain.verificationMethod)
    }
}
