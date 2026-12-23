# Activity Coordination

Documents `core/src/main/kotlin/com/dynaisle/core/{IslandActivity,ActivityCoordinator,ActivitySource}.kt` — the directive §8.2 "single source of truth."

## The contract: `ActivitySource`

Every platform adapter (notification, media, battery, timer) implements one interface:

```kotlin
interface ActivitySource {
    fun start(coordinator: ActivityCoordinator)
    fun stop()
}
```

An `ActivitySource` is handed the coordinator and is responsible for calling `submit`/`retract` on it as the underlying platform signal changes, and for releasing its own platform resources (listeners, receivers) in `stop()`. It never reads `coordinator.visibleActivity` and never renders anything — that one-way data flow (adapters → coordinator → renderer) is what keeps "only one thing owns the overlay" true as more sources are added (§8.2's exact requirement).

## Why a pure-Kotlin `TimerSource` ships in this phase, and the others don't yet

Of the four v0.1 sources (notification, media, battery, timer), timers are the only one with **no Android framework dependency at all** — a countdown is just elapsed wall-clock time. That makes `TimerSource` the first adapter implemented, because it can be written and unit-tested in `:core` today, in this environment, the same way `ActivityCoordinator` itself was: no emulator, no Android SDK, no network-blocked Gradle plugin needed to prove the logic works (once you can actually run `./gradlew :core:test`, since this environment still can't — see README).

Notification (`NotificationListenerService`), media (`MediaSessionManager`), and battery (`BatteryManager` broadcasts) all require real Android framework classes and therefore belong in `:app`. They are scaffolded as stub classes this phase (see `IMPLEMENTATION_TRACKER.md`) with their real implementation deferred to a session where device/emulator verification is possible — writing them blind, with no way to run or test them here, would risk exactly the "feature complete because a file exists" anti-pattern directive §18 warns against.

## Priority ordering is still provisional

`IslandActivity.PRIORITY_*` constants were a first engineering guess in the original scaffold (Media > Charging > Timer > Notification). Nothing in this phase's research changed that — it remains flagged in-code as pending real usage data, not a final product decision.
