package com.dynaisle.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dynaisle.app.DynaIsleApplication
import com.dynaisle.app.overlay.IslandOverlayContent

/**
 * Home dashboard (directive §7.2 "Home"). Includes a real live preview (not a mockup image): it
 * embeds the exact same `IslandOverlayContent` composable the overlay service renders, reading
 * from the same `ActivityCoordinator`, inside a simulated phone-top strip — directive §7.2's
 * "live preview wherever technically possible" without needing the overlay or a device running.
 */
@Composable
fun HomeScreen(
    onOpenDiagnostics: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenIslandStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = DynaIsleApplication.from(context)
    val coordinator = app.activityCoordinator

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "DynaIsle")

        Text(text = "Live preview")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color.Black),
            contentAlignment = Alignment.TopCenter,
        ) {
            IslandOverlayContent(coordinator = coordinator, activityActions = app.activityActions)
        }
        Text(
            text = "This mirrors exactly what the real overlay renders — same component, same " +
                "live data. It's empty when nothing is active (no notification/media/timer/" +
                "charging event right now).",
        )

        Button(onClick = onOpenOnboarding) { Text(text = "Setup / permissions") }
        Button(onClick = onOpenIslandStudio) { Text(text = "Island Studio") }
        Button(onClick = onOpenSettings) { Text(text = "Settings") }
        Button(onClick = onOpenDiagnostics) { Text(text = "Diagnostics") }
    }
}
