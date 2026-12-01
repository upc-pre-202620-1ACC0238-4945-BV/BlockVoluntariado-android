package com.example.blockvoluntariado.core.external

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class NominatimPlaceDto(
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("lat") val lat: String? = null,
    @SerializedName("lon") val lon: String? = null
)

/**
 * External third-party OpenStreetMap Nominatim API client for geocoding and address verification.
 */
interface NominatimService {

    @GET("search")
    suspend fun searchAddress(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 1,
        @Header("User-Agent") userAgent: String = "BlockVoluntariado-Android/1.0"
    ): Response<List<NominatimPlaceDto>>

    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "json",
        @Header("User-Agent") userAgent: String = "BlockVoluntariado-Android/1.0"
    ): Response<NominatimPlaceDto>
}
