package com.dynaisle.app.sources

import android.content.Intent
import android.os.BatteryManager
import androidx.test.core.app.ApplicationProvider
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.IslandActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * First real-device-API test in this project (via Robolectric, not a physical device — see
 * docs/IMPLEMENTATION_TRACKER.md P2-6 for why that distinction still matters). Confirms
 * BatterySource actually reacts to the real android.content.Intent/BroadcastReceiver machinery,
 * not just that it compiles against it.
 */
@RunWith(RobolectricTestRunner::class)
class BatterySourceTest {

    private fun batteryChangedIntent(level: Int, scale: Int, plugged: Int, status: Int): Intent =
        Intent(Intent.ACTION_BATTERY_CHANGED).apply {
            putExtra(BatteryManager.EXTRA_LEVEL, level)
            putExtra(BatteryManager.EXTRA_SCALE, scale)
            putExtra(BatteryManager.EXTRA_PLUGGED, plugged)
            putExtra(BatteryManager.EXTRA_STATUS, status)
        }

    @Test
    fun `charging broadcast submits a Charging activity with computed percent`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val coordinator = ActivityCoordinator()
        val source = BatterySource(context)
        source.start(coordinator)

        context.sendBroadcast(
            batteryChangedIntent(
                level = 42, scale = 100, plugged = BatteryManager.BATTERY_PLUGGED_USB,
                status = BatteryManager.BATTERY_STATUS_CHARGING,
            )
        )
        Robolectric.flushForegroundThreadScheduler()

        val visible = coordinator.visibleActivity.value
        assertTrue(visible is IslandActivity.Charging)
        val charging = visible as IslandActivity.Charging
        assertEquals(42, charging.batteryPercent)
        assertTrue(charging.isCharging)
        assertEquals(false, charging.isFull)
    }

    @Test
    fun `BATTERY_STATUS_FULL marks the Charging activity as full`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val coordinator = ActivityCoordinator()
        val source = BatterySource(context)
        source.start(coordinator)

        context.sendBroadcast(
            batteryChangedIntent(
                level = 100, scale = 100, plugged = BatteryManager.BATTERY_PLUGGED_AC,
                status = BatteryManager.BATTERY_STATUS_FULL,
            )
        )
        Robolectric.flushForegroundThreadScheduler()

        val visible = coordinator.visibleActivity.value
        assertTrue(visible is IslandActivity.Charging)
        assertTrue((visible as IslandActivity.Charging).isFull)
    }

    @Test
    fun `unplugging retracts the Charging activity`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val coordinator = ActivityCoordinator()
        val source = BatterySource(context)
        source.start(coordinator)

        context.sendBroadcast(
            batteryChangedIntent(
                level = 80, scale = 100, plugged = BatteryManager.BATTERY_PLUGGED_AC,
                status = BatteryManager.BATTERY_STATUS_CHARGING,
            )
        )
        Robolectric.flushForegroundThreadScheduler()
        assertTrue(coordinator.visibleActivity.value is IslandActivity.Charging)

        context.sendBroadcast(
            batteryChangedIntent(
                level = 81, scale = 100, plugged = 0,
                status = BatteryManager.BATTERY_STATUS_DISCHARGING,
            )
        )
        Robolectric.flushForegroundThreadScheduler()

        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `stop unregisters the receiver so further broadcasts are ignored`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val coordinator = ActivityCoordinator()
        val source = BatterySource(context)
        source.start(coordinator)
        source.stop()

        context.sendBroadcast(
            batteryChangedIntent(
                level = 10, scale = 100, plugged = BatteryManager.BATTERY_PLUGGED_USB,
                status = BatteryManager.BATTERY_STATUS_CHARGING,
            )
        )
        Robolectric.flushForegroundThreadScheduler()

        assertNull(coordinator.visibleActivity.value)
    }
}
