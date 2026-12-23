# Positioning & Differentiation (Phase 1 synthesis)

Based on `docs/research/competitor-analysis.md` and `docs/research/open-source-audit.md`.

## Positioning
**DynaIsle: a privacy-first, overlay-window Dynamic Island for Android — built on supported platform APIs, not Accessibility Service tricks.**

## Why this wedge, specifically
1. **The category leader's biggest technical/trust liability is confirmed, not assumed.** dynamicSpot — the dominant app by install count — documents itself as using `AccessibilityService` to render its popup, which a security-focused outlet flagged years ago and which conflicts with this directive's own §9 instruction against unjustified Accessibility Service use. A `SYSTEM_ALERT_WINDOW`-based overlay (the architecture this directive specifies) is both more aligned with Play's expectations and a legitimate, honest differentiator in store copy and privacy disclosures.
2. **No competitor found does calls or navigation well.** This is corroborated by the competitor research (coverage of 5+ apps, none advertising deep call/nav integration) — meaning the directive's "don't over-invest in features 6.3/6.6 early" guidance and "this is a genuine gap" can both be true: start without them, but they're a believable later differentiator, not a crowded one.
3. **Calibration-as-a-core-feature is validated, not invented.** Two separate competitors (dynamicSpot, NotiGuy) ship dedicated camera-hole calibration flows — this directive's "Island Studio" (§7.2) is matching, not guessing at, proven user demand.
4. **The most architecturally mature open-source reference (`ajitpal/dynamic-island-android`, MIT) already validates a modular, typed-event, multi-activity-source design** — giving real-world confirmation that the directive's central-coordinator approach (§8.2) is buildable, not just theoretically clean.

## What this means for Phase 2+ (non-binding for ordinary engineering calls, binding for brand/positioning copy)
- Store listing and in-app privacy copy should foreground "no Accessibility Service, local-first processing" as a stated differentiator — but only once that's actually true of the shipped build (never claim it before it's implemented and verified, per directive §22).
- Free tier should include full notification + media + charging + timer experience (matches the freemium norm found across competitors); Pro tier is the natural home for lock-screen presentation, advanced calibration, and (later) premium themes — mirroring what the market has already validated users will pay for.
- Calls and navigation/live-activities are explicitly **deferred, not rejected** — they're real differentiators once the core experience is solid, not a launch requirement.
