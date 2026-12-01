package com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote

import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.HorarioDto
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.valueObjects.UbicacionDto
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class CreateConvocatoriaRequestDto(
    @SerializedName("organizationId") val organizationId: Long? = null,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("causeType") val causeType: String,
    @SerializedName("totalVacancies") val totalVacancies: Int,
    @SerializedName("horario") val horario: HorarioDto,
    @SerializedName("ubicacion") val ubicacion: UbicacionDto
)

interface ConvocatoriaService {

    @GET("v1/convocatorias")
    suspend fun getConvocatorias(): Response<List<ConvocatoriaDto>>

    @GET("v1/convocatorias/organization/{organizationId}")
    suspend fun getConvocatoriasByOrganization(@Path("organizationId") organizationId: Long): Response<List<ConvocatoriaDto>>

    @GET("v1/convocatorias/{convocatoriaId}")
    suspend fun getConvocatoriasById(@Path("convocatoriaId") id: Int): Response<ConvocatoriaDto>

    @POST("v1/convocatorias")
    suspend fun createConvocatoria(@Body request: CreateConvocatoriaRequestDto): Response<ConvocatoriaDto>

    @PUT("v1/convocatorias/{convocatoriaId}")
    suspend fun updateConvocatoria(
        @Path("convocatoriaId") id: Int,
        @Body request: CreateConvocatoriaRequestDto
    ): Response<ConvocatoriaDto>

    @PATCH("v1/convocatorias/{convocatoriaId}/publicar")
    suspend fun publishConvocatoria(@Path("convocatoriaId") id: Int): Response<ConvocatoriaDto>

    @PATCH("v1/convocatorias/{convocatoriaId}/cerrar")
    suspend fun closeConvocatoria(@Path("convocatoriaId") id: Int): Response<ConvocatoriaDto>
}
