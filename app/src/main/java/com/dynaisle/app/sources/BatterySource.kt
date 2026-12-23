package com.dynaisle.app.sources

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.ActivitySource
import com.dynaisle.core.IslandActivity

/**
 * Directive §6.4. Uses the sticky `ACTION_BATTERY_CHANGED` broadcast rather than any polling —
 * the system only sends it on an actual state change, satisfying directive §10's "no recurring
 * unnecessary polling" and NFR-1 in product-requirements.md.
 *
 * One fixed `id` ("battery") is used for every submission, since there is only ever one battery
 * on the device — this is a single, continuously-updated activity, not a stream of new ones.
 */
class BatterySource(private val context: Context) : ActivitySource {

    private var receiver: BroadcastReceiver? = null

    override fun start(coordinator: ActivityCoordinator) {
        if (receiver != null) return // idempotent, per the ActivitySource contract

        val newReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val intentNonNull = intent ?: return
                val plugged = intentNonNull.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
                if (plugged != 0) {
                    coordinator.submit(toActivity(intentNonNull))
                } else {
                    // Charging is an ongoing activity, not a permanent fixture (unlike a Live
                    // Activity, battery level isn't glance-worthy when nothing is actively
                    // happening to it) — retract once unplugged rather than always occupying a
                    // priority slot.
                    coordinator.retract(ID)
                }
            }
        }
        receiver = newReceiver
        context.registerReceiver(newReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun stop() {
        receiver?.let { context.unregisterReceiver(it) }
        receiver = null
    }

    private fun toActivity(intent: Intent): IslandActivity.Charging {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)

        return IslandActivity.Charging(
            id = ID,
            batteryPercent = percent,
            isCharging = plugged != 0,
            isFull = status == BatteryManager.BATTERY_STATUS_FULL,
        )
    }

    companion object {
        private const val ID = "battery"
    }
}
