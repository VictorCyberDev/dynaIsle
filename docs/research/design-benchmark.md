# Design Benchmark — Apple Live Activities / Dynamic Island

Research date: 2026-12-23. Source: Apple's Human Interface Guidelines ("Live Activities") and the WWDC23 session "Design dynamic Live Activities," both publicly documented design guidance — no Apple source code, assets, or branding are referenced or reused anywhere in this project.

## State model (confirms directive §3.1's three-state design is the right shape)
- **Compact** is the default, single-activity presentation living around the camera housing.
- **Minimal** is specifically a multi-activity behavior: when more than one Live Activity is active at once, the system demotes extra activities to a small circular minimal presentation, keeping one "attached" (full compact view) and others "detached" (minimal) rather than trying to show everything at full size simultaneously. This is a concrete, useful precedent for DynaIsle's own §3.1 "multiple simultaneous activities" problem — demote, don't crowd.
- **Expanded** appears on a long-press or on an "alerting" update (a state change important enough to interrupt), and automatically contracts back to compact afterward. This "alerting update triggers temporary expansion, then auto-collapses" pattern is worth adopting directly — it's a concrete answer to directive §3.1's "transition states ... predictable" requirement, not just an aesthetic.
- Newer guidance (WWDC24+) extends the expanded view to both portrait and landscape and generally pushes toward "prioritize the few things people most need to know over time" rather than maximizing information density — directly relevant to directive §7.1's "avoid poor information density."

## Visual rules worth adopting as our own (reimplemented, not copied)
- **No custom background color or imagery inside the island itself** — treat it as a transparent canvas for foreground content, with only a tint color applied to text/symbols/border. This is a strong, specific answer to directive §7.1's "restrained colour" goal, and avoids a common amateur mistake (treating the island like a colorful card).
- **No interactive buttons inside the compact/minimal presentations** — interaction is handled by tapping through to the host app, not by in-place controls at the smallest sizes. This has a direct, important consequence for our own media-control design (§6.2): Apple's own system reserves true in-place playback controls for the *expanded* presentation, not compact/minimal. Worth mirroring rather than over-building interactive compact controls.
- Don't design app UI elements that try to visually draw attention to the island itself — the island is meant to feel like a quiet, ambient system surface, not something the hosting app's own interface competes with or mimics.

## What this means for DynaIsle specifically
This validates three of the directive's own instincts rather than contradicting them:
1. Compact/Minimal/Expanded as three *genuinely distinct* interaction models (not just three sizes of the same layout) — Minimal exists specifically to solve the multi-activity problem, which maps directly onto our own `ActivityCoordinator` "one visible, rest demoted" design already implemented in `core/`.
2. Auto-expand-on-alert, auto-collapse-after is a transition pattern to adopt directly for our own motion system (§3.3), not just inspiration — it's a specific, two-step state machine (collapse → expand-on-alert → auto-recollapse) we can implement and test.
3. Keep compact/minimal presentations non-interactive (tap-through only); put real controls in expanded only. This narrows the engineering surface for Phase 5 media controls and avoids a known over-build trap.

## Explicitly not copied
No Apple icon, glyph, animation curve value, asset, or exact visual design was reproduced — this document describes publicly stated *design principles* only, which is what directive §4.5 asks for ("use these as design-quality benchmarks... do not copy proprietary Apple assets").
