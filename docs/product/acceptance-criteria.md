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
| PR-13 | No call- or navigation-related code path exists in the v0.1 release build (confirms the scope boundary is real, not just documented) | Code review / build-variant check |

## Current actual status against these criteria
As of this commit: **PR-6, PR-9 are the only ones with any real evidence** (PR-6 by code review of the current, small `core/` module; PR-9 by manifest inspection) — both are IMPLEMENTED — NOT VERIFIED in `docs/IMPLEMENTATION_TRACKER.md` since even these haven't been confirmed by an actual build/lint run in this environment. Everything else is pending implementation work this tracker will update as it lands. No criterion here is marked passed without the evidence column in the tracker actually showing why.
