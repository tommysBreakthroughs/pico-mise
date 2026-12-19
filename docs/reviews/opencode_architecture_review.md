# Architecture & differentiation review

- **Reviewer:** opencode 1.4.0, `--model venice/gemini-4-neon --variant xhigh --agent plan`
- **Date:** 2026-12-19 (CET), during the Mise build.
- **Prompt scope:** official PICO Space Program judging criteria, current Mise architecture and emulator UX reality.
- **Raw trace:** [opencode_architecture_review.raw.log](opencode_architecture_review.raw.log) (tool trace included; contains no credentials).
- **How the feedback was used:** placement and right-sizing were prototyped and rejected after emulator testing (PICO placed the next window outside the initial viewport); timer-chime, idle-ticker gating, multi-timer badge, spatial hover feedback, template cleanup and the final verification loop were adopted. See [IMPLEMENTATION_NOTES.md](IMPLEMENTATION_NOTES.md).

---

### Critique Against Official Criteria (25% each)

**1. Innovation & Creativity — Strongest Honest Angle (a)**
A recipe + timer app is familiar, and without passthrough, hand/eye input, or scene understanding, Mise won't win on sensor novelty. Your strongest honest angle is **ambient physicalization of time across a decoupled spatial workbench**: separating prep/scaling (Library), high-legibility execution (Cook Mode), and peripheral urgency (Volumetric Timer Totem whose PBR color, counter-rotating shell, and orbiting satellites encode urgency without tab-switching). Pitch *calm spatial ergonomics*, not AR kitchen overlays.

**2. Spatial Experience Design — Fixing Window Overlap (b)**
Stacking Cook Mode and a transparent `1000dp³` Timer volume directly over a `1440×860dp` Library makes Mise feel like cluttered 2D modals—your biggest scoring risk.
- **Do:** Add SDK 6.3.4 `Placement` (`Placement.right(...)` / `Placement.top(...)` via `PlacementContext.containers` in `Main.kt`) and tighten default sizes (`Library` ~`1120×740dp` in `AndroidManifest.xml`, `Cook` ~`920×720dp`, `Timer` ~`720×520×520dp`). Anchor `COOK` right of `LIBRARY` and `TIMER` right/above `COOK` (fallback `LIBRARY`) for an unobstructed spatial triptych.
- **Keep:** All three container forms (Planar + Planar + Volumetric is your spatial differentiator).
- **Skip:** Stage-only `minimizeWindowContainer()`.
- **Add:** SDK `spatialHoverEffect` on `MiseButton`/`RecipeRow` for native PICO ray/pointer feedback.

**3. Technical Implementation — Highest-Leverage Polish (c)**
Your pure-Kotlin logic (`CookTimer`, `RecipeScaler`, `CookNavigator`) and multi-window Compose snapshot sync are credible. Three targeted fixes will stand out to PICO engineers reviewing code/APK:
- **Ticker & 3D smoothness:** `MiseState.ensureTicker()` ticks every 250 ms even when zero timers are running (wasting recompositions across all three windows), while 250 ms steps make `TimerVolume`'s satellites stutter at 4 Hz on video. Gate the ticker when idle, cache entity/material refs instead of `.find` per update, and drive smooth 30–60 fps orbit from frame time while active.
- **Remove template leftovers:** Delete `ExampleUnitTest.kt` (`2+2=4`), unused `assets/box.usdz`, `res/drawable/sci_fi_box.xml`, and unused `spatial-ui-sense`/`spatial-ui-tracking` deps in `app/build.gradle.kts`.
- **Surface multi-timer priority:** Show a compact `1 of N timers` badge in `TimerPanel` (and add `MiseState` tests) so `TimerFocus` urgency switching is visibly provable.

**4. Polish & Presentation — Agentic Workflow & Demo Video (d)**
- **Best Use of Agentic Workflow:** Avoid generic "AI wrote the code" claims. Document a **verifiable closed-loop workflow**: pure-Kotlin domain + JUnit test generation, PICO CLI/Gradle build + emulator install/screenshot verification, and automated architecture/SDK review loops (e.g., verifying `Placement` vs. stage-only minimize). Include a concise workflow diagram and exact CLI commands in Devpost/README.
- **Demo Video (60–90 s, real emulator capture):** Show the non-overlapping 3-window triptych upfront: select recipe → scale servings → open Cook Mode beside Library → start a 30 s step timer → show Timer Totem shift amber → urgent coral → finished chime, plus a competing quick timer demonstrating `TimerFocus`. Tight captions + real chime beat rushed voiceover.

### Risks & Overclaims (e)
- Never claim passthrough, counter anchoring, voice/hands-free control, or hand/eye input—judges install and test the APK.
- Don't cite "27 tests" while `ExampleUnitTest` remains.
- Verify `app-release.apk` installs cleanly on a fresh emulator via `adb install` and `ToneGenerator` (`STREAM_ALARM`) is audible in emulator capture.

### Top 5 Prioritized Recommendations
1. **Add `Placement` layout + right-size all 3 windows** (`Main.kt`, `AndroidManifest.xml`) — removes overlap clutter and creates a true spatial workbench. *(45–60 min)*
2. **Gate idle ticker + smooth `TimerVolume` 3D orbit + multi-timer badge** (`MiseState.kt`, `TimerVolume.kt`) — fixes idle recompositions and 4 Hz video stutter. *(45–60 min)*
3. **Add `spatialHoverEffect` to interactive controls** (`MiseUi.kt`, `HomePage.kt`) — native PICO pointer polish. *(25–30 min)*
4. **Strip template leftovers & unused SDK deps; add `MiseState` tests** (`ExampleUnitTest`, `box.usdz`, `sci_fi_box.xml`, `build.gradle.kts`). *(20–30 min)*
5. **Capture 75 s captioned emulator demo + write verifiable Agentic Workflow section** (CLI loop, test proof, clean APK check). *(60–90 min)*

### Positioning Statement
> **Mise** turns cooking into a calm, multi-window spatial workbench on PICO—pairing scaled prep and large-type step cards with a live-synced volumetric Timer Totem that makes kitchen urgency glanceable in 3D space.
