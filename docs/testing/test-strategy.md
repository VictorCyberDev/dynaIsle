# Test Strategy

Directive §14/§19. Did not exist as a dedicated file before this review pass (2026-12-26) — the
actual testing approach has been real and consistently applied since Phase 2, just never written
down as its own document. This describes what has actually been done, not an aspirational plan.

## What substitutes for what, in this environment

| Directive's ask (§14) | What this project actually has | Why |
|---|---|---|
| Unit tests (§14.1) | `:core` JUnit tests (`ActivityCoordinatorTest`, `TimerSourceTest`, `AlertAutoExpandTest`) | `:core` has zero Android dependencies by design (§8.1), so plain JUnit runs anywhere, including this environment |
| Integration tests (§14.2) | Robolectric tests in `:app` (`BatterySourceTest`, `NotificationSourceTest`) | Robolectric simulates the Android framework (API 34-pinned, see `robolectric.properties`) well enough to exercise real `BroadcastReceiver`/`NotificationListenerService`-adjacent code in a JVM, without a device |
| UI tests (§14.3) | **Not implemented** | Compose UI testing needs an instrumented environment (device/emulator) this chat session does not have; see Blocker B-1 in `RISKS_AND_BLOCKERS.md` |
| End-to-end scenarios (§14.4) | **Not implemented** | Same device dependency as UI tests |
| Physical device testing (§14.5) | **Not done, explicitly** | No device supplied yet (B-1); this is the single largest open testing gap in the project |
| CI (not named in §14, but used throughout) | GitHub Actions (`.github/workflows/ci.yml`): `:core:test` → `:app:testDebugUnitTest` → `:app:assembleDebug` on every push to `main` | Substitutes for local `gradle`/`./gradlew`, which this environment's network sandbox blocks (B-2) |

## What "VERIFIED" actually means in this project's tracker
A tracker row is marked VERIFIED only after a real CI run has been polled via `gh api` (never
assumed from a push succeeding) and its job-level or raw-log output confirms the specific claim —
e.g. a named test method passing, not just "the build succeeded." "IMPLEMENTED — COMPILE-VERIFIED
(CI)" means the code compiles and the app assembles, but no test specifically exercises the claim.
Neither status means "works correctly on a real device" — that's a separate, currently unmet bar
(see PROJECT_STATUS.md).

## Known structural limitation of this test suite
Every test in this project runs in a JVM (plain JUnit or Robolectric). None exercise:
- Real `WindowManager` overlay creation/positioning against an actual display cutout.
- Real permission-grant dialogs or their denial/revocation flows.
- Real gesture timing/feel (long-press thresholds, animation frame timing).
- Cross-app notification/media behavior from real third-party apps (Robolectric's `StatusBarNotification`/`MediaController` are hand-constructed in tests, not produced by a real app).

This is the same limitation named in every "IMPLEMENTED — COMPILE-VERIFIED (CI)" tracker row — this
file exists to state it once, centrally, rather than repeat it per row.

## Current test inventory (as of commit 562853d / CI run 52013722322)
- `:core` — 21 JUnit tests: `ActivityCoordinatorTest` (10), `TimerSourceTest` (5), `AlertAutoExpandTest` (6).
- `:app` — 10 Robolectric tests: `BatterySourceTest` (4), `NotificationSourceTest` (6).
- `:app:assembleDebug` — full debug APK compile, confirming every module/screen/service compiles together.

See `docs/testing/test-results.md` for the actual CI run evidence behind these numbers.
