package com.charlesmuchogo.research.data.remote

import com.charlesmuchogo.research.domain.models.FactOfTheDay
import com.charlesmuchogo.research.presentation.utils.Results

interface FactsRepository {
    suspend fun getFact(id: String): Results<FactOfTheDay>

    suspend fun getFacts(limit: Int = 20): Results<List<FactOfTheDay>>
}
