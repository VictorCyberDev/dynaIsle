# Project Status

Directive §19 root-doc requirement. Did not exist before this review pass (2026-12-26) — status
has lived in `IMPLEMENTATION_TRACKER.md` (per-requirement) and `DECISIONS.md` (per-decision) but
never as a single top-level snapshot. This file is that snapshot; it will be rewritten (not
appended to) at the end of each future phase.

## Where DynaIsle actually stands

| Phase | Status | Evidence |
|---|---|---|
| 0 — Repo audit | Complete | docs/IMPLEMENTATION_TRACKER.md P0-1 |
| 1 — Research & product definition | Substantively complete; one deferred item (P1-2b, 5 more OSS repos) | docs/research/*, docs/product/* |
| 2 — Foundation & architecture | Complete, CI-green | P2-1..P2-10 |
| 3 — Premium interface foundation | First slice complete (reduced Island Studio scope, documented) | P3-1..P3-6 |
| 4 — Island engine | Directive's own §16 scope substantively complete | P4-1..P4-9 |
| 5 — Core integrations | Complete, CI-green (Calls/Navigation added 2026-12-26, superseding a Phase 1 scope call with new research) | P5-1..P5-5 |
| 6 — Advanced personalisation | **Starting now** | — |
| 7 — Performance, reliability, security | Not started | — |
| 8 — Commercial readiness | Not started | — |
| 9 — Release candidate | Not started | — |

## What actually works today (real, CI-confirmed, not aspirational)
- Central `ActivityCoordinator` (single source of truth, priority-ordered, expiry-pruned) — unit tested, 21 passing `:core` tests as of the last confirmed run.
- Four platform adapters feeding it: Notification (incl. real Call/Navigation detection), Media, Battery, Timer — all submit-only, never touch the overlay directly (PR-6, verified by code review).
- A real `WindowManager` overlay with Compose rendering (Compact/Minimal-badge/Expanded), auto-expand/collapse, real tap-through, real controls (play/pause, dismiss, answer/decline/hang-up).
- Onboarding, Settings (theme + per-app allow-list), a reduced Island Studio (2-axis calibration), Home (with live preview), Diagnostics — all wired to real `DataStore`-backed state, nothing decorative.
- Reboot recovery via `BootCompletedReceiver`.
- GitHub Actions CI (`:core:test`, `:app:testDebugUnitTest`, `:app:assembleDebug`) green on every push since the first successful run.

## What does NOT work / has never been attempted
- **No physical device or emulator has been used at any point.** Every "IMPLEMENTED — COMPILE-VERIFIED (CI)" row in the tracker means exactly that: it compiles and (where tests exist) passes in a JVM/Robolectric environment, never that it has been seen running on a real screen.
- True Minimal dual-side cutout rendering (currently a count badge).
- Real cutout-geometry calibration defaults (current values are placeholders).
- The process-killed-while-running sub-case of background-service recovery (only the reboot sub-case is resolved).
- Any billing, monetisation, branding, or store-listing work (Phase 8, not started).
- Any accessibility audit beyond source-level review (see docs/design/design-review-log.md).
- Security/privacy formal review docs (`docs/security/*`) — scoped to Phase 7, not yet written.

## Honesty note
This file, `IMPLEMENTATION_TRACKER.md`, and `DECISIONS.md` are kept in agreement as a deliberate
practice — if you find a contradiction between them, that's a bug in this project's own record-
keeping, report it rather than trusting whichever one you read first.
