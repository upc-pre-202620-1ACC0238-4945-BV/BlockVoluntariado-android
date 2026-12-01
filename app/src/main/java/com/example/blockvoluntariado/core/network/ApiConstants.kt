package com.example.blockvoluntariado.core.network

import com.example.blockvoluntariado.BuildConfig

/**
 * Centralized API endpoint configuration.
 * On the main deployment branch, [BASE_URL] reads from BuildConfig.API_BASE_URL
 * (override via -PAPI_BASE_URL=https://<service>.onrender.com/api/ or update default after Render deploy).
 */
object ApiConstants {
    val BASE_URL: String = BuildConfig.API_BASE_URL
    const val NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/"
}
