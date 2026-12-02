package com.example.blockvoluntariado.feature.application.infrastructure.remote.dto

import com.example.blockvoluntariado.feature.application.domain.model.EstadoPostulacion
import com.example.blockvoluntariado.feature.application.domain.model.Postulacion
import com.google.gson.annotations.SerializedName

data class PostulacionDto(
    @SerializedName("id") val id: Long,
    @SerializedName("convocatoriaId") val convocatoriaId: Long,
    @SerializedName("volunteerId") val volunteerId: Long,
    @SerializedName("status") val status: String? = "PENDIENTE",
    @SerializedName("motivationMessage") val motivationMessage: String? = null,
    @SerializedName("rejectionReason") val rejectionReason: String? = null,
    @SerializedName("appliedAt") val appliedAt: String? = null,
    @SerializedName("convocatoriaTitle") val convocatoriaTitle: String? = null,
    @SerializedName("organizationName") val organizationName: String? = null,
    @SerializedName("volunteerName") val volunteerName: String? = null,
    @SerializedName("volunteerUsername") val volunteerUsername: String? = null
) {
    fun toDomain(): Postulacion {
        return Postulacion(
            id = id,
            convocatoriaId = convocatoriaId,
            volunteerId = volunteerId,
            status = EstadoPostulacion.fromString(status),
            motivationMessage = motivationMessage,
            rejectionReason = rejectionReason,
            appliedAt = appliedAt?.take(10) ?: "Reciente",
            convocatoriaTitle = convocatoriaTitle?.takeIf { it.isNotBlank() } ?: "Voluntariado #$convocatoriaId",
            organizationName = organizationName?.takeIf { it.isNotBlank() } ?: "Organización Aliada",
            volunteerName = volunteerName?.takeIf { it.isNotBlank() } ?: "Estudiante #$volunteerId",
            volunteerUsername = volunteerUsername?.takeIf { it.isNotBlank() }
        )
    }
}

data class CreatePostulacionRequestDto(
    @SerializedName("volunteerId") val volunteerId: Long,
    @SerializedName("motivationMessage") val motivationMessage: String? = null
)

data class RejectPostulacionRequestDto(
    @SerializedName("reason") val reason: String?
)
