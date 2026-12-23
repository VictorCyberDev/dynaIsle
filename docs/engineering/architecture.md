# Architecture Overview

Implements directive §8.1's layered separation, adapted to what's actually been built so far.

## Layers

1. **Domain (`:core` module, pure Kotlin, no Android dependency)**
   - `IslandActivity` — typed, sealed model of everything the island can show.
   - `ActivityCoordinator` — single source of truth (§8.2): accepts submissions/retractions, decides what's visible, exposes a `StateFlow<IslandActivity?>`.
   - `ActivitySource` (new, this phase) — the contract every platform adapter implements to feed the coordinator. Pure Kotlin so it, and anything that only depends on it, stays unit-testable without an emulator.
   - Why this split exists at all: during Phase 2 scaffolding, I tried to actually run the coordinator's unit tests in this environment and hit a real network restriction (session allowlist blocks Maven/Google/Gradle-plugin hosts — see `README.md`). Keeping domain logic Android-free means *you* can run `./gradlew :core:test` with zero Android SDK involved once you have normal network access, which is the fastest possible feedback loop for this layer.

2. **Platform Adapters (`:app`, Android-dependent)**
   - One adapter per activity source (notification, media, battery, timer; calls/navigation deferred per `feature-prioritisation.md`).
   - Each adapter implements `ActivitySource`, observes exactly the Android API it needs (NotificationListenerService, MediaSessionManager, BatteryManager broadcasts, a timer engine), converts platform events into `IslandActivity` instances, and calls `ActivityCoordinator.submit`/`retract`. No adapter is allowed to touch the overlay window (§8.2 — enforced by code review today, a module-boundary lint rule later).

3. **Overlay Rendering (`:app`, not yet implemented)**
   - `IslandCoordinatorService` (currently a compile stub) will own the single `WindowManager` overlay, observe `ActivityCoordinator.visibleActivity`, and render Compact/Minimal/Expanded per `docs/product/product-requirements.md` PR-1–PR-3.
   - Must respect the confirmed Android 15+ constraint: a background foreground-service (re)start requires the overlay to already be visible (see `docs/research/android-platform-research.md`). This is a real lifecycle-ordering constraint, not a nice-to-have — see `overlay-engine.md`.

4. **Presentation (`:app`, Compose, Phase 3)**
   - Home, Island Studio, Themes, Settings, Onboarding screens. Currently only a placeholder `MainActivity` exists.

5. **Diagnostics (not yet started)**
   - Permission/service status surface for the user; must never leak notification content (PR-8).

## What changed since the Phase 0-1 commit
Nothing architecturally — this document describes and names what was implicit in the original scaffold, plus introduces the `ActivitySource` contract (new file, see `activity-coordination.md`) needed before any real adapter can be written.
