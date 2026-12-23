# Feature Gap Analysis

Cross-reference of `competitor-analysis.md` against the directive's full feature list (§6). This is the explicit "what's missing in the market" view; `feature-prioritisation.md` is the "what we're building and when" view — read both together.

| Feature area | Covered well by any competitor found? | Gap / opportunity |
|---|---|---|
| Notifications (compact/expanded, reply actions) | Yes — dynamicSpot and NotiGuy both do this; table stakes | None — must match parity, not a differentiator alone |
| Media/music | Partially — dynamicSpot yes; NotiGuy appears notification-only in this research pass | A genuinely good, session-accurate media experience with no hardcoded app list is a real opportunity, not just parity |
| Camera-hole calibration | Yes — two competitors ship dedicated calibration UI | Already validated as essential, not a gap — see product-requirements.md PR-4 |
| Charging/battery | Not specifically called out in any source found, though described in category-roundup coverage | Likely present across competitors but under-marketed; low-risk, low-differentiation, still worth shipping (high glance value, cheap to build) |
| Timers | Not specifically confirmed for any named competitor in this research pass | Unconfirmed gap — worth a quick Play Store listing check before assuming it's a differentiator |
| Calls | **No competitor found advertises this** | Confirmed industry-wide gap — but directive itself cautions against overclaiming (§6.3) since Android has no CallKit equivalent; treat as "credible differentiator, not a safe bet" (see feature-prioritisation.md §4) |
| Navigation/live activities | **No competitor found advertises this** | Same shape as calls — real gap, uncertain feasibility; Android Live Updates API maturity needs its own research pass before committing |
| Privacy architecture (no Accessibility Service) | **No**, the opposite — the category leader uses Accessibility Service | This is the single clearest, most defensible gap found in this research: a confirmed weakness in the dominant competitor, not a guess |
| Calibration persistence across themes/presets | Partially (NotiGuy's "Interactive Camera Hole" is close) | Multiple saved presets tied to calibration is an incremental, believable improvement, not a wholly new idea |

## Honest limitation
This table reflects what public web search and outlet coverage surfaced on 2026-12-23 — it is not a substitute for directly installing and using each competitor app, which this environment cannot do (no Android device). Treat "no competitor found" as "not found in this research pass," not as a certainty.
