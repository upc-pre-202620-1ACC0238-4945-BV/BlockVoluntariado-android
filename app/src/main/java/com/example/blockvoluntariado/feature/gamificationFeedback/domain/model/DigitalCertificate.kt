package com.example.blockvoluntariado.feature.gamificationFeedback.domain.model

data class DigitalCertificate(
    val id: Long,
    val volunteerId: Long,
    val convocatoriaId: Long,
    val verificationHash: String,
    val accreditedHours: Int,
    val pdfDownloadUrl: String?,
    val issuedAt: String,
    val convocatoriaTitle: String = "University Social Volunteering",
    val organizationName: String = "BlockVoluntariado Partner",
    val isBlockchainVerified: Boolean = true,
    val issuerSignature: String? = null,
    val verificationMethod: String = "SHA-256 + Server HMAC-SHA256"
)
