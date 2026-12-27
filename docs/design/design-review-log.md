# Design Review Log

Directive §17 requires every screen to pass a 13-point design quality gate before being declared
complete. This file did not exist until this review pass (2026-12-26) — screens across Phases 2-4
were marked "IMPLEMENTED" in the tracker without ever going through this gate explicitly. That is
itself a finding of this review, not something to paper over: the gate is applied retroactively
here, honestly, including where the answer is "no" or "can't tell without a device."

No screenshot tooling is available in this environment (no emulator/device, no Compose Preview
renderer wired up here) — per directive §17, "do not claim visual verification without screenshots
or a real rendered interface." Every answer below is a source-level design review (spacing values,
color tokens, type scale, structural hierarchy as written in the Compose code), not a verified
rendered screenshot. That distinction is kept explicit per item, not blurred.

## Scoring key
✅ Addressed in code as written · ⚠️ Partially addressed / real gap named · ❓ Cannot be assessed without a device/renderer

## Home (`HomeScreen.kt`)
| # | Gate | Verdict | Note |
|---|---|---|---|
| 1 | Looks premium | ❓ | Uses the Phase 2 Material 3-based theme; no screenshot exists to judge against directive §7.1's "premium/elegant/confident" bar |
| 2 | Intentionally designed | ⚠️ | Live preview sits in a plain `Box` styled as a strip, not a simulated phone bezel — functional, documented as unpolished (DECISIONS.md 2026-12-25) |
| 3 | Clear hierarchy | ✅ | Island status → live preview → navigation shortcuts is a deliberate top-to-bottom order |
| 4 | Information density | ✅ | Four navigation targets (Onboarding/Settings/Island Studio/Diagnostics) plus one preview — not cluttered |
| 5 | Consistent spacing | ❓ | No device render to confirm actual rendered spacing, only the Compose modifiers as written |
| 6 | Coherent icons | ❓ | No custom iconography built yet — Phase 3 used default Material icons only; §13 original icon work is a Phase 8 (branding) deliverable |
| 7 | Deliberate typography | ❓ | Uses `MaterialTheme.typography` defaults from P2-7's restrained theme, not yet a custom type scale |
| 8 | Visually balanced | ❓ | Cannot assess without a render |
| 9 | Smooth transitions | ❓ | Navigation uses default Compose Navigation transitions, not custom ones — no motion-system.md exists yet (real gap, see below) |
| 10 | Dark/light both work | ⚠️ | `DynaIsleTheme(darkTheme)` is wired (P2-7, P3-1) but never rendered/compared side by side in this environment |
| 11 | Different screen sizes | ❓ | Not tested — no device/emulator |
| 12 | Accessible | ⚠️ | No explicit `contentDescription`/touch-target-size audit has been done on this screen yet — real gap, moved into Phase 7 |
| 13 | Communicates flagship promise | ❓ | Can't judge without seeing it rendered |

**Verdict: functional and structurally sound, but the directive's own bar ("premium," "flagship") is unverifiable from source alone — this screen needs a real render pass before it can honestly be called design-complete.**

## Onboarding (`OnboardingScreen.kt`)
| # | Gate | Verdict | Note |
|---|---|---|---|
| 1-2 | Premium / intentional | ❓ | Text-and-button flow, no illustration/animation accompanying each permission ask (directive §7.2 asks for "why each permission is needed" — present as text, not as a designed moment) |
| 3 | Clear hierarchy | ✅ | One permission ask at a time (progressive disclosure, matching §7.2's "do not overwhelm users") |
| 12 | Accessible | ⚠️ | Buttons/switches use default Material components (reasonable baseline), but no explicit audit |
| 13 | Flagship promise | ⚠️ | Correct in substance (progressive permissions, re-check on resume) but plain in presentation — a real gap against "staged, carefully designed experience" |

**Verdict: functionally correct and matches the directive's permission-sequencing requirement; visually minimal rather than "premium onboarding."**

## Settings / Island Studio (`SettingsScreen.kt`, `IslandStudioScreen.kt`)
| # | Gate | Verdict | Note |
|---|---|---|---|
| 2 | Intentional | ⚠️ | Island Studio is explicitly a reduced scope (2 sliders only — vertical/horizontal offset) by deliberate Phase 3 decision, not yet the "major differentiator" §7.2 calls for. Phase 6 is where shape/corner-radius/color/theme controls land. |
| 4 | Information density | ✅ | Settings groups are small and single-purpose (theme toggle, per-app list) |
| 9 | Smooth transitions | ❓ | Slider live-updates the real overlay (`wm.updateViewLayout`) — mechanism confirmed, motion quality unverified |
| 13 | Flagship promise | ⚠️ | Correctly non-decorative (every control has a real effect, §18) but visually under-built relative to the "Studio" ambition in §7.2 |

**Verdict: honest and functional, explicitly a first slice (documented in DECISIONS.md) — the real design-quality bar for Island Studio is a Phase 6 deliverable, not yet met.**

## Overlay rendering — Compact/Expanded (`IslandOverlayContent.kt`)
| # | Gate | Verdict | Note |
|---|---|---|---|
| 1 | Premium | ❓ | No device render — cannot assess against a real camera cutout |
| 9 | Smooth transitions | ❓ | `AnimatedContent`-driven state changes compile but have never been observed running |
| 12 | Accessible | ⚠️ | Compact/Expanded rely on tap/long-press distinctions (§15: "usable without requiring precise gestures") — a long-press gesture is a meaningful accessibility risk for users with motor impairments; not yet addressed. Real finding, carried into Phase 7. |
| 13 | Flagship promise | ❓ | This is the single most important surface in the entire product per §2/§3, and it is the least visually verifiable one in this environment |

**Verdict: this is the most important unresolved design-quality question in the whole project. Nothing here can honestly be marked design-complete without a real device render.**

## Cross-cutting gaps this review surfaces (not previously tracked as design-specific items)
1. **No `docs/design/design-system.md`, `motion-system.md`, or `screen-specifications.md` exist yet** — directive §19 names all three. The actual design tokens (color, spacing, type scale) currently live only inside `Theme.kt`'s code, not in a reviewable design doc. Closing this doesn't require a device and should happen before/alongside Phase 6's larger Island Studio work.
2. **Long-press-to-expand (P4-2's interaction model) has not been checked against §15's "usable without requiring precise gestures."** This is a real accessibility risk, not a cosmetic one — flagged for Phase 7's accessibility review, not deferred silently.
3. **No custom iconography** exists — default Material icons are used throughout. Original icon work is correctly scoped to Phase 8 (branding) per the directive's own phase breakdown, not a gap in Phases 1-5.

This log will be appended to, not rewritten, as more screens are built (Phase 6) and as device access (if it becomes available) allows the ❓ items to be resolved into ✅/⚠️ with an actual screenshot.

## Accessibility review (Phase 7, directive §16/§15, 2026-12-27)

A source-level accessibility pass across the whole app, closing the "carried into Phase 7" items
named above. As with the rest of this log: ✅/⚠️ for things actually checked against the code, ❓
only for what genuinely requires a device (TalkBack navigation order, actual touch-target hit
testing, real contrast measurement under ambient light).

| Area | Finding | Verdict |
|---|---|---|
| Long-press-to-expand gesture (§15 "usable without requiring precise gestures") | Still unresolved. `combinedClickable`'s long-press is the *only* way to manually expand the island without waiting for an auto-expand trigger. No alternative single-tap or accessibility-service-friendly path exists. This is a real, unresolved finding, not newly discovered but not fixed either — a proper fix (e.g. a tap-and-hold duration that respects `AccessibilityManager.isTouchExplorationEnabled()`, or an alternative affordance when TalkBack is on) needs device/TalkBack testing to get right rather than a guess. | ⚠️ Real gap, deferred to Phase 9's final defect audit or a dedicated accessibility pass with a device |
| Touch target size (compact island, §15) | `CompactContent`'s clickable `Box` sizes itself to its text content plus 8dp vertical padding — roughly 32-36dp tall by source inspection, below the ~48dp minimum Android's own accessibility guidance recommends for touch targets. Deliberately **not** patched reflexively this phase: real Dynamic Island-style compact pills are intentionally short (mimicking iOS's own ~37pt compact height), so forcing 48dp here is a genuine design-vs-accessibility tension, not a bug with one obvious fix — it needs a real design decision (and ideally a render to judge against), not a unilateral code change. | ⚠️ Real, named gap — open decision, not silently patched |
| Programmatic label/control association (Switch/Slider rows in `IslandStudioScreen.kt`, `SettingsScreen.kt`) | Labels (`Text`) sit visually next to `Switch`/`Slider` composables but are not joined via `Modifier.semantics(mergeDescendants = true)` or an equivalent `toggleable`/`Role` wiring. A screen reader encountering these rows gets the label and the control as two separate, unnamed announcements rather than one "Reduce motion, switch, off" announcement. Real, concrete, fixable gap — not fixed this phase due to the number of call sites involved; tracked rather than silently left for someone to discover later. | ⚠️ Real gap, not yet fixed |
| Color-independent meaning | Reviewed `OnboardingScreen.kt`'s permission-status indicators — these pair a ✓/✗ glyph with text, not color alone, so they pass directive §15's "do not communicate critical information through colour alone." Phase 6's accent-color/background contrast switch (`accentColor.luminance() > 0.5f`) is a genuine, if simplified (not full WCAG ratio), contrast safeguard — see IMPLEMENTATION_TRACKER.md P6-3. | ✅ |
| `contentDescription` on icons | Grepped the whole `app/` tree for `Icon(` composable usage: none found outside the one system-notification small icon (not a UI element needing a content description). No icon-only buttons exist anywhere in the app yet, so there is currently no content-description gap to find — this may change as Phase 8 branding work adds real iconography. | ✅ (for current UI; revisit when icons are added) |
| Reduced motion (§15/NFR-4) | Closed this phase — see IMPLEMENTATION_TRACKER.md P6-3. `reduceMotion` swaps the overlay's Compact↔Expanded transition to an instant cut. Not yet verified against the *system* "Remove animations" accessibility setting (i.e., DynaIsle's own toggle is independent of, not derived from, the OS-level setting) — a user who enabled the system setting still has to separately enable DynaIsle's own toggle. Named as a follow-up, not claimed as integrated. | ⚠️ Implemented but not integrated with the OS-level setting |

**Verdict:** two real, unresolved accessibility gaps (long-press-only expand, unlinked label/control
pairs) are carried forward rather than claimed fixed; one design-vs-accessibility tension (compact
touch-target size) is named as an open decision rather than unilaterally resolved; reduced-motion
and color-independence are each genuinely improved this phase, with their own remaining caveats
stated plainly.
