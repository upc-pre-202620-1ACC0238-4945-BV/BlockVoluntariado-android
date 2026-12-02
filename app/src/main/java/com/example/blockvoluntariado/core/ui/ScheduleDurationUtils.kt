package com.example.blockvoluntariado.core.ui

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Calcula las horas totales de un voluntariado multiplicando la duración diaria
 * (endTime - startTime) por el número de días entre startDate y endDate (inclusive).
 */
fun calculateScheduleHours(
    startDate: String?,
    endDate: String?,
    startTime: String?,
    endTime: String?
): Int {
    val startT = parseFlexibleLocalTime(startTime)
    val endT = parseFlexibleLocalTime(endTime)
    if (startT == null || endT == null || !endT.isAfter(startT)) {
        return 4
    }
    val dailyMinutes = Duration.between(startT, endT).toMinutes()
    if (dailyMinutes <= 0) return 4

    val startD = parseFlexibleLocalDate(startDate)
    val endD = parseFlexibleLocalDate(endDate)
    val days = if (startD != null && endD != null && !endD.isBefore(startD)) {
        ChronoUnit.DAYS.between(startD, endD) + 1
    } else {
        1L
    }
    return max(1, ((dailyMinutes * days) / 60.0).roundToInt())
}

private fun parseFlexibleLocalTime(raw: String?): LocalTime? {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isBlank()) return null
    val normalized = if (trimmed.length == 4 && trimmed[1] == ':') "0$trimmed" else trimmed
    return runCatching { LocalTime.parse(normalized) }
        .recoverCatching {
            if (normalized.length >= 5) LocalTime.parse(normalized.substring(0, 5))
            else throw IllegalArgumentException()
        }
        .getOrNull()
}

private fun parseFlexibleLocalDate(raw: String?): LocalDate? {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.length < 10) return null
    return runCatching { LocalDate.parse(trimmed.substring(0, 10)) }.getOrNull()
}
