# Competitor Analysis — Android "Dynamic Island" apps

Research date: 2026-12-23. Sources are cited inline; anything not sourced is my own read of the market, not a verified fact.

## Landscape

Every known competitor in this space is a **notification/overlay re-skin**, not a deep system integration. There is no dominant platform-maker entrant (no Samsung/Xiaomi/Google first-party equivalent found in this research pass).

### dynamicSpot (Jawomo) — market leader
- Positioned as "Dynamic Island for Android"; wraps a pill around the punch-hole camera that morphs on notification/music/call/charging events. [techradar.com, bgr.com]
- **Over 1 million installs** reported by April 2023, and a Czech outlet reported the Play listing had passed **5 million downloads** more recently (exact current count not verifiable without Play Store console access). [phonearena.com, smartprix.com, svetandroida.cz]
- Rating ~4.3 from 2,000+ users at an earlier milestone. [phonearena.com]
- **Architecture signal of note:** APK metadata states the app "uses the AccessibilityService API to display a dynamicSpot popup to enable multitasking" rather than `SYSTEM_ALERT_WINDOW`+overlay. [apkmirror.com] This is a meaningfully different (and riskier, Play-policy-wise) approach than the overlay-window architecture this directive specifies in §9 ("do not use Accessibility Service as an unjustified shortcut"). A 2022 outlet flagged security concerns about this exact choice. [soyacincau.com]
- Freemium: lock-screen presentation and other options gated behind a "Pro" tier. [phonearena.com]
- Early hands-on coverage was harsh on quality ("I just tried the Android version ... and it's awful"). [tomsguide.com] This is a 2022 first-impression, not necessarily current state — the app has since added Android 16 optimizations and automatic app detection per recent changelog entries. [apkmirror.com]

### NotiGuy
- Notification-only island (confirmed: "covers notifications only... won't activate when you play Spotify"). [maketecheasier.com]
- Differentiator: lets users manually map the camera-hole position via an "Interactive Camera Hole" calibration flow, with single-touch mapping free and more advanced calibration gated as premium. [maketecheasier.com]
- Supports inline actions (Reply, Mark as read) and configurable "Minimized Notification Style" shapes.
- **Gap vs. dynamicSpot**: no music/media integration found in this research pass — an opportunity if confirmed in deeper testing.

### Material Capsule, Action Notch, Dynamic Capsule: Live Control (Grice Mobile)
- Each covered only briefly in aggregate "N apps to replicate Dynamic Island" roundups; Material Capsule is described as extending beyond pure visual cloning with more personalization and shortcuts. [bgr.com]
- Dynamic Capsule: Live Control markets "notifications, music, charging and more" with a December 2026 update cadence — actively maintained. [play.google.com listing]
- Not enough independent coverage to assess quality, pricing, or complaints with confidence; flagged as needing direct Play Store inspection rather than further web search.

## Recurring themes across the category
- **Camera-hole calibration is treated as a core feature, not an edge case** — at least two competitors (dynamicSpot, NotiGuy) ship dedicated calibration UI. This validates directive §3.2/§7.2's emphasis on an "Island Studio" with device-specific calibration.
- **Freemium is the norm**: lock-screen presentation, advanced calibration, and extra customization are the typical paywall boundary, not core notification/music display. This is useful evidence for §12's free/Pro split.
- **No competitor found advertises deep call or navigation integration** — calls and live navigation activities appear to be a genuine, under-served gap industry-wide, consistent with this directive's framing of them as harder/riskier (§6.3, §6.6).
- **Accessibility-Service-based implementations draw scrutiny.** This is a real differentiation opportunity: a privacy-first, overlay-window (not Accessibility Service) architecture is both more defensible to users and more aligned with Play policy expectations.

## What this research could NOT establish
- Current, verifiable install counts, ratings, or revenue for any competitor (would require live Play Store console/API access, which I don't have here).
- Structured user-complaint data beyond what outlets quoted — a proper pass would need direct Play Store review scraping or the dev's own public review exports.
- Pricing of Pro tiers for any competitor (no price point was stated in any source found).

**Recommendation:** treat "privacy-first, overlay-based (not Accessibility Service) architecture with real media-session integration and calibration-first onboarding" as the initial wedge — it's defensible against the category leader's weakest point (AccessibilityService) and matches a confirmed under-served area (calls/navigation can come later without losing competitiveness, since no competitor does them well either).
