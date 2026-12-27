package com.dynaisle.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Plain JVM test, no Robolectric needed — [IslandProfile] has no Android dependencies, same rule
 * as :core (directive §18).
 */
class IslandProfileTest {

    @Test
    fun `serialize then parse round-trips all fields`() {
        val profile = IslandProfile(
            name = "Desk setup",
            offsetYDp = 12,
            offsetXDp = -5,
            cornerRadiusDp = 40,
            accentColorArgb = 0xFF6750A4.toInt(),
        )

        val roundTripped = IslandProfile.parse(profile.serialize())

        assertEquals(profile, roundTripped)
    }

    @Test
    fun `delimiter characters in the name are stripped, not escaped`() {
        val profile = IslandProfile(
            name = "Pipe|in|name",
            offsetYDp = 0,
            offsetXDp = 0,
            cornerRadiusDp = 50,
            accentColorArgb = 0,
        )

        val roundTripped = IslandProfile.parse(profile.serialize())

        assertEquals("Pipeinname", roundTripped?.name)
    }

    @Test
    fun `parse returns null for malformed input instead of throwing`() {
        assertNull(IslandProfile.parse("not|enough|fields"))
        assertNull(IslandProfile.parse("name|notanumber|0|50|0"))
        assertNull(IslandProfile.parse(""))
        assertNull(IslandProfile.parse("|0|0|50|0"))
    }
}
