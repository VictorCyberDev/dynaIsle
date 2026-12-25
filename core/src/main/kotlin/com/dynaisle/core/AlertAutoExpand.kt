package com.dynaisle.core

/**
 * Pure state machine for design-benchmark.md's "alerting update auto-expands then auto-collapses"
 * Live Activities pattern (directive §3.1/§7.2 Phase 4). Deliberately kept Android/Compose-free
 * and clock-injectable so the actual timing logic is unit-testable here, rather than only living
 * inside a Composable where it can't be — the overlay layer (IslandOverlayContent) only asks
 * [isAutoExpanded] on a timer tick; it owns no timing logic of its own.
 *
 * "New alert" is defined as: the id of the currently-visible activity changed since the last call
 * to [onVisibleActivityChanged]. An update-in-place to the *same* id (e.g. a media position tick)
 * is not a new alert and must not re-trigger auto-expand — only a genuinely new id does.
 */
class AlertAutoExpand(
    private val clock: () -> Long = System::currentTimeMillis,
    private val autoCollapseAfterMillis: Long = DEFAULT_AUTO_COLLAPSE_MILLIS,
) {
    private var lastSeenId: String? = null
    private var expandedUntilMillis: Long = Long.MIN_VALUE
    private var hasSeenFirstActivity = false

    /** Call whenever the coordinator's visible-activity id changes (including null). */
    fun onVisibleActivityChanged(newId: String?) {
        val isNewAlert = newId != null && newId != lastSeenId && hasSeenFirstActivity
        // The very first activity ever observed also counts as "new" — there's nothing to
        // compare it against, but it's still an alert the user hasn't seen yet.
        val isFirstEverActivity = newId != null && !hasSeenFirstActivity
        if (isNewAlert || isFirstEverActivity) {
            expandedUntilMillis = clock() + autoCollapseAfterMillis
        }
        lastSeenId = newId
        hasSeenFirstActivity = true
    }

    /** True while an auto-expand window from the most recent new alert is still open. */
    fun isAutoExpanded(): Boolean = clock() < expandedUntilMillis

    companion object {
        const val DEFAULT_AUTO_COLLAPSE_MILLIS = 3_000L
    }
}
