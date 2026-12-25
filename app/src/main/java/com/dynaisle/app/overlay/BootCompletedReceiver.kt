package com.dynaisle.app.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Closes part of the overlay-engine.md "background-restart-after-process-death" gap
 * (directive §16 Phase 4) — specifically the after-reboot sub-case. Resolved via real research,
 * cited in docs/research/android-platform-research.md's update: Android's own docs list the
 * foreground-service types a `BOOT_COMPLETED` receiver is barred from starting (camera, dataSync,
 * mediaPlayback, mediaProjection, microphone, phoneCall) — `specialUse`, which
 * IslandCoordinatorService declares, is not among them, and `BOOT_COMPLETED` itself is listed as
 * its own exemption from the general background-FGS-start restriction. So this is a legitimate
 * start, not a restriction workaround.
 *
 * Deliberately conservative: only restarts if the overlay permission was already granted before
 * the reboot (if it wasn't, the service's own onCreate would immediately stopSelf() anyway — this
 * just avoids a pointless process spin-up). Does NOT attempt to resolve the other sub-case
 * (process killed by the system while the device stays on, no reboot) — that one genuinely still
 * depends on whether the system's own START_STICKY restart of an already-foreground service is
 * exempt from the "must have a visible overlay" rule, which official docs don't state explicitly
 * either way; verifying it needs a real device, not more reading.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!Settings.canDrawOverlays(context)) return

        ContextCompat.startForegroundService(context, Intent(context, IslandCoordinatorService::class.java))
    }
}
