package com.dynaisle.core

/**
 * Typed representation of a single ongoing "activity" the island can present
 * (directive §8.2: platform adapters submit typed events to the coordinator —
 * they never touch the overlay directly).
 *
 * Deliberately a sealed hierarchy, not a generic bag of strings/ints: every
 * activity source (notification, media, charging, timer — calls/navigation
 * deferred per docs/product/positioning-and-differentiation.md) gets its own
 * payload shape, so the coordinator and renderer can exhaustively `when` over
 * them and the compiler catches a missing case when a new source is added.
 */
sealed class IslandActivity {
    /** Stable identity for de-duplication/update-in-place, independent of [priority]. */
    abstract val id: String

    /** Higher wins when multiple activities are eligible to be shown at once (§3.1). */
    abstract val priority: Int

    /** When this activity should be dropped if nothing refreshes it (null = no auto-expiry). */
    abstract val expiresAtMillis: Long?

    data class Notification(
        override val id: String,
        val packageName: String,
        val title: String,
        val text: String,
        val hasReplyAction: Boolean,
        override val expiresAtMillis: Long?,
    ) : IslandActivity() {
        override val priority: Int = PRIORITY_NOTIFICATION
    }

    data class Media(
        override val id: String,
        val packageName: String,
        val trackTitle: String,
        val artist: String,
        val isPlaying: Boolean,
        val positionMillis: Long,
        val durationMillis: Long?,
    ) : IslandActivity() {
        override val priority: Int = PRIORITY_MEDIA
        override val expiresAtMillis: Long? = null // lives as long as the media session does
    }

    data class Charging(
        override val id: String,
        val batteryPercent: Int,
        val isCharging: Boolean,
        val isFull: Boolean,
    ) : IslandActivity() {
        override val priority: Int = PRIORITY_CHARGING
        override val expiresAtMillis: Long? = null
    }

    data class Timer(
        override val id: String,
        val label: String,
        val endsAtMillis: Long,
        val isPaused: Boolean,
    ) : IslandActivity() {
        override val priority: Int = PRIORITY_TIMER
        override val expiresAtMillis: Long? = null // coordinator clears it on completion, not by expiry
    }

    companion object {
        // Ordering is a first engineering pass, not yet validated against directive §3.1's
        // "investigate how multiple ongoing activities should be prioritised" — revisit
        // once product-requirements.md (Phase 1, not yet written) sets real priority rules.
        const val PRIORITY_NOTIFICATION = 10
        const val PRIORITY_TIMER = 20
        const val PRIORITY_CHARGING = 30
        const val PRIORITY_MEDIA = 40
    }
}
