package com.dynaisle.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Design-system FOUNDATION only (directive §16 Phase 2 "Design system foundation" — the real
 * visual identity is directive §13/Phase 8, docs/brand/brand-strategy.md, not yet written).
 * This exists so the app has a real Material3 theme (dark AND light, directive §7.1/PR-12)
 * instead of the legacy `android:Theme.Material` placeholder it started with — not to make any
 * final brand decisions.
 *
 * Deliberately restrained, near-neutral palette for now: directive §7.1 explicitly warns
 * against "random colourful cards" and unexplained visual choices before there's a real design
 * system to justify them.
 */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
)

@Composable
fun DynaIsleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colorScheme, content = content)
}
