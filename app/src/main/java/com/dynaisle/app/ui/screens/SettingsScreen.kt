package com.dynaisle.app.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dynaisle.app.data.SettingsRepository
import kotlinx.coroutines.launch

private data class InstalledApp(val packageName: String, val label: String)

/**
 * Directive §7.2 "Settings" / §16 Phase 3. Two real, wired controls — not placeholders:
 * - Dark theme override, read by MainActivity to pick DynaIsleTheme's `darkTheme` param.
 * - Per-app notification allow-list, read by DynaIsleApplication → NotificationSource (closes
 *   the P2-6b gap flagged since Phase 2). Empty selection = allow all apps (unchanged default).
 */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()

    var useSystemTheme by remember { mutableStateOf(true) }
    var forceDarkTheme by remember { mutableStateOf(false) }
    var allowedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }

    LaunchedEffect(Unit) {
        launch { settingsRepository.useSystemTheme.collect { useSystemTheme = it } }
        launch { settingsRepository.forceDarkTheme.collect { forceDarkTheme = it } }
        launch { settingsRepository.allowedNotificationApps.collect { allowedPackages = it } }
        launch {
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            installedApps = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                .map { resolveInfo ->
                    InstalledApp(
                        packageName = resolveInfo.activityInfo.packageName,
                        label = resolveInfo.loadLabel(pm).toString(),
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(24.dp)) {
        Text(text = "Settings")

        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Match system theme")
            Switch(
                checked = useSystemTheme,
                onCheckedChange = { checked ->
                    useSystemTheme = checked
                    scope.launch { settingsRepository.setUseSystemTheme(checked) }
                },
            )
        }
        if (!useSystemTheme) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "Dark theme")
                Switch(
                    checked = forceDarkTheme,
                    onCheckedChange = { checked ->
                        forceDarkTheme = checked
                        scope.launch { settingsRepository.setForceDarkTheme(checked) }
                    },
                )
            }
        }

        Text(
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
            text = if (allowedPackages.isEmpty()) {
                "Allowed apps: all apps (tap any app below to restrict)"
            } else {
                "Allowed apps: ${allowedPackages.size} selected"
            },
        )

        LazyColumn {
            items(installedApps, key = { it.packageName }) { app ->
                val checked = allowedPackages.isEmpty() || app.packageName in allowedPackages
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            // First-ever uncheck converts the implicit "allow all" (empty set)
                            // into an explicit list containing every app except this one, so a
                            // single tap has an immediately understandable effect either way.
                            val baseline = if (allowedPackages.isEmpty()) {
                                installedApps.map { it.packageName }.toSet()
                            } else {
                                allowedPackages
                            }
                            val updated = if (isChecked) baseline + app.packageName else baseline - app.packageName
                            allowedPackages = updated
                            scope.launch { settingsRepository.setAllowedNotificationApps(updated) }
                        },
                    )
                    Text(text = app.label)
                }
            }
        }
    }
}
