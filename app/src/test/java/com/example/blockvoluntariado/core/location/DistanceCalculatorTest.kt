package com.example.blockvoluntariado.core.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceCalculatorTest {

    @Test
    fun haversineKm_returnsZeroForIdenticalCoordinates() {
        val distance = DistanceCalculator.haversineKm(-12.1041, -76.9630, -12.1041, -76.9630)
        assertEquals(0.0, distance, 0.0001)
    }

    @Test
    fun haversineKm_computesAccurateDistanceBetweenUpcAndMiraflores() {
        // UPC Monterrico (-12.1041, -76.9630) to Parque Kennedy Miraflores (-12.1219, -77.0297)
        val distanceKm = DistanceCalculator.haversineKm(-12.1041, -76.9630, -12.1219, -77.0297)
        assertTrue("Expected ~7.5 km but was $distanceKm", distanceKm in 7.0..8.2)
    }

    @Test
    fun haversineKm_isSymmetric() {
        val forward = DistanceCalculator.haversineKm(-12.1041, -76.9630, -12.0464, -77.0428)
        val reverse = DistanceCalculator.haversineKm(-12.0464, -77.0428, -12.1041, -76.9630)
        assertEquals(forward, reverse, 0.0001)
    }
}
