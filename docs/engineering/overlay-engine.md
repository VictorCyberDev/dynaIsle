# Overlay Engine — Lifecycle Design (Phase 4, design only — not yet implemented)

This documents the *design* for `IslandCoordinatorService` before writing it, per directive §8.3 and the instruction (§16, Phase 4) to "validate overlay lifecycle and rendering before integrating every activity source." No overlay-rendering code exists yet; this is the plan the implementation must follow.

## The ordering problem this design exists to solve

Confirmed in `docs/research/android-platform-research.md`: on API 35+ targets, an app holding `SYSTEM_ALERT_WINDOW` may only background-start a foreground service while it **already has a visible overlay window** (or another documented exemption applies). Naively, "start the foreground service, then show the overlay" is the obvious implementation order — and it's exactly backwards for a cold background start. The design below exists specifically to avoid writing that bug later.

## Planned lifecycle

1. **Foreground start (user-initiated):** app launch or a settings toggle starts `IslandCoordinatorService` from the foreground. This is always safe regardless of the API-35 restriction (the restriction only applies to *background* starts) — so the service shows its (possibly empty/idle) overlay window immediately as part of this foreground start, before anything else happens.
2. **Steady state:** once that first overlay window exists and the service is alive, subsequent updates (new notification, media change, etc.) are just coordinator `submit` calls — no new service start is needed, so the background-start restriction is irrelevant from here on, as long as the service/overlay stay alive.
3. **Background restart (process death, reboot):** this is the actual risk case. If the service process dies and something tries to restart it from the background (e.g. a `BroadcastReceiver` reacting to a notification arriving), that restart must either (a) rely on a documented exemption (to be identified in the still-open platform-research gap on `NotificationListenerService` binding behavior — see `android-platform-research.md`), or (b) defer actually showing content until the next foreground interaction, rather than attempting an FGS start that the system may refuse. **Which of (a) or (b) applies is not yet resolved** — it depends on confirming whether `NotificationListenerService`'s own binding counts as a qualifying foreground context, which is one of the four explicitly open platform-research gaps. Do not implement reboot/process-death recovery until that's confirmed; implementing it on a guess risks shipping silently-broken recovery (§18's "claim unsupported integrations work").
4. **Permission revocation:** `onCreate`/update path checks `Settings.canDrawOverlays()` before every window add/update; if false, tear the overlay down and stop the service rather than crashing (PR-5).
5. **Single-owner invariant:** `IslandCoordinatorService` is the *only* class in the codebase allowed to call `WindowManager.addView`/`updateViewLayout`/`removeView` for the island. This is enforced by code review today; a module/package-private visibility boundary (not yet set up) should enforce it structurally once the class exists.

## Explicitly deferred to the next session with platform-research access
- Confirming case 3 above before writing any reboot/process-death recovery code.
- Device-geometry calibration (display cutout APIs) — `docs/product/product-requirements.md` PR-4 depends on this and is tracked separately.
- Actual Compose-in-overlay rendering approach (a `ComposeView` added via `WindowManager` needs its own lifecycle wiring — `ViewTreeLifecycleOwner`/`SavedStateRegistry` — which is a known-tricky area worth its own short research pass before implementation, not assumed to "just work").
