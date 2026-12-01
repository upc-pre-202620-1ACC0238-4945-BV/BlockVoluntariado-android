package com.example.blockvoluntariado.core.Di

import com.example.blockvoluntariado.feature.authOnboarding.domain.repository.AuthRepository
import com.example.blockvoluntariado.feature.authOnboarding.infrastructure.repository.AuthRepositoryImpl
import com.example.blockvoluntariado.feature.discoveryVolunteering.domain.ConvocatoriasRepository
import com.example.blockvoluntariado.feature.discoveryVolunteering.infrastructure.Repositories.ConvocatoriaRepositoryImpl
import com.example.blockvoluntariado.feature.volunteerProfile.domain.VolunteerRepository
import com.example.blockvoluntariado.feature.volunteerProfile.infrastructure.Repositories.VolunteerRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun provideApplicationRepository(
        impl: com.example.blockvoluntariado.feature.application.infrastructure.repository.ApplicationRepositoryImpl
    ): com.example.blockvoluntariado.feature.application.domain.repository.ApplicationRepository

    @Binds
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    fun provideConvocatoriaRepository(impl: ConvocatoriaRepositoryImpl): ConvocatoriasRepository

    @Binds
    fun provideParticipationRepository(
        impl: com.example.blockvoluntariado.feature.participationTracking.infrastructure.repository.ParticipationRepositoryImpl
    ): com.example.blockvoluntariado.feature.participationTracking.domain.repository.ParticipationRepository

    @Binds
    fun provideGamificationRepository(
        impl: com.example.blockvoluntariado.feature.gamificationFeedback.infrastructure.repository.GamificationRepositoryImpl
    ): com.example.blockvoluntariado.feature.gamificationFeedback.domain.repository.GamificationRepository

    @Binds
    fun provideNotificationRepository(
        impl: com.example.blockvoluntariado.feature.notifications.infrastructure.repository.NotificationRepositoryImpl
    ): com.example.blockvoluntariado.feature.notifications.domain.repository.NotificationRepository

    @Binds
    fun provideVolunteerRepository(impl: VolunteerRepositoryImpl): VolunteerRepository
}
