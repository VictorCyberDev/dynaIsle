package com.dynaisle.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.dynaisle.app.DynaIsleApplication
import com.dynaisle.app.MainActivity
import com.dynaisle.core.ActivityCoordinator
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Real implementation, Phase 4 (directive §8.3). Owns the single WindowManager overlay for the
 * whole app (§8.2's "only one controller may own it") — no other class may add/update/remove
 * this view.
 *
 * Lifecycle follows docs/engineering/overlay-engine.md exactly:
 *  1. This service is only ever started via `startForegroundService` immediately followed by a
 *     foreground-context caller (e.g. a user tapping "enable" in Settings/onboarding, Phase 3 —
 *     not yet built, so currently nothing actually calls `startService`/`startForegroundService`
 *     on this class). `startForeground()` is called first thing in `onCreate`, before the
 *     overlay is added — this ordering is intentional and must not be reversed (see the class
 *     doc on why in overlay-engine.md: this is always a foreground start in practice, so the
 *     Android 15+ background-FGS-start restriction doesn't apply here, but the design is
 *     written so it doesn't accidentally start depending on that restriction's exemption either).
 *  2. Steady state: the overlay is added once; subsequent updates come from observing
 *     `ActivityCoordinator.visibleActivity`, not new service starts.
 *  3. Background-restart-after-process-death is explicitly NOT implemented — overlay-engine.md
 *     leaves this case open pending a platform-research gap (NotificationListenerService binding
 *     behavior). Implementing it now would be a guess, not a verified design.
 *  4. Permission revocation: checked in both onCreate and onStartCommand; overlay is torn down
 *     rather than crashing (PR-5).
 *
 * RUNTIME BEHAVIOR IS UNVERIFIED: no device/emulator is available in the environment this was
 * written in. CI confirms this compiles and the app assembles — it cannot confirm the overlay
 * actually appears, is positioned correctly, survives real lifecycle events, or that the
 * foreground-service-type declaration is accepted by a real device. Every behavioral claim here
 * is a design intention pending that verification — see IMPLEMENTATION_TRACKER.md.
 */
class IslandCoordinatorService : Service() {

    private val overlayLifecycleOwner = OverlayLifecycleOwner()
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null

    private val coordinator: ActivityCoordinator
        get() = DynaIsleApplication.from(applicationContext).activityCoordinator

    // NFR-1: a periodic check, not a continuously running animation/render loop — the actual
    // rendering is purely event-driven (Compose recomposes only when visibleActivity changes).
    private val pruneHandler = Handler(Looper.getMainLooper())
    private val pruneRunnable = object : Runnable {
        override fun run() {
            coordinator.pruneExpired()
            pruneHandler.postDelayed(this, PRUNE_INTERVAL_MILLIS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        overlayLifecycleOwner.performRestore()
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        startForeground(NOTIFICATION_ID, buildForegroundNotification())

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        addOverlayView()
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_START)
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        coordinator.visibleActivity
            .onEach { updateVisibility(it != null) }
            .launchIn(overlayLifecycleOwner.lifecycleScope)

        pruneHandler.postDelayed(pruneRunnable, PRUNE_INTERVAL_MILLIS)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        pruneHandler.removeCallbacks(pruneRunnable)
        removeOverlayView()
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        overlayLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    private fun addOverlayView() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(overlayLifecycleOwner)
            setViewTreeViewModelStoreOwner(overlayLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(overlayLifecycleOwner)
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnLifecycleDestroyed(overlayLifecycleOwner),
            )
            setContent { IslandOverlayContent(coordinator = coordinator) }
        }
        overlayView = composeView

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = cutoutTopOffsetPx(wm)
        }

        wm.addView(composeView, params)
    }

    private fun removeOverlayView() {
        overlayView?.let { windowManager?.removeView(it) }
        overlayView = null
        windowManager = null
    }

    private fun updateVisibility(visible: Boolean) {
        overlayView?.visibility = if (visible) View.VISIBLE else View.INVISIBLE
    }

    /**
     * Best-effort default using the real display cutout where available (API 30+'s
     * `currentWindowMetrics.windowInsets.displayCutout`) — this is NOT the calibration system
     * directive §3.2/PR-4 asks for (no manual override UI exists yet, that's Phase 3's "Island
     * Studio"). It exists so the island isn't badly misplaced before calibration exists, not as
     * a substitute for it.
     */
    private fun cutoutTopOffsetPx(wm: WindowManager): Int {
        val cutout = wm.currentWindowMetrics.windowInsets.displayCutout
        return cutout?.safeInsetTop ?: DEFAULT_TOP_OFFSET_PX
    }

    private fun buildForegroundNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "DynaIsle overlay", NotificationManager.IMPORTANCE_MIN),
            )
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("DynaIsle is running")
            .setSmallIcon(android.R.drawable.ic_dialog_info) // placeholder — real icon is Phase 8
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "island_coordinator"
        private const val NOTIFICATION_ID = 1
        private const val PRUNE_INTERVAL_MILLIS = 5_000L
        private const val DEFAULT_TOP_OFFSET_PX = 24
    }
}
