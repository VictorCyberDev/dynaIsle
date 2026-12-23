package com.dynaisle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier

/**
 * Placeholder Home screen entry point. Real screens (Home, Island Studio, Themes, Settings,
 * Onboarding — directive §7.2) are Phase 3 work; this exists only so the module has a valid
 * launcher activity and the project is buildable end-to-end from the first commit, per
 * directive §18 ("do not leave placeholder screens while declaring the feature complete" —
 * this is explicitly NOT declared complete; see docs/IMPLEMENTATION_TRACKER.md).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier) {
                    Text(text = "DynaIsle — scaffold, Phase 3 UI not yet built")
                }
            }
        }
    }
}
