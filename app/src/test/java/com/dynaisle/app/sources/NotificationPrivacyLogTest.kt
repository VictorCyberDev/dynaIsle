package com.dynaisle.app.sources

import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import com.dynaisle.core.ActivityCoordinator
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLog

/**
 * Directive §9 / PR-8: "Notification content is never written to logs, crash reports, or
 * diagnostics in plaintext." Previously this had only ever been checked by manual code review
 * (acceptance-criteria.md PR-8: "No CI log-content grep test has been written yet"). This closes
 * that specific, named gap with a real automated check rather than another manual read-through.
 *
 * Approach: post a notification whose title/text contain a unique marker string that would never
 * otherwise appear in this codebase's own log lines, then assert that marker is absent from every
 * line Robolectric's [ShadowLog] captured — covering any `Log.*` call made anywhere during
 * [NotificationSource.onPosted], not just the ones a manual reviewer happened to look at.
 *
 * Known scope limits, named rather than implied away:
 * - Only covers [NotificationSource]. [MediaSource]/[BatterySource]/[TimerSource] have no
 *   equivalent test yet — they're lower-risk (title/artist metadata is less sensitive than
 *   arbitrary notification text, and timers/battery carry no user-authored content at all), but
 *   that's a judgment call, not a verified absence of risk.
 * - [ShadowLog] only captures calls made through `android.util.Log`. It would not catch content
 *   written via a third-party crash-reporting SDK's own logging path — moot today since this
 *   project has no such SDK integrated, but worth remembering if one is ever added.
 */
@RunWith(RobolectricTestRunner::class)
class NotificationPrivacyLogTest {

    @Suppress("DEPRECATION")
    private fun fakeSbn(id: Int, notification: Notification): StatusBarNotification =
        StatusBarNotification(
            "com.example.caller", "com.example.caller", id, "tag-$id",
            10_000, Process.myPid(), 0, notification, Process.myUserHandle(), System.currentTimeMillis(),
        )

    @Test
    fun `notification title and text never appear in any log line`() {
        ShadowLog.clear()
        val marker = "DYNAISLE_PRIVACY_TEST_MARKER_8f21c4"

        val coordinator = ActivityCoordinator()
        val source = NotificationSource()
        source.start(coordinator)

        val notification = Notification.Builder(ApplicationProvider.getApplicationContext(), "chat")
            .setContentTitle(marker)
            .setContentText("$marker body")
            .build()

        source.onPosted(fakeSbn(1, notification))
        source.onRemoved(fakeSbn(1, notification))

        val allLogText = ShadowLog.getLogs().joinToString("\n") { "${it.tag}: ${it.msg}" }
        assertFalse(
            "Notification content (or a substring of it) was found in a log line — " +
                "this is exactly what PR-8 forbids",
            allLogText.contains(marker),
        )
    }
}
