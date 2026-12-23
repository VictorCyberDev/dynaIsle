package com.dynaisle.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Placeholder Home dashboard (directive §7.2 "Home"). Real content (island status, active
 * activities, quick controls, preview) is Phase 3 work — this currently only proves navigation
 * actually works end-to-end, which is this phase's job, not the screen's final design.
 */
@Composable
fun HomeScreen(onOpenDiagnostics: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "DynaIsle — Home (placeholder, Phase 3 builds the real dashboard)")
        Button(onClick = onOpenDiagnostics) {
            Text(text = "Diagnostics")
        }
    }
}
