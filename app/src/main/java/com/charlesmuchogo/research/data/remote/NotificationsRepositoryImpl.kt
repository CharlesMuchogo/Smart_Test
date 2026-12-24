package com.charlesmuchogo.research.data.remote

import com.charlesmuchogo.research.data.network.ApiHelper
import com.charlesmuchogo.research.data.network.Http
import com.charlesmuchogo.research.domain.dto.ErrorDTO
import com.charlesmuchogo.research.domain.dto.notifications.NotificationsResponse
import com.charlesmuchogo.research.domain.dto.notifications.UnreadCountResponse
import com.charlesmuchogo.research.domain.models.AppNotification
import com.charlesmuchogo.research.presentation.utils.ResultStatus
import com.charlesmuchogo.research.presentation.utils.Results
import com.charlesmuchogo.research.presentation.utils.decodeExceptionMessage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationsRepositoryImpl(
    private val http: Http,
    private val apiHelper: ApiHelper,
) : NotificationsRepository {

    private val _unreadCount = MutableStateFlow(0)
    override val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    override suspend fun getNotifications(type: String?): Results<List<AppNotification>> {
        val result = request<NotificationsResponse> {
            get("/api/mobile/notifications") {
                type?.let { parameter("type", it) }
            }
        }
        val data = result.data
        return if (result.status == ResultStatus.SUCCESS && data != null) {
            _unreadCount.value = data.unread
            Results(ResultStatus.SUCCESS, data.notifications.orEmpty(), null)
        } else {
            Results(ResultStatus.ERROR, null, result.message ?: DEFAULT_ERROR)
        }
    }

    override suspend fun refreshUnreadCount() {
        request<UnreadCountResponse> { get("/api/mobile/notifications/unread-count") }
            .data?.let { _unreadCount.value = it.unread }
    }

    override suspend fun markRead(id: Long) {
        request<UnreadCountResponse> { post("/api/mobile/notifications/$id/read") }
            .data?.let { _unreadCount.value = it.unread }
    }

    override suspend fun markAllRead(): Results<Unit> {
        val result = request<UnreadCountResponse> { post("/api/mobile/notifications/read") }
        return if (result.status == ResultStatus.SUCCESS) {
            _unreadCount.value = 0
            Results(ResultStatus.SUCCESS, Unit, null)
        } else {
            Results(ResultStatus.ERROR, null, result.message ?: DEFAULT_ERROR)
        }
    }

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

    private companion object {
        const val DEFAULT_ERROR = "Something went wrong. Try again"
    }
}
