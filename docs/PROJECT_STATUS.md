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
| 6 — Advanced personalisation | Complete, CI-green | P6-1..P6-5 |
| 7 — Performance, reliability, security | Directive's own §16 scope substantively complete | P7-1..P7-4, docs/security/*, docs/engineering/performance-strategy.md, docs/testing/performance-results.md, docs/research/android-compatibility-matrix.md |
| 8 — Commercial readiness | Directive's own §16 scope substantively complete, for Victor's chosen "free, no monetisation" path (billing deliberately excluded, not attempted) | P8-1..P8-5, docs/brand/*, docs/business/*, docs/legal/privacy-policy.md, docs/engineering/release-signing-guide.md |
| 9 — Release candidate | Not started | — |

## What actually works today (real, CI-confirmed, not aspirational)
- Central `ActivityCoordinator` (single source of truth, priority-ordered, expiry-pruned) — unit tested.
- Four platform adapters feeding it: Notification (incl. real Call/Navigation detection), Media, Battery, Timer — all submit-only, never touch the overlay directly (PR-6, verified by code review).
- A real `WindowManager` overlay with Compose rendering (Compact/Minimal-badge/Expanded), auto-expand/collapse, real tap-through, real controls (play/pause, dismiss, answer/decline/hang-up), Studio-customisable corner radius/accent color/reduce-motion (Phase 6).
- Onboarding, Settings (theme + per-app allow-list), Island Studio (2-axis calibration + corner radius + accent color + reduce-motion + saved profiles), Home (with live preview), Diagnostics — all wired to real `DataStore`-backed state, nothing decorative.
- Reboot recovery via `BootCompletedReceiver`; mid-session overlay-permission revocation and notification-listener disconnection are now both detected and handled gracefully (Phase 7).
- An automated test (`NotificationPrivacyLogTest`) now enforces that notification content never reaches logs, for `NotificationSource` (Phase 7).
- GitHub Actions CI (`:core:test`, `:app:testDebugUnitTest`, `:app:assembleDebug`) green on every push since the first successful run (one transient Robolectric-download flake on a doc-only commit, resolved by rerun — see DECISIONS.md).
- A property-driven release-signing scaffold and a baseline ProGuard ruleset exist in `app/build.gradle.kts`/`app/proguard-rules.pro`, with Victor's own step to generate the real keystore documented in `docs/engineering/release-signing-guide.md` — this agent deliberately never generates or holds that key (Phase 8).
- An original app icon (vector capsule/pill design, echoing the overlay's own compact silhouette) replaces the prior placeholder (Phase 8).
- A complete draft privacy policy, store listing, brand-strategy writeup (including the Apple "DYNAMIC ISLAND" trademark finding), and monetisation-strategy writeup all exist and are grounded in already-verified facts from earlier phases (Phase 8).

## What does NOT work / has never been attempted
- **No physical device or emulator has been used at any point.** Every "IMPLEMENTED — COMPILE-VERIFIED (CI)" row in the tracker means exactly that: it compiles and (where tests exist) passes in a JVM/Robolectric environment, never that it has been seen running on a real screen. No profiling/battery/frame-timing measurement has been possible for the same reason (`docs/testing/performance-results.md`).
- True Minimal dual-side cutout rendering (currently a count badge).
- Real cutout-geometry calibration defaults (current values are placeholders).
- The process-killed-while-running sub-case of background-service recovery (only the reboot sub-case is resolved).
- Any Google Play Billing/IAP code, purchase flow, or Pro-tier feature gate — Victor explicitly chose "free, no monetisation" for this release, so none of this was built or even scaffolded (Phase 8).
- Two named, unresolved accessibility gaps: the long-press-only expand gesture, and unlinked label/control pairs for screen readers (see docs/design/design-review-log.md's Phase 7 accessibility review).
- OEM background-restriction awareness in the UX (no in-app guidance for Xiaomi/Samsung/OnePlus-style autostart/battery-exemption settings yet — see docs/research/android-compatibility-matrix.md).
- Real store-listing screenshots (no device); a real keystore (Victor's own step, not done here); legal trademark clearance for "DynaIsle" (research only, not a legal opinion); the privacy policy's placeholder effective date and contact info (deferred to actual publication).

## Honesty note
This file, `IMPLEMENTATION_TRACKER.md`, and `DECISIONS.md` are kept in agreement as a deliberate
practice — if you find a contradiction between them, that's a bug in this project's own record-
keeping, report it rather than trusting whichever one you read first.
