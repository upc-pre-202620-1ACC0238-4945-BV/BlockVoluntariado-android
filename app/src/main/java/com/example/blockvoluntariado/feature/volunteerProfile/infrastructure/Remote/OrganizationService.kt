package com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class OrganizationProfileDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("userId") val userId: Long? = null,
    @SerializedName("email") val email: String = "",
    @SerializedName("organizationName") val organizationName: String = "",
    @SerializedName("ruc") val ruc: String? = "",
    @SerializedName("phoneNumber") val phoneNumber: String? = "",
    @SerializedName("district") val district: String? = "",
    @SerializedName("address") val address: String? = "",
    @SerializedName("description") val description: String? = "",
    @SerializedName("website") val website: String? = ""
)

data class UpdateOrganizationProfileRequestDto(
    @SerializedName("organizationName") val organizationName: String,
    @SerializedName("ruc") val ruc: String?,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("district") val district: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("website") val website: String?
)

interface OrganizationService {

    @GET("v1/organizations/me")
    suspend fun getMyOrganizationProfile(): Response<OrganizationProfileDto>

    @GET("v1/organizations/{userId}/profile")
    suspend fun getOrganizationProfileByUserId(
        @Path("userId") userId: Long
    ): Response<OrganizationProfileDto>

    @PUT("v1/organizations/me")
    suspend fun updateMyOrganizationProfile(
        @Body request: UpdateOrganizationProfileRequestDto
    ): Response<OrganizationProfileDto>
}
