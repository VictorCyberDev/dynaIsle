# Monetisation Strategy

Directive §12. Written during Phase 8 (2026-12-27/28).

## Decision

**DynaIsle ships free, with no monetisation, for this release.** Victor was asked explicitly
whether to (a) ship free with no monetisation, (b) ship free now but architect for a later Pro
tier, (c) implement Google Play Billing now, or (d) hold Phase 8 entirely, and chose (a). This is
recorded here as the actual product decision, not an engineering default — directive §12 requires
a decision to be made and justified, and this is it.

**Consequence for the codebase:** no Google Play Billing Library dependency, no purchase/
entitlement/subscription code, no "Pro" feature gate anywhere in the app. Every feature built in
Phases 2–7 (full notification/media/call/navigation/charging/timer support, Studio customisation,
saved profiles) ships to every user identically. Directive §12's explicit rules — "do not fake
premium access," "do not ship non-functional purchase buttons" — are trivially satisfied because
there is no premium tier and no purchase UI of any kind.

## Evidence this decision was made against (directive: "do not invent a subscription price")

Research into how directly comparable apps monetise today, cited rather than assumed:

| App | Model | Price point | Source |
|---|---|---|---|
| dynamicSpot | Free + one-time IAP for extra gestures/shape editing | ~US$4.99 (reported as "US$499" cents) | [gadgetmatch.com](https://www.gadgetmatch.com/dynamic-island-android-app-dynamicspot/) |
| dynamicSpot (lock-screen feature) | Separate "Pro tier" unlock | Not specified in source | [phonearena.com](https://www.phonearena.com/news/app-gives-android-users-dynamic-island-feature_id142703) |
| Dynamic Pills – OS 26 Live | Free tier (music, notifications, battery, timers) + "Premium Alert Types" one-time unlock | Not specified in source | [appgoblin.info](https://appgoblin.info/apps/com.launchertrends.dynamicisland) |
| Dynamic Island – Notch Alerts, Dynamic Island Lab, Dynamic Island: iOsland | Free (with IAP or ads in some cases) | Varies, not consistently disclosed | `brand-strategy.md`'s competitor table |

**Pattern observed:** the dominant model in this exact category is free core functionality plus a
**one-time IAP** (not a subscription) for secondary customisation features — directly matching
directive §12's own suggested split ("Free: core island functionality... Pro: premium themes,
advanced animation, advanced Studio controls..."). No competitor in this research publishes a
subscription price for this product category specifically, so a subscription model would not be
following observed market practice here. This is useful evidence **for if/when monetisation is
revisited**, not a justification for implementing anything now.

## What this means for a possible future Pro tier (not implemented, not committed to)

If monetisation is revisited later, the features this project has already built map reasonably
onto directive §12's own Free/Pro split without any code restructuring, because nothing is gated
today:
- **Already-free-tier-shaped:** core notifications, media, calls, navigation, charging, timers
  (§6.1–§6.7), basic theme toggle, basic calibration.
- **Already-Pro-tier-shaped, if a future decision gates them:** Studio corner-radius/accent-color
  customisation, multiple saved profiles (Phase 6) — these map directly onto §12's own suggested
  Pro features ("Advanced Studio controls," "Multiple saved profiles," "Additional customisation").

This is an observation about fit, not a plan — no gating exists, and building it would require a
new, separate authorization and its own Google Play Billing integration work (directive §12's full
list: purchase verification, entitlements, restore purchases, subscription status, cancellation,
grace periods, billing errors, offline behaviour, testing, security — none of which has been
started).

## Revisit triggers

Reasonable, non-binding future reasons to revisit this decision: real install/usage numbers once
published (today: zero, pre-release), hosting/support costs becoming non-trivial (today: zero —
no backend exists, see `docs/security/data-safety-review.md`), or Victor simply deciding the
product has matured enough to warrant it. None of these have happened yet.
