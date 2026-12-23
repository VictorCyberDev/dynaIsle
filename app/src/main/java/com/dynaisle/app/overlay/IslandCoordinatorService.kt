package com.dynaisle.app.overlay

import android.app.Service
import android.content.Intent
import android.os.IBinder

/**
 * NOT YET IMPLEMENTED. This is a compile-time stub only, declared in the manifest so the
 * module builds end-to-end from the first commit.
 *
 * Real implementation (Phase 4, directive §8.3) must handle:
 *  - Holding the single WindowManager overlay for the whole app (only one controller may own it).
 *  - Starting itself as a foreground service WITH a declared service type, respecting the
 *    confirmed Android 15+ rule that SYSTEM_ALERT_WINDOW apps may only background-start a
 *    foreground service while an overlay window is already visible (see
 *    docs/research/android-platform-research.md).
 *  - Observing ActivityCoordinator.visibleActivity and rendering state changes.
 *  - Surviving/recovering from process death, permission revocation, and reboot per §8.3.
 *
 * Do not add rendering logic here before the overlay lifecycle design in
 * docs/engineering/overlay-engine.md exists (not yet written) — this is a placeholder, not an
 * invitation to improvise the real implementation piecemeal.
 */
class IslandCoordinatorService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
