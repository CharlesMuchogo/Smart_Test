package com.charlesmuchogo.research.domain.dto.facts

import com.charlesmuchogo.research.domain.models.FactOfTheDay
import kotlinx.serialization.Serializable

@Serializable
data class FactResponse(
    val fact: FactOfTheDay? = null,
)

@Serializable
data class FactsResponse(
    val facts: List<FactOfTheDay>? = null,
)
