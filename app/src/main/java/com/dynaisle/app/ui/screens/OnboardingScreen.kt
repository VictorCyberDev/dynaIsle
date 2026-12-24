package com.dynaisle.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.dynaisle.app.diagnostics.DiagnosticsRepository
import com.dynaisle.app.overlay.IslandCoordinatorService

/**
 * Directive §7.2 "Onboarding" / §16 Phase 3. This is the only place in the app that can request
 * the two permissions IslandCoordinatorService needs (`SYSTEM_ALERT_WINDOW`,
 * `NotificationListenerService` binding) and the only caller of
 * `startForegroundService(IslandCoordinatorService)` — the service was implemented in Phase 4
 * but nothing called it until this screen existed.
 *
 * Both permissions are granted through system settings screens Android doesn't let an app skip
 * or auto-answer (by design), so this screen's job is explaining why each is needed and
 * re-checking state when the user returns — not pretending to grant them directly.
 */
@Composable
fun OnboardingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val diagnostics = remember { DiagnosticsRepository(context) }
    var snapshot by remember { mutableStateOf(diagnostics.snapshot()) }

    // Settings screens are separate Activities; there's no reliable result code for "granted"
    // from either one (overlay permission's result is unreliable across OEMs, and the
    // notification-listener settings screen returns no result at all), so re-read real state
    // every time this screen resumes instead of trusting the launcher's result.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                snapshot = diagnostics.snapshot()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { snapshot = diagnostics.snapshot() }

    val notificationListenerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { snapshot = diagnostics.snapshot() }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Set up DynaIsle")
        Text(
            text = "DynaIsle needs two permissions to show the island overlay: " +
                "\"Display over other apps\" (so it can draw around the camera cutout) and " +
                "notification access (so it knows what to show there).",
        )

        Text(
            text = if (snapshot.canDrawOverlays) "✓ Overlay permission granted" else "✗ Overlay permission not granted",
        )
        if (!snapshot.canDrawOverlays) {
            Button(onClick = {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                )
                overlayPermissionLauncher.launch(intent)
            }) {
                Text(text = "Grant overlay permission")
            }
        }

        Text(
            text = if (snapshot.notificationListenerEnabled) {
                "✓ Notification access granted"
            } else {
                "✗ Notification access not granted"
            },
        )
        if (!snapshot.notificationListenerEnabled) {
            Button(onClick = {
                notificationListenerLauncher.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }) {
                Text(text = "Grant notification access")
            }
        }

        if (snapshot.canDrawOverlays) {
            // Notification access is not strictly required to start the service — the overlay
            // can still show media/timer/charging activities without it — so this button is
            // gated only on the permission IslandCoordinatorService itself checks before adding
            // the overlay view (Settings.canDrawOverlays, see its onCreate/onStartCommand).
            Button(onClick = {
                val serviceIntent = Intent(context, IslandCoordinatorService::class.java)
                ContextCompat.startForegroundService(context, serviceIntent)
            }) {
                Text(text = "Start DynaIsle")
            }
            Button(onClick = {
                context.stopService(Intent(context, IslandCoordinatorService::class.java))
            }) {
                Text(text = "Stop DynaIsle")
            }
        }
    }
}
