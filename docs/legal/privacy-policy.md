# DynaIsle Privacy Policy

*Draft, Phase 8. Grounded directly in `docs/security/privacy-architecture.md` and
`docs/security/data-safety-review.md` — every factual claim below traces to a real, verified
statement in one of those two files, not to generic privacy-policy boilerplate. This draft should
be reviewed before publication (ideally by Victor or counsel), and the "Effective date" and contact
details filled in before it's actually published anywhere.*

**Effective date:** [to be filled in at publication]

## Summary

DynaIsle does not collect, store, or transmit your personal data to anyone, including its own
developer. Everything the app reads — your notifications, media playback, battery level — is held
only in your device's memory while the app is running, to draw the on-screen overlay, and is never
written to a file, sent over a network, or seen by anyone but you.

## What DynaIsle reads, and why

To provide its core feature (a Dynamic-Island-style overlay showing live activity from other
apps), DynaIsle reads:
- **Notifications** from apps you've explicitly allowed (via Android's Notification Access
  permission and DynaIsle's own per-app allow-list in Settings) — their category, title, text, and
  sender/caller information where applicable.
- **Media playback information** (track title, artist, play/pause state) from the Android media
  session system, so you can control playback from the island.
- **Battery charge state**, to show a charging indicator.

**None of this is stored anywhere or sent anywhere.** It exists only in memory, for as long as it's
needed to show the current overlay state, and disappears the moment that notification is dismissed,
the media session ends, or the app stops running.

## What DynaIsle stores on your device

The only data DynaIsle saves is **your own settings and preferences**: which apps you've allowed to
show notifications, your chosen theme, your Island Studio customisation (position, corner radius,
accent color, saved profiles), and whether you've enabled reduced motion. This is stored locally on
your device only, using Android's standard app-preferences storage. It may be included in Android's
own device-to-device or cloud backup of your apps' settings (the same mechanism most apps use), but
it is never transmitted to DynaIsle's developer or any third party.

## What DynaIsle does not do

- It does not have internet access at all — there is no DynaIsle server, and no network request of
  any kind is possible from within the app.
- It does not use any analytics, advertising, or crash-reporting service.
- It does not use Android's Accessibility Service to read your screen.
- It does not access your location, contacts, call log, phone number, SMS messages, camera, or
  microphone — none of these permissions are requested.
- It does not share, sell, or disclose any information to anyone, because it collects none to
  share in the first place.

## Permissions DynaIsle requests, and why

See `docs/security/permission-inventory.md` for the full technical breakdown. In summary: "Display
over other apps" (to show the overlay at all), notification access (to read the notifications you
allow), foreground-service and notification-post permissions (required by Android for a persistent
on-screen feature), and boot-completed (to restore the overlay after you restart your phone, if it
was active before). None of these grant DynaIsle any capability beyond what's described above.

## Children's privacy

DynaIsle does not knowingly collect information from anyone, including children, because it does
not collect information from anyone at all, as described above.

## Changes to this policy

If DynaIsle's data practices ever change (for example, if a future version adds an optional feature
that does use the network), this policy will be updated to reflect that honestly, and the
"Effective date" above will change accordingly.

## Contact

[To be filled in — an email address or support contact Victor wants published alongside this
policy, e.g. for the Play Console's required privacy-policy link.]
