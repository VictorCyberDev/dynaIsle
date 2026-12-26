# Test Results

Directive §14.6: every major milestone must have test command, environment, result, failures,
logs, known limitations, remaining work. This consolidates what has already been recorded
per-row in `IMPLEMENTATION_TRACKER.md` into the single dedicated file the directive names — no new
testing was performed to write this file, it is a consolidation of already-real, already-cited
evidence.

## Environment
GitHub Actions, `ubuntu-latest` runner, JDK 17, AGP 8.7.2 / Kotlin 2.0.21, via
`gradle/actions/setup-gradle@v4`. Not a local run (this chat session's network sandbox blocks
Maven Central/Google Maven/Gradle Plugin Portal — see `RISKS_AND_BLOCKERS.md` B-2).

## Command
```
gradle :core:test :app:testDebugUnitTest :app:assembleDebug
```
(`.github/workflows/ci.yml`'s three steps, run on every push to `main`.)

## Most recent confirmed green run
[Run 52013722322](https://github.com/VictorCyberDev/dynaIsle/actions/runs/52013722322) — all 12
job steps `success`, confirmed via `gh api repos/VictorCyberDev/dynaIsle/actions/runs/52013722322/jobs`
and the raw log (`BUILD SUCCESSFUL` for `:core:test`, `:app:testDebugUnitTest`,
`:app:assembleDebug`, each timestamped).

| Task | Result | Notes |
|---|---|---|
| `:core:test` | BUILD SUCCESSFUL | 21 tests (10 `ActivityCoordinatorTest` + 5 `TimerSourceTest` + 6 `AlertAutoExpandTest`) — Gradle's test task fails the build on any failing test, so BUILD SUCCESSFUL is real pass evidence for all 21, not merely compile evidence |
| `:app:testDebugUnitTest` | BUILD SUCCESSFUL | 10 Robolectric tests (4 `BatterySourceTest` + 6 `NotificationSourceTest`) — same reasoning |
| `:app:assembleDebug` | BUILD SUCCESSFUL | Full debug APK compiled — confirms every screen, service, and adapter compiles together, not just in isolation |

**Known limitation of this evidence, stated plainly:** plain Gradle console output in this
environment does not print individual test names/counts (confirmed limitation, not a new one this
session) — the counts above come from counting actually-authored `@Test`-annotated methods in the
source files, cross-checked against each file's own content, not from a test-report artifact
(artifact download isn't reachable through this session's network sandbox either).

## Failures encountered and fixed (kept for history, not hidden — directive §14.6/§18)
- **Run 51493161435** (Phase 3): `:app:compileDebugKotlin` failed — missing `androidx.compose.runtime.getValue` import in `MainActivity.kt`. Fixed in the next commit; re-run (51541591568) succeeded.
- No other CI failures recorded across Phases 2-5 — every other push succeeded on first attempt. This is stated as fact because it was checked (via `gh api` on each run), not assumed because no failure was noticed.

## Explicitly not covered by any of the above
- UI tests, end-to-end scenarios, physical-device tests — see `test-strategy.md` and
  `RISKS_AND_BLOCKERS.md` B-1. Zero runs of any kind exist for these categories; this is not a
  rounding-error gap, it's the single largest unmet testing requirement in the directive.
