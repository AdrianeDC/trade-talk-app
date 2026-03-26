package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Notification
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {

    private val repository = AppRepository()

    val notifications = MutableLiveData<List<Notification>>()
    val unreadCount   = MutableLiveData<Int>()
    val isLoading     = MutableLiveData<Boolean>()

    fun loadNotifications(userId: Int) {
        if (userId == 0) return
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getNotifications(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    notifications.value = response.body()?.notifications ?: emptyList()
                    unreadCount.value   = response.body()?.unread_count ?: 0
                } else {
                    notifications.value = emptyList()
                    unreadCount.value   = 0
                }
            } catch (e: Exception) {
                notifications.value = emptyList()
                unreadCount.value   = 0
            } finally {
                isLoading.value = false
            }
        }
    }

    fun markAllRead(userId: Int) {
        viewModelScope.launch {
            try {
                repository.markNotificationsRead(userId)
                unreadCount.value    = 0
                notifications.value  = notifications.value?.map { it.copy(is_read = true) }
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    fun markOneRead(userId: Int, notificationId: Int) {
        viewModelScope.launch {
            try {
                repository.markNotificationsRead(userId, notificationId)
                val current = unreadCount.value ?: 0
                if (current > 0) unreadCount.value = current - 1
                notifications.value = notifications.value?.map {
                    if (it.notification_id == notificationId) it.copy(is_read = true) else it
                }
            } catch (e: Exception) {
                // fail silently
            }
        }
    }
}