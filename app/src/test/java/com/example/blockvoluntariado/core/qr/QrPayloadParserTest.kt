package com.example.blockvoluntariado.core.qr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrPayloadParserTest {

    @Test
    fun extractCertificateHash_handlesPrefixedPayload() {
        val sampleHash = "a".repeat(64)
        val payload = QrPayloadParser.buildCertificatePayload(sampleHash)
        assertEquals("BV-CERT:$sampleHash", payload)
        assertEquals(sampleHash, QrPayloadParser.extractCertificateHash(payload))
    }

    @Test
    fun extractCertificateHash_handlesVerificationUrlWithQueryParams() {
        val hash = "0123456789abcdef".repeat(4)
        val url = "https://blockvoluntariado.org/api/v1/certificados/verificar/$hash?source=qr"
        assertEquals(hash, QrPayloadParser.extractCertificateHash(url))
    }

    @Test
    fun extractCertificateHash_returnsNullForBlankOrActivityPayload() {
        assertNull(QrPayloadParser.extractCertificateHash("   "))
        assertNull(QrPayloadParser.extractCertificateHash("BV-ACT:42"))
    }

    @Test
    fun extractActivityId_parsesValidActivityQrAndRejectsInvalidOnes() {
        val payload = QrPayloadParser.buildActivityPayload(105L)
        assertEquals(105L, QrPayloadParser.extractActivityId(payload))
        assertNull(QrPayloadParser.extractActivityId("BV-ACT:not-a-number"))
        assertNull(QrPayloadParser.extractActivityId("BV-CERT:abc12345"))
    }
}
