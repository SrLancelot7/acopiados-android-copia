package com.example.acopiados.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.data.network.PublicacionApiService
import com.example.acopiados.data.network.dto.NotificacionDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val api: PublicacionApiService
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<NotificacionDto>>(emptyList())
    val notifications: StateFlow<List<NotificacionDto>> = _notifications.asStateFlow()

    val unreadCount: StateFlow<Int> = _notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    init { load() }

    fun load() {
        viewModelScope.launch {
            try { _notifications.value = api.getNotifications() }
            catch (_: Exception) {}
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            try {
                api.markAsRead(id)
                _notifications.value = _notifications.value.map {
                    if (it.id == id) it.copy(readAt = "read") else it
                }
            } catch (_: Exception) {}
        }
    }
}
