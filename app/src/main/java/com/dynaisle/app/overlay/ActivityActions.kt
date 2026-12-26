package com.dynaisle.app.overlay

import android.content.Context
import android.content.Intent
import com.dynaisle.app.sources.MediaSource
import com.dynaisle.app.sources.NotificationSource
import com.dynaisle.core.IslandActivity
import com.dynaisle.core.TimerSource

/**
 * Directive §7.2 Phase 4 "real controls in Expanded" / "real tap-through". Kept as a small
 * interface (rather than IslandOverlayContent reaching into NotificationSource/MediaSource
 * directly) so the Compose layer only ever depends on *what* an action means for an
 * [IslandActivity], never on *which* adapter implements it.
 */
interface ActivityActions {
    /** Primary tap action: open the host app / notification, same as tapping it in the shade
     *  or launcher would. A no-op for activity types with no "host app" to open (Charging,
     *  Timer) — Expanded simply shows no open affordance for those, see IslandOverlayContent. */
    fun open(activity: IslandActivity)

    /** Dismiss this activity. For Notification, cancels the real underlying notification (not
     *  just the island's local copy). For Timer, cancels the timer. For Call, declines an
     *  incoming call or hangs up an ongoing one (directive §6.3: only ever wired when the real
     *  notification supplied that PendingIntent — see IslandActivity.Call's own doc). No-op for
     *  Media/Charging/Navigation, which have no "dismiss" concept of their own. */
    fun dismiss(activity: IslandActivity)

    /** Media-only; no-op for every other activity type. */
    fun togglePlayPause(activity: IslandActivity)

    /** Call-only (directive §6.3's Answer action); no-op for every other activity type. */
    fun answerCall(activity: IslandActivity)

    companion object {
        /** Used by previews/tests where wiring real adapters isn't meaningful. */
        val NONE: ActivityActions = object : ActivityActions {
            override fun open(activity: IslandActivity) = Unit
            override fun dismiss(activity: IslandActivity) = Unit
            override fun togglePlayPause(activity: IslandActivity) = Unit
            override fun answerCall(activity: IslandActivity) = Unit
        }
    }
}

class RealActivityActions(
    private val context: Context,
    private val notificationSource: NotificationSource,
    private val mediaSource: MediaSource,
    private val timerSource: TimerSource,
) : ActivityActions {

    override fun open(activity: IslandActivity) {
        when (activity) {
            is IslandActivity.Notification -> notificationSource.open(activity.id)
            is IslandActivity.Media -> openHostApp(activity.packageName)
            // A navigation app's ongoing notification still has its own contentIntent (tapping it
            // in the system shade reopens the app) — same open() path as Notification.
            is IslandActivity.Navigation -> notificationSource.open(activity.id)
            // A call notification's primary tap target is Answer, not a generic "open" — exposed
            // separately via answerCall() instead of overloading open() for it.
            is IslandActivity.Call, is IslandActivity.Charging, is IslandActivity.Timer -> Unit
        }
    }

    override fun dismiss(activity: IslandActivity) {
        when (activity) {
            is IslandActivity.Notification -> notificationSource.dismiss(activity.id)
            is IslandActivity.Timer -> timerSource.cancel(activity.id)
            is IslandActivity.Call -> notificationSource.declineOrHangUpCall(activity.id)
            is IslandActivity.Media, is IslandActivity.Charging, is IslandActivity.Navigation -> Unit
        }
    }

    override fun togglePlayPause(activity: IslandActivity) {
        if (activity is IslandActivity.Media) mediaSource.togglePlayPause()
    }

    override fun answerCall(activity: IslandActivity) {
        if (activity is IslandActivity.Call) notificationSource.answerCall(activity.id)
    }

    private fun openHostApp(packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    }
}
