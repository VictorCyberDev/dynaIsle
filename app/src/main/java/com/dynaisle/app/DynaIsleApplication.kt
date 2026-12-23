package com.dynaisle.app

import android.app.Application
import android.content.Context
import com.dynaisle.app.sources.BatterySource
import com.dynaisle.app.sources.MediaSource
import com.dynaisle.app.sources.NotificationSource
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.TimerSource

/**
 * Minimal manual composition root — intentionally not Hilt/Dagger. Directive §8's "where
 * justified" is the bar: a handful of singletons shared between a few Android components
 * (the notification listener service, the overlay service, future UI) doesn't yet justify a DI
 * framework's complexity. Revisit if/when the object graph grows past this.
 *
 * [activityCoordinator] is the one and only instance for the whole process (directive §8.2 —
 * a single source of truth only means something if there really is only one).
 */
class DynaIsleApplication : Application() {

    val activityCoordinator = ActivityCoordinator()

    val timerSource = TimerSource()
    val notificationSource = NotificationSource()
    val mediaSource by lazy { MediaSource(applicationContext) }
    val batterySource by lazy { BatterySource(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        // Every source is cheap to run even with no overlay yet to render its output — each
        // just keeps `activityCoordinator` current in memory (submit/retract), which is
        // harmless background bookkeeping, not visible work. Starting them all here (rather
        // than waiting for IslandCoordinatorService, Phase 4) means the coordinator's state is
        // always accurate, which will matter the moment the renderer does exist.
        timerSource.start(activityCoordinator)
        notificationSource.start(activityCoordinator)
        mediaSource.start(activityCoordinator)
        batterySource.start(activityCoordinator)
    }

    companion object {
        fun from(context: Context): DynaIsleApplication =
            context.applicationContext as DynaIsleApplication
    }
}
