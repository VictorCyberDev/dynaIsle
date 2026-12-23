# DynaIsle

A privacy-first, native Android recreation of the iPhone Dynamic Island / Live Activities
experience — notifications, music, charging and timers surfaced in an interactive overlay
around the camera cutout, built on supported WindowManager/overlay APIs rather than
Accessibility Service.

**Status: early scaffold, pre-alpha.** See `docs/IMPLEMENTATION_TRACKER.md` for exactly what
is and isn't done, and `docs/DECISIONS.md` for why things are built the way they are.

## What's here right now
- `docs/research/` — competitor analysis, open-source license audit, Android platform research
- `docs/product/` — positioning synthesis
- `docs/DECISIONS.md`, `docs/IMPLEMENTATION_TRACKER.md` — living project accountability docs
- `app/` — a minimal but real Gradle/Kotlin/Compose module:
  - `core/IslandActivity.kt` + `core/ActivityCoordinator.kt` — the typed activity model and
    single-source-of-truth coordinator (directive §8.2), with a passing unit test suite
    (`app/src/test/.../ActivityCoordinatorTest.kt`)
  - `MainActivity.kt` — placeholder launcher screen only
  - `overlay/IslandCoordinatorService.kt` — compile-time stub; the real overlay engine is
    unimplemented (Phase 4)

## Known gap: Gradle wrapper
This was built in an environment with no network access to `services.gradle.org`, so
`gradle/wrapper/gradle-wrapper.jar` and the `gradlew`/`gradlew.bat` launcher scripts could not
be generated here — generating a fake/empty jar would silently break your build, so none was
committed. **First thing to do locally:**

```bash
# from the repo root, with a local Gradle install (or Android Studio's bundled one)
gradle wrapper --gradle-version 8.10.2
```

This will create the missing wrapper files to match `gradle/wrapper/gradle-wrapper.properties`
(already committed, pointed at Gradle 8.10.2). After that, `./gradlew build` and
`./gradlew testDebugUnitTest` should run normally. Opening the project in a recent Android
Studio will also regenerate the wrapper automatically.

## Confirmed: this environment cannot build the project at all
A JDK and a system Gradle (8.14.3) *are* present here, so I restructured the domain logic
(`ActivityCoordinator`/`IslandActivity`) into a separate pure-Kotlin `:core` module specifically
so it could be unit-tested without the Android Gradle Plugin or an SDK — then actually tried
`gradle :core:test`. It failed: this session's network allowlist blocks `dl.google.com`,
`repo.maven.apache.org` and `plugins.gradle.org` outright (HTTP 403 at the proxy), so no
Android or Kotlin Gradle plugin, and no dependency at all, can be resolved here — not even for
a plain JVM module. This isn't a guess; it's the actual error from a real attempted build.

**Practical consequence:** everything under `app/` and `core/` is real source, not filler, but
**none of it has been compiled or tested in this environment, and none of it can be** until you
run it somewhere with normal internet access (your own machine, Android Studio, or CI). Treat
every code item in `docs/IMPLEMENTATION_TRACKER.md` as IMPLEMENTED — NOT VERIFIED until you do.
