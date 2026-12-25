# Decisions Log

## 2026-12-23 — Baseline architecture direction
- **Decision:** Build DynaIsle as a native Kotlin + Jetpack Compose app, `minSdk 31` (Android 12+), `compileSdk`/`targetSdk 35`, with a single central activity-coordination service owning one overlay window (directive §8.2), fed by typed events from per-source platform adapters (notification, media, battery, timer; calls/navigation deferred).
- **Why:** Matches the most architecturally mature MIT-licensed reference found in open-source research (`ajitpal/dynamic-island-android`), avoids the Accessibility-Service approach used by the category leader (a confirmed trust/Play-policy liability), and is consistent with confirmed Android 15+ restrictions requiring a visible overlay before a background foreground-service start is allowed.
- **Alternative considered:** Accessibility-Service-based rendering (what dynamicSpot does). Rejected — directive §9 explicitly disallows this as an unjustified shortcut, and it's the dominant competitor's documented weak point, not something to copy.

## 2026-12-23 — Repo access and attribution
- **Decision:** Work directly in `VictorCyberDev/dynaIsle` with push access, committing docs/scaffolding incrementally rather than batching everything into one commit.
- **Why:** Victor asked to commit as we go rather than review a local diff first.

## 2026-12-24 — Phase 1/2 review pass (requested audit)
- **Review performed:** Re-examined all Phase 1 docs (`docs/research/*.md`, `docs/product/*.md`) for presence/coherence against the directive's own Phase 1 deliverable list, and all Phase 2 code (`:core`, `:app` adapters, theme/navigation/persistence/diagnostics) against `docs/IMPLEMENTATION_TRACKER.md`'s own claims.
- **Finding — Phase 1:** All 6 research docs and 4 product docs exist, each sourced from a real, named action (live web search, actual `git clone` + LICENSE read, official Android docs) rather than invented. The one acknowledged gap (P1-2b, 5 additional open-source repos) remains openly DEFERRED, not silently dropped. No internal contradictions found between competitor-analysis → positioning → product-requirements → acceptance-criteria chain.
- **Finding — Phase 2:** All code files the tracker claims exist, do exist, and all compile + pass tests per real CI runs (not re-asserted from memory — confirmed again via `gh api` against run IDs already logged in the tracker). No decorative/non-functional code found at the time of this review.
- **Gap identified and acted on:** `NotificationSource` previously had no per-app filtering even though `SettingsRepository.allowedNotificationApps` existed — a storage field with nothing reading it. This review closes that gap (see Phase 3 entry below) rather than leaving a setting that would do nothing.
- **Conclusion:** Phase 1 and Phase 2 are substantively complete and consistent with their own documented status. Proceeding to Phase 3 (premium interface foundation) and deepening Phase 4 (overlay engine) per Victor's request.

## 2026-12-24 — Phase 3 scope choices
- **Decision:** Build Onboarding (permission requests + start/stop), Settings (dark-theme toggle + per-app notification allow-list, now actually enforced by `NotificationSource`), and a minimal "Island Studio" screen limited to vertical calibration offset (persisted, and actually read by `IslandCoordinatorService` to reposition the live overlay).
- **Why:** Directive §18 forbids decorative controls that don't do anything. Full Island Studio (shape/size/color customization) and a full per-app icon-based picker both depend on richer design-system work and real device testing to be meaningful; building them now would risk sliders/toggles with no real effect. Calibration offset was built end-to-end (UI → DataStore → service reads it reactively) specifically because it's simple enough to wire for real in this environment.
- **Deferred, explicitly:** Horizontal calibration, shape/corner-radius customization, accent color theming, full Island Studio live-canvas editor — all left for a later pass once real device feedback on default positioning is available.

## 2026-12-25 — Completing Phase 3/4 per directive's own scope

**Phase 4 deepening (requested: "complete all stage 3 and 4"):**
- **Minimal state:** implemented as a secondary-activity-count badge next to Compact ("+N"), backed by a new `ActivityCoordinator.activeActivities` StateFlow (core, tested). Not true dual-side cutout positioning — that needs two independent `WindowManager` views and a real device to verify placement against; building it blind risks the exact "decorative/unverifiable" trap directive §18 warns about. Documented as a known simplification in `IslandOverlayContent.kt`'s doc comment, not silently assumed to be the real thing.
- **Auto-expand-on-alert / auto-collapse:** implemented via a new pure, clock-injectable `AlertAutoExpand` class in `:core` (fully unit-tested — new-id triggers, same-id-in-place doesn't, window expiry, first-ever activity) — kept out of the Compose layer specifically so the timing logic is testable at all.
- **Real tap-through + real Expanded controls:** closes both gaps flagged since Phase 4 began. `NotificationSource` now tracks each notification's real `contentIntent` and can fire it (open) or call back into `DynaIsleNotificationListenerService.cancelNotification` (dismiss) — cancelling the *real* notification, not just the island's local copy. `MediaSource` now tracks the controller currently represented and exposes `togglePlayPause()` via its real `MediaController.transportControls`. A new `ActivityActions` interface (app layer) keeps `IslandOverlayContent` from depending on any specific adapter — it only knows "open/dismiss/toggle-play-pause", not which class implements each.
- **Interaction model change:** tap on Compact now opens the host app (real tap-through) rather than toggling expand/collapse (the earlier placeholder). Long-press now manually expands. This is a documented design choice (see `IslandOverlayContent.kt`), not a byte-for-byte copy of Apple's gesture model, since Apple's own uses a system-level long-press affordance we have no equivalent hook for.
- **Horizontal calibration** added alongside the existing vertical offset (same wiring pattern: DataStore → reactive `WindowManager.updateViewLayout`), since it's equally mechanical to verify even without a device providing the *right* values.
- **`BOOT_COMPLETED` background-restart — reboot sub-case resolved and implemented.** Re-researched rather than left blocked: official docs confirm `BOOT_COMPLETED` is itself an exemption from the background-FGS-start restriction, and Android 15's `BOOT_COMPLETED`-specific type restriction doesn't include `specialUse`. See `docs/research/android-platform-research.md`'s 2026-12-25 update and `BootCompletedReceiver`. The *other* sub-case (process killed while the device stays on) remains genuinely open — official docs don't resolve it either way, and this is stated plainly rather than guessed at.
- **Full-charge surfacing** (`Charging.isFull`) turned out to already be implemented from the prior session; this pass added the missing test case rather than re-implementing it.

**What "complete" does NOT mean here, stated plainly:** every item above is compile/test-verified only (CI), not device-verified. Device-dependent items explicitly NOT attempted because they cannot be verified without a physical device, per directive's own anti-fabrication rules (§2, §18):
- Real cutout-geometry calibration defaults (current defaults are a placeholder, not derived from any device measurement).
- True Minimal dual-side rendering.
- Whether the tap/long-press interaction actually feels right, whether animations (`AnimatedContent`) render smoothly, whether `specialUse` FGS type passes current Play Console review.
- The process-killed-while-running background-restart sub-case.
- Phases 5–9 (personalization, performance/security hardening, commercial readiness, release candidate) remain entirely unstarted — "complete Phase 3 and 4" was the scope of this pass, not the whole directive.

## Open decisions (not yet made — flagged per directive §22, not silently deferred)
- Product name "DynaIsle" — not yet researched for trademark/Play-naming conflicts (directive §13). Continuing to use it as a working name per directive §1.
- Monetisation split and pricing (§12) — needs its own research pass; not invented here.
- minSdk floor of 31 is a provisional engineering call based on open-source precedent, not yet cross-checked against Play Store's current device-distribution data.
