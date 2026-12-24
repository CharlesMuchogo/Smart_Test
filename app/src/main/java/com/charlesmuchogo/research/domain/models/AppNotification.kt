package com.charlesmuchogo.research.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class AppNotification(
    val id: Long,
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val link: String = "",
    val count: Int = 1,
    val readAt: String? = null,
    val createdAt: String = "",
) {
    val isRead: Boolean get() = readAt != null

    companion object {
        const val TYPE_RESULT = "result"
        const val TYPE_MESSAGE = "message"
        const val TYPE_FACT = "fact"
    }
}
