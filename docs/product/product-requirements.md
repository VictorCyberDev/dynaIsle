# Product Requirements (v0.1 — Phase 1 baseline)

This is a first pass derived from the master directive + research docs. It will be revised as implementation surfaces real constraints (see `docs/DECISIONS.md` for the log of changes and why).

## Core experience requirements

| ID | Requirement | Source | Priority |
|---|---|---|---|
| PR-1 | The island presents in Compact, Minimal, and Expanded states, matching the Apple-benchmark state model (one activity "attached"/full, others demoted to Minimal, never multiple full-size activities competing for space) | directive §3.1, design-benchmark.md | Essential |
| PR-2 | An "alerting" update (e.g. a new notification arriving, a timer completing) triggers a temporary auto-expand, which auto-collapses back to Compact after a short interval | design-benchmark.md | Essential |
| PR-3 | Compact and Minimal presentations are **non-interactive except tap-to-open**; real controls (play/pause/skip, reply, dismiss) only exist in Expanded | design-benchmark.md | Essential |
| PR-4 | Camera-cutout position/size is calibrated per-device during onboarding, with a manual override UI (validated as necessary, not optional, by competitor research) | §3.2, §7.2, competitor-analysis.md | Essential |
| PR-5 | The island never renders without a currently-valid overlay permission; losing the permission mid-session gracefully tears down the overlay rather than crashing | §9, §8.3 | Essential |
| PR-6 | The architecture uses a single `ActivityCoordinator` as the only source of truth for "what is currently visible"; no platform adapter (notification/media/battery/timer) ever touches the overlay window directly | §8.2 (implemented: `core/ActivityCoordinator.kt`) | Essential |
| PR-7 | On Android 15+ targets, the app does not attempt to background-start its foreground service unless the overlay window is already visible or another documented exemption applies | android-platform-research.md (confirmed platform constraint) | Essential |
| PR-8 | Notification content is never written to logs, crash reports, or diagnostics in plaintext | §9 | Essential |
| PR-9 | The app does not request Accessibility Service permission for any core feature | §9, competitor-analysis.md (differentiation) | Essential |
| PR-10 | Per-app controls let the user choose which apps' notifications may reach the island | §6.1, feature-prioritisation.md | Essential |
| PR-11 | Media presentation reflects the actual active `MediaSession`; if multiple sessions exist, the coordinator picks one by a defined, documented rule (not "whichever happened to update last" silently) | §6.2 | Essential |
| PR-12 | Dark and light appearance are both fully supported at launch | §7.1 | Essential |
| PR-13 | ~~Calls and navigation/live-activity support are explicitly out of scope for the initial release~~ **SUPERSEDED 2026-12-26 (Phase 1/2 review pass):** Phase 1 scoped these out because no credible platform API path had been identified at the time (feature-prioritisation.md's "Experimental" bucket). Phase 5 research found one — `Notification.CATEGORY_CALL`/`Notification.CallStyle` and `Notification.CATEGORY_NAVIGATION`, both confirmed against the official API reference — matching directive §6.3/§6.6's "where supported, through legitimate Android APIs" framing exactly. Both are now implemented (see IMPLEMENTATION_TRACKER.md P5-1..P5-5, DECISIONS.md 2026-12-26 entry). Superseding a prior decision with new evidence, recorded rather than silently overwritten, per directive §22. | feature-prioritisation.md, DECISIONS.md | Superseded — implemented |

## Non-functional requirements

| ID | Requirement | Source |
|---|---|---|
| NFR-1 | No continuous polling loop runs when no activity is active (coordinator is event-driven, not timer-driven, except for expiry pruning which is cheap and infrequent) | §10, §8.3 — implemented in `ActivityCoordinator.pruneExpired()` |
| NFR-2 | The app functions with zero network permission for its core notification/media/charging/timer experience (local-first) | §9 |
| NFR-3 | Every permission requested has a written justification in `docs/security/permission-inventory.md` (written Phase 7, 2026-12-27 — see IMPLEMENTATION_TRACKER.md P7-3) | §9 |
| NFR-4 | Reduced-motion accessibility setting disables non-essential animation (implemented Phase 6 — see IMPLEMENTATION_TRACKER.md P6-3; not yet linked to the OS-level "Remove animations" setting, see design-review-log.md's accessibility review) | §3.3, §15 |

## Explicitly out of scope for v0.1 (see feature-prioritisation.md for full reasoning)
Accessibility-Service rendering path; in-place Compact/Minimal controls; deep per-navigation-app integration (turn-by-turn inside the island — basic CATEGORY_NAVIGATION content surfacing is now in scope and implemented, see PR-13); billing/monetisation (researched separately, not gating v0.1 architecture).
