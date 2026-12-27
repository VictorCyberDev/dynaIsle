# Performance Results

Directive §14.6/§19's "results," not "plan" — see `docs/engineering/performance-strategy.md` for
the plan this is meant to report against.

## Status as of Phase 7 (2026-12-27): no performance results exist yet

This is not an oversight being hidden — it's the honest state. Every item in
`performance-strategy.md`'s "what should be measured" list requires a physical Android device or
emulator (`dumpsys batterystats`, frame-timing traces, `dumpsys meminfo`), and none has been
available in this environment at any point in this project (`RISKS_AND_BLOCKERS.md` B-1).

## What exists instead

Compile-time and unit-test evidence that the performance-relevant *code paths* exist and behave as
designed in a JVM/Robolectric environment — not a substitute for real measurement, but the next
best verifiable thing:

- `core/src/test/kotlin/com/dynaisle/core/ActivityCoordinatorTest.kt` — confirms `pruneExpired()`
  only removes genuinely-expired activities, not a timing measurement of how often it should run.
- `AlertAutoExpandTest` (Phase 4) — confirms the auto-expand/collapse state machine's *logic* is
  correct against an injected clock; does not measure the real-clock 200ms poll's actual CPU/battery
  cost.
- This phase's `NotificationSourceTest.clearAll()` tests — confirm permission-revocation teardown
  releases all tracked activities, relevant to the memory-growth question `performance-strategy.md`
  raises, but not a measurement of memory itself.

## What this file will contain once a device exists

Each future entry here should follow the same evidence discipline as
`docs/testing/test-results.md`: command run, environment, raw output or a faithful summary of it,
and what it does and doesn't prove — not a bare "passed."
