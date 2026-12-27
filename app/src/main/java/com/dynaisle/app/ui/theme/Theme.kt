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
    // Phase 6 "Studio customisation" accent override (directive §16/§7.2). Null keeps the
    // existing neutral default above untouched — the app's own chrome isn't meant to be
    // re-themed, only `primary` is overridden so interactive accents (buttons, sliders, the
    // overlay's own accent, via IslandOverlayContent) can follow the user's chosen colour.
    accentColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val baseScheme = if (darkTheme) DarkColors else LightColors
    val colorScheme = if (accentColor != null) baseScheme.copy(primary = accentColor) else baseScheme
    MaterialTheme(colorScheme = colorScheme, content = content)
}
