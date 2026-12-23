# Decisions Log

## 2026-12-23 — Baseline architecture direction
- **Decision:** Build DynaIsle as a native Kotlin + Jetpack Compose app, `minSdk 31` (Android 12+), `compileSdk`/`targetSdk 35`, with a single central activity-coordination service owning one overlay window (directive §8.2), fed by typed events from per-source platform adapters (notification, media, battery, timer; calls/navigation deferred).
- **Why:** Matches the most architecturally mature MIT-licensed reference found in open-source research (`ajitpal/dynamic-island-android`), avoids the Accessibility-Service approach used by the category leader (a confirmed trust/Play-policy liability), and is consistent with confirmed Android 15+ restrictions requiring a visible overlay before a background foreground-service start is allowed.
- **Alternative considered:** Accessibility-Service-based rendering (what dynamicSpot does). Rejected — directive §9 explicitly disallows this as an unjustified shortcut, and it's the dominant competitor's documented weak point, not something to copy.

## 2026-12-23 — Repo access and attribution
- **Decision:** Work directly in `VictorCyberDev/dynaIsle` with push access, committing docs/scaffolding incrementally rather than batching everything into one commit.
- **Why:** Victor asked to commit as we go rather than review a local diff first.

## Open decisions (not yet made — flagged per directive §22, not silently deferred)
- Product name "DynaIsle" — not yet researched for trademark/Play-naming conflicts (directive §13). Continuing to use it as a working name per directive §1.
- Monetisation split and pricing (§12) — needs its own research pass; not invented here.
- minSdk floor of 31 is a provisional engineering call based on open-source precedent, not yet cross-checked against Play Store's current device-distribution data.
