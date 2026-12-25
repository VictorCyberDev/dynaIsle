package com.dynaisle.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The single source of truth for which [IslandActivity] instances exist and which one is
 * currently shown (directive §8.2). Platform adapters (notification listener, media-session
 * observer, battery receiver, timer engine) call [submit]/[retract] and never touch the
 * overlay window themselves; the overlay renderer only ever reads [visibleActivity].
 *
 * This is plain, framework-free Kotlin on purpose: it has no Android dependency, so it is
 * directly unit-testable (see app/src/test) without an emulator or Robolectric. The overlay
 * service wraps this with the actual WindowManager/foreground-service plumbing in Phase 4.
 */
class ActivityCoordinator(private val clock: () -> Long = System::currentTimeMillis) {

    private val activities = linkedMapOf<String, IslandActivity>()

    private val _visibleActivity = MutableStateFlow<IslandActivity?>(null)
    val visibleActivity: StateFlow<IslandActivity?> = _visibleActivity.asStateFlow()

    /** All currently-held activities, highest priority first. Added for the Minimal-state
     *  renderer (design-benchmark.md's "Minimal solves the multi-activity problem" pattern,
     *  directive §3.1/§7.2 Phase 4): [visibleActivity] alone can't tell the renderer whether
     *  there's anything to demote-rather-than-hide, so it needs the full list, not just the top
     *  one. Still a single source of truth — this is a read of the same internal state, not a
     *  second one. */
    private val _activeActivities = MutableStateFlow<List<IslandActivity>>(emptyList())
    val activeActivities: StateFlow<List<IslandActivity>> = _activeActivities.asStateFlow()

    /** Submits a new activity, or updates an existing one if [IslandActivity.id] matches. */
    @Synchronized
    fun submit(activity: IslandActivity) {
        pruneExpired()
        activities[activity.id] = activity
        recomputeVisible()
    }

    /** Removes an activity by id (e.g. notification dismissed, media session ended). */
    @Synchronized
    fun retract(id: String) {
        activities.remove(id)
        recomputeVisible()
    }

    /** Call periodically (or on wake) so time-based expiry doesn't require a running timer loop. */
    @Synchronized
    fun pruneExpired() {
        val now = clock()
        val expired = activities.values.filter { it.expiresAtMillis != null && it.expiresAtMillis!! <= now }
        expired.forEach { activities.remove(it.id) }
        if (expired.isNotEmpty()) recomputeVisible()
    }

    private fun recomputeVisible() {
        val sorted = activities.values.sortedByDescending { it.priority }
        _visibleActivity.value = sorted.firstOrNull()
        _activeActivities.value = sorted
    }
}
