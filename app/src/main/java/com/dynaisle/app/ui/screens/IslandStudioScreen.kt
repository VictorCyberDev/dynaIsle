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
 * docs/DECISIONS.md "2026-12-24 — Phase 3 scope choices"). Both position axes (vertical and
 * horizontal) are wired end-to-end (slider → DataStore → IslandCoordinatorService repositioning
 * the live overlay), because position is simple enough to verify the *mechanism* of without a
 * device, even though the *right default values* still need one. Shape/size/color remain
 * deliberately out of scope — shipping sliders for those with no way to see the result would risk
 * exactly the "decorative controls" directive §18 forbids.
 */
@Composable
fun IslandStudioScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()

    var offsetYDp by remember { mutableFloatStateOf(0f) }
    var offsetXDp by remember { mutableFloatStateOf(0f) }
    var loadedY by remember { mutableStateOf(false) }
    var loadedX by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            settingsRepository.calibrationOffsetDp.collect {
                if (!loadedY) {
                    offsetYDp = it.toFloat()
                    loadedY = true
                }
            }
        }
        launch {
            settingsRepository.calibrationOffsetXDp.collect {
                if (!loadedX) {
                    offsetXDp = it.toFloat()
                    loadedX = true
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Island Studio — position")
        Text(
            text = "Adjust if the island sits in the wrong place relative to your camera cutout. " +
                "This updates the running overlay immediately if DynaIsle is active.",
        )

        Text(text = "Vertical offset: ${offsetYDp.toInt()} dp")
        Slider(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            value = offsetYDp,
            valueRange = -40f..100f,
            onValueChange = { newValue ->
                offsetYDp = newValue
                scope.launch { settingsRepository.setCalibrationOffsetDp(newValue.toInt()) }
            },
        )

        Text(text = "Horizontal offset: ${offsetXDp.toInt()} dp")
        Slider(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            value = offsetXDp,
            valueRange = -60f..60f,
            onValueChange = { newValue ->
                offsetXDp = newValue
                scope.launch { settingsRepository.setCalibrationOffsetXDp(newValue.toInt()) }
            },
        )
    }
}
