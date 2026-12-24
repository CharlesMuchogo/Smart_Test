package com.charlesmuchogo.research.data.remote

import com.charlesmuchogo.research.domain.models.AppNotification
import com.charlesmuchogo.research.presentation.utils.Results
import kotlinx.coroutines.flow.StateFlow

interface NotificationsRepository {
    val unreadCount: StateFlow<Int>

    suspend fun getNotifications(type: String? = null): Results<List<AppNotification>>

    suspend fun refreshUnreadCount()

    suspend fun markRead(id: Long)

    suspend fun markAllRead(): Results<Unit>
}
