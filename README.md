# Mise — spatial cooking copilot

**Build with AI — PICO Space Program 2027**  
**Track:** Best Native Spatial SDK Track Submission · **Category:** Best Use of Agentic Workflow  
**Runtime:** Kotlin · PICO Spatial SDK 6.3.4 · Android 15 (API 35) · PICO Emulator 6.3.1

> Mise turns cooking into a calm, multi-window kitchen workbench: scaled prep and large-type steps are easy to read, while a live, volumetric **Timer Totem** makes time an object you can see across the room.

**Status:** v1.0.0 — built, locally tested and verified in the official PICO Emulator. 27/27 unit tests pass; the release APK has been installed, launched, interacted with and smoke-tested. The release APK is attached to the GitHub Release; test evidence and submission materials are in this repository.

![Mise library with a recipe scaled to four servings](docs/screenshots/web/02_library_scaled.jpg)

## What it does

- **Library (planar, default window):** eight original recipes with times, difficulty, tags and tips. Choose a recipe, read the ingredient list, and scale from 1 to 12 servings. Quantities become kitchen fractions such as `1 1/2 tbsp` where that is useful, and grams/millilitres stay whole. The first-run strip teaches the spatial flow.
- **Cook mode (planar):** a step-by-step guide with an oversized instruction card, progress bar, real timed steps, pause/resume/restart/clear controls and a completion screen. A timer pill in the cook header always shows the most urgent running timer.
- **Timer Totem (volumetric):** a true 3D timer — a PhysicallyBasedMaterial core cube inside a translucent shell, orbited by three satellites. Colour, spin and satellite orbit follow the timer: amber while running, coral when urgent, sage when paused, coral when finished. An `AttachmentPanel` carries the live readout, 1/5/10-minute quick timers, pause/resume/restart/clear controls and a Close button.
- **One shared clock:** all three containers read and write the same `MiseState`. Starting a timer in Cook mode immediately updates the Library pill and the 3D Totem. When several timers exist, the Totem follows the most urgent running timer, then the paused one, then a finished one, and labels the count with `TIMER TOTEM · N ACTIVE`.
- **Native finishing touches:** PICO `spatialHoverEffect()` on buttons, rows and chips; a native `ToneGenerator` chime on the alarm stream when any timer reaches zero; no network, accounts, API keys or paid services inside the app.

## Why this is spatial

| PICO capability | How Mise uses it |
|---|---|
| Multi-window layouts | Library, Cook Mode and Timer Totem are three independently openable `WindowContainer`s; the two larger ones open in front and the volumetric Totem floats above the active window. The PICO OS window controls let the user move them. |
| True volumetric content | The Totem is a `Form.Volumetric` container with `SpatialView` ECS entities, PBR materials, transparent blending, 3D transforms and an `AttachmentPanel` that floats in 3D. |
| PICO Spatial UI | PICO `Text`, spatial material cards, spatial hover feedback and clickable targets that work with the PICO OS pointer/ray. |
| PICO state and navigation | `LocalSpatialNavigator` opens, reuses (by tag), brings forward and closes containers; `LocalSpatialNavigator.current` drives the Close controls. |
| PICO SDK / CLI | Built with `DefaultWindowContainer`, `WindowContainer`, `Form.Planar`, `Form.Volumetric`, `SpatialView`, `AttachmentPanel`, ECS components and PICO CLI 1.0.0. |

Mise deliberately does **not** use the camera, passthrough, eye tracking or hand tracking. It is an honest Native Spatial SDK app that can be tested entirely in the official emulator.

## Screenshots (real captures from the PICO Emulator)

The full-resolution captures and their capture conditions are listed in [docs/SCREENSHOTS.md](docs/SCREENSHOTS.md). Web-sized copies live in `docs/screenshots/web/`.

| | |
|---|---|
| ![Library onboarding](docs/screenshots/web/01_library.jpg) | ![Scaled ingredients](docs/screenshots/web/02_library_scaled.jpg) |
| Initial Library with onboarding. | Scaling to four servings updates every ingredient. |
| ![Cook mode step 1](docs/screenshots/web/03_cook_mode.jpg) | ![Cook mode with a running step timer](docs/screenshots/web/04_cook_timer_running.jpg) |
| Cook mode, step 1 of 5. | A real 30-second step timer is running. |
| ![Timer Totem with two active timers](docs/screenshots/web/05_timer_totem_multi.jpg) | ![Finished Timer Totem](docs/screenshots/web/06_timer_totem_finished.jpg) |
| The Totem with two active timers; the urgent step timer is in focus. | The finished timer: coral totem, 0:00 and "Time is up". |
| ![Completion screen](docs/screenshots/web/07_cook_done.jpg) | |
| All five steps complete. | |

## Quick start

### Requirements

- macOS 14+ on Apple Silicon (official PICO Emulator requirement: M1 Pro or higher, 16 GB RAM, 32 GB free disk; verified here on a Mac mini M4, 24 GB RAM, macOS 27.2). Windows is supported by PICO; this package was verified on macOS.
- Node.js 20+ (verified with v26.3.1).
- JDK 17 (verified with OpenJDK 17.0.21).
- Android SDK: Platform 35, Sources for Android 35, Build-Tools 35.0.0 or newer, Platform-Tools.
- [PICO CLI](https://developer.picoxr.com/document/pico-cli/) 1.0.0 and the official PICO Emulator 6.3.1.
- For entry only: a PICO developer account, the PICO Space Program Discord, Devpost and a public YouTube channel. These are owner actions documented in the checklist.

### Build and test

```bash
# 1. JDK 17 and Android SDK 35 must be available.
export JAVA_HOME="${JAVA_HOME:-/path/to/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-/path/to/Android/Sdk}"
export PICO_HOME="${PICO_HOME:-$HOME/Library/PICO/sdk}"

# 2. Point Gradle at the Android SDK (local.properties is intentionally gitignored).
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties

# 3. Run the 27 unit tests and build an installable release APK.
./gradlew testDebugUnitTest assembleRelease
APK=app/build/outputs/apk/release/app-release.apk

# 4. Optional: validate on the official PICO Emulator.
pico-cli emulator install          # ~2.3 GB download, ~7 GB extracted
pico-cli emulator start            # creates and boots the managed AVD
adb install -r "$APK"
adb shell am start -n com.dawnclerk.mise/.platform.LaunchActivity
```

The release APK is signed with the standard Android debug keystore so that it is immediately installable for the hackathon. It is not intended for store distribution. The debug APK is built the same way for local iteration.

The locally delivered package also contains `dist/Mise-1.0.0.apk` (the same release APK, staged for the GitHub Release). Because the template's `.gitignore` excludes `*.apk`, the APK is **not** committed: a fresh clone should either download `Mise-1.0.0.apk` from the GitHub Release or use the Gradle output above.

**Tooling note:** this package was built using a minimal manual JDK 17 + Android SDK 35 + PICO CLI path. PICO's official `pico-cli setup` flow is optional and may also install agent plugins, Unity tooling and region services; the full `pico-cli doctor` therefore still lists those user-level items as unconfigured. The build, unit tests, emulator and semantic-interaction path above were verified without them. The owner can run the official setup before or after cloning, as PICO's docs direct.

### Automated emulator smoke test

```bash
export PICO_CLI="$(command -v pico-cli)"   # or the absolute path to the CLI
APK=app/build/outputs/apk/release/app-release.apk   # or the downloaded Mise-1.0.0.apk
scripts/emulator_smoke.sh "$APK"
```

The script installs the APK, cold-launches the app, drives the real controls through PICO CLI's semantic `interact query/perform` API and verifies the Library, Cook Mode, volumetric Timer Totem, quick timer, step timer and close paths. The latest release-APK run is saved in [docs/verification/emulator_smoke.log](docs/verification/emulator_smoke.log), with screenshots and JSON evidence alongside it. See [docs/VERIFICATION.md](docs/VERIFICATION.md).

## Architecture

![Architecture diagram](docs/architecture.png)

The architecture diagram is available as [PNG](docs/architecture.png) and [SVG](docs/architecture.svg). The longer explanation, including the window/state model, the pure-Kotlin domain and the deliberately rejected options, is in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

Key source areas:

- `app/src/main/java/com/dawnclerk/mise/model/` — recipe data and types.
- `app/src/main/java/com/dawnclerk/mise/logic/` — testable timer, scaling, step-navigation and focus logic.
- `app/src/main/java/com/dawnclerk/mise/state/MiseState.kt` — shared Compose snapshot state, ticker and chime callback.
- `app/src/main/java/com/dawnclerk/mise/content/` — Library, Cook Mode and Timer Totem UI/ECS scenes.
- `app/src/main/java/com/dawnclerk/mise/ui/MiseUi.kt` — warm editorial palette, cards, buttons, hover and progress primitives.
- `app/src/main/java/com/dawnclerk/mise/navigation/MiseWindows.kt` — container IDs and reusable tags.
- `app/src/test/java/com/dawnclerk/mise/` — 27 JUnit tests across four suites.

## Agentic workflow

Mise was built in a closed, verifiable AI loop, not "vibe-coded and hoped for":

1. The **PICO CLI** scaffolded the Spatial SDK project and pulled the SDK knowledge base.
2. A **DeepSeek Harness coding agent** implemented the current architecture and tests.
3. **Gradle** ran `testDebugUnitTest` and built debug/release APKs; failures were fixed before moving on.
4. The **PICO Emulator** installed, cold-launched, and was driven through PICO CLI's real semantic controls; the smoke script checks each window and timer path.
5. Two **opencode plan runs** (model `venice/gemini-4-neon`, xhigh) were made under the AI-tool limit: an architecture/differentiation review that completed, and a final red-team pass whose critique was recovered from its trace after the wrapper's five-minute cap; the findings were triaged and addressed. See [docs/reviews/IMPLEMENTATION_NOTES.md](docs/reviews/IMPLEMENTATION_NOTES.md).

Details, exact commands, and what the reviews changed are in [docs/AGENTIC_WORKFLOW.md](docs/AGENTIC_WORKFLOW.md) and the transcripts under [docs/reviews/](docs/reviews/). A full AI-use disclosure is in [docs/AI_DISCLOSURE.md](docs/AI_DISCLOSURE.md).

## Verification summary

| Check | Result | Evidence |
|---|---|---|
| Unit tests | 27 tests, 0 failures, 0 errors, 0 skipped | [docs/VERIFICATION.md](docs/VERIFICATION.md), [test-summary.txt](docs/verification/test-summary.txt), [testDebugUnitTest.log](docs/verification/testDebugUnitTest.log) |
| Debug build | `assembleDebug` successful | [assembleDebug.log](docs/verification/assembleDebug.log) |
| Release build | `assembleRelease` successful, signed with debug key | GitHub Release asset `Mise-1.0.0.apk` (local staging copy `dist/Mise-1.0.0.apk`), SHA-256 in [dist/SHA256SUMS.txt](dist/SHA256SUMS.txt) |
| Clean install | `adb install` succeeded on a fresh PICO Emulator install after uninstall | [emulator_install.txt](docs/verification/emulator_install.txt), [emulator_smoke.log](docs/verification/emulator_smoke.log) |
| Automated smoke test | Passed on the release APK | [emulator_smoke.log](docs/verification/emulator_smoke.log), [emulator_smoke.png](docs/verification/emulator_smoke.png) |
| UI evidence | 7 real captures on the official PICO emulator | [docs/screenshots/](docs/screenshots/) |

## Honest limitations

- **Emulator-tested, not headset-tested.** There was no physical PICO device in this environment. The PICO rules explicitly allow the official emulator, and the emulator run is real.
- **No passthrough, camera, hand tracking, eye tracking or scene understanding.** The spatial value is in multi-window composition, a true volumetric 3D timer, PBR animation, an AttachmentPanel and native spatial hover.
- **Windows open in front and may overlap.** The SDK's `placement` DSL was prototyped and tested, but the new window landed outside the initial emulator viewport; it was reverted in favour of discoverable foreground windows. The user can move windows in PICO OS. `minimizeWindowContainer` is documented as stage-only and was not used.
- **Session state is in memory.** Closing/force-stopping the app resets selected recipe, servings and timers. A persistence layer (and physical-device validation) is the first post-hackathon task.
- **No in-app frontier model.** The app is offline by design and does not request network permission. We are not entering the Best Use of Frontier Models category. The AI story is the verifiable Agentic Workflow used to build and verify the app.
- **Recipes are original hackathon content**, not professionally tested. Taste and adapt.
- **The APK is signed with the standard debug key.** Fine for the hackathon emulator; not a store release.
- **The timer chime code path exists, but audibility was not independently verified** by the assistant through the emulator's host audio. The owner should confirm it when recording the demo.

## Submission materials

- [PICO submission copy](docs/SUBMISSION_FORM.md) — exact text for the Devpost form (inspiration, what it does, how it was built, AI use, testing instructions, future plans).
- [Owner upload checklist](docs/OWNER_UPLOAD_CHECKLIST.md) — the only steps that need the owner: accounts, rules acceptance, GitHub release, YouTube, Devpost submission.
- [Demo video script](docs/DEMO_SCRIPT.md) — ≤2:30 shot list with captions, including the required Best Use of Agentic Workflow explanation. No synthetic voice-over; the owner can add narration if desired.
- [AI disclosure](docs/AI_DISCLOSURE.md), [Agentic workflow](docs/AGENTIC_WORKFLOW.md), [Verification report](docs/VERIFICATION.md), [Architecture](docs/ARCHITECTURE.md), [Screenshot manifest](docs/SCREENSHOTS.md).
- [Project site source](site/) — optional companion page; the root [Dockerfile](Dockerfile) serves it as a PORT-aware static server for Render. The PICO submission does not require a website.

## License and credits

Our original source, recipes and documentation are released under the [MIT License](LICENSE), copyright 2026 Tomas Jan Gebhardt. PICO SDK artifacts, the generated PICO project template and template launcher-icon assets remain subject to PICO's own licenses and terms; they are not relicensed by this repository. No third-party images, music, fonts (beyond system fonts) or recipe text are included.

Built for **Build with AI — PICO Space Program 2027**. Entrant: Tomas Jan Gebhardt (Dawnclerk), Prague, Czech Republic; EU/EEA eligible.
