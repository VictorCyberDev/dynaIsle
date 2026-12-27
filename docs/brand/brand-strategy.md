# Brand Strategy

Directive §13. Written during Phase 8 (2026-12-27/28), after Victor chose "free, no monetisation"
for the commercial direction (`docs/business/monetisation-strategy.md`). As the directive itself
insists: **this is research with citations, not a trademark-clearance opinion** — "do not claim
trademark clearance from a simple web search" is followed literally below. Nothing here should be
read as legal advice; a real clearance search by a trademark attorney is recommended before any
public release, and that recommendation is the single most important line in this document.

## The most important finding first: Apple holds a registered trademark on "DYNAMIC ISLAND"

A web search for prior art found a live USPTO registration: **"DYNAMIC ISLAND," filed by Apple
Inc., serial number 97585886, registration number 7377338, status "Registered"**
([gleanmark.com/trademark/uspto-97585886](https://gleanmark.com/trademark/uspto-97585886)). This
doesn't mean "DynaIsle" infringes it — the names are different words, and trademark risk turns on
likelihood of confusion in context, which is a legal judgment this document isn't qualified to
make. But it does mean two things worth being explicit about:
1. **Apple has actually registered the phrase**, not just used it as marketing language — so any
   store-listing or marketing copy that uses the literal phrase "Dynamic Island" to describe this
   app (beyond a single factual, comparative "island-style" description, which several competitors
   already do) carries more legal risk than it might appear to, and should be avoided or minimized.
2. Several existing competitor apps use "Dynamic Island" directly in their own app names today (see
   below) with no apparent enforcement action visible from this research — but the absence of
   visible enforcement against small apps is not the same as the practice being safe, and isn't
   something this document can respond to with more than "noted, not relied upon."

## Existing apps with similar names or positioning (prior art)

A search for "DynaIsle" itself returned **no apps, domains, or trademark filings using that exact
name** — the closest matches found were unrelated product names that merely start with "Dyna" (e.g.
Dynadot, a domain registrar) or contain "Isle"/"Isles" as an unrelated word. That's a reasonably
positive signal for the specific string "DynaIsle," but it is not the same as a clearance check,
and a basic web/app-store search cannot see unregistered common-law trademark use, pending
applications, or marks registered outside the jurisdictions these sources index.

Several Android apps already occupy this exact product category under their own, different names —
directly relevant to *market* positioning even though none of them use "DynaIsle":

| App name | Positioning | Source |
|---|---|---|
| Dynamic Island – dynamicSpot | Free w/ IAP; notification popup, media controls, timer display | [sourceforge.net/app/dynamicspot](https://sourceforge.net/app/dynamicspot/android/) |
| Dynamic Island – Notch Alerts | Notifications, music animation, charging/Bluetooth alerts | [chrome-stats.com](https://chrome-stats.com/d/dynamic.island.notification) — notably requests `ACCESS_COARSE_LOCATION` and uses Accessibility Service, exactly the broader-privacy-surface pattern DynaIsle's `permission-inventory.md` names as a deliberate differentiator |
| Dynamic Island Lab | ~41.5K installs, 3.49★ average | [appgoblin.info](https://appgoblin.info/apps/io.iftech.widgetlab.dynamicisland) |
| Dynamic Island: iOsland, iOS16 | In-app purchases; claims no data collection | [appgoblin.info](https://appgoblin.info/apps/com.dynamicisland.android.iosland) |
| Dynamic Island for Android | 32.2K installs, 303 ratings, 3.50★ | [appgoblin.info trends](https://appgoblin.info/apps/com.island.appnextg/trends) |
| Dynamic Island (original, 2022) | Ad-supported, ~3K installs | [appgoblin.info](https://appgoblin.info/apps/com.kyraa.dynamic.island) |

This is a crowded, low-differentiation niche by name alone — reinforcing why `docs/research/competitor-analysis.md`'s existing emphasis on privacy (no Accessibility Service, no location/analytics) is a real differentiator rather than a marketing claim: the Notch Alerts competitor above is a concrete example of the more invasive pattern DynaIsle avoids.

## Domain availability

Searches for `dynaisle.com`/`dynaisle.app` did not return a conclusive WHOIS/registration result
either way through the sources available to this research. **This should be checked directly at a
registrar (e.g. Namecheap, Dynadot, Google Domains) before any public launch** — this document does
not claim availability it hasn't verified.

## Recommendation

Given the above, three options, with no single one being obviously correct from research alone:

1. **Keep "DynaIsle"** — no app, trademark filing, or domain conflict was found for the exact name;
   accept the (unquantified, not legally assessed) proximity to Apple's registered "Dynamic Island"
   mark as a residual risk, mitigated by never using Apple's literal phrase in marketing copy and
   never using Apple-style visual iconography (directive §13's own rule, already followed).
2. **Adopt a working alternative for public release** that doesn't echo Apple's registered phrase
   at all — e.g. a name built around "cutout," "pill," "notch," or an invented, non-descriptive word
   — trading away existing familiarity/SEO-adjacency to the (very real) "Dynamic Island for Android"
   search category for lower trademark risk.
3. **Get an actual trademark clearance search done** (a paid service or a few hours of an IP
   attorney's time) before deciding, rather than deciding from this research alone.

Per directive §13 ("do not rename the product without approval"), **this document does not rename
DynaIsle** — it surfaces the Apple-trademark finding plainly so Victor can decide with that
information, continuing under the current name (per the explicit instruction already given this
session to proceed under the working name through Phase 8) unless told otherwise.

## Visual identity (directive §13's other required deliverables)

- **App icon:** `app/src/main/res/drawable/ic_launcher_foreground.xml` (new, this phase) — an
  original vector design: a rounded pill/capsule shape (the overlay's own silhouette, not Apple's
  cutout-camera shape) on a solid background, in the app's existing dark/accent palette. No
  reproduction of Apple's icon, camera-cutout imagery, or any existing competitor's mark.
- **Brand colours:** reuses the existing `DarkColors`/`LightColors` from `ui/theme/Theme.kt` rather
  than inventing a separate, disconnected "brand" palette — the app's own UI *is* the brand surface
  here, there being no separate marketing site yet.
- **Typography:** the app uses Compose Material 3's default type scale; no custom brand typeface
  has been licensed or bundled, which is an honest gap, not an oversight — a bundled custom font is
  a real licensing/APK-size decision better made once there's a reason to (a marketing site, print
  material), not retrofitted speculatively.
- **Logo direction / store screenshots direction / product voice:** see
  `docs/business/store-listing.md` (this phase) for the actual draft copy and voice; a separate
  from-scratch "logo" beyond the app icon itself hasn't been produced — same reasoning as typography
  above.

## Known gap

No legal professional has reviewed any of this. The Apple trademark finding above is real and
cited, but what it *means* for this specific product is a judgment this document deliberately does
not make.
