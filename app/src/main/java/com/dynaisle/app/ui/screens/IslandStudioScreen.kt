package com.dynaisle.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.dynaisle.app.data.IslandProfile
import com.dynaisle.app.data.SettingsRepository
import kotlinx.coroutines.launch

/**
 * Directive §7.2 "Island Studio" / §3.2 / PR-4.
 *
 * Phase 3 shipped only the two calibration-offset sliders (see docs/DECISIONS.md "2026-12-24 —
 * Phase 3 scope choices"), deliberately leaving shape/color/profiles out because shipping
 * decorative-looking sliders with no device to see the result risked directive §18's
 * "decorative controls" warning.
 *
 * Phase 6 ("Advanced personalisation", directive §16) adds exactly that: corner radius, an
 * accent-color swatch picker (a small fixed set of presets, not a full color wheel — directive
 * §7.1 "avoid... excessive settings clutter"), a reduce-motion toggle (directive §15/NFR-4), and
 * saved profiles (save the current Studio state under a name; list, apply, delete). The same
 * caveat as Phase 3 still applies: the *mechanism* (slider/toggle → DataStore → live overlay) is
 * verifiable without a device; whether the resulting look is actually good is not, and remains
 * tracked in docs/design/design-review-log.md.
 */
private val AccentPresets = listOf(
    0xFF1C1B1F.toInt() to "Default", // matches the overlay's original hardcoded black
    0xFFD0BCFF.toInt() to "Lavender",
    0xFF6750A4.toInt() to "Purple",
    0xFF386A20.toInt() to "Green",
    0xFFB3261E.toInt() to "Red",
    0xFFFFFFFF.toInt() to "White",
)

@Composable
fun IslandStudioScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()

    var offsetYDp by remember { mutableFloatStateOf(0f) }
    var offsetXDp by remember { mutableFloatStateOf(0f) }
    var cornerRadiusDp by remember { mutableFloatStateOf(SettingsRepository.DEFAULT_CORNER_RADIUS_DP.toFloat()) }
    var accentArgb by remember { mutableStateOf(SettingsRepository.DEFAULT_ACCENT_ARGB) }
    var loadedY by remember { mutableStateOf(false) }
    var loadedX by remember { mutableStateOf(false) }
    var loadedCorner by remember { mutableStateOf(false) }
    var loadedAccent by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }

    val reduceMotion by settingsRepository.reduceMotion.collectAsState(initial = false)
    val savedProfiles by settingsRepository.savedProfiles.collectAsState(initial = emptyList())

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
        launch {
            settingsRepository.cornerRadiusDp.collect {
                if (!loadedCorner) {
                    cornerRadiusDp = it.toFloat()
                    loadedCorner = true
                }
            }
        }
        launch {
            settingsRepository.accentColorArgb.collect {
                if (!loadedAccent) {
                    accentArgb = it
                    loadedAccent = true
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

        HorizontalDivider()
        Text(text = "Island Studio — appearance")

        Text(text = "Corner radius: ${cornerRadiusDp.toInt()} dp")
        Slider(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            value = cornerRadiusDp,
            valueRange = 8f..60f,
            onValueChange = { newValue ->
                cornerRadiusDp = newValue
                scope.launch { settingsRepository.setCornerRadiusDp(newValue.toInt()) }
            },
        )

        Text(text = "Accent color")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccentPresets.forEach { (argb, label) ->
                val isSelected = argb == accentArgb
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(argb), CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = CircleShape,
                            )
                            .clickable {
                                accentArgb = argb
                                scope.launch { settingsRepository.setAccentColorArgb(argb) }
                            },
                    )
                    Text(text = label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = "Reduce motion")
            Switch(
                checked = reduceMotion,
                onCheckedChange = { enabled ->
                    scope.launch { settingsRepository.setReduceMotion(enabled) }
                },
            )
        }

        HorizontalDivider()
        Text(text = "Saved profiles")
        Text(text = "Save the current position and appearance settings above as a named preset.")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(0.6f),
                value = newProfileName,
                onValueChange = { newProfileName = it },
                label = { Text("Profile name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )
            Button(
                onClick = {
                    val name = newProfileName.trim()
                    if (name.isNotEmpty()) {
                        scope.launch {
                            settingsRepository.saveProfile(
                                IslandProfile(
                                    name = name,
                                    offsetYDp = offsetYDp.toInt(),
                                    offsetXDp = offsetXDp.toInt(),
                                    cornerRadiusDp = cornerRadiusDp.toInt(),
                                    accentColorArgb = accentArgb,
                                ),
                            )
                        }
                        newProfileName = ""
                    }
                },
            ) {
                Text(text = "Save")
            }
        }

        if (savedProfiles.isEmpty()) {
            Text(
                text = "No saved profiles yet.",
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            savedProfiles.forEach { profile ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = profile.name, modifier = Modifier.padding(top = 10.dp))
                    Row {
                        TextButton(
                            onClick = {
                                scope.launch { settingsRepository.applyProfile(profile) }
                                offsetYDp = profile.offsetYDp.toFloat()
                                offsetXDp = profile.offsetXDp.toFloat()
                                cornerRadiusDp = profile.cornerRadiusDp.toFloat()
                                accentArgb = profile.accentColorArgb
                            },
                        ) { Text(text = "Apply") }
                        TextButton(
                            onClick = { scope.launch { settingsRepository.deleteProfile(profile.name) } },
                        ) { Text(text = "Delete") }
                    }
                }
            }
        }
    }
}
