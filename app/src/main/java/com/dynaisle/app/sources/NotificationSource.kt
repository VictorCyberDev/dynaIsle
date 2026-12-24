package com.dynaisle.app.sources

import android.app.Notification
import android.service.notification.StatusBarNotification
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.ActivitySource
import com.dynaisle.core.IslandActivity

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

    fun onPosted(sbn: StatusBarNotification) {
        val allowed = allowedPackages
        if (allowed.isNotEmpty() && sbn.packageName !in allowed) return

        val notification = sbn.notification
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
        coordinator?.retract(idFor(sbn))
    }

    private fun idFor(sbn: StatusBarNotification): String = sbn.key

    companion object {
        private const val DEFAULT_LIFETIME_MILLIS = 15_000L
    }
}
