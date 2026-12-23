# Android Platform Research

Research date: 2026-12-23. Sources: official Android developer documentation (developer.android.com) plus the open-source audit above.

## Overlay / foreground-service restrictions (confirmed against current docs)

- **`SYSTEM_ALERT_WINDOW` + background foreground-service starts are restricted starting with apps that target API 35 (Android 15):** an app holding `SYSTEM_ALERT_WINDOW` may only start a foreground service from the background if it **currently has a visible overlay window** (or meets another documented exemption). [developer.android.com/develop/background-work/services/fgs/changes]
  - **Direct architectural consequence for DynaIsle:** the overlay (island) window must already be showing, or the activity-coordination service needs one of the other exemptions (e.g. a user-initiated action), before it can start/restart its foreground service in the background. This needs to be designed into Phase 4's overlay lifecycle, not patched in later.
- Apps targeting API 34+ must declare the specific foreground-service type permission (e.g. `FOREGROUND_SERVICE_CAMERA`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`) or the system throws `SecurityException`. A media-session-reading foreground service will need `FOREGROUND_SERVICE_MEDIA_PLAYBACK`-equivalent declarations researched per current service-type docs.
- **Android 16 (API 36):** background jobs started from a foreground service must now obey standard job quotas (previously some were exempt); `BOOT_COMPLETED` receivers face further restrictions on which foreground service types they may launch — relevant to "resume island after reboot" (§8.3).
- `dataSync`/`mediaProcessing` foreground services are capped at 6 hours per 24-hour period on API 35+ targets, after which `Service.onTimeout()` fires and the service must self-stop or the system throws a fatal `RemoteServiceException`. Not directly our use case (we're not doing long data-sync), but worth keeping in mind if any background processing (e.g. artwork caching) is modeled as a `dataSync` FGS type.

## Confirmed via the open-source audit (not independently re-derived, but corroborated by real shipping code)

- `ajitpal/dynamic-island-android` targets `minSdk 31` (Android 12+) — a reasonable floor given punch-hole/display-cutout APIs and modern overlay behavior are inconsistent on older versions. Both it and OpenIsland target `compileSdk`/`targetSdk 35`.
- Android's `RenderEffect` API (confirmed used by `sileo-android`) is the correct, official API to investigate for the liquid/gooey morph animation between pill and expanded states — this points research toward `android.graphics.RenderEffect` / `RenderNode` rather than a hand-rolled shader approach, pending deeper API-level verification.

## Still to verify before Phase 2 architecture freeze (not yet done — flagged, not fabricated)
- Current official guidance on `NotificationListenerService` changes for Android 15/16 (sensitive-content redaction rules in particular — directive §6.1 requires this).
- `MediaSessionManager`/`MediaController` current-version behavior for multiple simultaneous sessions (§6.2's "multiple media sessions" requirement).
- Display cutout API behavior differences across OEMs (Samsung One UI, MIUI/HyperOS, ColorOS) — the audit found `ajitpal`'s README mentioning Poco/HyperOS explicitly as a tested target, which is a useful lead, not a substitute for our own device-geometry research.
- Baseline Profiles / Macrobenchmark current setup steps for a Compose overlay app specifically (most official examples target in-app Compose UI, not a `WindowManager`-added overlay — may need adaptation).

These four are genuine gaps in this pass, not omissions I'm glossing over — recommend they're the first items in the next research session before Phase 4 (Island engine) architecture is locked.
