# Permission Inventory

Directive §9 / NFR-3: "Every permission requested has a written justification... before release."
Written during Phase 7's security review (2026-12-27) — this file didn't exist before, so NFR-3
was unmet until now; it closes that specific, named gap.

| Permission | Manifest declaration | Why DynaIsle needs it | What it does NOT grant |
|---|---|---|---|
| `SYSTEM_ALERT_WINDOW` ("Display over other apps") | `<uses-permission>` + runtime grant via `Settings.canDrawOverlays()`/`ACTION_MANAGE_OVERLAY_PERMISSION` | The entire product is an overlay window drawn on top of other apps — this is the one permission the app cannot function at all without | Does not grant input interception outside the overlay's own bounds; other apps' touch events pass through untouched |
| `FOREGROUND_SERVICE` | `<uses-permission>` | `IslandCoordinatorService` must run as a foreground service to keep the overlay window alive while the app itself isn't in the foreground (directive §8.3) | Does not grant background network, location, or any capability beyond staying alive with a visible notification |
| `FOREGROUND_SERVICE_SPECIAL_USE` | `<uses-permission>` | The overlay service's use case (a persistent on-screen UI element, not media playback/location/etc.) doesn't fit any of Android's more specific FGS types (`mediaPlayback`, `location`, …), so `specialUse` is the documented fit — see android-platform-research.md. This is a real, acknowledged Play Store policy risk (RISKS_AND_BLOCKERS.md R-1): Google requires a clear description of the special use case at submission and can reject apps whose justification isn't convincing, which has not been tested since no Play Console submission has happened yet. | Does not itself grant any capability beyond letting the FGS type declaration pass manifest validation |
| `POST_NOTIFICATIONS` (API 33+) | `<uses-permission>` + runtime request | `IslandCoordinatorService`'s foreground-service notification (required by Android for any foreground service) needs this on API 33+ to actually display | Does not grant *reading* other apps' notifications — that's the separate, much more sensitive notification-listener access below |
| `RECEIVE_BOOT_COMPLETED` | `<uses-permission>` | `BootCompletedReceiver` restarts the overlay (if it was active before reboot) without the user needing to manually relaunch the app | Does not grant any other boot-time capability; the receiver does nothing except conditionally start the one service |
| Notification access ("Notification access" in Settings, not a manifest `<uses-permission>`) | `<service>` declaration with `android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"` + an intent-filter for `NotificationListenerService`; the *user* grants this by finding DynaIsle in Settings > Apps > Special access > Notification access | This is how `NotificationSource` reads other apps' notifications (directive §6.1, §6.3, §6.6) — the single most sensitive permission this app holds, since it can in principle see any notification's full content | Does not grant the ability to read notifications from apps whose developer has marked them `FLAG_NO_CLEAR`/sensitive in ways the OS itself restricts (e.g. some banking app notifications may be redacted at the OS level before `NotificationListenerService` ever sees them) |

## Explicitly NOT requested, and why that's a deliberate feature

- **No `BIND_ACCESSIBILITY_SERVICE`** — directive §9/PR-9 and competitor-analysis.md identify this
  as a real differentiator: several competing "Dynamic Island for Android" apps use Accessibility
  Service to read screen content, which is both a much broader privacy surface and a common reason
  such apps get flagged or rejected. DynaIsle gets Call/Navigation content from notification
  categories alone (Phase 5), never from reading the screen.
- **No `INTERNET`** — see `privacy-architecture.md`; there's nothing in this app that needs network
  access yet, and adding it (e.g. for Play Billing in Phase 8) should require updating this file.
- **No location, contacts, microphone, camera, SMS, call-log, or phone-state permissions** — none
  of this app's features (notifications, media, battery, timers, calls detected via notification
  category, navigation content) require them. In particular, Call detection does *not* use
  `READ_PHONE_STATE`/`READ_CALL_LOG` — it relies entirely on `Notification.CallStyle`/
  `CATEGORY_CALL`, which a dialer app itself posts (directive §6.3's "notification-based, not
  telephony-API-based" framing, confirmed in Phase 5).

## Known gap

This file documents *why* each permission is requested. It does not yet verify that the
in-app justification text shown during onboarding (`OnboardingScreen.kt`) matches this inventory
word-for-word — that cross-check hasn't been done and is a reasonable, low-effort follow-up.
