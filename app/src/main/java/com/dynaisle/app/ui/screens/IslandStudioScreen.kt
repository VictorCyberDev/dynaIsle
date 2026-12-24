package com.dynaisle.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dynaisle.app.data.SettingsRepository
import kotlinx.coroutines.launch

/**
 * Directive §7.2 "Island Studio" / §3.2 / PR-4 — deliberately narrow for this pass (see
 * docs/DECISIONS.md "2026-12-24 — Phase 3 scope choices"). Only the vertical offset axis, because
 * it's the one piece that can be wired end-to-end (slider → DataStore →
 * IslandCoordinatorService repositioning the live overlay) without a real device to calibrate
 * against for shape/size/color. Shipping sliders for those now, with no device to verify they
 * visually land right, would risk exactly the "decorative controls" directive §18 forbids.
 */
@Composable
fun IslandStudioScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()

    var offsetDp by remember { mutableFloatStateOf(0f) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsRepository.calibrationOffsetDp.collect {
            if (!loaded) {
                offsetDp = it.toFloat()
                loaded = true
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Island Studio — vertical position")
        Text(
            text = "Adjust if the island sits too high or low relative to your camera cutout. " +
                "This updates the running overlay immediately if DynaIsle is active.",
        )
        Text(text = "Offset: ${offsetDp.toInt()} dp")
        Slider(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            value = offsetDp,
            valueRange = -40f..100f,
            onValueChange = { newValue ->
                offsetDp = newValue
                scope.launch { settingsRepository.setCalibrationOffsetDp(newValue.toInt()) }
            },
        )
    }
}
