package com.example.blockvoluntariado.feature.notifications.infrastructure.repository

import com.example.blockvoluntariado.feature.notifications.domain.model.AppNotification
import com.example.blockvoluntariado.feature.notifications.domain.model.NotificationPreference
import com.example.blockvoluntariado.feature.notifications.domain.repository.NotificationRepository
import com.example.blockvoluntariado.feature.notifications.infrastructure.remote.NotificationService
import com.example.blockvoluntariado.feature.notifications.infrastructure.remote.dto.NotificationPreferencesDto
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val service: NotificationService
) : NotificationRepository {

    override suspend fun getUserNotifications(userId: Long): Result<List<AppNotification>> {
        return try {
            val dtoList = service.getUserNotifications(userId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsRead(notificationId: Long): Result<AppNotification> {
        return try {
            val dto = service.markNotificationAsRead(notificationId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(userId: Long): Result<List<AppNotification>> {
        return try {
            val dtoList = service.markAllAsRead(userId)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPreferences(userId: Long): Result<NotificationPreference> {
        return try {
            val dto = service.getPreferences(userId)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePreferences(
        userId: Long,
        emailEnabled: Boolean,
        pushEnabled: Boolean,
        causeAlerts: Boolean
    ): Result<NotificationPreference> {
        val dto = NotificationPreferencesDto(
            userId = userId,
            emailEnabled = emailEnabled,
            pushEnabled = pushEnabled,
            causeAlerts = causeAlerts
        )
        return try {
            val updatedDto = service.updatePreferences(userId, dto)
            Result.success(updatedDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
