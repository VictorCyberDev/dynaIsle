# Data Safety Review

Directive §9, §19, §16 Phase 7 "Security review" / "Privacy review". This is an *engineering-side*
pre-draft for the Play Console "Data safety" form (directive §16 Phase 8 explicitly lists "Data
Safety assessment" as its own deliverable) — written now, during Phase 7, because the underlying
facts (what data is collected/shared) are a security/architecture question, not a store-listing
copywriting one. Phase 8 should use this file as its source of truth rather than re-deriving it.

## Does DynaIsle collect or share user data?

**No, by the Play Console's definition of "collect" (transmitted off the device or persisted
somewhere accessible to the developer).** See `privacy-architecture.md` for the full breakdown;
summarized for the Data Safety form's categories:

| Data Safety category | Collected? | Shared with third parties? | Basis |
|---|---|---|---|
| Personal info (name, email, etc.) | No | No | App has no sign-in, no account, no user-identity concept at all |
| Messages (notification content, in Play's taxonomy "App activity"/"Other in-app content") | No | No | Read in-memory only, rendered live, never persisted or transmitted (`privacy-architecture.md`) |
| Audio (call/media metadata) | No | No | Same — in-memory only |
| App activity (which apps' notifications are allowed) | Stored locally only | No | `SettingsRepository`'s DataStore file never leaves the device except via the OS's own Auto Backup (user's own Google account, not DynaIsle's) |
| Device or other identifiers | No | No | No analytics/ad SDK, no `ANDROID_ID`/advertising-ID usage anywhere in the codebase (grep-verified this review) |
| Location, financial, health, contacts, etc. | No | No | Not requested, not read |

## Verification method

Grepped the full `app/` and `core/` source trees for: `Firebase`, `Analytics`, `Crashlytics`,
`AdMob`, `okhttp`, `Retrofit`, `HttpURLConnection`, and `.google.com` (as a sanity check for any
accidentally-embedded telemetry endpoint). None found. Cross-checked against
`app/build.gradle.kts`'s and `core/build.gradle.kts`'s dependency lists — no networking, analytics,
or ad dependency is present. This is a stronger form of evidence than "we didn't intend to collect
anything" — it's "there is no code path capable of collecting anything."

## What would change this

- Phase 8 adding Google Play Billing (if monetisation is approved) would add Google's own billing
  library, which itself reports purchase-related data to Google — that's a real, expected change to
  this file's answer for at least the "Financial info" category, to be made explicitly when/if that
  happens, not left for someone to notice later.
- Any future crash-reporting or analytics integration would require revisiting every row above.

## Known gap

This review was done by source inspection (grep + dependency list), not by a dynamic/runtime
network-traffic capture (e.g. running the app under a proxy and confirming zero outbound
connections) — that would be the stronger verification, and requires a device/emulator that isn't
available in this environment. Tracked as a device-dependent follow-up, not silently assumed done.
