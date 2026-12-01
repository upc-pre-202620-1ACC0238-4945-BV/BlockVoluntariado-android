package com.example.blockvoluntariado.feature.discoveryVolunteering

import com.example.blockvoluntariado.core.local.ConvocatoriaDao
import com.example.blockvoluntariado.core.local.ConvocatoriaEntity
import com.example.blockvoluntariado.core.local.FavoriteConvocatoriaDao
import com.example.blockvoluntariado.core.local.FavoriteConvocatoriaEntity
import com.example.blockvoluntariado.feature.application.infrastructure.remote.ApplicationService
import com.example.blockvoluntariado.feature.application.infrastructure.repository.ApplicationRepositoryImpl
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.valueObjects.EstadoConvocatoria
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Remote.ConvocatoriaService
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories.ConvocatoriaRepositoryImpl
import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.remote.GamificationService
import com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.repository.GamificationRepositoryImpl
import com.example.blockvoluntariado.feature.notifications.infrastructure.remote.NotificationService
import com.example.blockvoluntariado.feature.notifications.infrastructure.repository.NotificationRepositoryImpl
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.remote.ParticipationService
import com.example.blockvoluntariado.feature.participationTracking.infrastructure.repository.ParticipationRepositoryImpl
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private class FakeConvocatoriaDao : ConvocatoriaDao {
    val store = LinkedHashMap<Int, ConvocatoriaEntity>()

    override suspend fun fetchAllConvocatorias(): List<ConvocatoriaEntity> = store.values.toList()

    override suspend fun fetchConvocatoriaById(id: Int): ConvocatoriaEntity? = store[id]

    override suspend fun clearConvocatorias() {
        store.clear()
    }

    override suspend fun upsertConvocatorias(entities: List<ConvocatoriaEntity>) {
        entities.forEach { store[it.id] = it }
    }
}

private class FakeFavoriteDao : FavoriteConvocatoriaDao {
    private val ids = linkedSetOf<Int>()

    override suspend fun fetchFavoriteIds(): List<Int> = ids.toList()

    override suspend fun insertFavorite(entity: FavoriteConvocatoriaEntity) {
        ids.add(entity.convocatoriaId)
    }

    override suspend fun deleteFavorite(convocatoriaId: Int) {
        ids.remove(convocatoriaId)
    }
}

class ConvocatoriaPersistenceQaTest {

    private fun buildRetrofit(handler: (okhttp3.Request) -> Pair<Int, String>): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain ->
                val req = chain.request()
                val (code, json) = handler(req)
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message(if (code in 200..299) "OK" else "Error")
                    .body(json.toResponseBody("application/json".toMediaType()))
                    .build()
            })
            .build()

        return Retrofit.Builder()
            .baseUrl("https://blockvoluntariado-api.onrender.com/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Test
    fun createAndPublishConvocatoria_sendsExpectedJson_publishes_andUpdatesRoomCache() = runBlocking {
        val calls = mutableListOf<String>()
        var capturedPostBody = ""
        val dao = FakeConvocatoriaDao()

        val retrofit = buildRetrofit { req ->
            calls.add("${req.method} ${req.url.encodedPath}")
            when {
                req.method == "POST" && req.url.encodedPath.endsWith("/v1/convocatorias") -> {
                    val buf = Buffer()
                    req.body?.writeTo(buf)
                    capturedPostBody = buf.readUtf8()
                    201 to """
                        {
                          "id": 42,
                          "organizationId": 2,
                          "title": "Beach Cleanup",
                          "description": "Coastal recovery",
                          "causeType": "Environment",
                          "totalVacancies": 25,
                          "occupiedVacancies": 0,
                          "horario": {"startDate":"2026-12-10","endDate":"2026-12-10","startTime":"09:00","endTime":"13:00"},
                          "ubicacion": {"district":"Chorrillos","addressLine":"Agua Dulce","latitude":-12.1642,"longitude":-77.0246},
                          "status": "BORRADOR"
                        }
                    """.trimIndent()
                }
                req.method == "PATCH" && req.url.encodedPath.endsWith("/v1/convocatorias/42/publicar") -> {
                    200 to """
                        {
                          "id": 42,
                          "organizationId": 2,
                          "title": "Beach Cleanup",
                          "description": "Coastal recovery",
                          "causeType": "Environment",
                          "totalVacancies": 25,
                          "occupiedVacancies": 0,
                          "horario": {"startDate":"2026-12-10","endDate":"2026-12-10","startTime":"09:00","endTime":"13:00"},
                          "ubicacion": {"district":"Chorrillos","addressLine":"Agua Dulce","latitude":-12.1642,"longitude":-77.0246},
                          "status": "PUBLICADA"
                        }
                    """.trimIndent()
                }
                req.method == "GET" && req.url.encodedPath.endsWith("/v1/convocatorias") -> {
                    200 to """
                        [
                          {"id": 1, "organizationId": 2, "title": "Seeded", "description": "Seed", "causeType": "Education", "totalVacancies": 10, "occupiedVacancies": 0, "status": "PUBLICADA"},
                          {"id": 42, "organizationId": 2, "title": "Beach Cleanup", "description": "Coastal recovery", "causeType": "Environment", "totalVacancies": 25, "occupiedVacancies": 0, "status": "PUBLICADA"}
                        ]
                    """.trimIndent()
                }
                else -> 404 to "{}"
            }
        }

        val repo = ConvocatoriaRepositoryImpl(
            service = retrofit.create(ConvocatoriaService::class.java),
            convocatoriaDao = dao,
            favoriteDao = FakeFavoriteDao()
        )

        val created = repo.createAndPublishConvocatoria(
            title = "Beach Cleanup",
            description = "Coastal recovery",
            causeType = "Environment",
            totalVacancies = 25,
            district = "Chorrillos",
            addressLine = "Agua Dulce",
            startDate = "2026-12-10",
            startTime = "09:00",
            endTime = "13:00",
            latitude = -12.1642,
            longitude = -77.0246
        )

        assertTrue(created.isSuccess)
        assertEquals(EstadoConvocatoria.PUBLICADA, created.getOrNull()?.status)
        assertTrue(capturedPostBody.contains("\"addressLine\":\"Agua Dulce\""))
        assertTrue(capturedPostBody.contains("\"startDate\":\"2026-12-10\""))

        val listResult = repo.getConvocatorias()
        assertTrue(listResult.isSuccess)
        assertEquals(2, listResult.getOrNull()?.size)
        assertEquals(2, dao.store.size)
        assertEquals(
            listOf(
                "POST /api/v1/convocatorias",
                "PATCH /api/v1/convocatorias/42/publicar",
                "GET /api/v1/convocatorias"
            ),
            calls
        )
    }

    @Test
    fun createAndPublishConvocatoria_failsOn400_401_500_withoutCachingFakeEntry() = runBlocking {
        for (code in listOf(400, 401, 500)) {
            val dao = FakeConvocatoriaDao()
            val retrofit = buildRetrofit { _ -> code to """{"message":"error $code"}""" }
            val repo = ConvocatoriaRepositoryImpl(
                service = retrofit.create(ConvocatoriaService::class.java),
                convocatoriaDao = dao,
                favoriteDao = FakeFavoriteDao()
            )

            val result = repo.createAndPublishConvocatoria(
                title = "Fail",
                description = "Desc",
                causeType = "Environment",
                totalVacancies = 10,
                district = "Lima",
                addressLine = "Av 1",
                startDate = "2026-12-10",
                startTime = "09:00",
                endTime = "13:00",
                latitude = null,
                longitude = null
            )

            assertTrue("Expected failure for HTTP $code", result.isFailure)
            assertTrue("Room cache should remain empty on HTTP $code", dao.store.isEmpty())
        }
    }

    @Test
    fun createAndPublishConvocatoria_failsWhenPublishReturns500() = runBlocking {
        val dao = FakeConvocatoriaDao()
        val retrofit = buildRetrofit { req ->
            if (req.method == "POST") {
                201 to """{"id": 50, "organizationId": 2, "title": "Draft", "description": "Desc", "causeType": "Environment", "totalVacancies": 10, "occupiedVacancies": 0, "status": "BORRADOR"}"""
            } else {
                500 to """{"message":"publish failed"}"""
            }
        }
        val repo = ConvocatoriaRepositoryImpl(
            service = retrofit.create(ConvocatoriaService::class.java),
            convocatoriaDao = dao,
            favoriteDao = FakeFavoriteDao()
        )

        val result = repo.createAndPublishConvocatoria(
            title = "Draft",
            description = "Desc",
            causeType = "Environment",
            totalVacancies = 10,
            district = "Lima",
            addressLine = "Av 1",
            startDate = "2026-12-10",
            startTime = "09:00",
            endTime = "13:00",
            latitude = null,
            longitude = null
        )

        assertTrue(result.isFailure)
        assertTrue(dao.store.isEmpty())
    }

    @Test
    fun applicationRepository_returnsFailureOn401_insteadOfFakeSuccess() = runBlocking {
        val retrofit = buildRetrofit { _ -> 401 to """{"message":"Unauthorized"}""" }
        val repo = ApplicationRepositoryImpl(retrofit.create(ApplicationService::class.java))

        val applyResult = repo.applyToConvocatoria(convocatoriaId = 1L, volunteerId = 1L, motivation = "Help")
        val listResult = repo.getMyApplications(1L)

        assertTrue(applyResult.isFailure)
        assertTrue(listResult.isFailure)
    }

    @Test
    fun gamificationParticipationAndNotificationRepositories_failWithoutDemoFallbacks() = runBlocking {
        val retrofit = buildRetrofit { _ -> 500 to """{"message":"Server error"}""" }
        val gamificationRepo = GamificationRepositoryImpl(retrofit.create(GamificationService::class.java))
        val participationRepo = ParticipationRepositoryImpl(
            service = retrofit.create(ParticipationService::class.java),
            convocatoriaService = retrofit.create(ConvocatoriaService::class.java)
        )
        val notificationRepo = NotificationRepositoryImpl(retrofit.create(NotificationService::class.java))

        assertTrue(gamificationRepo.getCertificatesByVolunteer(1L).isFailure)
        assertTrue(gamificationRepo.getGamificationProfile(1L).isFailure)
        assertTrue(gamificationRepo.submitReviewOrganization(2L, 1L, 5, "Great").isFailure)
        assertTrue(participationRepo.getMyScheduledActivities(1L).isFailure)
        assertTrue(participationRepo.startActividad(1L).isFailure)
        assertTrue(notificationRepo.getUserNotifications(1L).isFailure)
        assertTrue(notificationRepo.markAsRead(1L).isFailure)
        assertTrue(notificationRepo.updatePreferences(1L, true, true, true).isFailure)
    }

    @Test
    fun organizationProjectManagement_endpointsAndCertificateIssuanceWorkEndToEnd() = runBlocking {
        val calls = mutableListOf<String>()
        val dao = FakeConvocatoriaDao()
        val retrofit = buildRetrofit { req ->
            calls.add("${req.method} ${req.url.encodedPath}")
            when {
                req.method == "GET" && req.url.encodedPath.endsWith("/v1/convocatorias/organization/2") ->
                    200 to """[{"id": 42, "organizationId": 2, "title": "Org Project", "description": "Desc", "causeType": "Environment", "totalVacancies": 15, "occupiedVacancies": 0, "status": "PUBLICADA"}]"""
                req.method == "PUT" && req.url.encodedPath.endsWith("/v1/convocatorias/42") ->
                    200 to """{"id": 42, "organizationId": 2, "title": "Org Project Updated", "description": "New", "causeType": "Environment", "totalVacancies": 20, "occupiedVacancies": 0, "status": "PUBLICADA"}"""
                req.method == "PATCH" && req.url.encodedPath.endsWith("/v1/convocatorias/42/cerrar") ->
                    200 to """{"id": 42, "organizationId": 2, "title": "Org Project Updated", "description": "New", "causeType": "Environment", "totalVacancies": 20, "occupiedVacancies": 0, "status": "CERRADA"}"""
                req.method == "GET" && req.url.encodedPath.endsWith("/v1/convocatorias/42/postulantes") ->
                    200 to """[{"id": 77, "convocatoriaId": 42, "volunteerId": 9, "status": "PENDIENTE", "motivationMessage": "Quiero apoyar"}]"""
                req.method == "PATCH" && req.url.encodedPath.endsWith("/v1/postulaciones/77/aceptar") ->
                    200 to """{"id": 77, "convocatoriaId": 42, "volunteerId": 9, "status": "ACEPTADA"}"""
                req.method == "GET" && req.url.encodedPath.endsWith("/v1/actividades/convocatoria/42") ->
                    404 to """{"message": "Not found"}"""
                req.method == "POST" && req.url.encodedPath.endsWith("/v1/actividades") ->
                    201 to """{"id": 12, "convocatoriaId": 42, "titulo": "Org Project Updated", "status": "PLANIFICADA", "fechaActividad": "2026-12-10", "asistencias": []}"""
                req.method == "POST" && req.url.encodedPath.endsWith("/v1/volunteers/9/certificados") ->
                    201 to """{"id": 88, "volunteerId": 9, "convocatoriaId": 42, "verificationHash": "abc123", "accreditedHours": 4}"""
                else -> 404 to "{}"
            }
        }

        val convRepo = ConvocatoriaRepositoryImpl(
            service = retrofit.create(ConvocatoriaService::class.java),
            convocatoriaDao = dao,
            favoriteDao = FakeFavoriteDao()
        )
        val appRepo = ApplicationRepositoryImpl(retrofit.create(ApplicationService::class.java))
        val partRepo = ParticipationRepositoryImpl(
            service = retrofit.create(ParticipationService::class.java),
            convocatoriaService = retrofit.create(ConvocatoriaService::class.java)
        )
        val gamRepo = GamificationRepositoryImpl(retrofit.create(GamificationService::class.java))

        assertEquals(1, convRepo.getConvocatoriasByOrganization(2L).getOrThrow().size)
        val updated = convRepo.updateConvocatoria(
            id = 42,
            title = "Org Project Updated",
            description = "New",
            causeType = "Environment",
            totalVacancies = 20,
            district = "Miraflores",
            addressLine = "Av 1",
            startDate = "2026-12-10",
            startTime = "09:00",
            endTime = "13:00",
            latitude = null,
            longitude = null
        ).getOrThrow()
        assertEquals("Org Project Updated", updated.title)
        assertEquals(EstadoConvocatoria.CERRADA, convRepo.closeConvocatoria(42).getOrThrow().status)

        val applicants = appRepo.getApplicantsByConvocatoria(42L).getOrThrow()
        assertEquals(1, applicants.size)
        assertEquals("Quiero apoyar", applicants.first().motivationMessage)
        assertEquals("ACEPTADA", appRepo.acceptApplication(77L).getOrThrow().status.name)

        val act = partRepo.getOrCreateActividadByConvocatoria(42L, "Org Project Updated", "2026-12-10").getOrThrow()
        assertEquals(12L, act.id)

        val cert = gamRepo.issueCertificate(9L, 42L, 4).getOrThrow()
        assertEquals("abc123", cert.verificationHash)
    }
}
