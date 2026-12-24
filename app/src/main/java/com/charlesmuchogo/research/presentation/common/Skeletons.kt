package com.charlesmuchogo.research.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.shimmer

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    )
}

@Composable
private fun SkeletonLine(width: Dp, height: Dp = 12.dp) {
    SkeletonBlock(modifier = Modifier.width(width).height(height), shape = CircleShape)
}

private data class BubbleSpec(val mine: Boolean, val lines: List<Dp>)

private val bubbleSpecs = listOf(
    BubbleSpec(mine = false, lines = listOf(220.dp, 160.dp)),
    BubbleSpec(mine = true, lines = listOf(150.dp)),
    BubbleSpec(mine = false, lines = listOf(240.dp, 210.dp, 120.dp)),
    BubbleSpec(mine = true, lines = listOf(190.dp, 90.dp)),
    BubbleSpec(mine = false, lines = listOf(130.dp)),
    BubbleSpec(mine = true, lines = listOf(210.dp, 170.dp)),
    BubbleSpec(mine = false, lines = listOf(200.dp, 140.dp)),
)

@Composable
fun ChatMessagesLoading(
    modifier: Modifier = Modifier,
    showAvatars: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .shimmer()
            .semantics { contentDescription = "Loading messages" }
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Bottom),
    ) {
        bubbleSpecs.forEach { spec ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (spec.mine) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.Bottom,
            ) {
                if (!spec.mine && showAvatars) {
                    SkeletonBlock(modifier = Modifier.size(32.dp), shape = CircleShape)
                    Spacer(Modifier.width(8.dp))
                }
                val bubbleShape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (spec.mine) 18.dp else 4.dp,
                    bottomEnd = if (spec.mine) 4.dp else 18.dp,
                )
                Column(
                    modifier = Modifier
                        .clip(bubbleShape)
                        .background(
                            if (spec.mine) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = if (spec.mine) Alignment.End else Alignment.Start,
                ) {
                    spec.lines.forEach { SkeletonLine(width = it) }
                }
            }
        }
    }
}

@Composable
fun ConversationListLoading(
    modifier: Modifier = Modifier,
    rows: Int = 4,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shimmer()
            .semantics { contentDescription = "Loading" },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val titleWidths = listOf(140.dp, 180.dp, 120.dp, 160.dp, 150.dp, 130.dp)
        val subtitleWidths = listOf(210.dp, 160.dp, 190.dp, 140.dp, 200.dp, 170.dp)
        repeat(rows) { index ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SkeletonBlock(modifier = Modifier.size(48.dp), shape = CircleShape)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonLine(width = titleWidths[index % titleWidths.size], height = 14.dp)
                    SkeletonLine(width = subtitleWidths[index % subtitleWidths.size])
                }
                SkeletonLine(width = 28.dp, height = 10.dp)
            }
        }
    }
}

@Composable
fun NotificationListLoading(
    modifier: Modifier = Modifier,
    rows: Int = 6,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shimmer()
            .semantics { contentDescription = "Loading notifications" },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SkeletonLine(width = 64.dp, height = 10.dp)
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth().height(150.dp),
            shape = RoundedCornerShape(24.dp),
        )
        val widths = listOf(190.dp, 150.dp, 210.dp, 170.dp, 130.dp)
        repeat(rows - 1) { index ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SkeletonBlock(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonLine(width = widths[index % widths.size], height = 14.dp)
                    SkeletonBlock(modifier = Modifier.fillMaxWidth().height(12.dp), shape = CircleShape)
                    SkeletonLine(width = 120.dp)
                }
            }
        }
    }
}
