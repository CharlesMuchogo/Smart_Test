package com.charlesmuchogo.research.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charlesmuchogo.research.data.remote.NotificationsRepository
import com.charlesmuchogo.research.domain.models.AppNotification
import com.charlesmuchogo.research.presentation.utils.ResultStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import javax.inject.Inject

enum class NotificationFilter(val type: String?) {
    ALL(null),
    RESULTS(AppNotification.TYPE_RESULT),
    MESSAGES(AppNotification.TYPE_MESSAGE),
    HEALTH_TIPS(AppNotification.TYPE_FACT),
}

data class NotificationsState(
    val filter: NotificationFilter = NotificationFilter.ALL,
    val notifications: List<AppNotification> = emptyList(),
    val status: ResultStatus = ResultStatus.INITIAL,
    val error: String? = null,
    val unread: Int = 0,
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsState())
    val state: StateFlow<NotificationsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.unreadCount.collect { count -> _state.update { it.copy(unread = count) } }
        }
    }

    fun load(showLoading: Boolean = _state.value.notifications.isEmpty()) {
        viewModelScope.launch {
            if (showLoading) _state.update { it.copy(status = ResultStatus.LOADING) }
            val result = repository.getNotifications(_state.value.filter.type)
            _state.update {
                if (result.status == ResultStatus.SUCCESS) {
                    it.copy(status = ResultStatus.SUCCESS, notifications = result.data.orEmpty(), error = null)
                } else if (it.notifications.isNotEmpty()) {
                    it.copy(status = ResultStatus.SUCCESS)
                } else {
                    it.copy(status = ResultStatus.ERROR, error = result.message)
                }
            }
        }
    }

    fun selectFilter(filter: NotificationFilter) {
        if (filter == _state.value.filter) return
        _state.update { it.copy(filter = filter, notifications = emptyList()) }
        load(showLoading = true)
    }

    fun open(notification: AppNotification) {
        if (notification.isRead) return
        val now = Clock.System.now().toString()
        _state.update { state ->
            state.copy(notifications = state.notifications.map { if (it.id == notification.id) it.copy(readAt = now) else it })
        }
        viewModelScope.launch { repository.markRead(notification.id) }
    }

    fun markAllRead() {
        val now = Clock.System.now().toString()
        _state.update { state ->
            state.copy(notifications = state.notifications.map { if (it.isRead) it else it.copy(readAt = now) })
        }
        viewModelScope.launch { repository.markAllRead() }
    }
}
