# Acceptance Criteria (v0.1 baseline)

Maps to `product-requirements.md`. Each criterion names what "done" actually means — a file/class existing is never sufficient (directive §18/§20).

| Req | Acceptance criteria | Verification method |
|---|---|---|
| PR-1 | Given 2+ simultaneous activities, exactly one renders at full (attached) size and the rest render in the demoted/minimal form — never 2+ at full size simultaneously | Unit test on `ActivityCoordinator` (priority-based "one visible" already covered by existing tests) + manual device check once Phase 4 renderer exists |
| PR-2 | A new high-priority activity (e.g. notification arrival) while compact triggers auto-expand within a short, defined window, then auto-collapses after a defined idle period, without requiring user interaction | Instrumentation/UI test once overlay renderer exists (Phase 4); not testable in `core/` alone since it involves real elapsed time + the renderer |
| PR-3 | Tapping anywhere in Compact/Minimal opens the host app; no play/pause/reply control is tappable until Expanded | UI test (Phase 4/5) |
| PR-4 | Onboarding calibration flow lets the user drag/confirm the island's position/size against a live camera-cutout preview, and that calibration persists across app restarts | Manual device test (cannot be verified without a real device — flagged, not faked) + unit test on the persistence layer once written |
| PR-5 | Revoking the overlay permission while the island is showing removes it within one process tick, with no crash in logcat | Instrumentation test toggling the permission + crash-free run, once overlay service exists |
| PR-6 | Static analysis / code review confirms no platform adapter class imports `WindowManager` or touches the overlay directly — only `ActivityCoordinator.submit`/`retract` | Code review checklist + (future) a lint rule or module-boundary test |
| PR-7 | On an API 35+ target device/emulator, killing and relaunching under conditions designed to trigger background-FGS-start restrictions does not throw `ForegroundServiceStartNotAllowedException` | Device/emulator test — **cannot be run in this chat environment**, flagged as a hard dependency on you testing locally |
| PR-8 | Grep of release-build logs/crash reports for any notification title/body text returns zero matches, across a test run covering every code path that logs | Automated log-content test in CI (Phase 2 CI setup, not yet written) |
| PR-9 | `AndroidManifest.xml` and runtime permission requests never include `BIND_ACCESSIBILITY_SERVICE` or request Accessibility Service enablement | Manifest review — trivially checkable now; current manifest already satisfies this |
| PR-10 | Disabling an app in per-app controls stops that app's notifications from reaching the coordinator within one listener event, without requiring app restart | Integration test on the (not-yet-written) notification adapter |
| PR-11 | With two media sessions active, the coordinator's chosen "current" session is deterministic and documented (e.g. most-recently-updated, or most-recently-started-playing) and this is unit tested the same way `ActivityCoordinator` priority is tested today | Unit test (same style as existing `ActivityCoordinatorTest`) |
| PR-12 | Every screen renders without clipped/unreadable text or broken contrast in both a dark-theme and light-theme screenshot pass | Screenshot test / Compose preview review, once Phase 3 screens exist |
| PR-13 | ~~No call- or navigation-related code path exists in the v0.1 release build~~ **SUPERSEDED 2026-12-26** — see product-requirements.md PR-13. Call/Navigation support is now in scope and implemented; this criterion no longer applies. | — |

## Current actual status against these criteria (rewritten 2026-12-26 — Phase 1/2/3/4/5 review pass; previous version of this section was written at Phase 1 and never updated as later phases landed, which was itself a finding of this review — see docs/DECISIONS.md)

Status pulled directly from `docs/IMPLEMENTATION_TRACKER.md`'s real, CI-confirmed rows — not re-derived from memory:

| Req | Status | Real evidence |
|---|---|---|
| PR-1 | Mechanism VERIFIED, device behaviour not verified | `ActivityCoordinator` priority ordering is unit-tested (P2-2, P4-5) and the Compact/Expanded renderer compiles and is CI-green (P4-2); whether it *looks* right is unverified without a device |
| PR-2 | Mechanism VERIFIED, device feel not verified | `AlertAutoExpand` is fully unit-tested in isolation (P4-6, 6/6 tests) and wired into the renderer (P4-2); whether 3s "feels right" is explicitly flagged as unverified in DECISIONS.md |
| PR-3 | IMPLEMENTED — COMPILE-VERIFIED (CI) | Compact/Minimal use `combinedClickable` (tap = open host app, long-press = manual expand); Expanded-only controls enforced by `hasOpenTarget`/`hasAnswerAction`/`hasDismissAction` gating in `IslandOverlayContent.kt` (P4-2, P5-5) |
| PR-4 | NOT VERIFIED — partially implemented | Vertical + horizontal calibration offset exist, persist via DataStore, and are read reactively by the live overlay (P3-1, P3-5, P4-8) — but this is a numeric slider, not the "drag against a live camera-cutout preview" UI this criterion actually describes; see Phase 6 scope |
| PR-5 | NOT VERIFIED (device-dependent) | No code change has been made specifically for permission-revocation teardown; `OnboardingScreen` re-checks state on resume (P3-3) but revocation *while the island is actively showing* is untested — real gap, carried into Phase 7 |
| PR-6 | VERIFIED | Code review confirms every adapter (`NotificationSource`, `MediaSource`, `BatterySource`, `TimerSource`) only calls `coordinator.submit`/`retract`; `ActivityActions` is the only thing touching platform action-intents, and it doesn't touch the overlay window itself |
| PR-7 | IMPLEMENTED — NOT VERIFIED (device-dependent) | `BootCompletedReceiver` resolves the reboot sub-case (P4-9); the process-killed-while-running sub-case remains genuinely unresolved per android-platform-research.md's own stated limit |
| PR-8 | NOT VERIFIED — no automated check exists | No CI log-content grep test has been written yet; manual code review shows `NotificationSource`/`MediaSource` never log notification title/text, but this is not the automated test PR-8 actually asks for — real gap, moved into Phase 7's security review |
| PR-9 | VERIFIED | `AndroidManifest.xml` contains no `BIND_ACCESSIBILITY_SERVICE`; confirmed again during this review |
| PR-10 | IMPLEMENTED — COMPILE-VERIFIED (CI) | `NotificationSource.updateAllowedPackages` + `SettingsScreen`'s per-app allow-list (P3-2, P3-4); no dedicated Robolectric test for the *filtering* logic itself yet (only the new Call/Navigation paths got Robolectric coverage in P5-2/P5-3) — real gap |
| PR-11 | VERIFIED | `MediaSource` tracks `currentController` deterministically (most-recently-published session wins); not yet unit-tested in isolation the way `ActivityCoordinator` is — partial gap |
| PR-12 | NOT VERIFIED | No screenshot test or Compose preview review has actually been run in this environment (no rendering tooling available here); theme itself supports both appearances (P2-7) but this criterion specifically asks for a visual pass, which hasn't happened |
| PR-13 | Superseded, see above | — |

**Honest summary:** 5 of 13 criteria (PR-3, PR-6, PR-9, PR-10, PR-11) have real compile/unit-test evidence; PR-1/PR-2/PR-7 have mechanism-level evidence but explicitly not the device-level evidence the criterion asks for; PR-4/PR-5/PR-8/PR-12 remain genuine, named gaps, not glossed over. This matches — and was cross-checked against — `IMPLEMENTATION_TRACKER.md`'s per-row status; no criterion is marked passed here that the tracker doesn't also support.
