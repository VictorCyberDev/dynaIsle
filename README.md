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

## How this is actually verified: CI, not a local build
This session's network allowlist blocks `dl.google.com`, `repo.maven.apache.org` and
`plugins.gradle.org` outright (HTTP 403), so nothing here can be built or tested locally in
this environment — confirmed by a real failed `gradle :core:test` attempt, not assumed.

Instead, every push runs [`.github/workflows/ci.yml`](.github/workflows/ci.yml) on GitHub's own
runners (normal internet access): `:core:test`, `:app:testDebugUnitTest`, and a full
`:app:assembleDebug` compile. I watch these runs via the GitHub API and fix real failures as
they come up — two genuine ones so far (missing `android.useAndroidX=true`, a missing launcher
icon resource), both logged in `docs/DECISIONS.md`. As of the latest push, all three steps pass:
see `docs/IMPLEMENTATION_TRACKER.md` for the specific run link and what each VERIFIED status
is actually backed by.

**What CI does *not* cover:** anything that needs a real device or emulator — overlay-window
behavior, display-cutout geometry, permission dialogs, battery/performance measurement. Those
stay IMPLEMENTED — NOT VERIFIED until you (or a future session with device access) run them.
