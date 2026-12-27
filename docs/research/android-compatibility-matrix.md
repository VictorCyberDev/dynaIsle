# Android Compatibility Matrix

Directive §8.5/§19. Written during Phase 7 (2026-12-27) rather than earlier, because its subject
— real-device/OEM behaviour — only became relevant once the app had enough functionality
(foreground service, overlay, notification listener) for OEM background-restriction behaviour to
matter. Nothing in this file has been confirmed against a real device of any of these
manufacturers (no device/emulator is available in this environment — `RISKS_AND_BLOCKERS.md` B-1);
every claim below is sourced from public, cited documentation of general Android OEM behaviour, not
from testing DynaIsle itself on these devices.

## Why this matters for DynaIsle specifically

Three of this app's permissions/components are exactly the kind OEM power-management layers
target: a persistent foreground service (`IslandCoordinatorService`), a `NotificationListenerService`
binding, and `RECEIVE_BOOT_COMPLETED`. If an OEM's battery manager kills the foreground service or
revokes the notification-listener binding, the overlay silently stops updating (or disappears
entirely) with no in-app indication unless the user happens to reopen DynaIsle. Phase 7 added one
mitigation already (see DECISIONS.md): `onListenerDisconnected()` now clears stale state instead of
leaving the island frozen on outdated content — but it cannot *prevent* an OEM from killing the
service in the first place, only recover gracefully when the system notifies the app that it has.

## OEM background-restriction behaviour (cited, not device-tested)

| Manufacturer | Known restriction pattern | Source |
|---|---|---|
| Xiaomi (MIUI/HyperOS) | Autostart denied by default for new apps; an aggressive "Battery Saver" can kill background services; a separate, easy-to-miss per-app "Background autostart" permission exists on MIUI 14+ | [dontkillmyapp.com/xiaomi](https://dontkillmyapp.com/xiaomi); summarized in [dev.to/szymonwalczak](https://dev.to/szymonwalczak/surviving-android-battery-killers-in-capacitor-apps-4im7) |
| Samsung (One UI) | "Sleeping apps"/"Deep sleeping apps" lists apply automatic background restrictions after ~3 days of inactivity; a "Background usage limits" screen lets a user explicitly exempt an app via "Never sleeping apps" | [dev.to/szymonwalczak](https://dev.to/szymonwalczak/surviving-android-battery-killers-in-capacitor-apps-4im7); [help.biolovision.net background-services guide](https://help.biolovision.net/Keep_Background_Services_Alive_on_Android_(by_Brand)) |
| OnePlus (OxygenOS/ColorOS-derived) | Historically ranked among the most aggressive OEMs for background-process killing by the community-run dontkillmyapp.com scorecard; an "App Auto-Launch" control and "Advanced optimization" battery settings can both suppress background activity | [dontkillmyapp.com/oneplus](https://dontkillmyapp.com/oneplus); [androidpolice.com dontkillmyapp coverage](https://www.androidpolice.com/2019/01/13/dontkillmyapp-com-shames-oems-that-needlessly-kill-useful-background-processes-to-save-battery-life/) |
| Huawei/Honor (EMUI/HarmonyOS/Magic UI) | "App launch management" auto-managed mode blocks autostart and background activity by default per app | [dev.to/szymonwalczak](https://dev.to/szymonwalczak/surviving-android-battery-killers-in-capacitor-apps-4im7) |
| General pattern across Samsung, Xiaomi, Huawei, Oppo, Vivo, OnePlus, Honor, Realme | All of the above restrict background activity for non-system apps beyond stock Android's own Doze/App Standby | [OneSignal: targeting certain Android manufacturers](https://documentation.onesignal.com/docs/en/example-target-certain-android-manufacturers-and-devices) |

## What this means for DynaIsle's own documentation and UX, concretely

- Directive §9/§15 already calls for clear onboarding justification of each permission —
  `OnboardingScreen.kt` covers overlay/notification-listener/notification-post permissions, but
  does **not** currently mention OEM-specific "autostart"/"battery optimization exemption" settings
  at all. This is a real, named gap: a user on a Xiaomi or OnePlus device who grants every in-app
  permission correctly can still have the service killed by the OEM layer with no explanation from
  the app. Fixing this (e.g. a device-manufacturer-aware tip, linking to the OEM's own settings
  screen) is a reasonable Phase 8/9 UX follow-up, not implemented this phase.
- No code in this project currently checks `Build.MANUFACTURER` or attempts to deep-link into any
  OEM-specific settings activity (e.g. MIUI's autostart-management activity). Adding that without a
  device to test the deep-link intents against would risk shipping broken `Intent`s for OEMs this
  project cannot verify — deliberately not attempted this phase for that reason.

## Known gap

This is desk research, not device validation. `docs/testing/device-validation.md` (directive §19's
named file, not yet created) is where real per-device test results belong once hardware is
available; this file should not be mistaken for that.
