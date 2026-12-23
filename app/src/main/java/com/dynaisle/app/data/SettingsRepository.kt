package com.dynaisle.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "dynaisle_settings")

/**
 * Directive §16 Phase 2 "Data persistence". Deliberately narrow for this phase: only the two
 * settings actually needed by code written so far (dark/light override for `DynaIsleTheme`,
 * and the per-app notification allow-list `NotificationSource` doesn't yet consult — see
 * IMPLEMENTATION_TRACKER.md P2-6b). More settings (Island Studio calibration, themes, saved
 * presets — directive §11) get their own keys here as Phase 3/6 actually builds the screens
 * that need them, rather than speculatively added now.
 */
class SettingsRepository(private val context: Context) {

    val useSystemTheme: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_USE_SYSTEM_THEME] ?: true }

    val forceDarkTheme: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_FORCE_DARK_THEME] ?: false }

    /** Package names allowed to post to the island. Empty set = "allow all" (the current default
     *  behavior in NotificationSource, which doesn't filter yet — see P2-6b). */
    val allowedNotificationApps: Flow<Set<String>> =
        context.dataStore.data.map { it[KEY_ALLOWED_APPS] ?: emptySet() }

    suspend fun setForceDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_FORCE_DARK_THEME] = enabled }
    }

    suspend fun setAllowedNotificationApps(packages: Set<String>) {
        context.dataStore.edit { it[KEY_ALLOWED_APPS] = packages }
    }

    companion object {
        private val KEY_USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
        private val KEY_FORCE_DARK_THEME = booleanPreferencesKey("force_dark_theme")
        private val KEY_ALLOWED_APPS = stringSetPreferencesKey("allowed_notification_apps")
    }
}
