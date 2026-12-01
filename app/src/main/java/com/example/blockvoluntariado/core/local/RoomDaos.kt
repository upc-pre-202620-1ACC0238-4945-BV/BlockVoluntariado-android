package com.example.blockvoluntariado.core.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert

@Dao
interface ConvocatoriaDao {
    @Query("SELECT * FROM convocatorias")
    suspend fun fetchAllConvocatorias(): List<ConvocatoriaEntity>

    @Query("SELECT * FROM convocatorias WHERE id = :id")
    suspend fun fetchConvocatoriaById(id: Int): ConvocatoriaEntity?

    @Query("DELETE FROM convocatorias")
    suspend fun clearConvocatorias()

    @Upsert
    suspend fun upsertConvocatorias(entities: List<ConvocatoriaEntity>)

    @Transaction
    suspend fun replaceAllConvocatorias(entities: List<ConvocatoriaEntity>) {
        clearConvocatorias()
        if (entities.isNotEmpty()) {
            upsertConvocatorias(entities)
        }
    }
}

@Dao
interface FavoriteConvocatoriaDao {
    @Query("SELECT convocatoriaId FROM favorite_convocatorias")
    suspend fun fetchFavoriteIds(): List<Int>

    @Upsert
    suspend fun insertFavorite(entity: FavoriteConvocatoriaEntity)

    @Query("DELETE FROM favorite_convocatorias WHERE convocatoriaId = :convocatoriaId")
    suspend fun deleteFavorite(convocatoriaId: Int)
}

@Dao
interface VolunteerProfileDao {
    @Query("SELECT * FROM volunteer_profiles WHERE id = :id")
    suspend fun fetchById(id: Long): VolunteerProfileEntity?

    @Upsert
    suspend fun upsertProfile(entity: VolunteerProfileEntity)
}
