package com.charlesmuchogo.research.data.remote

import com.charlesmuchogo.research.data.network.ApiHelper
import com.charlesmuchogo.research.data.network.Http
import com.charlesmuchogo.research.domain.dto.ErrorDTO
import com.charlesmuchogo.research.domain.dto.facts.FactResponse
import com.charlesmuchogo.research.domain.dto.facts.FactsResponse
import com.charlesmuchogo.research.domain.models.FactOfTheDay
import com.charlesmuchogo.research.presentation.utils.ResultStatus
import com.charlesmuchogo.research.presentation.utils.Results
import com.charlesmuchogo.research.presentation.utils.decodeExceptionMessage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodeURLPathPart

class FactsRepositoryImpl(
    private val http: Http,
    private val apiHelper: ApiHelper,
) : FactsRepository {

    override suspend fun getFact(id: String): Results<FactOfTheDay> =
        request<FactResponse> { get("/api/facts/${id.encodeURLPathPart()}") }.map { it.fact }

    override suspend fun getFacts(limit: Int): Results<List<FactOfTheDay>> =
        request<FactsResponse> {
            get("/api/facts") { parameter("limit", limit) }
        }.map { it.facts.orEmpty() }

    private suspend inline fun <reified T : Any> request(crossinline call: suspend HttpClient.() -> HttpResponse): Results<T> {
        return try {
            val response = http.client.call()
            if (response.status != HttpStatusCode.OK) {
                val error = apiHelper.safeApiCall(response.status) { response.body<ErrorDTO>() }
                Results.error(error.data?.message ?: error.message ?: DEFAULT_ERROR)
            } else {
                apiHelper.safeApiCall(response.status) { response.body<T>() }
            }
        } catch (e: Exception) {
            Results.error(decodeExceptionMessage(e))
        }
    }

    private fun <T, R> Results<T>.map(transform: (T) -> R?): Results<R> {
        val value = data
        val mapped = if (status == ResultStatus.SUCCESS && value != null) transform(value) else null
        return if (mapped != null) {
            Results(ResultStatus.SUCCESS, mapped, null)
        } else {
            Results(ResultStatus.ERROR, null, message ?: DEFAULT_ERROR)
        }
    }

    private companion object {
        const val DEFAULT_ERROR = "Something went wrong. Try again"
    }
}
