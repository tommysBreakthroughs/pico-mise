# Architecture

![Mise architecture](architecture.png)

Mise is a native Kotlin app for PICO OS 6 built with the **PICO Spatial SDK 6.3.4**. It uses three `WindowContainer`s that share one Compose snapshot-state singleton, one pure-Kotlin domain, and one timer clock.

## 1. Spatial containers

| Container | Form | Default | Role |
|---|---|---|---|
| `MiseLibrary` | Planar | 1440 × 860 dp | Recipe library, ingredient scaling, onboarding strip, global timer pill |
| `MiseCook` | Planar | 1280 × 760 dp | Step-by-step instructions, real step timers, completion screen |
| `MiseTimer` | Volumetric | 1000 × 1000 × 1000 dp | 3D timer totem + floating AttachmentPanel with readout, quick timers and controls |

- The default container is declared in `AndroidManifest.xml` and rendered through `DefaultWindowContainer { PicoTheme { HomePage() } }`.
- The other two are declared in `Main.kt` with `WindowContainer(...)`. Both are opened via `LocalSpatialNavigator` with stable tags so repeated taps reuse the existing window rather than spawning duplicates.
- The Cook window is declared with `ContainerResizeType.ContentMinSize`; the Totem is `Form.Volumetric` with `VolumeAlignment.Tilted` and no material background, so the 3D scene floats over other windows.

**Window behavior in the emulator.** PICO opens a new container in front of the focused one. Both planar windows therefore overlap the library, and the volumetric window overlays the active window with a transparent background. We prototyped the SDK 6.3.4 `placement` lambda (right of the focused container), but in the emulator the new window appeared outside the initial viewport; it was reverted. `minimizeWindowContainer` is documented as usable only when a stage is open, so it was not used. The windows can be repositioned by the user with PICO's native window controls. This is a deliberate trade-off: discoverable foreground windows over an off-screen triptych.

## 2. Shared state

`MiseState` is a Kotlin singleton with Compose snapshot state and is the single source of truth for all three containers:

- selected recipe and per-recipe servings (1–12),
- cook recipe, step index, completion flag,
- active timers (step timers and quick timers),
- first-run onboarding flag,
- current clock and timer-finished callback.

`MiseState` owns one `CoroutineScope(Dispatchers.Main.immediate)` ticker. The ticker only advances the clock while at least one timer is `RUNNING`; otherwise it does not write state and does not recompose the windows. While timers are running it updates at 10 Hz. When a countdown reaches zero, the timer is marked `FINISHED` and the application-level `onTimerFinished` callback plays a short `ToneGenerator` chime. Timer focus is computed by `TimerFocus.focus(timers, now)`: the running timer with the least time left, then the paused timer with the least time left, then a finished timer. `TimerFocus.tone(...)` maps that state to idle / running / urgent / paused / finished for colour and motion.

Start, pause, resume, restart and clear operations are available in both the Cook step row and the Totem panel. Quick timers (1, 5 and 10 minutes) are created inside the Totem. The Totem shows `TIMER TOTEM · N ACTIVE` when more than one timer is running or paused.

## 3. Pure-Kotlin domain

All domain logic is independent of Android and the SDK, which is why it can be unit-tested on the JVM.

- [`CookTimer`](../app/src/main/java/com/dawnclerk/mise/logic/CookTimer.kt) — immutable timestamp-based countdown model. `remainingSeconds(now)` uses `endsAtMillis` while running and `remainingWhenPaused` while paused. It provides `pause`, `resume`, `restart`, `markFinished`, `progress`, `isUrgent` and label formatting. `TimeFormat` formats `m:ss` and `h:mm:ss`.
- [`RecipeScaler`](../app/src/main/java/com/dawnclerk/mise/logic/RecipeScaler.kt) — scales ingredient quantities from the recipe's base servings to 1–12 servings and formats common kitchen fractions; grams and millilitres round to whole numbers.
- [`CookNavigator`](../app/src/main/java/com/dawnclerk/mise/logic/CookNavigator.kt) — clamped step navigation.
- [`TimerFocus`](../app/src/main/java/com/dawnclerk/mise/logic/CookTimer.kt) — focus selection and tone mapping across multiple timers.
- [`RecipeCatalog`](../app/src/main/java/com/dawnclerk/mise/model/RecipeCatalog.kt) — eight original recipes with ingredients, timed steps, tags, tips and difficulty.

The unit suite has **27 tests** across four classes: catalog integrity, exhaustive scaling for every recipe × 12 serving counts, fraction/gram formatting, timer start/pause/resume/restart/finish transitions, urgency, focus selection, tone mapping, formatting and clamped step navigation. Results and commands are in [VERIFICATION.md](VERIFICATION.md).

## 4. Timer Totem scene

The volumetric content is a PICO ECS scene hosted by `SpatialView`:

- A **core** `ModelEntity`: 0.26 m rounded box, `PhysicallyBasedMaterial` with metallic 0.35 and roughness 0.22, rotating with timer progress.
- A **shell** `ModelEntity`: 0.43 m rounded box, transparent blending, counter-rotating.
- **Three satellites**: 0.075 m rounded boxes on a 0.24 m orbit around the core, with a slight vertical bob; their phase and colour follow the focused timer.
- An **AttachmentPanel**: 350 × 330 dp, PICO `backgroundMaterial()` plus a dark, 93 % opaque brand card for readability. It displays the focused timer, quick-timer buttons, and pause/resume/restart/clear/close controls.
- Everything is shifted left/right inside the 1000-dp volume (core at x = −0.16 m, panel at x = +0.25 m) so nothing is partially outside the volumetric bounds, which would trigger expensive clipping and hide the Close button. This was found and fixed by emulator screenshots.
- Colours: idle warm-grey, running amber, urgent coral, paused sage, finished coral; the timer's colour, the panel time and the cube update together through Compose state → `SpatialView.update`.

## 5. PICO APIs in use

- `DefaultWindowContainer`, `WindowContainer`, `Form.Planar`, `Form.Volumetric`, `WindowContainerSize`, `VolumeAlignment`.
- `LocalSpatialNavigator.openWindowContainer(id, tag)`, `closeWindowContainer()`.
- `SpatialView` with `initial`, `update`, `attachments`; ECS `ModelEntity`, `TransformComponent`, `ModelComponent`, `MeshResource.createBox`, `PhysicallyBasedMaterial`, `BlendingMode`, `Color4`, `EulerAngles`, `Vector3`.
- `AttachmentPanel` from the `attachments` builder, with `backgroundMaterial()`.
- PICO `Text`, `Button`-like clickable surfaces, `spatialHoverEffect()`, and PICO's Compose-based `Modifier`/`Column`/`Row` layout.
- `ToneGenerator` from Android's audio API for the chime (it uses the alarm stream and never blocks timer logic; failures are caught).

The manifest contains no camera, microphone, location, network or Bluetooth permission.

## 6. Build and verification pipeline

1. PICO CLI 1.0.0 generated the planar Spatial SDK project, pulled the 6.3 knowledge base and installed the PICO Emulator 6.3.1.
2. JDK 17 + Android SDK 35 (Platform, Sources, Build-Tools, Platform-Tools) built the app with Gradle 8.13, AGP 8.13.2 and Kotlin 2.1.20.
3. `./gradlew testDebugUnitTest assembleRelease` produced the release APK; the APK is signed with the standard Android debug keystore for hackathon installation.
4. `adb install` / `pico-cli interact query|perform` drove the real emulator. [scripts/emulator_smoke.sh](../scripts/emulator_smoke.sh) automates an end-to-end pass across all three windows, with fixture outputs in [docs/verification/](verification/).
5. Two opencode plan runs (`venice/gemini-4-neon`, xhigh) critiqued the architecture and final package. The second run's critique was recovered from its trace after the wrapper's five-minute cap; [IMPLEMENTATION_NOTES.md](reviews/IMPLEMENTATION_NOTES.md) records what was adopted, what was rejected, and the red-team disposition.

See [AGENTIC_WORKFLOW.md](AGENTIC_WORKFLOW.md) for the full repair loop and tool/model list.

## 7. Deliberate omissions and trade-offs

- **No Stage:** three independent WindowContainers give the multi-window spatial story with less platform risk; a Stage could enable window minimisation and custom placement later.
- **No persistence:** session state resets on process death. A DataStore/JSON persistence layer is the first post-hackathon task.
- **No camera/passthrough/hand/eye tracking:** the app does not request permissions and cannot overclaim sensor features. Spatial value comes from multi-window composition, volume, PBR animation and PICO spatial hover.
- **No in-app frontier model:** the app is fully offline and has no API-key or data-egress surface. This is why the entry is not in the Best Use of Frontier Models category.
- **No right-side placement:** tested and reverted because the emulator did not auto-frame the new window. Foreground overlap is easier for first-time users and judges.
- **No sound in the captured demo assets:** the app's native completion chime exists but the assistant did not verify audibility in the owner's audio environment; the owner should confirm it while recording.

## 8. Source map

- `Main.kt` — declares all three containers.
- `content/HomePage.kt` — Library and recipe detail.
- `content/CookPage.kt` — step flow, timers and completion.
- `content/TimerVolume.kt` — 3D scene and AttachmentPanel.
- `state/MiseState.kt` — shared state, clock and chime callback.
- `ui/MiseUi.kt` — palette, cards, buttons, progress, hover and PICO typography.
- `logic/` and `model/` — pure logic and recipes.
- `src/test/` — JUnit suites.
- `scripts/emulator_smoke.sh` — automated release-APK smoke test.
- `docs/` — this design, verification, reviews, demo script, submission copy and screenshots.
