
package com.example.blockvoluntariado.Main.NavigationShared

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blockvoluntariado.core.notifications.LocalNotificationSoundHelper
import com.example.blockvoluntariado.core.storage.TokenManager
import com.example.blockvoluntariado.feature.authOnboarding.domain.usecase.LogoutUseCase
import com.example.blockvoluntariado.feature.notifications.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionActionsViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val notificationRepository: NotificationRepository,
    @ApplicationContext private val appContext: Context,
    private val tokenManager: TokenManager
) : ViewModel() {

    val isOrganization = tokenManager.roleFlow
        .map { it.equals("ROLE_ORGANIZATION", ignoreCase = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val currentUsername = tokenManager.usernameFlow
        .map { it.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val currentVolunteerId = combine(
        tokenManager.volunteerIdFlow,
        tokenManager.userIdFlow
    ) { volunteerId, userId ->

        (volunteerId ?: userId ?: 1L)
            .coerceIn(1L, Int.MAX_VALUE.toLong())
            .toInt()

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        1
    )

    private val _isSigningOut = MutableStateFlow(false)
    val isSigningOut = _isSigningOut.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _unreadNotificationsCount = MutableStateFlow(0)
    val unreadNotificationsCount = _unreadNotificationsCount.asStateFlow()

    init {
        startNotificationPolling()
    }

    private fun startNotificationPolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                refreshNotifications()
                delay(20_000L)
            }
        }
    }

    fun refreshNotifications() {
        viewModelScope.launch(Dispatchers.IO) {
            val userId = tokenManager.userIdFlow.firstOrNull() ?: return@launch
            if (userId <= 0L) return@launch
            notificationRepository.getUserNotifications(userId)
                .onSuccess { list ->
                    _unreadNotificationsCount.value = list.count { !it.isRead }
                    LocalNotificationSoundHelper.notifyNewUnread(appContext, userId, list)
                }
        }
    }

    fun signOut(onComplete: () -> Unit) {

        if (_isSigningOut.value) return

        viewModelScope.launch {

            _isSigningOut.value = true
            _error.value = null

            try {
                logoutUseCase()
                onComplete()
            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                _error.value =
                    "No fue posible cerrar la sesión."
            } finally {
                _isSigningOut.value = false
            }
        }
    }
}
