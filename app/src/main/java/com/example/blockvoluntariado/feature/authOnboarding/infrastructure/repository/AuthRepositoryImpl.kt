package com.example.blockvoluntariado.feature.authOnboarding.infrastructure.repository

import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.authOnboarding.domain.model.AuthSession
import com.example.blockvoluntariado.feature.authOnboarding.domain.model.User
import com.example.blockvoluntariado.feature.authOnboarding.domain.repository.AuthRepository
import com.example.blockvoluntariado.feature.authOnboarding.infrastructure.remote.AuthService
import com.example.blockvoluntariado.feature.authOnboarding.infrastructure.remote.dto.PasswordRecoveryRequestDto
import com.example.blockvoluntariado.feature.authOnboarding.infrastructure.remote.dto.SignInRequestDto
import com.example.blockvoluntariado.feature.authOnboarding.infrastructure.remote.dto.SignUpRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authService: AuthService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<User> {
        return try {
            val response = authService.login(SignInRequestDto(username, password))
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val roles = dto.roles ?: listOf("ROLE_STUDENT")
                val primaryRole = roles.firstOrNull() ?: "ROLE_STUDENT"
                val resolvedVolunteerId = if (primaryRole == "ROLE_STUDENT") dto.volunteerId ?: dto.id else null
                tokenManager.saveSession(
                    token = dto.token,
                    userId = dto.id,
                    username = dto.username,
                    role = primaryRole,
                    volunteerId = resolvedVolunteerId
                )
                Result.success(User(dto.id, dto.username, dto.token, roles))
            } else {
                Result.failure(Exception("Authentication failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerStudent(email: String, password: String): Result<User> {
        return try {
            val response = authService.registerStudent(SignUpRequestDto(email, password))
            if (response.isSuccessful && response.body() != null) {
                login(email, password)
            } else {
                Result.failure(Exception("Student registration failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerOrganization(email: String, password: String): Result<User> {
        return try {
            val response = authService.registerOrganization(SignUpRequestDto(email, password))
            if (response.isSuccessful && response.body() != null) {
                login(email, password)
            } else {
                Result.failure(Exception("Organization registration failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recoverPassword(email: String): Result<String> {
        return try {
            val response = authService.passwordRecovery(PasswordRecoveryRequestDto(email))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception("Password recovery failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getSessionFlow(): Flow<AuthSession> {
        return combine(
            tokenManager.tokenFlow,
            tokenManager.userIdFlow,
            tokenManager.usernameFlow,
            tokenManager.roleFlow,
            tokenManager.volunteerIdFlow
        ) { token, userId, username, role, volunteerId ->
            AuthSession(
                token = token,
                userId = userId,
                username = username,
                role = role,
                volunteerId = volunteerId
            )
        }
    }

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}
