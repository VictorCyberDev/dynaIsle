package com.dynaisle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActivityCoordinatorTest {

    @Test
    fun `no activities means nothing visible`() {
        val coordinator = ActivityCoordinator()
        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `single submitted activity becomes visible`() {
        val coordinator = ActivityCoordinator()
        val timer = IslandActivity.Timer(id = "t1", label = "Pasta", endsAtMillis = 1_000L, isPaused = false)

        coordinator.submit(timer)

        assertEquals(timer, coordinator.visibleActivity.value)
    }

    @Test
    fun `higher priority activity wins over lower priority`() {
        val coordinator = ActivityCoordinator()
        val notification = IslandActivity.Notification(
            id = "n1", packageName = "com.example.chat", title = "Alex", text = "hey",
            hasReplyAction = true, expiresAtMillis = null,
        )
        val media = IslandActivity.Media(
            id = "m1", packageName = "com.example.music", trackTitle = "Song", artist = "Artist",
            isPlaying = true, positionMillis = 0L, durationMillis = 180_000L,
        )

        coordinator.submit(notification)
        coordinator.submit(media)

        // Media has higher PRIORITY than Notification in the current (provisional) ordering.
        assertEquals(media, coordinator.visibleActivity.value)
    }

    @Test
    fun `retracting the visible activity falls back to the next highest priority`() {
        val coordinator = ActivityCoordinator()
        val notification = IslandActivity.Notification(
            id = "n1", packageName = "com.example.chat", title = "Alex", text = "hey",
            hasReplyAction = false, expiresAtMillis = null,
        )
        val charging = IslandActivity.Charging(id = "c1", batteryPercent = 42, isCharging = true, isFull = false)

        coordinator.submit(notification)
        coordinator.submit(charging)
        coordinator.retract("c1")

        assertEquals(notification, coordinator.visibleActivity.value)
    }

    @Test
    fun `updating an existing id replaces it in place rather than duplicating`() {
        val coordinator = ActivityCoordinator()
        val first = IslandActivity.Timer(id = "t1", label = "Pasta", endsAtMillis = 1_000L, isPaused = false)
        val updated = first.copy(isPaused = true)

        coordinator.submit(first)
        coordinator.submit(updated)
        coordinator.retract("t1")

        assertNull(coordinator.visibleActivity.value)
    }

    @Test
    fun `activeActivities lists every held activity, highest priority first`() {
        val coordinator = ActivityCoordinator()
        val notification = IslandActivity.Notification(
            id = "n1", packageName = "com.example.chat", title = "Alex", text = "hey",
            hasReplyAction = false, expiresAtMillis = null,
        )
        val media = IslandActivity.Media(
            id = "m1", packageName = "com.example.music", trackTitle = "Song", artist = "Artist",
            isPlaying = true, positionMillis = 0L, durationMillis = 180_000L,
        )

        coordinator.submit(notification)
        coordinator.submit(media)

        assertEquals(listOf(media, notification), coordinator.activeActivities.value)
    }

    @Test
    fun `activeActivities shrinks when an activity is retracted`() {
        val coordinator = ActivityCoordinator()
        val notification = IslandActivity.Notification(
            id = "n1", packageName = "com.example.chat", title = "Alex", text = "hey",
            hasReplyAction = false, expiresAtMillis = null,
        )
        coordinator.submit(notification)
        coordinator.retract("n1")

        assertEquals(emptyList<IslandActivity>(), coordinator.activeActivities.value)
    }

    @Test
    fun `incoming call preempts media as the highest-priority activity`() {
        val coordinator = ActivityCoordinator()
        val media = IslandActivity.Media(
            id = "m1", packageName = "com.example.music", trackTitle = "Song", artist = "Artist",
            isPlaying = true, positionMillis = 0L, durationMillis = 180_000L,
        )
        val call = IslandActivity.Call(
            id = "call1", callerName = "Alex", isVideo = false, isOngoing = false,
            hasAnswerAction = true, hasDeclineOrHangUpAction = true,
        )

        coordinator.submit(media)
        coordinator.submit(call)

        assertEquals(call, coordinator.visibleActivity.value)
    }

    @Test
    fun `call ending falls back to media`() {
        val coordinator = ActivityCoordinator()
        val media = IslandActivity.Media(
            id = "m1", packageName = "com.example.music", trackTitle = "Song", artist = "Artist",
            isPlaying = true, positionMillis = 0L, durationMillis = 180_000L,
        )
        val call = IslandActivity.Call(
            id = "call1", callerName = "Alex", isVideo = false, isOngoing = true,
            hasAnswerAction = false, hasDeclineOrHangUpAction = true,
        )

        coordinator.submit(media)
        coordinator.submit(call)
        coordinator.retract("call1")

        assertEquals(media, coordinator.visibleActivity.value)
    }

    @Test
    fun `expired activity is pruned and no longer visible`() {
        var now = 0L
        val coordinator = ActivityCoordinator(clock = { now })
        val notification = IslandActivity.Notification(
            id = "n1", packageName = "com.example.chat", title = "Alex", text = "hey",
            hasReplyAction = false, expiresAtMillis = 500L,
        )

        coordinator.submit(notification)
        assertEquals(notification, coordinator.visibleActivity.value)

        now = 1_000L
        coordinator.pruneExpired()

        assertNull(coordinator.visibleActivity.value)
    }
}
