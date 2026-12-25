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

    companion object {
        private val KEY_USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
        private val KEY_FORCE_DARK_THEME = booleanPreferencesKey("force_dark_theme")
        private val KEY_ALLOWED_APPS = stringSetPreferencesKey("allowed_notification_apps")
        private val KEY_CALIBRATION_OFFSET_DP = intPreferencesKey("calibration_offset_dp")
        private val KEY_CALIBRATION_OFFSET_X_DP = intPreferencesKey("calibration_offset_x_dp")
    }
}
