package com.dynaisle.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "dynaisle_settings")

/**
 * Directive §16 "Data persistence". Grows one key at a time as a real screen needs it, rather
 * than speculatively: theme override (SettingsScreen → MainActivity), per-app notification
 * allow-list (SettingsScreen → NotificationSource, closing P2-6b), and vertical calibration
 * offset (IslandStudioScreen → IslandCoordinatorService). More settings (saved presets, themes
 * beyond dark/light, directive §11) get their own keys here as later phases build the screens
 * that need them.
 */
class SettingsRepository(private val context: Context) {

    val useSystemTheme: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_USE_SYSTEM_THEME] ?: true }

    val forceDarkTheme: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_FORCE_DARK_THEME] ?: false }

    /** Package names allowed to post to the island. Empty set = "allow all". Phase 3's
     *  SettingsScreen writes this and NotificationSource.updateAllowedPackages() now actually
     *  consumes it (wired via DynaIsleApplication) — closing the P2-6b gap. */
    val allowedNotificationApps: Flow<Set<String>> =
        context.dataStore.data.map { it[KEY_ALLOWED_APPS] ?: emptySet() }

    /** Vertical offset (dp, can be negative) added to the best-effort cutout-based default the
     *  overlay uses for its top position. Read reactively by IslandCoordinatorService. Default
     *  0 = no adjustment. */
    val calibrationOffsetDp: Flow<Int> =
        context.dataStore.data.map { it[KEY_CALIBRATION_OFFSET_DP] ?: 0 }

    /** Horizontal offset (dp, can be negative) from center. Same wiring/rationale as
     *  [calibrationOffsetDp] — shape/size/color axes remain deliberately out of scope (see
     *  docs/DECISIONS.md), but both position axes are simple enough to verify the mechanism of
     *  (persist → live-reposition) even without a device to confirm the *right* values. */
    val calibrationOffsetXDp: Flow<Int> =
        context.dataStore.data.map { it[KEY_CALIBRATION_OFFSET_X_DP] ?: 0 }

    suspend fun setUseSystemTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_USE_SYSTEM_THEME] = enabled }
    }

    suspend fun setForceDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_FORCE_DARK_THEME] = enabled }
    }

    suspend fun setAllowedNotificationApps(packages: Set<String>) {
        context.dataStore.edit { it[KEY_ALLOWED_APPS] = packages }
    }

    suspend fun setCalibrationOffsetDp(value: Int) {
        context.dataStore.edit { it[KEY_CALIBRATION_OFFSET_DP] = value }
    }

    suspend fun setCalibrationOffsetXDp(value: Int) {
        context.dataStore.edit { it[KEY_CALIBRATION_OFFSET_X_DP] = value }
    }

    // Phase 6 / directive §16 "Studio customisation" + §7.2's Island Studio axis list (shape,
    // corner radius, colour). Both are simple enough to wire end-to-end (persist → live-apply to
    // the real overlay) without a device, same reasoning as the two calibration offsets above —
    // whether the *chosen* default values look right is still unverified without one.

    /** Compact-state corner radius in dp. Expanded derives a proportionally smaller radius from
     *  this rather than storing a second independent value (directive §11: "avoid exposing dozens
     *  of technical controls that confuse ordinary users") — see IslandOverlayContent.kt. */
    val cornerRadiusDp: Flow<Int> =
        context.dataStore.data.map { it[KEY_CORNER_RADIUS_DP] ?: DEFAULT_CORNER_RADIUS_DP }

    /** The island's own background tint, as an ARGB int (`android.graphics.Color`-compatible).
     *  Default is the near-black chrome every build so far has hardcoded. */
    val accentColorArgb: Flow<Int> =
        context.dataStore.data.map { it[KEY_ACCENT_COLOR_ARGB] ?: DEFAULT_ACCENT_ARGB }

    /** Directive §3.3/§15 "reduced-motion accessibility behaviour" / NFR-4 — previously an
     *  acknowledged gap (product-requirements.md), closed this phase. When true, the overlay's
     *  Compact↔Expanded transition uses `snap()` instead of an animated spec. */
    val reduceMotion: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_REDUCE_MOTION] ?: false }

    /** Directive §16 Phase 6 "Saved profiles" — each entry is one [IslandProfile] serialized via
     *  [IslandProfile.serialize]. A `Set` (not a `List`) is DataStore Preferences' only built-in
     *  collection type; order isn't meaningful for a named set of presets, so this is fine without
     *  reaching for a JSON dependency (directive §18: no unnecessary dependencies). */
    val savedProfiles: Flow<List<IslandProfile>> =
        context.dataStore.data.map { prefs ->
            (prefs[KEY_SAVED_PROFILES] ?: emptySet()).mapNotNull { IslandProfile.parse(it) }
        }

    suspend fun setCornerRadiusDp(value: Int) {
        context.dataStore.edit { it[KEY_CORNER_RADIUS_DP] = value }
    }

    suspend fun setAccentColorArgb(value: Int) {
        context.dataStore.edit { it[KEY_ACCENT_COLOR_ARGB] = value }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[KEY_REDUCE_MOTION] = enabled }
    }

    /** Replaces any existing profile with the same name (profiles are keyed by name, last save
     *  wins) rather than accumulating duplicates. */
    suspend fun saveProfile(profile: IslandProfile) {
        context.dataStore.edit { prefs ->
            val existing = (prefs[KEY_SAVED_PROFILES] ?: emptySet())
                .mapNotNull { IslandProfile.parse(it) }
                .filterNot { it.name == profile.name }
            prefs[KEY_SAVED_PROFILES] = (existing + profile).map { it.serialize() }.toSet()
        }
    }

    suspend fun deleteProfile(name: String) {
        context.dataStore.edit { prefs ->
            val remaining = (prefs[KEY_SAVED_PROFILES] ?: emptySet())
                .mapNotNull { IslandProfile.parse(it) }
                .filterNot { it.name == name }
            prefs[KEY_SAVED_PROFILES] = remaining.map { it.serialize() }.toSet()
        }
    }

    /** Applies every axis a saved profile holds in one go — used by "Apply" in IslandStudioScreen
     *  so switching profiles doesn't flash through intermediate states one setter at a time. */
    suspend fun applyProfile(profile: IslandProfile) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CALIBRATION_OFFSET_DP] = profile.offsetYDp
            prefs[KEY_CALIBRATION_OFFSET_X_DP] = profile.offsetXDp
            prefs[KEY_CORNER_RADIUS_DP] = profile.cornerRadiusDp
            prefs[KEY_ACCENT_COLOR_ARGB] = profile.accentColorArgb
        }
    }

    companion object {
        private val KEY_USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
        private val KEY_FORCE_DARK_THEME = booleanPreferencesKey("force_dark_theme")
        private val KEY_ALLOWED_APPS = stringSetPreferencesKey("allowed_notification_apps")
        private val KEY_CALIBRATION_OFFSET_DP = intPreferencesKey("calibration_offset_dp")
        private val KEY_CALIBRATION_OFFSET_X_DP = intPreferencesKey("calibration_offset_x_dp")
        private val KEY_CORNER_RADIUS_DP = intPreferencesKey("corner_radius_dp")
        private val KEY_ACCENT_COLOR_ARGB = intPreferencesKey("accent_color_argb")
        private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        private val KEY_SAVED_PROFILES = stringSetPreferencesKey("saved_island_profiles")

        const val DEFAULT_CORNER_RADIUS_DP = 50
        const val DEFAULT_ACCENT_ARGB = 0xFF1C1B1F.toInt()
    }
}
