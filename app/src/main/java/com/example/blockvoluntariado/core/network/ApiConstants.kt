package com.example.blockvoluntariado.core.network

/**
 * Centralized API endpoint configuration.
 * Replace [BASE_URL] with the deployed Azure App Service base URL when ready:
 * e.g. "https://<your-app-name>.azurewebsites.net/api/"
 */
object ApiConstants {
    const val BASE_URL = "http://10.0.2.2:8080/api/"
    const val NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/"
}
