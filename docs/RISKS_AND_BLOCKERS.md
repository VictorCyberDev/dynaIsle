# Risks and Blockers

Directive §19/§20 root-doc requirement. Did not exist before this review pass (2026-12-26).

## Active blockers

| ID | Blocker | Why it matters | What was attempted | Alternatives | What's needed to resolve |
|---|---|---|---|---|---|
| B-1 | No physical Android device or emulator in this environment | Directive §14.5: an emulator/device is required for final validation; overlay rendering, cutout geometry, gesture feel, and animation smoothness cannot be honestly verified without one | CI (GitHub Actions) substitutes for compile/unit-test verification; Robolectric substitutes for some runtime behavior (BatterySource, NotificationSource) | None that close the full gap — Robolectric cannot render a real overlay window or display cutout | A real test device model from Victor (directive §14.5 explicitly says to ask for this when preparing physical-device acceptance testing — asking now, since Phase 6-9 work increasingly depends on it) |
| B-2 | This chat environment's network blocks Maven Central/Google Maven/Gradle Plugin Portal | Can't run `gradle`/`./gradlew` locally | Built CI as the verification substitute instead (documented in DECISIONS.md 2026-12-23) | None found | Not expected to resolve from this side; CI is a durable substitute, not a workaround to retire |
| B-3 | Google Play Console access not available in this environment | Can't verify specialUse FGS justification language, Data Safety form behavior, or billing setup against real policy UI | None yet — Phase 8 work | Review published Play policy docs instead of the console itself | Defer to Phase 8; flag explicitly when that phase's docs are written, not claimed as verified |

## Open risks

| ID | Risk | Affects | Severity (unverified guess, not measured) | Mitigation so far |
|---|---|---|---|---|
| R-1 | `specialUse` foreground-service type may not pass current Play Console review for this use case | Release viability (Phase 8/9) | Unknown — flagged, not guessed at | Justification string drafted in manifest (P4-4); needs real Play Console submission or current policy-doc review to confirm |
| R-2 | CallStyle/CATEGORY_NAVIGATION detection has not been confirmed against real dialer/navigation apps (Google Phone, Samsung Phone, WhatsApp, Google Maps, Waze) | Phase 5 feature correctness | Unknown | Implementation follows official API docs exactly; silent-degrade behavior (falls through to ordinary notification) is intentional and documented, not a crash risk |
| R-3 | Long-press-to-expand gesture may not meet §15's "usable without requiring precise gestures" accessibility bar | Accessibility compliance | Real, named (see design-review-log.md) | Not yet mitigated — carried into Phase 7's accessibility review |
| R-4 | No automated check exists yet confirming notification content never reaches logs (PR-8) | Privacy claim credibility | Real gap — manual code review only, not the automated CI check the acceptance criterion specifies | Carried into Phase 7 |
| R-5 | Product name "DynaIsle" has not been checked for trademark/Play-naming conflicts (directive §13) | Legal/commercial risk before any public release | Not yet researched | Continuing as a working name per directive's own explicit permission to do so until Phase 8 |
| R-6 | minSdk 31 floor is an engineering guess, not cross-checked against current Play Store device-distribution data | Market reach | Low urgency until Phase 8 | Revisit when store-listing work begins |

## Resolved (kept for history, not deleted)
- Background-restart-after-process-death — reboot sub-case: resolved via `BootCompletedReceiver` + `BOOT_COMPLETED` exemption research (2026-12-25). The process-killed-while-device-stays-on sub-case remains open — tracked in `docs/research/android-platform-research.md`'s own 2026-12-25 entry, not duplicated here.
