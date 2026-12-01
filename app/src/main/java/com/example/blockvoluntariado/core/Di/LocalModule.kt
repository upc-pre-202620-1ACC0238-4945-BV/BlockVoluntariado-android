package com.example.blockvoluntariado.core.Di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.blockvoluntariado.core.local.AppDatabase
import com.example.blockvoluntariado.core.local.ConvocatoriaDao
import com.example.blockvoluntariado.core.local.FavoriteConvocatoriaDao
import com.example.blockvoluntariado.core.local.VolunteerProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder<AppDatabase>(context, "blockvoluntariado-database")
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    @Provides
    @Singleton
    fun provideConvocatoriaDao(database: AppDatabase): ConvocatoriaDao = database.convocatoriaDao()

    @Provides
    @Singleton
    fun provideFavoriteConvocatoriaDao(database: AppDatabase): FavoriteConvocatoriaDao = database.favoriteConvocatoriaDao()

    @Provides
    @Singleton
    fun provideVolunteerProfileDao(database: AppDatabase): VolunteerProfileDao = database.volunteerProfileDao()
}
