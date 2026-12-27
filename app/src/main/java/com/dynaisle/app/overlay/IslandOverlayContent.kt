package com.dynaisle.app.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.AlertAutoExpand
import com.dynaisle.core.IslandActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Directive §3.1/§7.2 Compact/Minimal/Expanded rendering.
 *
 * Interaction model (a documented design choice, not a literal copy of Apple's — flagged here
 * rather than silently assumed):
 *  - Tap on Compact/Minimal opens the host app/notification ([ActivityActions.open]) — real
 *    tap-through, not a toggle.
 *  - Long-press on Compact/Minimal manually expands — a stand-in for however a future gesture
 *    spec wants this triggered, since nothing requires Expanded be reachable only via an alert.
 *  - An alerting update (a new activity id — design-benchmark.md's pattern) auto-expands via
 *    [AlertAutoExpand] and auto-collapses after its window closes, overriding any stale manual
 *    state from a previous activity.
 *  - Tap on Expanded's background (not on one of its action buttons) collapses back to Compact.
 *  - Expanded carries real controls per directive §7.2 Phase 4: Open, Play/Pause (Media only),
 *    Dismiss (Notification/Timer; Media/Charging have no dismiss concept).
 *
 * Still a known simplification: Minimal here is a secondary-count badge next to Compact, not a
 * second activity rendered on the opposite side of the cutout — true dual-side positioning would
 * need two independent WindowManager views and isn't attempted without a device to verify it
 * against real cutout geometry (see docs/DECISIONS.md).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IslandOverlayContent(
    coordinator: ActivityCoordinator,
    activityActions: ActivityActions = ActivityActions.NONE,
    // Phase 6 "Studio customisation" (directive §16/§7.2). Defaults match the app's pre-Phase-6
    // hardcoded values exactly, so a caller that doesn't pass these (e.g. an existing test) sees
    // no behaviour change.
    cornerRadiusDp: Int = 50,
    accentColor: Color = Color.Black,
    // Directive §15/NFR-4 reduced-motion accessibility behaviour — previously a named gap
    // (RISKS_AND_BLOCKERS.md R-3 territory; this specific one was tracked in product-requirements
    // as NFR-4, not the gesture risk). When true, Compact<->Expanded switches instantly instead of
    // animating, for users who've asked the system (or this app) to minimise motion.
    reduceMotion: Boolean = false,
) {
    val activity by coordinator.visibleActivity.collectAsState()
    val activeActivities by coordinator.activeActivities.collectAsState()

    val autoExpand = remember { AlertAutoExpand() }
    var autoExpandedNow by remember { mutableStateOf(false) }
    var manualOverride by remember { mutableStateOf<Boolean?>(null) }

    val current = activity ?: run {
        manualOverride = null
        return
    }

    LaunchedEffect(current.id) {
        autoExpand.onVisibleActivityChanged(current.id)
        // A new alert always starts from the fresh auto-expand state, not whatever the user left
        // the previous activity's expand state at.
        manualOverride = null
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            autoExpandedNow = autoExpand.isAutoExpanded()
            delay(200L)
        }
    }

    val expanded = manualOverride ?: autoExpandedNow
    val secondaryCount = (activeActivities.size - 1).coerceAtLeast(0)

    val expandedCornerRadiusDp = (cornerRadiusDp * 0.56f).let { if (it < 8f) 8f else it }

    AnimatedContent(
        targetState = expanded,
        label = "island_state",
        transitionSpec = {
            if (reduceMotion) {
                // Directive §15/NFR-4: no animated motion at all, state changes instantly.
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                // Approximates AnimatedContent's own implicit default (fade+scale) explicitly,
                // since specifying transitionSpec at all means this branch must supply one.
                (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith
                    (fadeOut() + scaleOut(targetScale = 0.92f))
            }
        },
    ) { isExpanded ->
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .background(
                    accentColor,
                    RoundedCornerShape(if (isExpanded) expandedCornerRadiusDp.dp else cornerRadiusDp.dp),
                )
                .combinedClickable(
                    onClick = {
                        if (isExpanded) manualOverride = false else activityActions.open(current)
                    },
                    onLongClick = { if (!isExpanded) manualOverride = true },
                )
                .widthIn(min = 64.dp)
                .padding(
                    horizontal = if (isExpanded) 20.dp else 16.dp,
                    vertical = if (isExpanded) 16.dp else 8.dp,
                ),
        ) {
            // Directive §17 design-quality gate includes contrast; with the background now a
            // user-chosen colour (previously always Color.Black), hardcoded white text would be
            // unreadable against a light accent. A plain luminance check against black/white is a
            // simple, dependency-free stand-in for full WCAG contrast-ratio math.
            val contentColor = if (accentColor.luminance() > 0.5f) Color.Black else Color.White
            if (isExpanded) {
                ExpandedContent(
                    current,
                    activityActions,
                    contentColor = contentColor,
                    onCollapse = { manualOverride = false },
                )
            } else {
                CompactContent(current, secondaryCount, contentColor = contentColor)
            }
        }
    }
}

@Composable
private fun CompactContent(activity: IslandActivity, secondaryCount: Int, contentColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = compactLabel(activity), color = contentColor, style = MaterialTheme.typography.labelMedium)
        // Minimal-state stand-in (see file doc): a small "+N" badge rather than a second
        // side-by-side activity render.
        if (secondaryCount > 0) {
            Text(
                text = "+$secondaryCount",
                color = contentColor.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun ExpandedContent(
    activity: IslandActivity,
    actions: ActivityActions,
    contentColor: Color,
    onCollapse: () -> Unit,
) {
    Column {
        Text(text = expandedTitle(activity), color = contentColor, style = MaterialTheme.typography.titleMedium)
        Text(
            text = expandedDetail(activity),
            color = contentColor.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (hasOpenTarget(activity)) {
                TextButton(onClick = { actions.open(activity) }) { Text(text = "Open") }
            }
            if (activity is IslandActivity.Media) {
                TextButton(onClick = { actions.togglePlayPause(activity) }) {
                    Text(text = if (activity.isPlaying) "Pause" else "Play")
                }
            }
            if (hasAnswerAction(activity)) {
                TextButton(onClick = { actions.answerCall(activity) }) { Text(text = "Answer") }
            }
            if (hasDismissAction(activity)) {
                TextButton(onClick = { actions.dismiss(activity); onCollapse() }) {
                    Text(text = dismissLabel(activity))
                }
            }
        }
    }
}

private fun hasOpenTarget(activity: IslandActivity): Boolean = when (activity) {
    is IslandActivity.Notification, is IslandActivity.Media, is IslandActivity.Navigation -> true
    is IslandActivity.Charging, is IslandActivity.Timer, is IslandActivity.Call -> false
}

private fun hasAnswerAction(activity: IslandActivity): Boolean =
    activity is IslandActivity.Call && !activity.isOngoing && activity.hasAnswerAction

private fun hasDismissAction(activity: IslandActivity): Boolean = when (activity) {
    is IslandActivity.Notification, is IslandActivity.Timer -> true
    is IslandActivity.Call -> activity.hasDeclineOrHangUpAction
    is IslandActivity.Media, is IslandActivity.Charging, is IslandActivity.Navigation -> false
}

/** "Decline"/"Hang up" read more naturally than a generic "Dismiss" for a Call. */
private fun dismissLabel(activity: IslandActivity): String =
    if (activity is IslandActivity.Call) {
        if (activity.isOngoing) "Hang up" else "Decline"
    } else {
        "Dismiss"
    }

private fun compactLabel(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.title
    is IslandActivity.Media -> activity.trackTitle
    is IslandActivity.Charging -> "${activity.batteryPercent}%"
    is IslandActivity.Timer -> activity.label
    is IslandActivity.Call -> activity.callerName
    is IslandActivity.Navigation -> activity.instruction
}

private fun expandedTitle(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.title
    is IslandActivity.Media -> activity.trackTitle
    is IslandActivity.Charging -> if (activity.isFull) "Fully charged" else "Charging"
    is IslandActivity.Timer -> activity.label
    is IslandActivity.Call -> activity.callerName
    is IslandActivity.Navigation -> activity.instruction
}

private fun expandedDetail(activity: IslandActivity): String = when (activity) {
    is IslandActivity.Notification -> activity.text
    is IslandActivity.Media -> activity.artist
    is IslandActivity.Charging -> "${activity.batteryPercent}%"
    is IslandActivity.Timer -> if (activity.isPaused) "Paused" else "Running"
    is IslandActivity.Call -> when {
        activity.isOngoing -> if (activity.isVideo) "Video call in progress" else "Call in progress"
        activity.isVideo -> "Incoming video call"
        else -> "Incoming call"
    }
    is IslandActivity.Navigation -> activity.detail
}
