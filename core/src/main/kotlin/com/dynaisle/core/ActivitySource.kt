package com.dynaisle.core

/**
 * Contract every platform adapter implements (directive §8.4). An ActivitySource observes
 * exactly the platform signal it owns and converts it into [IslandActivity] submissions/
 * retractions on the [ActivityCoordinator] — it never reads [ActivityCoordinator.visibleActivity]
 * and never touches the overlay window itself. See docs/engineering/activity-coordination.md.
 */
interface ActivitySource {
    /** Begin observing and submitting to [coordinator]. Idempotent: calling twice is a no-op. */
    fun start(coordinator: ActivityCoordinator)

    /** Stop observing and release any platform resources (listeners, receivers, timers). */
    fun stop()
}
