package com.dynaisle.app.diagnostics

import android.content.Context
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Directive §16 Phase 2 "Diagnostics foundation" / §7.2 "Diagnostics" screen requirements.
 * Deliberately read-only and side-effect-free: this reports current permission state, it never
 * requests permissions itself (that belongs to onboarding, Phase 3). Per directive §7.2 /
 * PR-8, this must never surface notification content — and it doesn't: these two checks are
 * both boolean permission states, nothing about any specific notification.
 */
data class DiagnosticsSnapshot(
    val canDrawOverlays: Boolean,
    val notificationListenerEnabled: Boolean,
)

class DiagnosticsRepository(private val context: Context) {

    fun snapshot(): DiagnosticsSnapshot = DiagnosticsSnapshot(
        canDrawOverlays = Settings.canDrawOverlays(context),
        notificationListenerEnabled = isNotificationListenerEnabled(),
    )

    private fun isNotificationListenerEnabled(): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return context.packageName in enabledPackages
    }
}
