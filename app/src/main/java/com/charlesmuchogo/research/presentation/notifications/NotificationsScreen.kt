package com.charlesmuchogo.research.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.charlesmuchogo.research.R
import com.charlesmuchogo.research.domain.models.AppNotification
import com.charlesmuchogo.research.navController
import com.charlesmuchogo.research.navigation.DeepLink
import com.charlesmuchogo.research.navigation.DeepLinks
import com.charlesmuchogo.research.navigation.FactOfTheDayPage
import com.charlesmuchogo.research.navigation.PendingNavigation
import com.charlesmuchogo.research.presentation.authentication.AuthControllerScreen
import com.charlesmuchogo.research.presentation.common.AppErrorScreen
import com.charlesmuchogo.research.presentation.common.NotificationListLoading
import com.charlesmuchogo.research.presentation.utils.ResultStatus
import com.charlesmuchogo.research.ui.theme.extendedColors
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsRoot() {
    AuthControllerScreen(
        authRequired = true,
        showTopBar = true,
        screen = { NotificationsScreen() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen() {
    val viewModel = hiltViewModel<NotificationsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var refreshing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.status) { if (state.status != ResultStatus.LOADING) refreshing = false }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = stringResource(R.string.back))
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.notifications),
                        fontWeight = FontWeight.ExtraBold,
                    )
                },
                actions = {
                    if (state.unread > 0) {
                        TextButton(onClick = viewModel::markAllRead) {
                            Text(stringResource(R.string.mark_all_read), fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            FilterRow(selected = state.filter, onSelect = viewModel::selectFilter)

            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    refreshing = true
                    viewModel.load(showLoading = false)
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.status == ResultStatus.ERROR -> AppErrorScreen(
                        errorDescription = state.error,
                        onRetry = { viewModel.load(showLoading = true) },
                    )

                    state.notifications.isEmpty() && state.status != ResultStatus.SUCCESS -> NotificationsLoading()

                    state.notifications.isEmpty() -> NotificationsEmpty()

                    else -> NotificationsList(
                        notifications = state.notifications,
                        onOpen = { notification ->
                            viewModel.open(notification)
                            openNotification(notification)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterRow(selected: NotificationFilter, onSelect: (NotificationFilter) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NotificationFilter.entries.forEach { filter ->
            val label = when (filter) {
                NotificationFilter.ALL -> stringResource(R.string.notifications_all)
                NotificationFilter.RESULTS -> stringResource(R.string.notifications_results)
                NotificationFilter.MESSAGES -> stringResource(R.string.notifications_messages)
                NotificationFilter.HEALTH_TIPS -> stringResource(R.string.notifications_health_tips)
            }
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(label, fontWeight = if (filter == selected) FontWeight.SemiBold else FontWeight.Medium) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

private sealed interface NotificationRow {
    data class Header(val label: Int) : NotificationRow
    data class FactHero(val notification: AppNotification) : NotificationRow
    data class Item(val notification: AppNotification) : NotificationRow
}

@Composable
private fun NotificationsList(notifications: List<AppNotification>, onOpen: (AppNotification) -> Unit) {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val rows = remember(notifications, today) { buildRows(notifications, today) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(rows, key = { row ->
            when (row) {
                is NotificationRow.Header -> "header-${row.label}"
                is NotificationRow.FactHero -> "hero-${row.notification.id}"
                is NotificationRow.Item -> "item-${row.notification.id}"
            }
        }) { row ->
            when (row) {
                is NotificationRow.Header -> Text(
                    text = stringResource(row.label).uppercase(Locale.getDefault()),
                    modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                is NotificationRow.FactHero -> FactHeroCard(row.notification, onClick = { onOpen(row.notification) })
                is NotificationRow.Item -> NotificationCard(row.notification, today, onClick = { onOpen(row.notification) })
            }
        }
    }
}

private fun buildRows(notifications: List<AppNotification>, today: LocalDate): List<NotificationRow> {
    val yesterday = today.minus(DatePeriod(days = 1))
    val heroId = notifications.firstOrNull { it.type == AppNotification.TYPE_FACT && localDate(it.createdAt) == today }?.id
    val rows = mutableListOf<NotificationRow>()
    var currentGroup: Int? = null
    notifications.forEach { notification ->
        val date = localDate(notification.createdAt)
        val group = when (date) {
            today -> R.string.today
            yesterday -> R.string.yesterday
            else -> R.string.earlier
        }
        if (group != currentGroup) {
            rows += NotificationRow.Header(group)
            currentGroup = group
        }
        rows += if (notification.id == heroId) NotificationRow.FactHero(notification) else NotificationRow.Item(notification)
    }
    return rows
}

@Composable
private fun FactHeroCard(notification: AppNotification, onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val hero = if (dark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
    val onHero = if (dark) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(hero)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(156.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .border(2.dp, onHero.copy(alpha = 0.14f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(92.dp)
                .align(Alignment.TopEnd)
                .offset(x = 18.dp, y = (-18).dp)
                .clip(CircleShape)
                .background(onHero.copy(alpha = 0.12f)),
        )
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(onHero.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = onHero, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = stringResource(R.string.fact_of_the_day).uppercase(Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = onHero,
                )
                Text(
                    text = formatTime(notification.createdAt, "HH:mm"),
                    style = MaterialTheme.typography.labelMedium,
                    color = onHero.copy(alpha = 0.85f),
                )
            }
            Column(modifier = Modifier.widthIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = onHero,
                )
                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = onHero.copy(alpha = 0.92f),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.read_more), fontWeight = FontWeight.SemiBold, color = onHero)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = onHero, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: AppNotification, today: LocalDate, onClick: () -> Unit) {
    val style = notificationStyle(notification.type)
    val unread = !notification.isRead
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (unread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(style.container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(style.icon, contentDescription = null, tint = style.content, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = notification.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = relativeTime(notification.createdAt, today),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val body = if (notification.type == AppNotification.TYPE_FACT) stringResource(R.string.fact_of_the_day) else notification.body
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (unread) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

private data class NotificationStyle(val icon: ImageVector, val container: Color, val content: Color)

@Composable
private fun notificationStyle(type: String): NotificationStyle = when (type) {
    AppNotification.TYPE_RESULT -> NotificationStyle(
        Icons.AutoMirrored.Outlined.Assignment,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.onPrimaryContainer,
    )

    AppNotification.TYPE_MESSAGE -> NotificationStyle(
        Icons.AutoMirrored.Outlined.Chat,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.onTertiaryContainer,
    )

    AppNotification.TYPE_FACT -> NotificationStyle(
        Icons.Outlined.Lightbulb,
        MaterialTheme.extendedColors.amberContainer,
        MaterialTheme.extendedColors.onAmberContainer,
    )

    else -> NotificationStyle(
        Icons.Outlined.NotificationsNone,
        MaterialTheme.colorScheme.surfaceVariant,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun NotificationsLoading() {
    NotificationListLoading(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
}

@Composable
private fun NotificationsEmpty() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.NotificationsNone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Text(
            text = stringResource(R.string.notifications_empty_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.notifications_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Button(onClick = { navController.navigate(FactOfTheDayPage("latest")) }, shape = CircleShape) {
            Text(stringResource(R.string.read_todays_fact), fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun openNotification(notification: AppNotification) {
    val link = runCatching { DeepLinks.parse(notification.link.toUri()) }.getOrNull() ?: return
    when (link) {
        is DeepLink.Screen -> navController.navigate(link.route) { launchSingleTop = true }
        is DeepLink.Tab -> {
            navController.popBackStack()
            PendingNavigation.open(link)
        }
    }
}

private fun localDate(createdAt: String): LocalDate? =
    runCatching { Instant.parse(createdAt).toLocalDateTime(TimeZone.currentSystemDefault()).date }.getOrNull()

private fun formatTime(createdAt: String, pattern: String): String =
    runCatching {
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(Instant.parse(createdAt).toEpochMilliseconds()))
    }.getOrDefault("")

private fun relativeTime(createdAt: String, today: LocalDate): String {
    val instant = runCatching { Instant.parse(createdAt) }.getOrNull() ?: return ""
    val minutes = (Clock.System.now() - instant).inWholeMinutes
    return when {
        minutes < 1 -> "now"
        minutes < 60 -> "${minutes}m"
        localDate(createdAt) == today -> "${minutes / 60}h"
        else -> {
            val date = localDate(createdAt)
            if (date != null && date.year == today.year) formatTime(createdAt, "d MMM") else formatTime(createdAt, "d MMM yyyy")
        }
    }
}
