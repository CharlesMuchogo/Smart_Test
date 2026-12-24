package com.charlesmuchogo.research.domain.dto.notifications

import com.charlesmuchogo.research.domain.models.AppNotification
import kotlinx.serialization.Serializable

@Serializable
data class NotificationsResponse(
    val notifications: List<AppNotification>? = null,
    val unread: Int = 0,
)

@Serializable
data class UnreadCountResponse(
    val unread: Int = 0,
)
