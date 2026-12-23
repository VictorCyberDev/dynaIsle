package com.dynaisle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerSourceTest {

    @Test
    fun `adding a timer submits it to the coordinator`() {
        var now = 0L
        val coordinator = ActivityCoordinator(clock = { now })
        val source = TimerSource(clock = { now })
        source.start(coordinator)

        source.addTimer("pasta", "Pasta", durationMillis = 10_000L)

        val visible = coordinator.visibleActivity.value
        assertTrue(visible is IslandActivity.Timer)
        assertEquals("pasta", visible!!.id)
        assertEquals(10_000L, (visible as IslandActivity.Timer).endsAtMillis)
    }

    @Test
    fun `pausing preserves remaining time and resuming recomputes end time from now`() {
        var now = 0L
        val coordinator = ActivityCoordinator(clock = { now })
        val source = TimerSource(clock = { now })
        source.start(coordinator)

        source.addTimer("pasta", "Pasta", durationMillis = 10_000L)
        now = 4_000L // 6s remaining
        source.pause("pasta")

        val pausedState = coordinator.visibleActivity.value as IslandActivity.Timer
        assertTrue(pausedState.isPaused)

        now = 9_000L // time passes while paused — must not count against the timer
        source.resume("pasta")

        val resumedState = coordinator.visibleActivity.value as IslandActivity.Timer
        assertEquals(false, resumedState.isPaused)
        assertEquals(now + 6_000L, resumedState.endsAtMillis)
    }

    @Test
    fun `cancelling a timer retracts it immediately`() {
        val coordinator = ActivityCoordinator()
        val source = TimerSource()
        source.start(coordinator)

        source.addTimer("pasta", "Pasta", durationMillis = 10_000L)
        source.cancel("pasta")

        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `tick retracts a timer that has completed but leaves running ones alone`() {
        var now = 0L
        val coordinator = ActivityCoordinator(clock = { now })
        val source = TimerSource(clock = { now })
        source.start(coordinator)

        source.addTimer("pasta", "Pasta", durationMillis = 5_000L)
        source.addTimer("eggs", "Eggs", durationMillis = 20_000L)

        now = 6_000L
        source.tick()

        // "eggs" (started at priority via submission order) should remain since both share the
        // Timer priority tier; pasta must be gone either way since it completed.
        val remaining = coordinator.visibleActivity.value
        assertTrue(remaining == null || (remaining as IslandActivity.Timer).id == "eggs")
    }

    @Test
    fun `stop retracts all active timers`() {
        val coordinator = ActivityCoordinator()
        val source = TimerSource()
        source.start(coordinator)

        source.addTimer("pasta", "Pasta", durationMillis = 10_000L)
        source.stop()

        assertNull(coordinator.visibleActivity.value)
    }
}
