# PICO Space Program submission copy

> **Owner review required.** This is a draft in the entrant's voice based on the work in this repository. Verify all facts, links and the official form fields on submission day; the rules were last updated 16 December 2026. The Devpost form may have per-field length limits — trim without dropping the AI disclosure or PICO-specific testing instructions. Do not add accounts or send anything on the owner's behalf; this file is only copy.

## Project name

**Mise — spatial cooking copilot**

## Tagline

**A calm, multi-window kitchen workbench with a 3D timer totem.**

## Track and categories

- **Track:** Best Native Spatial SDK Track Submission (PICO Spatial SDK / Kotlin)
- **Optional category:** Best Use of Agentic Workflow
- **Do not select:** Best Use of Frontier Models, Best Mobile App Port, Best XR Port categories, or University Cup unless the owner is individually eligible. Mise has no in-app frontier model, is not a port, and is not submitted as a university project. All track/category selections must match the final submission form and rules.

## Built with

Kotlin · PICO Spatial SDK 6.3.4 · PICO Spatial UI · PICO CLI 1.0.0 · Android 15 (API 35) · Jetpack Compose-based spatial UI · Gradle 8.13 · JUnit 4 · PICO Emulator 6.3.1

## Inspiration

Cooking with a tablet is a flat experience: the recipe, the next step and the timer compete in one small rectangle, and the cook keeps washing their hands to wake the screen. I wanted to design for **spatial ergonomics** instead of AR kitchen overlays. Mise separates the cooking work into places: a Library to choose and scale a recipe, a Cook Mode with one large, readable instruction, and a volumetric Timer Totem that keeps time visible as a physical object. The 3D Totem was the seed of the project — kitchen time should be glanceable across the room, not hidden in another tab.

## What it does

Mise is an offline native spatial app for PICO OS 6 with three linked windows:

- **Library (planar):** eight original recipes, tags, difficulty, tips, and real ingredient scaling from 1 to 12 servings. Spatially, it is the calm prep surface, with a dismissible onboarding strip and a timer pill that stays in sync when other windows start timers.
- **Cook Mode (planar):** a step-by-step guide with a progress bar, oversized instructions, real timed steps, pause/resume/restart/clear controls, and a completion screen. It opens as its own window and reuses its single instance on repeat launches.
- **Timer Totem (volumetric):** a PICO ECS scene with a PhysicallyBasedMaterial core cube, a transparent counter-rotating shell, and three orbiting satellites. Colour, spin and orbit follow timer urgency. A floating AttachmentPanel provides a live readout, 1/5/10-minute quick timers, pause/restart/clear/close controls, and a native completion chime.

A single shared state drives every window. With multiple timers, the Totem prioritises the most urgent running timer, then a paused one, then a finished one, and shows `TIMER TOTEM · N ACTIVE`. The app uses PICO's spatial hover feedback and requests no network, camera, microphone or location permission. It runs in the official PICO Emulator; no headset is needed.

## How I built it

I built Mise with the **PICO Spatial SDK 6.3.4** in Kotlin. The app uses `DefaultWindowContainer` and two explicit `WindowContainer`s, `LocalSpatialNavigator` for opening/closing windows by ID and tag, a `SpatialView` with PICO ECS entities for the Totem, an `AttachmentPanel` for its controls, PICO's Compose-based UI and `spatialHoverEffect` for pointer feedback.

The core logic is pure Kotlin and independent of Android: `CookTimer` (timestamp-based countdown, pause/resume/restart/finish, urgency), `RecipeScaler` (servings and kitchen fractions), `CookNavigator` and `TimerFocus` (multi-timer priority and tone mapping). There are 27 JUnit tests and all pass. The release APK was installed and driven through the official PICO Emulator 6.3.1 using PICO CLI's semantic `interact query/perform` controls and a repeatable smoke script.

I used AI coding tools openly: **PICO CLI 1.0.0** scaffolded the project and provided the SDK knowledge and emulator; a **DeepSeek Harness** AI coding agent (**deepseek-flash** model) implemented the app, tests, documentation and diagrams; and two **opencode** plan-review runs (model `venice/gemini-4-neon`, xhigh) critiqued the architecture and final package. I reviewed and verified the result locally before this submission. Details are in the repository's `docs/AI_DISCLOSURE.md` and `docs/AGENTIC_WORKFLOW.md`.

## Best Use of Agentic Workflow — how the agent built it

The build ran as a verifiable loop, not a one-shot generation:

1. `pico-cli project create` generated the PICO Spatial SDK project; `pico-cli knowledge pull` fetched the SDK 6.3 knowledge base.
2. The coding agent inspected the PICO APIs, wrote the Kotlin domain and Compose/ECS screens, then ran `./gradlew testDebugUnitTest assembleRelease` after each change.
3. Failures became test cases: the final suite covers recipe integrity, all recipes across all 12 serving counts, fraction/rounding rules, every timer transition, focus selection, tone mapping and step navigation.
4. The agent installed and launched the APK in the PICO Emulator, then used PICO CLI's semantic controls to read the real UI and perform clicks. A smoke script now replays the Library → Cook Mode → Timer Totem → quick timer → step timer → close path.
5. Two opencode plan runs (an architecture/differentiation review and a final red-team pass) critiqued the work against the official judging criteria. I kept the recommendations that survived emulator testing (timer chime, idle-ticker gating, multi-timer badge, spatial hover, bounds/readability fixes, template cleanup, an extra real test suite) and rejected window placement because the emulator did not auto-frame the new window. Both review traces are in the repository.

The demo video includes a short segment showing this loop, as required for the Best Use of Agentic Workflow category.

## Challenges I ran into

- Making a 3D timer **readable** while it floats in front of other windows: I added a dark, rounded card inside the PICO AttachmentPanel so the live time and controls stay legible.
- A panel placed too far right was clipped by the volumetric WindowContainer boundary. I moved and narrowed it so the Close button and all controls are fully inside the volume, with the satellites still visible.
- Coordinating multiple timers across three windows: one shared state and a single focus-selection function keep the Cook row, Library pill and Totem in sync.
- The PICO SDK's `minimizeWindowContainer` is documented as stage-only, and a `Placement` triptych left the new window outside the initial emulator viewport. I kept discoverable foreground windows and let PICO's native window controls handle arrangement.
- There was no physical PICO headset in the environment, so all verification is on the official emulator, which the rules allow.

## Accomplishments I am proud of

- A complete, genuinely working three-container PICO OS 6 app: planar library, planar cook flow, and a true volumetric ECS timer with PBR materials and a floating spatial control panel.
- 27/27 JUnit tests passing with real domain coverage, plus a reproducible release-APK smoke test on the official PICO Emulator.
- A local-first, permission-light design: no network, no accounts, no API keys, no camera/microphone access inside the app.
- A full AGENTIC-WORKFLOW paper trail: PICO CLI scaffold, test/build loop, emulator interactions, architecture review and red-team review, with adversarial suggestions adopted or explicitly rejected.

## What I learned

Spatial design is not just bigger UI. The most useful interactions in Mise are the ones that give each part of cooking its own place, while keeping a single source of truth so the places agree. I also learned to test spatial claims in the emulator: PICO's window-bounds clipping and focus behaviour only became obvious in real captures. Working with an AI agent works best when every generated claim has a command, a test or a capture behind it.

## What's next for Mise

- Physical PICO device testing and fine-tuning for hand/controller comfort.
- Session persistence for timers, selected recipe and servings, so the kitchen survives an app restart.
- A closer look at stage-based layouts, eye/hand tracking and optional hands-free step advancement (none of these are claimed in this submission).
- More recipes, bilingual/card content and accessibility options for low-vision users.
- Optionally, a bring-your-own-model "sous-chef" assistant if I can add one without compromising the offline, key-free core.

## Testing instructions for judges

1. Install **PICO CLI 1.0.0** and the **PICO Emulator 6.3.1** from PICO's developer documentation, then start the emulator. No headset is needed.
2. Download **`Mise-1.0.0.apk`** from the GitHub Release (link below) and install it on the running emulator with `adb install -r Mise-1.0.0.apk` or `pico-cli app install Mise-1.0.0.apk`.
3. Launch **Mise** from the PICO app launcher, or run `adb shell am start -n com.dawnclerk.mise/.platform.LaunchActivity`.
4. Use the PICO OS pointer/ray to select a recipe, scale servings with −/+, then tap **Cook mode**. Tap **Start 0:30 timer**. Use the timer pill in the Cook header to open the **Timer Totem**; start **5 min** to see two active timers and focus behaviour. Wait for the 30-second timer to finish and clear the 5-minute timer to see the finished state.
5. No login, network connection, API key or paid service is required. A reproducible smoke script is in the repository at `scripts/emulator_smoke.sh`; screenshots and test evidence are under `docs/`.
6. Known scope: the app is verified in the official PICO Emulator and was not tested on a physical PICO headset. It deliberately does not use camera, passthrough, hand tracking or eye tracking.

## Links to fill in (owner)

- GitHub repository: `https://github.com/tommysBreakthroughs/pico-mise` (owner to create/push and verify)
- APK release: `https://github.com/tommysBreakthroughs/pico-mise/releases/tag/v1.0.0` (owner to create and upload `dist/Mise-1.0.0.apk`)
- Demo video (public YouTube): `[owner to add; use docs/DEMO_SCRIPT.md]`; if the chime is recorded, capture host audio separately because `adb screenrecord` is silent.
- Optional project site: `[owner to add if deployed]`
- PICO developer account email: `[owner to add if the form asks]`
- PICO Space Program registration (optional for entry, required for finale invitation for selected finalists): `https://app.picospaceprogram.com/`
