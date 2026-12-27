package com.dynaisle.app.sources

import android.app.Notification
import android.app.Person
import android.app.PendingIntent
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.ActivitySource
import com.dynaisle.core.IslandActivity
import java.util.concurrent.ConcurrentHashMap

/**
 * Directive §6.1. Unlike the other sources, this one isn't driven by a listener it registers
 * itself — the system instantiates [DynaIsleNotificationListenerService] and calls it directly,
 * so this class exposes [onPosted]/[onRemoved] for that service to forward into, in addition to
 * the standard [ActivitySource] [start]/[stop] (which just records the coordinator reference).
 *
 * Per-app filtering (directive §6.1 "users should be able to control which apps can appear") is
 * implemented via [updateAllowedPackages]: SettingsScreen (Phase 3) writes the allow-list to
 * SettingsRepository, and DynaIsleApplication collects that flow and pushes updates here. An
 * empty allow-list means "allow all" (the default, unconfigured state).
 */
class NotificationSource : ActivitySource {

    private var coordinator: ActivityCoordinator? = null

    @Volatile
    private var allowedPackages: Set<String> = emptySet()

    // Phase 4 "real tap-through" / "real controls in Expanded": each posted notification's own
    // contentIntent (supplied by the posting app) is kept here, keyed by the same id the
    // coordinator uses, so open() can fire the real intent rather than nothing happening on tap.
    private val contentIntents = ConcurrentHashMap<String, PendingIntent>()

    // Set by DynaIsleNotificationListenerService (the only thing that can actually cancel a real
    // notification — NotificationListenerService.cancelNotification is an instance method on it,
    // not available here). dismiss() is a no-op until that's wired, same pattern as elsewhere in
    // this codebase for an Android capability only a system-component subclass holds.
    var cancelNotification: ((key: String) -> Unit)? = null

    // Phase 5 / directive §6.3: Notification.CallStyle's own answer/decline/hang-up PendingIntents
    // (EXTRA_ANSWER_INTENT/EXTRA_DECLINE_INTENT/EXTRA_HANG_UP_INTENT), keyed the same way as
    // contentIntents. Only populated when the originating notification actually supplied them —
    // a plain CATEGORY_CALL notification with no CallStyle extras leaves these empty, and the UI
    // correctly shows no answer/decline buttons for it (directive §18: never fabricate an action).
    private val answerIntents = ConcurrentHashMap<String, PendingIntent>()
    private val declineOrHangUpIntents = ConcurrentHashMap<String, PendingIntent>()

    // Phase 7 "Permission recovery" (directive §16/§9): every id this source has ever submitted
    // to the coordinator and not yet retracted, tracked independently of the intent maps above —
    // a notification with no contentIntent at all would otherwise leave no trace in any of them,
    // which would make clearAll() below miss it. Backed by a ConcurrentHashMap-derived key set
    // for the same thread-safety reason the intent maps are ConcurrentHashMaps, not a plain
    // MutableSet.
    private val activeIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    override fun start(coordinator: ActivityCoordinator) {
        this.coordinator = coordinator
    }

    override fun stop() {
        coordinator = null
    }

    /** Called from a coroutine collecting SettingsRepository.allowedNotificationApps. Empty set
     *  means no restriction configured yet — allow every app, matching prior default behavior. */
    fun updateAllowedPackages(packages: Set<String>) {
        allowedPackages = packages
    }

    /** Fires the real notification's own contentIntent, exactly like tapping it in the system
     *  shade would. No-op (not a crash) if the notification already expired/was removed, or the
     *  posting app provided no contentIntent at all (both real, unremarkable cases). */
    fun open(id: String) {
        val pendingIntent = contentIntents[id] ?: return
        try {
            pendingIntent.send()
        } catch (e: PendingIntent.CanceledException) {
            // The posting app cancelled this PendingIntent (e.g. it already handled the
            // notification elsewhere) — nothing more to do, not an error state worth surfacing.
        }
    }

    /** Cancels the real notification, not just the island's local copy of it — see
     *  [cancelNotification]'s doc for why this has to be wired in from outside. */
    fun dismiss(id: String) {
        cancelNotification?.invoke(id)
    }

    /** Fires the real CallStyle answer PendingIntent. No-op if the call was never answerable
     *  (plain CATEGORY_CALL notification with no CallStyle extras) or already ended. */
    fun answerCall(id: String) = sendCallIntent(answerIntents[id])

    /** Fires the real CallStyle decline/hang-up PendingIntent (whichever the source notification
     *  supplied — incoming calls expose decline, ongoing calls expose hang-up; DynaIsle doesn't
     *  need to distinguish them for this action). */
    fun declineOrHangUpCall(id: String) = sendCallIntent(declineOrHangUpIntents[id])

    private fun sendCallIntent(pendingIntent: PendingIntent?) {
        pendingIntent ?: return
        try {
            pendingIntent.send()
        } catch (e: PendingIntent.CanceledException) {
            // Same real, unremarkable case as open(): the call ended before the tap landed.
        }
    }

    fun onPosted(sbn: StatusBarNotification) {
        val allowed = allowedPackages
        if (allowed.isNotEmpty() && sbn.packageName !in allowed) return

        val notification = sbn.notification

        // Calls and turn-by-turn navigation are themselves ongoing notifications (directive
        // §6.3/§6.6) — they must be intercepted *before* the generic ongoing-notification skip
        // below, which exists to avoid duplicating media/download-style ongoing notifications
        // that already have their own dedicated source.
        when (notification.category) {
            Notification.CATEGORY_CALL -> { handleCall(sbn, notification); return }
            Notification.CATEGORY_NAVIGATION -> { handleNavigation(sbn, notification); return }
        }

        // Ongoing/foreground-service notifications (media players, download progress, etc.)
        // are surfaced by their own dedicated sources (MediaSource and, later, a downloads
        // source) — showing them again here would duplicate activities for the same real-world
        // event under two different ids.
        if (notification.flags and Notification.FLAG_ONGOING_EVENT != 0) return

        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isEmpty() && text.isEmpty()) return // nothing glanceable to show

        val hasReplyAction = notification.actions?.any { it.remoteInputs?.isNotEmpty() == true } ?: false

        notification.contentIntent?.let { contentIntents[idFor(sbn)] = it }
        activeIds += idFor(sbn)

        coordinator?.submit(
            IslandActivity.Notification(
                id = idFor(sbn),
                packageName = sbn.packageName,
                title = title,
                text = text,
                hasReplyAction = hasReplyAction,
                // A fixed lifetime (directive doesn't specify one — this is a first engineering
                // guess) rather than null: an un-dismissed notification shouldn't occupy the
                // island forever once it's no longer fresh. 15s chosen as a starting point;
                // revisit once there's real usage data (same caveat as IslandActivity priority
                // ordering).
                expiresAtMillis = System.currentTimeMillis() + DEFAULT_LIFETIME_MILLIS,
            )
        )
    }

    fun onRemoved(sbn: StatusBarNotification) {
        val id = idFor(sbn)
        contentIntents.remove(id)
        answerIntents.remove(id)
        declineOrHangUpIntents.remove(id)
        activeIds.remove(id)
        coordinator?.retract(id)
    }

    /** Called from [DynaIsleNotificationListenerService.onListenerDisconnected] (directive §16
     *  Phase 7 "Permission recovery"): if the user revokes notification access while DynaIsle is
     *  running, Android severs the listener binding but — unlike SYSTEM_ALERT_WINDOW, which
     *  IslandCoordinatorService already re-checks on every onCreate/onStartCommand — nothing was
     *  previously watching for this. Without this, the island would keep showing whatever
     *  Notification/Call/Navigation activities were visible at the moment of revocation forever,
     *  since no further onNotificationRemoved callback will ever arrive for them. Retracts every
     *  activity this source is responsible for and clears all per-id state, so a later re-grant
     *  starts from a clean slate rather than replaying stale PendingIntents. */
    fun clearAll() {
        val idsToRetract = activeIds.toList()
        activeIds.clear()
        contentIntents.clear()
        answerIntents.clear()
        declineOrHangUpIntents.clear()
        idsToRetract.forEach { coordinator?.retract(it) }
    }

    /** Directive §6.3: built only from [Notification.CallStyle]'s own extras — no telephony API,
     *  no InCallService. [Notification.EXTRA_CALL_TYPE] distinguishes incoming (ringing) from an
     *  already-answered ongoing call; [Notification.EXTRA_ANSWER_INTENT] /
     *  [Notification.EXTRA_DECLINE_INTENT] / [Notification.EXTRA_HANG_UP_INTENT] are only present
     *  when the calling app actually used CallStyle (confirmed against the official
     *  Notification.CallStyle reference — see docs/DECISIONS.md Phase 5 entry); a plain
     *  CATEGORY_CALL notification without them still surfaces as a Call activity, just with no
     *  answer/decline affordance. */
    private fun handleCall(sbn: StatusBarNotification, notification: Notification) {
        val id = idFor(sbn)
        val extras = notification.extras

        val callerPerson = extras.getParcelableCompat(Notification.EXTRA_CALL_PERSON, Person::class.java)
        val callerName = callerPerson?.name?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: return // nothing identifiable to show

        val callType = extras.getInt(Notification.EXTRA_CALL_TYPE, -1)
        val isOngoing = callType == Notification.CallStyle.CALL_TYPE_ONGOING
        val isVideo = extras.getBoolean(Notification.EXTRA_CALL_IS_VIDEO, false)

        val answerIntent = extras.getParcelableCompat(Notification.EXTRA_ANSWER_INTENT, PendingIntent::class.java)
        val declineOrHangUpIntent =
            extras.getParcelableCompat(Notification.EXTRA_DECLINE_INTENT, PendingIntent::class.java)
                ?: extras.getParcelableCompat(Notification.EXTRA_HANG_UP_INTENT, PendingIntent::class.java)

        answerIntent?.let { answerIntents[id] = it }
        declineOrHangUpIntent?.let { declineOrHangUpIntents[id] = it }
        activeIds += id

        coordinator?.submit(
            IslandActivity.Call(
                id = id,
                callerName = callerName,
                isVideo = isVideo,
                isOngoing = isOngoing,
                hasAnswerAction = answerIntent != null,
                hasDeclineOrHangUpAction = declineOrHangUpIntent != null,
            )
        )
    }

    /** Directive §6.6: shows only what the navigation app's own ongoing notification already
     *  chose to display (title/text) — no per-app Maps/Waze integration, no re-derivation of
     *  turn-by-turn state. Reuses [contentIntents] (same tap-to-open mechanism as [open]) rather
     *  than a separate map, since navigation notifications don't have their own answer/decline
     *  concept. */
    private fun handleNavigation(sbn: StatusBarNotification, notification: Notification) {
        val extras = notification.extras
        val instruction = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val detail = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (instruction.isEmpty() && detail.isEmpty()) return // nothing glanceable to show

        notification.contentIntent?.let { contentIntents[idFor(sbn)] = it }
        activeIds += idFor(sbn)

        coordinator?.submit(
            IslandActivity.Navigation(
                id = idFor(sbn),
                packageName = sbn.packageName,
                instruction = instruction,
                detail = detail,
                // Navigation notifications are continuously refreshed by the source app while a
                // route is active, so — like Media — there's no fixed lifetime: it's retracted
                // via onRemoved() when the real notification disappears, not by expiry.
                expiresAtMillis = null,
            )
        )
    }

    private fun idFor(sbn: StatusBarNotification): String = sbn.key

    /** minSdk is 31, but Bundle.getParcelable(String, Class) is API 33+ — calling the typed
     *  overload directly on a real API 31/32 device would throw NoSuchMethodError at runtime,
     *  not merely emit a deprecation warning. This gates on Build.VERSION.SDK_INT the same way
     *  AndroidX's BundleCompat.getParcelable does (that artifact isn't a declared dependency here,
     *  so the fallback is inlined rather than pulling it in for one call site). */
    @Suppress("DEPRECATION")
    private fun <T> Bundle.getParcelableCompat(key: String, clazz: Class<T>): T? =
        if (Build.VERSION.SDK_INT >= 33) {
            getParcelable(key, clazz)
        } else {
            @Suppress("UNCHECKED_CAST")
            getParcelable(key) as? T
        }

    companion object {
        private const val DEFAULT_LIFETIME_MILLIS = 15_000L
    }
}
