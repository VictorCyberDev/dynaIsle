# Privacy Architecture

Directive §9 / §19. Written during Phase 7's security/privacy review (2026-12-27), describing the
actual implementation, not an intended design.

## What leaves the device

**Nothing, by architecture.** `AndroidManifest.xml` does not declare the `INTERNET` permission, and
no dependency in `app/build.gradle.kts` or `core/build.gradle.kts` is a networking, analytics, or
crash-reporting library. This isn't a policy the app follows — it's structurally impossible for the
app to make a network call in its current form (satisfies NFR-2). If a future phase adds analytics,
crash reporting, or a billing SDK (Phase 8 may add Google Play Billing, which does require network
access), that change must be called out explicitly here, not added quietly.

## What's read, and where it stays

| Source | What's read | Where it goes |
|---|---|---|
| `NotificationSource` (`NotificationListenerService`) | Posted notifications' category, title, text, package name, and (for calls) caller name/video flag from `CallStyle` extras | Held only in-memory as `IslandActivity` instances inside `ActivityCoordinator`'s `StateFlow`s; rendered directly by the overlay Compose UI. Never written to a file, log, or any persisted store. |
| `MediaSource` (`MediaSessionManager`) | Now-playing track title/artist, playback state | Same as above — in-memory only |
| `BatterySource` (`ACTION_BATTERY_CHANGED` broadcast) | Charge level, charging state | Same as above |
| Calibration offsets, corner radius, accent color, reduce-motion, saved profiles, theme/allow-list settings | User-entered values | `SettingsRepository` → DataStore Preferences, a local file in the app's private data directory (`/data/data/com.dynaisle.app/files/datastore/`), not backed up off-device unless the OS's own Auto Backup includes it (see "Backup" below) |

No notification or media content is ever written to permanent storage. Only the user's own
Studio/settings choices persist, and those are preferences, not other people's message content.

## Logs and diagnostics

Directive §9/PR-8: notification and media content must never reach logs, crash reports, or
diagnostics in plaintext. `app/src/test/java/com/dynaisle/app/sources/NotificationPrivacyLogTest.kt`
(added this phase) is the first automated check for this — it posts a notification with a unique
marker string and asserts the marker never appears in anything Robolectric's `ShadowLog` captured.
Manual code review of `NotificationSource.kt` and `MediaSource.kt` confirms no `Log.*` call
anywhere references `notification.extras`, `sbn.notification`, or a `MediaMetadata` field — the
only logging in the app layer at all is Android's own default system logs. This is now
automated-test-covered for `NotificationSource` specifically (see `permission-inventory.md` and
`IMPLEMENTATION_TRACKER.md` P7 rows); `MediaSource`/`BatterySource`/`TimerSource` still rely on
manual review only — a named, not-yet-closed gap.

## Backup

Checked this phase: `AndroidManifest.xml`'s `<application>` tag has `android:allowBackup="true"`
with no `android:fullBackupContent` restriction, so the Studio/settings DataStore file is eligible
for inclusion in Android's own Auto Backup to the user's Google account (or OEM-equivalent) on
Android versions that support it. Since notification/media content is never persisted at all (only
in-memory, per the table above), what's actually at risk of being backed up is limited to the
user's own calibration offsets, chosen accent color, reduce-motion flag, saved-profile names, and
notification allow-list (which *app package names* the user chose to allow — itself a low-sensitivity
fact, but one that reveals something about which apps the user has installed). This is a real,
named trade-off, not a vulnerability requiring an immediate fix: Auto Backup is the same mechanism
most Android apps rely on for exactly this kind of first-run-convenience preference restore, and
disabling it would mean a reinstall loses all Studio customisation. Recorded here as a considered
decision rather than an oversight; revisit if a future phase adds anything more sensitive to
DataStore.

## Third-party data

DynaIsle reads *metadata about* other apps' notifications and media sessions (because that's its
entire purpose), but it does not collect, transmit, aggregate, or retain that data beyond rendering
it live in the overlay. There is no concept of "DynaIsle's own backend" because there is no backend.
