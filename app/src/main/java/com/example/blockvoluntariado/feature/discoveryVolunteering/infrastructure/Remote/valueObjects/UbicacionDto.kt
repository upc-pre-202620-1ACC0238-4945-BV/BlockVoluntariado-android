package com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects

import com.google.gson.annotations.SerializedName

data class UbicacionDto(
    @SerializedName(value = "addressLine", alternate = ["address"]) val address: String?,
    @SerializedName("district") val district: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)
