package com.dynaisle.app.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.IslandActivity

/**
 * Directive §3.1/§7.2 Compact/Expanded rendering, applying design-benchmark.md's "no interactive
 * controls outside Expanded" rule (PR-3) — note there genuinely are no buttons here at all yet,
 * in either state; tap only toggles compact/expanded.
 *
 * Known, deliberate simplifications vs. the full design (tracked in IMPLEMENTATION_TRACKER.md,
 * not silently diverged from):
 *  - No Minimal state yet — only Compact and Expanded. Minimal only matters once 2+ activities
 *    can be visible candidates at once, which needs its own design pass before implementing.
 *  - No auto-expand-on-alert / auto-collapse (design-benchmark.md's transition pattern) — tap
 *    toggles manually instead. A real "alerting update" needs a signal IslandActivity doesn't
 *    carry yet (is this update routine or does it deserve interruption?).
 *  - Tap toggles compact/expanded in place, rather than compact/minimal tapping through to the
 *    host app (PR-3's real spec) — opening the host app needs a PendingIntent threaded through
 *    from the originating notification/session, not yet wired into IslandActivity.
 *  - No real controls in Expanded (play/pause, reply, dismiss) — same PendingIntent/
 *    MediaController-action wiring gap.
 */
@Composable
fun IslandOverlayContent(coordinator: ActivityCoordinator) {
    val activity by coordinator.visibleActivity.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    val current = activity ?: run {
        expanded = false
        return
    }

    AnimatedContent(targetState = expanded, label = "island_state") { isExpanded ->
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .background(Color.Black, RoundedCornerShape(if (isExpanded) 28.dp else 50.dp))
                .clickable { expanded = !expanded }
                .widthIn(min = 64.dp)
                .padding(
                    horizontal = if (isExpanded) 20.dp else 16.dp,
                    vertical = if (isExpanded) 16.dp else 8.dp,
                ),
        ) {
            if (isExpanded) {
                ExpandedContent(current)
            } else {
                CompactContent(current)
            }
        }
    }
}

@Composable
private fun CompactContent(activity: IslandActivity) {
    Text(text = compactLabel(activity), color = Color.White, style = MaterialTheme.typography.labelMedium)
}

@Composable
private fun ExpandedContent(activity: IslandActivity) {
    Column {
        Text(text = expandedTitle(activity), color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text(
            text = expandedDetail(activity),
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun compactLabel(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.title
    is IslandActivity.Media -> activity.trackTitle
    is IslandActivity.Charging -> "${activity.batteryPercent}%"
    is IslandActivity.Timer -> activity.label
}

private fun expandedTitle(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.title
    is IslandActivity.Media -> activity.trackTitle
    is IslandActivity.Charging -> if (activity.isFull) "Fully charged" else "Charging"
    is IslandActivity.Timer -> activity.label
}

private fun expandedDetail(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.text
    is IslandActivity.Media -> activity.artist
    is IslandActivity.Charging -> "${activity.batteryPercent}%"
    is IslandActivity.Timer -> if (activity.isPaused) "Paused" else "Running"
}
