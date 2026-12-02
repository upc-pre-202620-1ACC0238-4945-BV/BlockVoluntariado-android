package com.example.blockvoluntariado.feature.gamificationFeedback.domain.model

data class DigitalCertificate(
    val id: Long,
    val volunteerId: Long,
    val convocatoriaId: Long,
    val organizationId: Long? = null,
    val verificationHash: String,
    val accreditedHours: Int,
    val pdfDownloadUrl: String?,
    val issuedAt: String,
    val convocatoriaTitle: String = "Voluntariado",
    val organizationName: String = "Organización Aliada",
    val volunteerName: String? = null,
    val district: String? = null,
    val addressLine: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val isBlockchainVerified: Boolean = true,
    val issuerSignature: String? = null,
    val verificationMethod: String = "SHA-256 + Server HMAC-SHA256"
)
