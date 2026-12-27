package com.dynaisle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.dynaisle.app.data.SettingsRepository
import com.dynaisle.app.ui.AppNavHost
import com.dynaisle.app.ui.theme.DynaIsleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepository = SettingsRepository(applicationContext)
        setContent {
            // useSystemTheme defaults true (SettingsRepository's own default), so until the
            // user opens Settings and overrides it, this keeps following the system theme
            // exactly as before — forceDarkTheme only takes effect once useSystemTheme is false.
            val useSystemTheme by settingsRepository.useSystemTheme.collectAsState(initial = true)
            val forceDarkTheme by settingsRepository.forceDarkTheme.collectAsState(initial = false)
            val darkTheme = if (useSystemTheme) isSystemInDarkTheme() else forceDarkTheme

            // Deliberately NOT wiring the Studio accent colour into the app's own chrome here:
            // accentColorArgb's default (DEFAULT_ACCENT_ARGB) intentionally matches the overlay's
            // pre-Phase-6 hardcoded background so existing island appearance is unchanged until a
            // user opens Studio and picks a colour. Reusing that same value as MaterialTheme's
            // `primary` would make the app's buttons/sliders black by default — a real visual
            // regression, not a customisation. Theme.kt's accentColor param exists for a future,
            // deliberate "match app chrome to island colour" option; it isn't auto-applied here.
            DynaIsleTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }
}
