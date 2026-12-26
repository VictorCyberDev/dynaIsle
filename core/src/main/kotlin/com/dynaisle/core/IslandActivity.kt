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

    /**
     * Phase 5 / directive §6.3. Deliberately NOT a telephony-API integration (no READ_PHONE_STATE,
     * no InCallService/ConnectionService role) — this is built entirely from the calling app's own
     * [Notification.CATEGORY_CALL] / [Notification.CallStyle] notification, the same
     * NotificationListenerService channel every other source already uses. That keeps the
     * "no Accessibility Service, no extra sensitive permissions" positioning (see
     * docs/product/positioning-and-differentiation.md) true for calls too. [hasAnswerAction] and
     * [hasDeclineOrHangUpAction] are only ever true when the originating notification actually
     * supplied that PendingIntent (directive §6.3/§18: never fabricate an action the source app
     * didn't expose) — a calling app using plain CATEGORY_CALL without CallStyle extras still
     * shows up here, just with no actionable buttons.
     */
    data class Call(
        override val id: String,
        val callerName: String,
        val isVideo: Boolean,
        /** False = ringing/incoming (Answer/Decline); true = already answered (Hang up only). */
        val isOngoing: Boolean,
        val hasAnswerAction: Boolean,
        val hasDeclineOrHangUpAction: Boolean,
    ) : IslandActivity() {
        // Highest of all: directive §3.1 treats a call as the most urgent possible interruption —
        // it should preempt media playback, charging, timers, and ordinary notifications alike.
        override val priority: Int = PRIORITY_CALL
        override val expiresAtMillis: Long? = null // lives exactly as long as the real call notification does
    }

    /**
     * Phase 5 / directive §6.6. Same constraint as [Call]: built only from a navigation app's own
     * ongoing [Notification.CATEGORY_NAVIGATION] notification content (title/text it already
     * chose to show), never a direct per-app integration with Google Maps/Waze/etc — directive
     * §6.6 explicitly forbids claiming "direct integration with every navigation application".
     * [instruction] is deliberately whatever the source notification's title already says (e.g.
     * "Turn left in 200m"); DynaIsle does not parse or reinterpret turn-by-turn semantics itself.
     */
    data class Navigation(
        override val id: String,
        val packageName: String,
        val instruction: String,
        val detail: String,
        override val expiresAtMillis: Long?,
    ) : IslandActivity() {
        override val priority: Int = PRIORITY_NAVIGATION
    }

    companion object {
        // Ordering is a first engineering pass, not yet validated against directive §3.1's
        // "investigate how multiple ongoing activities should be prioritised" — revisit
        // once product-requirements.md (Phase 1, not yet written) sets real priority rules.
        const val PRIORITY_NOTIFICATION = 10
        const val PRIORITY_TIMER = 20
        const val PRIORITY_NAVIGATION = 25
        const val PRIORITY_CHARGING = 30
        const val PRIORITY_MEDIA = 40
        const val PRIORITY_CALL = 50
    }
}
