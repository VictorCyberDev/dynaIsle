# Performance Strategy

Directive §10, §16 Phase 7 "Profiling"/"Battery optimisation". This file names the strategy and
honestly separates what's been *designed for* from what's been *measured* — the directive's own
anti-hallucination rules (§22) forbid claiming a measurement that never happened.

## Design-level battery/performance choices already in the code (verifiable by reading it)

| Choice | Where | Why |
|---|---|---|
| Event-driven rendering, not a render loop | `ActivityCoordinator`'s `StateFlow`s drive Compose recomposition only when `visibleActivity` actually changes | Satisfies NFR-1 — no continuous CPU/GPU work while nothing is happening |
| One 5-second periodic timer, not several | `IslandCoordinatorService.pruneRunnable` | Phase 7 added the permission-revocation re-check (see DECISIONS.md) onto this *same* existing timer rather than starting a second one, deliberately to avoid compounding wakeups |
| `AlertAutoExpand`'s poll loop is scoped to "an activity is currently visible," not "always" | `IslandOverlayContent`'s `while (isActive) { delay(200) }` loop only runs inside the `AnimatedContent` branch where `current != null` | When no activity is showing, there is nothing to poll and nothing runs |
| No network stack at all | `privacy-architecture.md` | Zero network-related battery cost is the strongest possible answer here, structurally, not by configuration |
| `FOREGROUND_SERVICE_SPECIAL_USE`, not a bound/started-and-restarted pattern | `IslandCoordinatorService` | One long-lived foreground service with `START_STICKY`, not a pattern that repeatedly starts/stops/restarts (each of which has its own overhead) |

## What hasn't been measured, and why

No CPU profiler (Android Studio Profiler, `perfetto`), battery usage stats
(`dumpsys batterystats`), or frame-timing tool (`perfetto`/`GfxInfo`) has been run against this app,
because none of that tooling works without a real device or emulator — profiling an app that has
never been installed on anything is not possible, and this environment has neither (see
`RISKS_AND_BLOCKERS.md` B-1). Any claim of "X% battery drain" or "Y ms frame time" without having
run such a tool would be fabricated, which directive §22 explicitly forbids — so this document does
not make one.

## What should be measured once a device exists

1. `dumpsys batterystats` comparison: battery drain over a fixed period with DynaIsle's overlay
   service running vs. not running, isolating the service's own marginal cost.
2. Frame timing of the Compact→Expanded `AnimatedContent` transition via `perfetto` or the Layout
   Inspector's rendering metrics — directive §10 asks for "no dropped frames," which needs an actual
   frame-timing trace to confirm, not a code read.
3. Confirm the 200ms `AlertAutoExpand` poll's wake-up cost against `dumpsys batterystats`'s wakeup
   alarm/CPU-wakelock accounting, specifically during an active call/navigation session when the
   island is visible for an extended period.
4. Memory profiling (`adb shell dumpsys meminfo com.dynaisle.app`) during a long notification-heavy
   session, to check the `ConcurrentHashMap`-backed intent maps in `NotificationSource` (and the
   new `activeIds` set from Phase 7) don't grow unbounded if `onNotificationRemoved` is ever missed
   for some notification (a scenario this project has not been able to reproduce without a device).

See `docs/testing/performance-results.md` for the companion "what did we actually run" ledger —
intentionally kept separate from this strategy document so the distinction between plan and
evidence stays visible.
