package com.dynaisle.app.sources

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.content.Intent
import android.os.Process
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import com.dynaisle.core.ActivityCoordinator
import com.dynaisle.core.IslandActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

/**
 * Phase 5 / directive §6.3, §6.6, §14.1: closes part of the long-standing P2-6b/P4-7 gap ("no
 * runtime test yet for NotificationSource — shadowing NotificationListenerService correctly in
 * Robolectric is more involved than BatterySource's plain BroadcastReceiver") for the new
 * Call/Navigation category-detection paths specifically, using StatusBarNotification's own public
 * (if deprecated) constructor rather than a hand-rolled fake, the same approach BatterySourceTest
 * uses for real Intent/BroadcastReceiver machinery.
 *
 * Still not covered here (pre-existing gap, unchanged by this pass): the plain
 * IslandActivity.Notification/Media paths already in onPosted — those remain compile-verified
 * only, per docs/IMPLEMENTATION_TRACKER.md P2-6b/P4-7.
 */
@RunWith(RobolectricTestRunner::class)
class NotificationSourceTest {

    @Suppress("DEPRECATION")
    private fun fakeSbn(id: Int, notification: Notification): StatusBarNotification =
        StatusBarNotification(
            "com.example.caller", "com.example.caller", id, "tag-$id",
            10_000, android.os.Process.myPid(), 0, notification, Process.myUserHandle(), System.currentTimeMillis(),
        )

    private fun pendingIntent(): PendingIntent {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        return PendingIntent.getBroadcast(
            context, 0, Intent("com.dynaisle.app.TEST_ACTION"),
            PendingIntent.FLAG_IMMUTABLE,
        )
    }

    @Test
    fun `incoming CallStyle notification submits a Call activity with real answer and decline actions`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val answerIntent = pendingIntent()
        val declineIntent = pendingIntent()
        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setStyle(
                Notification.CallStyle.forIncomingCall(
                    Person.Builder().setName("Alex").build(),
                    declineIntent,
                    answerIntent,
                )
            )
            .build()

        source.onPosted(fakeSbn(1, notification))

        val visible = coordinator.visibleActivity.value
        assertTrue(visible is IslandActivity.Call)
        val call = visible as IslandActivity.Call
        assertEquals("Alex", call.callerName)
        assertFalse(call.isOngoing)
        assertTrue(call.hasAnswerAction)
        assertTrue(call.hasDeclineOrHangUpAction)
    }

    @Test
    fun `ongoing CallStyle notification is marked ongoing with only a hang-up action`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val hangUpIntent = pendingIntent()
        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setStyle(Notification.CallStyle.forOngoingCall(Person.Builder().setName("Jordan").build(), hangUpIntent))
            .build()

        source.onPosted(fakeSbn(2, notification))

        val call = coordinator.visibleActivity.value as IslandActivity.Call
        assertTrue(call.isOngoing)
        assertFalse(call.hasAnswerAction)
        assertTrue(call.hasDeclineOrHangUpAction)
    }

    @Test
    fun `plain CATEGORY_CALL notification without CallStyle extras shows no answer or decline action`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setContentTitle("Unknown caller")
            .build()

        source.onPosted(fakeSbn(3, notification))

        val call = coordinator.visibleActivity.value as IslandActivity.Call
        assertEquals("Unknown caller", call.callerName)
        assertFalse(call.hasAnswerAction)
        assertFalse(call.hasDeclineOrHangUpAction)
    }

    @Test
    fun `answerCall and declineOrHangUpCall fire the real PendingIntents`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val answerIntent = pendingIntent()
        val declineIntent = pendingIntent()
        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setStyle(
                Notification.CallStyle.forIncomingCall(
                    Person.Builder().setName("Alex").build(), declineIntent, answerIntent,
                )
            )
            .build()
        val sbn = fakeSbn(4, notification)
        source.onPosted(sbn)

        val id = (coordinator.visibleActivity.value as IslandActivity.Call).id
        // Real PendingIntent.send() against a registered-but-unhandled broadcast action simply
        // succeeds without delivering anywhere meaningful in this test — the point here is that
        // it doesn't throw, confirming the real intents (not placeholders) were wired through.
        source.answerCall(id)
        source.declineOrHangUpCall(id)

        source.onRemoved(sbn)
        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `CATEGORY_NAVIGATION notification submits a Navigation activity from its own content`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "nav")
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setOngoing(true)
            .setContentTitle("Turn left in 200m")
            .setContentText("Main St")
            .build()

        source.onPosted(fakeSbn(5, notification))

        val visible = coordinator.visibleActivity.value
        assertTrue(visible is IslandActivity.Navigation)
        val nav = visible as IslandActivity.Navigation
        assertEquals("Turn left in 200m", nav.instruction)
        assertEquals("Main St", nav.detail)
        assertEquals("com.example.caller", nav.packageName)
    }

    @Test
    fun `a call outranks an ongoing navigation activity for island visibility`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val nav = Notification.Builder(ApplicationProvider.getApplicationContext(), "nav")
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setOngoing(true)
            .setContentTitle("Continue straight")
            .build()
        source.onPosted(fakeSbn(6, nav))
        assertTrue(coordinator.visibleActivity.value is IslandActivity.Navigation)

        val answerIntent = pendingIntent()
        val declineIntent = pendingIntent()
        val call = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setStyle(
                Notification.CallStyle.forIncomingCall(
                    Person.Builder().setName("Alex").build(), declineIntent, answerIntent,
                )
            )
            .build()
        source.onPosted(fakeSbn(7, call))

        assertTrue(coordinator.visibleActivity.value is IslandActivity.Call)
    }

    @Test
    fun `clearAll retracts a plain notification activity that had no contentIntent`() {
        // Deliberately exercises the case activeIds exists to cover: a notification with no
        // contentIntent at all leaves nothing in contentIntents, so clearAll() must not rely on
        // that map alone to know this id is active.
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "chat")
            .setContentTitle("Alex")
            .setContentText("hey")
            .build()
        source.onPosted(fakeSbn(8, notification))
        assertTrue(coordinator.visibleActivity.value is IslandActivity.Notification)

        source.clearAll()

        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `clearAll retracts an in-progress call and navigation activity together`() {
        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val nav = Notification.Builder(ApplicationProvider.getApplicationContext(), "nav")
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setOngoing(true)
            .setContentTitle("Continue straight")
            .build()
        source.onPosted(fakeSbn(9, nav))

        val answerIntent = pendingIntent()
        val declineIntent = pendingIntent()
        val call = Notification.Builder(ApplicationProvider.getApplicationContext(), "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setOngoing(true)
            .setStyle(
                Notification.CallStyle.forIncomingCall(
                    Person.Builder().setName("Alex").build(), declineIntent, answerIntent,
                )
            )
            .build()
        source.onPosted(fakeSbn(10, call))
        assertTrue(coordinator.visibleActivity.value is IslandActivity.Call)

        source.clearAll()

        assertNull(coordinator.visibleActivity.value)
        assertTrue(coordinator.activeActivities.value.isEmpty())
    }
}
