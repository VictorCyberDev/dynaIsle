package com.dynaisle.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertAutoExpandTest {

    @Test
    fun `not expanded before any activity is seen`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now })
        assertFalse(autoExpand.isAutoExpanded())
    }

    @Test
    fun `first ever activity triggers auto-expand`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now }, autoCollapseAfterMillis = 3_000L)

        autoExpand.onVisibleActivityChanged("n1")

        assertTrue(autoExpand.isAutoExpanded())
    }

    @Test
    fun `auto-expand window closes after the configured duration`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now }, autoCollapseAfterMillis = 3_000L)

        autoExpand.onVisibleActivityChanged("n1")
        assertTrue(autoExpand.isAutoExpanded())

        now = 3_001L
        assertFalse(autoExpand.isAutoExpanded())
    }

    @Test
    fun `a genuinely new id re-triggers auto-expand`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now }, autoCollapseAfterMillis = 3_000L)

        autoExpand.onVisibleActivityChanged("n1")
        now = 3_001L
        assertFalse(autoExpand.isAutoExpanded())

        autoExpand.onVisibleActivityChanged("n2")
        assertTrue(autoExpand.isAutoExpanded())
    }

    @Test
    fun `an update-in-place with the same id does not re-trigger auto-expand`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now }, autoCollapseAfterMillis = 3_000L)

        autoExpand.onVisibleActivityChanged("m1")
        now = 3_001L
        assertFalse(autoExpand.isAutoExpanded())

        // Same id again (e.g. a media position tick updated the activity in place) — must not
        // reopen the auto-expand window.
        autoExpand.onVisibleActivityChanged("m1")
        assertFalse(autoExpand.isAutoExpanded())
    }

    @Test
    fun `null visible activity does not trigger auto-expand`() {
        var now = 0L
        val autoExpand = AlertAutoExpand(clock = { now }, autoCollapseAfterMillis = 3_000L)

        autoExpand.onVisibleActivityChanged(null)

        assertFalse(autoExpand.isAutoExpanded())
    }
}
