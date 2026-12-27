# Decisions Log

## 2026-12-23 — Baseline architecture direction
- **Decision:** Build DynaIsle as a native Kotlin + Jetpack Compose app, `minSdk 31` (Android 12+), `compileSdk`/`targetSdk 35`, with a single central activity-coordination service owning one overlay window (directive §8.2), fed by typed events from per-source platform adapters (notification, media, battery, timer; calls/navigation deferred).
- **Why:** Matches the most architecturally mature MIT-licensed reference found in open-source research (`ajitpal/dynamic-island-android`), avoids the Accessibility-Service approach used by the category leader (a confirmed trust/Play-policy liability), and is consistent with confirmed Android 15+ restrictions requiring a visible overlay before a background foreground-service start is allowed.
- **Alternative considered:** Accessibility-Service-based rendering (what dynamicSpot does). Rejected — directive §9 explicitly disallows this as an unjustified shortcut, and it's the dominant competitor's documented weak point, not something to copy.

## 2026-12-23 — Repo access and attribution
- **Decision:** Work directly in `VictorCyberDev/dynaIsle` with push access, committing docs/scaffolding incrementally rather than batching everything into one commit.
- **Why:** Victor asked to commit as we go rather than review a local diff first.

## 2026-12-24 — Phase 1/2 review pass (requested audit)
- **Review performed:** Re-examined all Phase 1 docs (`docs/research/*.md`, `docs/product/*.md`) for presence/coherence against the directive's own Phase 1 deliverable list, and all Phase 2 code (`:core`, `:app` adapters, theme/navigation/persistence/diagnostics) against `docs/IMPLEMENTATION_TRACKER.md`'s own claims.
- **Finding — Phase 1:** All 6 research docs and 4 product docs exist, each sourced from a real, named action (live web search, actual `git clone` + LICENSE read, official Android docs) rather than invented. The one acknowledged gap (P1-2b, 5 additional open-source repos) remains openly DEFERRED, not silently dropped. No internal contradictions found between competitor-analysis → positioning → product-requirements → acceptance-criteria chain.
- **Finding — Phase 2:** All code files the tracker claims exist, do exist, and all compile + pass tests per real CI runs (not re-asserted from memory — confirmed again via `gh api` against run IDs already logged in the tracker). No decorative/non-functional code found at the time of this review.
- **Gap identified and acted on:** `NotificationSource` previously had no per-app filtering even though `SettingsRepository.allowedNotificationApps` existed — a storage field with nothing reading it. This review closes that gap (see Phase 3 entry below) rather than leaving a setting that would do nothing.
- **Conclusion:** Phase 1 and Phase 2 are substantively complete and consistent with their own documented status. Proceeding to Phase 3 (premium interface foundation) and deepening Phase 4 (overlay engine) per Victor's request.

## 2026-12-24 — Phase 3 scope choices
- **Decision:** Build Onboarding (permission requests + start/stop), Settings (dark-theme toggle + per-app notification allow-list, now actually enforced by `NotificationSource`), and a minimal "Island Studio" screen limited to vertical calibration offset (persisted, and actually read by `IslandCoordinatorService` to reposition the live overlay).
- **Why:** Directive §18 forbids decorative controls that don't do anything. Full Island Studio (shape/size/color customization) and a full per-app icon-based picker both depend on richer design-system work and real device testing to be meaningful; building them now would risk sliders/toggles with no real effect. Calibration offset was built end-to-end (UI → DataStore → service reads it reactively) specifically because it's simple enough to wire for real in this environment.
- **Deferred, explicitly:** Horizontal calibration, shape/corner-radius customization, accent color theming, full Island Studio live-canvas editor — all left for a later pass once real device feedback on default positioning is available.

## 2026-12-25 — Completing Phase 3/4 per directive's own scope

**Phase 4 deepening (requested: "complete all stage 3 and 4"):**
- **Minimal state:** implemented as a secondary-activity-count badge next to Compact ("+N"), backed by a new `ActivityCoordinator.activeActivities` StateFlow (core, tested). Not true dual-side cutout positioning — that needs two independent `WindowManager` views and a real device to verify placement against; building it blind risks the exact "decorative/unverifiable" trap directive §18 warns about. Documented as a known simplification in `IslandOverlayContent.kt`'s doc comment, not silently assumed to be the real thing.
- **Auto-expand-on-alert / auto-collapse:** implemented via a new pure, clock-injectable `AlertAutoExpand` class in `:core` (fully unit-tested — new-id triggers, same-id-in-place doesn't, window expiry, first-ever activity) — kept out of the Compose layer specifically so the timing logic is testable at all.
- **Real tap-through + real Expanded controls:** closes both gaps flagged since Phase 4 began. `NotificationSource` now tracks each notification's real `contentIntent` and can fire it (open) or call back into `DynaIsleNotificationListenerService.cancelNotification` (dismiss) — cancelling the *real* notification, not just the island's local copy. `MediaSource` now tracks the controller currently represented and exposes `togglePlayPause()` via its real `MediaController.transportControls`. A new `ActivityActions` interface (app layer) keeps `IslandOverlayContent` from depending on any specific adapter — it only knows "open/dismiss/toggle-play-pause", not which class implements each.
- **Interaction model change:** tap on Compact now opens the host app (real tap-through) rather than toggling expand/collapse (the earlier placeholder). Long-press now manually expands. This is a documented design choice (see `IslandOverlayContent.kt`), not a byte-for-byte copy of Apple's gesture model, since Apple's own uses a system-level long-press affordance we have no equivalent hook for.
- **Horizontal calibration** added alongside the existing vertical offset (same wiring pattern: DataStore → reactive `WindowManager.updateViewLayout`), since it's equally mechanical to verify even without a device providing the *right* values.
- **`BOOT_COMPLETED` background-restart — reboot sub-case resolved and implemented.** Re-researched rather than left blocked: official docs confirm `BOOT_COMPLETED` is itself an exemption from the background-FGS-start restriction, and Android 15's `BOOT_COMPLETED`-specific type restriction doesn't include `specialUse`. See `docs/research/android-platform-research.md`'s 2026-12-25 update and `BootCompletedReceiver`. The *other* sub-case (process killed while the device stays on) remains genuinely open — official docs don't resolve it either way, and this is stated plainly rather than guessed at.
- **Full-charge surfacing** (`Charging.isFull`) turned out to already be implemented from the prior session; this pass added the missing test case rather than re-implementing it.

**What "complete" does NOT mean here, stated plainly:** every item above is compile/test-verified only (CI), not device-verified. Device-dependent items explicitly NOT attempted because they cannot be verified without a physical device, per directive's own anti-fabrication rules (§2, §18):
- Real cutout-geometry calibration defaults (current defaults are a placeholder, not derived from any device measurement).
- True Minimal dual-side rendering.
- Whether the tap/long-press interaction actually feels right, whether animations (`AnimatedContent`) render smoothly, whether `specialUse` FGS type passes current Play Console review.
- The process-killed-while-running background-restart sub-case.
- Phases 5–9 (personalization, performance/security hardening, commercial readiness, release candidate) remain entirely unstarted — "complete Phase 3 and 4" was the scope of this pass, not the whole directive.

## 2026-12-26 — Phase 5 begins: Calls and Navigation (directive §16/§6.3/§6.6)

- **Scope read from the original directive, re-confirmed from source:** re-read the full original master directive (the attachment it was pasted as) before starting this phase, specifically to avoid guessing at Phase 5's exact deliverables after context compaction. §16 lists Phase 5 as "Implement and test: Notifications, Media, Charging, Timers, Calls where supported, Navigation and live activities where supported." Notifications/Media/Charging/Timers were already built across Phases 2-4; this entry covers the two genuinely new deliverables — Calls and Navigation — both explicitly deferred in Phase 1's positioning doc ("deferred, not rejected... real differentiators once the core experience is solid").
- **Decision: both built as notification-category detection, not a telephony/navigation API integration.** Calls: detected via `Notification.category == Notification.CATEGORY_CALL`, posted by whichever dialer/calling app the user has, read through the same `NotificationListenerService` channel every other source already uses. No `READ_PHONE_STATE`, no `InCallService`/`ConnectionService` role, no new permission at all. Navigation: detected via `Notification.category == Notification.CATEGORY_NAVIGATION`, showing only the title/text the navigation app's own ongoing notification already chose to display.
- **Why this approach and not an Accessibility Service or per-app integration:** directive §9 forbids unjustified Accessibility Service use (and it's the dominant competitor's documented weak point — see the 2026-12-23 positioning entry); §6.3 and §6.6 both say "where supported... through legitimate Android APIs" and explicitly forbid claiming direct integration with every calling/navigation app. Riding the existing notification-listener channel keeps the "no Accessibility Service, no extra sensitive permissions" positioning claim true for Calls and Navigation too, and costs zero new permissions.
- **Real actions, verified against official API, not invented:** `Notification.CallStyle` (confirmed via developer.android.com, added API 31 — within minSdk 31) exposes `EXTRA_CALL_TYPE`, `EXTRA_CALL_PERSON`, `EXTRA_CALL_IS_VIDEO`, `EXTRA_ANSWER_INTENT`, `EXTRA_DECLINE_INTENT`, `EXTRA_HANG_UP_INTENT` as real, documented extras — confirmed by official reference before writing any code that reads them (directive §22's "verify before implementing" rule). Answer/Decline/Hang-up buttons only ever render when the source notification actually supplied that specific `PendingIntent` (directive §18: never fabricate an action) — a calling app using plain `CATEGORY_CALL` without `CallStyle` still shows the caller's name, just with no actionable buttons, rather than being silently dropped or given a fake button.
- **Priority ordering:** `IslandActivity.Call` given the highest priority of all activity types (above Media) — an incoming/ongoing call is the single most urgent interruption directive §3.1 describes, and should preempt everything else. `IslandActivity.Navigation` placed between Timer and Charging — persistently relevant while a route is active, but not as urgent as a live call. Both additions are, like every other priority value in this file, a first engineering pass pending real product-requirements validation, not a final answer.
- **Runtime-compatibility fix caught before it shipped:** `Bundle.getParcelable(String, Class<T>)` is API 33+, but minSdk is 31 — using it directly would throw `NoSuchMethodError` on a real API 31/32 device despite compiling fine against compileSdk 35. Added an inline `Build.VERSION.SDK_INT`-gated compat helper (same pattern AndroidX's `BundleCompat.getParcelable` uses) rather than pulling in the AndroidX Core artifact for one call site.
- **Test coverage:** new `NotificationSourceTest.kt` (Robolectric) — the first runtime test for `NotificationSource` at all, closing part of the long-standing P2-6b/P4-7 gap for the new Call/Navigation paths specifically, using `StatusBarNotification`'s own public (if deprecated) constructor rather than a hand-rolled fake. Covers: incoming CallStyle call (both actions present), ongoing CallStyle call (hang-up only), plain CATEGORY_CALL with no CallStyle extras (no actions), real PendingIntent firing not throwing, CATEGORY_NAVIGATION content surfacing, and Call outranking Navigation for visibility. The pre-existing plain Notification/Media paths in `onPosted` remain compile-verified only — unchanged by this pass, not newly claimed as tested.
- **What this does NOT mean, stated plainly:** no device verification that a real dialer app (Google Phone, Samsung Phone, Truecaller, etc.) actually posts `CallStyle` notifications the way the official docs describe for every OEM — this is believed accurate from official API docs but unconfirmed on physical hardware, same caveat as every other overlay-rendering claim in this file. No per-app navigation integration (Google Maps vs. Waze are treated identically — whatever title/text each posts is shown verbatim). WhatsApp/Telegram/other VoIP calling apps' actual notification `category`/`CallStyle` usage was not individually verified — if a given app doesn't set `CATEGORY_CALL` or doesn't use `CallStyle`, its calls simply won't be detected as calls (they'd fall through to being treated as an ordinary notification instead, which is a silent degrade, not a crash).

## 2026-12-26 — Review and verification pass: Phases 1-5 against directive's own quality bar (§17, §19, §23)

**Requested:** re-read the original directive in full (again, to re-ground this specific pass — not
relying on paraphrase) and check Phases 1-5 against its quality criteria and the intended app
experience, before continuing to Phases 6-9.

**Real findings, not a rubber stamp:**
1. **`docs/product/acceptance-criteria.md` and `product-requirements.md` were stale since Phase 1** — their "Current actual status" section and PR-13 ("Calls/navigation out of scope for v0.1") had never been updated as Phases 2-5 landed, and PR-13 directly *contradicted* the Phase 5 work just completed. Fixed: PR-13 marked SUPERSEDED with the reasoning (Phase 1 had no credible API path; Phase 5 research found one — `Notification.CallStyle`/`CATEGORY_NAVIGATION`), and the acceptance-criteria status table rewritten against real per-criterion tracker evidence (5 of 13 have real test evidence; the rest are honestly named as mechanism-only or unverified, not silently marked done).
2. **No design-quality-gate (§17) self-assessment had ever been performed**, despite several screens being marked "IMPLEMENTED" in the tracker. Created `docs/design/design-review-log.md` applying the 13-point gate retroactively and honestly to Home, Onboarding, Settings/Island Studio, and the overlay renderer — most items are marked ❓ (cannot assess without a device/screenshot) rather than assumed passing, per §17's own rule against claiming visual verification without one.
3. **Several directive-named root/category docs were simply missing**: `docs/PROJECT_STATUS.md`, `docs/RISKS_AND_BLOCKERS.md`, `docs/testing/test-strategy.md`, `docs/testing/test-results.md` — all created this pass, consolidating already-real evidence (no new testing was invented to populate them). Still missing and explicitly tracked, not silently dropped: `docs/security/*` (correctly scoped to Phase 7 per the directive's own phase breakdown), `docs/business/*` and `docs/brand/*` (Phase 8), `licence-and-attribution-register.md`, `android-compatibility-matrix.md`, `user-journeys.md`, `information-architecture.md` — lower-priority than the above and deferred the same way P1-2b was, named in `RISKS_AND_BLOCKERS.md`/tracker rather than ignored.
4. **A real accessibility risk was surfaced, not previously tracked**: the Compact→Expanded long-press gesture (P4-2's interaction model) has never been checked against §15's "usable without requiring precise gestures." Logged as R-3 in `RISKS_AND_BLOCKERS.md`, carried into Phase 7's accessibility review rather than fixed reflexively mid-review (fixing it well needs the Phase 7 accessibility pass, not a rushed patch here).
5. **What held up:** PR-6 (single source of truth — no adapter touches the overlay directly) and PR-9 (no Accessibility Service) both re-confirmed by direct code/manifest review during this pass, same as when first claimed. The core architecture claim in §8.2/§23 ("the architecture is maintainable, state management is coherent") holds up under this review.

**Conclusion:** Phases 1-5 are substantively real — nothing found was a fabricated claim — but the
project's own documentation had drifted out of sync with its own implementation in exactly the way
§19 warns against ("documentation must describe the actual implementation, not an imagined future
state"). That drift is now corrected. The single largest honest gap carried forward is unchanged
from every prior phase: no physical device or emulator has been used at any point, so every design-
quality and interaction-feel claim in §17/§23 remains unverified by a real screenshot or render, not
just by this review.

**Proceeding to Phase 6 (advanced personalisation) per Victor's explicit instruction.**

## 2026-12-27 — Phase 6: Advanced personalisation (directive §16)

**What was built:** corner radius, accent color, and reduce-motion as real, persisted,
live-applied Studio settings (previously hardcoded: `Color.Black`, `28.dp`/`50.dp`), plus a
saved-profiles mechanism (name + the four customisable axes, save/apply/delete).

**Deliberate choices, recorded rather than left implicit:**
1. **Saved-profile serialization is a delimited string, not JSON.** Directive §18 says not to
   introduce unnecessary dependencies; DataStore Preferences' `stringSetPreferencesKey` only needs
   a `Set<String>`, and five fixed fields (one free-text name, four numbers) don't need a
   general-purpose parser. `IslandProfile.parse()` returns null on anything malformed rather than
   throwing, so a hand-edited or corrupted DataStore entry can't crash the settings screen.
2. **The accent-color override was deliberately NOT wired into the app's own chrome** (buttons,
   sliders, nav in MainActivity/Theme.kt), even though `DynaIsleTheme` now accepts an
   `accentColor` parameter. `accentColorArgb`'s default intentionally matches the overlay's
   original hardcoded background (near-black) so existing island appearance is unchanged until a
   user actively opens Studio and picks a color — but reusing that same default as the app's
   `MaterialTheme.primary` would make the app's own buttons black by default, a real visual
   regression dressed up as a "customisation." Left as an open decision below.
3. **Expanded-state corner radius is derived from the compact radius** (×0.56, floored at 8dp)
   rather than a second independent slider — avoiding directive §7.1's "excessive settings
   clutter" warning for an axis most users won't want to tune separately from the primary one.
4. **Reduce-motion is implemented as `EnterTransition.None`/`ExitTransition.None`** (an instant
   cut) rather than a custom `snap()` animation spec — functionally equivalent (no animated
   properties means no animation), and avoids a type-signature mismatch between `AnimationSpec`
   and the `SizeTransform`-returning `using` infix that a first attempt incorrectly reached for
   (caught during this pass, not shipped).
5. **Contrast is handled with a plain luminance check** (`accentColor.luminance() > 0.5f` → black
   text, else white), not full WCAG contrast-ratio math — a real but acknowledged simplification,
   same spirit as every other "simple heuristic, not the full spec" choice in this project so far.

**Verified:** [run 52091396536](https://github.com/VictorCyberDev/dynaIsle/actions/runs/52091396536)
— `:core:test`, `:app:testDebugUnitTest` (including 3 new `IslandProfileTest` cases), and
`:app:assembleDebug` all succeeded, polled directly via `gh api`, not assumed from the push.

**Not done this phase, named rather than silently dropped:** an animation-*intensity* setting
beyond the binary reduce-motion toggle (directive's own phrasing under Phase 6 is plural,
"Animation settings"); per-profile notification-allow-list overrides (a saved profile currently
covers only position/shape/color, not the Phase-3 per-app allow-list); a DataStore-backed
(Robolectric) test of the actual save/apply/delete round trip, as opposed to the pure
serialize/parse unit test that exists. All three are now tracked in IMPLEMENTATION_TRACKER.md's
P6 rows rather than left implicit.

**Proceeding to Phase 7 (performance, reliability, and security) per Victor's explicit
instruction to continue through Phase 9.**

## 2026-12-27 — Phase 7: Performance, reliability, and security (directive §16)

**What was built (real code, not just docs):**
1. `IslandCoordinatorService.pruneRunnable` now also calls `Settings.canDrawOverlays()` on its
   existing 5s tick, and `stopSelf()`s if the overlay permission was revoked mid-session. Chose to
   extend the existing timer rather than add a second one — directive §10's "no recurring
   unnecessary polling" goal weighed against directive §9's "permission recovery" requirement; up
   to ~5s detection latency is the accepted cost.
2. `NotificationSource.clearAll()` + a new `activeIds` set, called from a new
   `DynaIsleNotificationListenerService.onListenerDisconnected()` override. Previously, revoking
   notification access while DynaIsle was running left the island frozen on stale content forever
   — nothing reacted to the disconnection at all. Deliberately does **not** call `requestRebind()`:
   that API exists for the app to recover from disabling itself, not to fight back against a user's
   own revocation, which would be contrary to directive §9's intent.
3. `NotificationPrivacyLogTest` — the first automated (not just manually-reviewed) check that
   notification content never reaches a log line, using Robolectric's `ShadowLog` and a unique
   marker string. Closes PR-8's previously-named gap for `NotificationSource` specifically.

**What was reviewed and documented, with real findings rather than a rubber stamp:**
- `docs/security/privacy-architecture.md`, `permission-inventory.md` (closes NFR-3),
  `data-safety-review.md` — verified via actual grep + dependency-list inspection (not assumed)
  that no networking/analytics dependency exists anywhere in the project.
- `docs/engineering/performance-strategy.md` / `docs/testing/performance-results.md` — explicitly
  state that zero profiling/battery/frame-timing measurement has been possible (no device), rather
  than fabricating numbers, which directive §22 forbids outright.
- `docs/research/android-compatibility-matrix.md` — cited public OEM-restriction documentation
  (Xiaomi/Samsung/OnePlus/Huawei), explicitly labeled as desk research, not device-tested; surfaced
  a real, unimplemented onboarding gap (no OEM-specific autostart guidance exists in-app).
- `design-review-log.md`'s new accessibility-review section — found and named two real,
  **unresolved** gaps (long-press-only expand gesture; unlinked label/control pairs for screen
  readers) rather than claiming them fixed, and explicitly declined to force the compact island's
  touch target to 48dp without device/design input, since that would trade away the Dynamic-Island
  visual benchmark this whole product is built around — recorded as an open decision, not a
  unilateral call.

**Verified:** [run 52155699122](https://github.com/VictorCyberDev/dynaIsle/actions/runs/52155699122)
— `:core:test`, `:app:testDebugUnitTest` (including the new `NotificationPrivacyLogTest` and 2 new
`clearAll()` cases), and `:app:assembleDebug` all succeeded, polled via `gh api`.

**Not done this phase, named rather than silently dropped:** any actual performance measurement
(requires a device); extending the privacy-log test to `MediaSource`/`BatterySource`/`TimerSource`;
fixing either of the two named accessibility gaps (both need device/TalkBack testing to do right);
any in-app OEM-restriction guidance.

**CI flake encountered and resolved, recorded honestly:** the first push for this phase (commit
`cd2640c`, a doc-only follow-up commit) failed CI on run `52155986175` — `:app:testDebugUnitTest`
failed with every test in the suite throwing the same `java.io.IOException` from inside
Robolectric's `MavenArtifactFetcher` (an SDK-jar download blip in the GitHub Actions runner), not a
real regression — confirmed by reading the failure logs (`gh run view --log-failed`) and noting the
diff was documentation-only. Fixed by `gh run rerun 52155986175`, which then succeeded; confirmed
via `gh api .../jobs` that both `:app:testDebugUnitTest` and `:app:assembleDebug` passed on rerun.
Noted here rather than silently reusing the first (failed) run as if it had passed.

**Proceeding to Phase 8 (commercial readiness) requires Victor's explicit authorisation before any
billing implementation or cost is incurred, per the directive's own §16/§25 instructions — this is
flagged here rather than assumed, and Phase 8/9 work will stop short of anything requiring that
authorisation until it's given.**

## 2026-12-27/28 — Phase 8: Commercial readiness (directive §16, scoped by Victor's explicit choice)

**Authorisation obtained before starting, per directive §16/§25:** asked Victor directly how
Phase 8 should proceed (options offered: free/no-monetisation, free-with-planned-IAP-later,
implement billing now, hold off entirely). **Victor's answer: "Free, no monetisation."** This
decision governs everything below — no Google Play Billing integration, no purchase/entitlement
code, no Pro-tier feature gate was written or even scaffolded this phase.

**Real finding surfaced, not glossed over:** `brand-strategy.md` research turned up a registered
USPTO trademark on the literal phrase **"DYNAMIC ISLAND"** (serial 97585886, registration 7377338,
status Registered, owned by Apple Inc.). No direct conflict was found for the string "DynaIsle"
itself (no competing app, domain registration, or trademark filing under that exact name), but this
is a web-search finding, not a legal clearance opinion, and is labeled as such in the doc. Per
directive §13 ("do not rename without approval"), the name was **not** unilaterally changed — three
options (keep name / rename / pursue real trademark clearance) are laid out for Victor to decide,
with a recommendation to add an explicit "not affiliated with Apple" disclaimer to the store listing
in the meantime (already included in the `store-listing.md` draft).

**Deliberate scope boundary, recorded rather than left implicit:** this agent will not generate,
store, or commit the release signing keystore or its passwords, under any circumstance. Added a
property-driven `signingConfigs { create("release") {...} }` scaffold in `app/build.gradle.kts`
that reads `DYNAISLE_RELEASE_STORE_FILE`/`DYNAISLE_RELEASE_STORE_PASSWORD`/
`DYNAISLE_RELEASE_KEY_ALIAS`/`DYNAISLE_RELEASE_KEY_PASSWORD` as Gradle properties that are never
set in this environment or in CI, so the release build type simply has no signing config until
Victor supplies his own keystore outside this environment — explained in full, along with the
`keytool -genkeypair` command for Victor to run himself, in
`docs/engineering/release-signing-guide.md`. Why: a release signing key is an irreversible credential
for the Play Store listing — if this agent generated or held it, its loss or compromise inside this
environment (no durable private-credential storage exists here) would be unrecoverable for Victor.
`.gitignore` updated to exclude `*.jks`, `*.keystore`, `keystore.properties` defensively, even
though none are ever written here.

**Other real work this phase:** `proguard-rules.pro` added (a near-empty baseline, with reasoning
comments noting no reflection/annotation-driven serialization/JNI exists in this codebase to break),
wired into the `release` build type's `proguardFiles(...)`, but `isMinifyEnabled` deliberately left
`false` — R8 behavior is unverifiable without a device, and flipping it blind risks a silent runtime
break directive §18 warns against. App icon redesigned as an original vector capsule/pill shape
(matching the overlay's own compact-state silhouette), replacing the prior placeholder — checked by
reading vector-path geometry against Android's adaptive-icon safe zone, not by rendering on a real
launcher (named gap, not claimed as visually verified). `privacy-policy.md` and
`data-safety-review.md`-grounded `store-listing.md` drafted directly from Phase 7's
already-CI-verified security facts, not invented; screenshots explicitly **not** produced (no
device) and named as a gap rather than faked.

**Not done this phase, named rather than silently dropped:** any billing/IAP code (out of scope by
Victor's own choice); real screenshots; legal trademark clearance; actual keystore generation
(Victor's own step); filling in the privacy policy's placeholder effective date and contact details
(deferred to actual publication time).

**Proceeding to Phase 9 (release candidate)** — directive §16 lists this as the final phase; unlike
Phase 8's billing question, Phase 9 carries no authorisation gate of its own, though its own
"do not publish to Google Play... without explicit authorisation" rule still applies to the actual
publish step, not to preparing the release candidate itself.

## Open decisions (not yet made — flagged per directive §22, not silently deferred)
- Whether the app's own chrome (not just the overlay) should ever follow the Studio accent color — deferred from Phase 6 (see above); needs real design input, not an engineering default.
- Product name "DynaIsle" vs. Apple's registered "DYNAMIC ISLAND" trademark — researched this phase (see Phase 8 entry above: no direct conflict found for "DynaIsle" itself, but this is not a legal clearance opinion). Victor still needs to choose: keep the name as-is with a non-affiliation disclaimer, rename, or pursue real trademark clearance before any public release.
- minSdk floor of 31 is a provisional engineering call based on open-source precedent, not yet cross-checked against Play Store's current device-distribution data.
- Whether/when to pursue a possible future Pro tier — explicitly not a commitment, see `docs/business/monetisation-strategy.md`'s "Revisit triggers" section; this release ships free with no monetisation per Victor's explicit choice.
