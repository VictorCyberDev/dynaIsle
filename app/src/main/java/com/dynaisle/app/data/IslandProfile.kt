package com.dynaisle.app.data

/**
 * A named snapshot of the Island Studio customisation axes (directive §16 Phase 6 "Saved
 * profiles"). Plain data class, no Android dependencies, so it's unit-testable as a pure JVM test
 * the same way `:core` types are.
 *
 * Serialized with a simple `|`-delimited string rather than JSON (directive §18: "don't introduce
 * unnecessary dependencies" — DataStore Preferences' `stringSetPreferencesKey` only needs a
 * `Set<String>`, and five fixed, always-numeric-or-sanitized fields don't need a general-purpose
 * parser).
 */
data class IslandProfile(
    val name: String,
    val offsetYDp: Int,
    val offsetXDp: Int,
    val cornerRadiusDp: Int,
    val accentColorArgb: Int,
) {
    /** `|` is the field delimiter, so it's stripped from the name on the way in rather than
     *  escaped — a profile name is free text a user typed in a settings field, not data that
     *  needs lossless round-tripping. */
    fun serialize(): String {
        val safeName = name.replace(DELIMITER, "")
        return listOf(safeName, offsetYDp, offsetXDp, cornerRadiusDp, accentColorArgb)
            .joinToString(DELIMITER)
    }

    companion object {
        private const val DELIMITER = "|"
        private const val FIELD_COUNT = 5

        /** Returns null for anything that doesn't parse cleanly rather than throwing — a
         *  corrupted or foreign-written DataStore entry should be silently dropped from the saved
         *  list, not crash the settings screen. */
        fun parse(serialized: String): IslandProfile? {
            val parts = serialized.split(DELIMITER)
            if (parts.size != FIELD_COUNT) return null
            val name = parts[0]
            if (name.isBlank()) return null
            val offsetY = parts[1].toIntOrNull() ?: return null
            val offsetX = parts[2].toIntOrNull() ?: return null
            val cornerRadius = parts[3].toIntOrNull() ?: return null
            val accentArgb = parts[4].toIntOrNull() ?: return null
            return IslandProfile(name, offsetY, offsetX, cornerRadius, accentArgb)
        }
    }
}
