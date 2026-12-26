# Feature Prioritisation

Synthesized from `docs/research/competitor-analysis.md`, `open-source-audit.md`, `android-platform-research.md`, and `design-benchmark.md`.

## 1. Essential launch features
- Compact / Minimal / Expanded island states with the demote-not-crowd multi-activity model (validated by Apple's own Minimal-state precedent; already modeled in `core/ActivityCoordinator`).
- Notification display with reply/mark-read actions where the source notification actually exposes them (never simulated — directive §6.1).
- Media session integration: artwork, title/artist, play/pause/skip, progress — but **controls live in Expanded only**, matching the Apple benchmark's "no interactive buttons in compact/minimal" rule. This is a scope-narrowing decision, not a feature cut.
- Charging/battery presentation (simple, high-glance-value, low engineering risk).
- Timer/countdown with start/pause/resume/cancel.
- Camera-cutout calibration flow in onboarding — validated as core, not optional, by two separate competitors (dynamicSpot, NotiGuy) shipping dedicated calibration UI.
- Permission-justified onboarding (overlay + notification access, explained before requested — directive §9/§7.2).
- Dark/light theme support.

## 2. High-value differentiators
- **"No Accessibility Service" as a stated, verifiable privacy claim** — directly targets the category leader's confirmed weak point. Must not be claimed in store copy until actually true of the shipped build.
- Per-app notification controls (which apps may trigger the island) — table stakes among privacy-conscious users, under-emphasized by some competitors per research.
- Multiple saved Island Studio presets/themes.
- Alert-triggers-expand-then-auto-collapse transition pattern (from the Apple benchmark) as a polish differentiator over competitors' more basic resize behavior.

## 3. Advanced features
- Advanced Island Studio controls (position/shape/transparency granularity beyond basic calibration).
- Premium theme packs.
- Deeper per-app activity-style customization.

## 4. Experimental features
- **Call presentation — MOVED to High-value differentiator / implemented, 2026-12-26.** Originally placed here because no credible platform API path had been identified (no CallKit equivalent, and READ_PHONE_STATE/InCallService would conflict with §9's permission-minimalism rule). Phase 5 research confirmed `Notification.CATEGORY_CALL` + `Notification.CallStyle` (API 31+, within minSdk) as a legitimate, documented path requiring zero new permissions — matching §6.3's "where supported, through legitimate Android APIs" exactly. Implemented; see IMPLEMENTATION_TRACKER.md P5-1/P5-2.
- **Navigation/live-activity support — MOVED to High-value differentiator / implemented, 2026-12-26.** Same resolution via `Notification.CATEGORY_NAVIGATION` content surfacing (title/text only, no per-app integration — the "deep" version below remains correctly out of scope). See P5-1/P5-3.
- Nothing-OS-style physical LED / Glyph sync (idea surfaced by Dot-Island research, independently reimplementable — the *idea* isn't licensed, only Dot-Island's *code* is restricted).

## 5. Unsupported or rejected (for now)
- Accessibility-Service-based rendering — rejected on both policy-risk and differentiation grounds (directive §9, competitor-analysis.md).
- In-place playback controls in Compact/Minimal states — rejected per the Apple design benchmark's own rule, not a platform limitation.
- Deep per-navigation-app integration (e.g., full turn-by-turn inside the island) — no public API path found to support this credibly; revisit only if a specific supported API is identified.

## Every directive requirement must land somewhere
Every §6 feature group above has an explicit bucket (1–5); none were silently dropped. Calls and navigation specifically moved from "core requirement" framing in the raw directive to **Experimental**, with the reasoning (no credible platform API, no competitor doing it well either) recorded here rather than silently deprioritized.
