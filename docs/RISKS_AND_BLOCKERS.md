# Risks and Blockers

Directive §19/§20 root-doc requirement. Did not exist before this review pass (2026-12-26).

## Active blockers

| ID | Blocker | Why it matters | What was attempted | Alternatives | What's needed to resolve |
|---|---|---|---|---|---|
| B-1 | No physical Android device or emulator in this environment | Directive §14.5: an emulator/device is required for final validation; overlay rendering, cutout geometry, gesture feel, and animation smoothness cannot be honestly verified without one | CI (GitHub Actions) substitutes for compile/unit-test verification; Robolectric substitutes for some runtime behavior (BatterySource, NotificationSource) | None that close the full gap — Robolectric cannot render a real overlay window or display cutout | A real test device model from Victor (directive §14.5 explicitly says to ask for this when preparing physical-device acceptance testing — asking now, since Phase 6-9 work increasingly depends on it) |
| B-2 | This chat environment's network blocks Maven Central/Google Maven/Gradle Plugin Portal | Can't run `gradle`/`./gradlew` locally | Built CI as the verification substitute instead (documented in DECISIONS.md 2026-12-23) | None found | Not expected to resolve from this side; CI is a durable substitute, not a workaround to retire |
| B-3 | Google Play Console access not available in this environment | Can't verify specialUse FGS justification language, or Data Safety form behavior, against the real policy UI | `docs/business/store-listing.md` and `docs/security/data-safety-review.md` drafted against published Play policy docs instead (Phase 8) | Review published Play policy docs instead of the console itself | Defer final submission to whenever Victor has Play Console access; flag explicitly, not claimed as verified from here. (Billing setup no longer applies — Victor chose "free, no monetisation" for this release, Phase 8.) |
| B-4 | No real device or launcher to render the redesigned app icon, or capture real store-listing screenshots | Phase 8/9 — store listing and icon visual-fidelity claims cannot be honestly verified from this environment | Icon checked by reading vector-path geometry against Android's adaptive-icon safe zone only; screenshots explicitly not produced, named as a gap in `store-listing.md` rather than faked | None that close the gap without a device | Same device/launcher Victor would need to provide per B-1 |

## Open risks

| ID | Risk | Affects | Severity (unverified guess, not measured) | Mitigation so far |
|---|---|---|---|---|
| R-1 | `specialUse` foreground-service type may not pass current Play Console review for this use case | Release viability (Phase 8/9) | Unknown — flagged, not guessed at | Justification string drafted in manifest (P4-4); needs real Play Console submission or current policy-doc review to confirm |
| R-2 | CallStyle/CATEGORY_NAVIGATION detection has not been confirmed against real dialer/navigation apps (Google Phone, Samsung Phone, WhatsApp, Google Maps, Waze) | Phase 5 feature correctness | Unknown | Implementation follows official API docs exactly; silent-degrade behavior (falls through to ordinary notification) is intentional and documented, not a crash risk |
| R-3 | Long-press-to-expand gesture may not meet §15's "usable without requiring precise gestures" accessibility bar | Accessibility compliance | Real, named (see design-review-log.md's Phase 7 accessibility review) | Still unmitigated after the Phase 7 review pass — needs device/TalkBack testing to fix properly, not a guess |
| R-4 | ~~No automated check exists yet confirming notification content never reaches logs (PR-8)~~ **PARTIALLY RESOLVED 2026-12-27 (Phase 7):** `NotificationPrivacyLogTest` now automates this for `NotificationSource`, CI-enforced. `MediaSource`/`BatterySource`/`TimerSource` still have manual-review-only coverage — residual risk, not a full close | Privacy claim credibility | Reduced — one of four sources now has an automated check | Extend the same marker-string-in-ShadowLog technique to the other three sources |
| R-5 | Product name "DynaIsle" vs. Apple's registered "DYNAMIC ISLAND" trademark (serial 97585886, reg. 7377338) | Legal/commercial risk before any public release | **Researched 2026-12-27 (Phase 8):** no direct conflict found for the exact string "DynaIsle" (no competing app, domain, or trademark filing), but this is web-search research, not a legal clearance opinion — see `docs/brand/brand-strategy.md` | Three options laid out for Victor (keep name + add non-affiliation disclaimer / rename / pursue real trademark clearance); a non-affiliation disclaimer already drafted into `store-listing.md` as an interim mitigation |
| R-6 | minSdk 31 floor is an engineering guess, not cross-checked against current Play Store device-distribution data | Market reach | Low urgency until Phase 8 | Revisit when store-listing work begins |
| R-7 | OEM background-restriction layers (Xiaomi/Samsung/OnePlus/Huawei and others) can kill `IslandCoordinatorService` or sever the notification-listener binding with no in-app warning beyond what Phase 7's `onListenerDisconnected()` handler now catches | Reliability on real devices — could make the app appear broken on common OEM skins with no explanation to the user | New this phase, sourced from public OEM-restriction documentation, not device-tested (see `docs/research/android-compatibility-matrix.md`) | Onboarding does not yet mention OEM-specific autostart/battery-exemption settings at all — a real, concrete, not-yet-implemented UX gap, named as a Phase 8/9 follow-up |
| R-8 | `android:allowBackup="true"` with no `fullBackupContent` restriction means the Studio/settings DataStore file (calibration offsets, accent color, notification allow-list, saved profiles) is eligible for the OS's own Auto Backup | Low-severity privacy consideration — no notification/media content is ever persisted, only the user's own preference choices (see `docs/security/privacy-architecture.md`) | Reviewed and accepted as a reasonable trade-off this phase, not an oversight | Revisit only if something more sensitive is ever added to DataStore |

## Accepted trade-offs (not risks — deliberate choices, recorded so they aren't mistaken for gaps later)
- Permission-revocation detection for `SYSTEM_ALERT_WINDOW` piggybacks on the existing 5s prune
  timer rather than a dedicated listener, accepting up to ~5s detection latency to avoid a second
  recurring timer (Phase 7, DECISIONS.md).
- The compact island's touch-target height is not forced to Android's 48dp minimum, because doing
  so would visibly deviate from the Dynamic-Island visual benchmark this whole product is based on
  — named as an open design-vs-accessibility decision in design-review-log.md, not silently decided
  either way.

## Resolved (kept for history, not deleted)
- Background-restart-after-process-death — reboot sub-case: resolved via `BootCompletedReceiver` + `BOOT_COMPLETED` exemption research (2026-12-25). The process-killed-while-device-stays-on sub-case remains open — tracked in `docs/research/android-platform-research.md`'s own 2026-12-25 entry, not duplicated here.
