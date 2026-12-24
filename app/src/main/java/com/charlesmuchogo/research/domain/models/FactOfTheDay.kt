package com.charlesmuchogo.research.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FactOfTheDay(
    val id: String,
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val details: String = "",
    val tip: String = "",
    @SerialName("created_at")
    val createdAt: String = "",
)
