package com.example.blockvoluntariado.core.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [
        ConvocatoriaEntity::class,
        FavoriteConvocatoriaEntity::class,
        VolunteerProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun convocatoriaDao(): ConvocatoriaDao
    abstract fun favoriteConvocatoriaDao(): FavoriteConvocatoriaDao
    abstract fun volunteerProfileDao(): VolunteerProfileDao
}
