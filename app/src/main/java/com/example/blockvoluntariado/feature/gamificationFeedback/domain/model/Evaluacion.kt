package com.example.blockvoluntariado.feature.gamificationFeedback.domain.model

enum class TipoEvaluador {
    ONG,
    VOLUNTARIO
}

data class Evaluacion(
    val id: Long,
    val evaluadorId: Long,
    val evaluadoId: Long,
    val tipoEvaluador: TipoEvaluador,
    val score: Int, // 1 a 5
    val feedback: String?,
    val fecha: String,
    val evaluadorName: String? = null,
    val evaluadorUsername: String? = null
)

data class ParticipantRatingSummary(
    val volunteerId: Long,
    val volunteerName: String,
    val volunteerUsername: String? = null,
    val averageScore: Double = 0.0,
    val totalReviews: Int = 0,
    val reviews: List<Evaluacion> = emptyList()
)
