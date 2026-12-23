package com.dynaisle.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dynaisle.app.diagnostics.DiagnosticsRepository

/**
 * Directive §7.2 "Diagnostics" — real permission-status content (not a placeholder), since
 * DiagnosticsRepository already exists and is simple enough to wire up now rather than stub.
 * Per PR-8, shows only boolean permission state, never notification content.
 */
@Composable
fun DiagnosticsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var snapshot by remember {
        mutableStateOf(DiagnosticsRepository(context).snapshot())
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = "Overlay permission: ${if (snapshot.canDrawOverlays) "granted" else "not granted"}")
        Text(
            text = "Notification access: " +
                if (snapshot.notificationListenerEnabled) "granted" else "not granted",
        )
        Text(text = "(Requesting permissions is Phase 3 onboarding work — this screen only reports current state.)")
    }
}
