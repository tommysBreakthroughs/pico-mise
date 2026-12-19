# Screenshot manifest

All images in `docs/screenshots/` are **real captures of the Mise release APK running in the official PICO Emulator 6.3.1** on macOS. They were taken with `adb exec-out screencap -p` at the emulator's native 2160 × 2158 display resolution. No UI was mocked, composited or AI-generated. The room behind the windows is the PICO Emulator's built-in environment scene, not an in-app camera/passthrough feature.

- **Capture date:** 2026-12-19
- **APK:** `dist/Mise-1.0.0.apk` (version 1.0.0, versionCode 1), SHA-256 `417114ce908f85a39f2281880a18e8067ea24440bcd3f6801fb6c6e655f86457`
- **Emulator:** PICO Emulator 6.3.1 (AVD `Pico_Emulator_6_3`), PICO OS 6 image
- **Test recipe:** Lemon Orzo with Peas, scaled from 2 to 4 servings
- **Room scene:** the emulator's stock bedroom environment
- **Edits:** full-resolution PNGs are unedited captures. `web/*.jpg` are 1600-pixel-wide, quality-85 downscales for README/site use; the originals are the canonical evidence.

| File | What it shows | State at capture |
|---|---|---|
| [01_library.png](screenshots/01_library.png) | First launch, default planar Library | Onboarding strip visible; Lemon Orzo with Peas selected at 2 servings |
| [02_library_scaled.png](screenshots/02_library_scaled.png) | Scaled recipe | Onboarding dismissed; servings increased to 4; ingredients and the recipe-row label update to Serves 4 |
| [03_cook_mode.png](screenshots/03_cook_mode.png) | Cook Mode opened from the Library | Step 1 of 5, 30-second step timer available; Library is dimmed behind the new window |
| [04_cook_timer_running.png](screenshots/04_cook_timer_running.png) | Timed step running | The real 30-second step timer is running; the timer pill appears in the Cook header and Library header; the Library continues to show the doubled ingredients from the earlier step |
| [05_timer_totem_multi.png](screenshots/05_timer_totem_multi.png) | Volumetric Timer Totem, two active timers | 30-second step timer and 5-minute quick timer; title shows **TIMER TOTEM · 2 ACTIVE**; focus is the urgent step timer (0:17, coral), and the cube has turned coral |
| [06_timer_totem_finished.png](screenshots/06_timer_totem_finished.png) | Finished timer after the 5-minute quick timer is cleared | Step timer at 0:00, "Time is up", coral totem, Restart/Clear, quick timers; Cook Mode row behind shows the finished step |
| [07_cook_done.png](screenshots/07_cook_done.png) | Cook completion screen in a fresh session | All five steps advanced, "Finish cooking" tapped; Cook again / Back to library buttons |

Web copies: [docs/screenshots/web/](screenshots/web/). The screenshots are referenced from the [README](../README.md) and the optional [site](../site/).

## Interaction sequence used

1. Cold launch the release APK, dismiss the onboarding strip, and tap **+** twice (2 → 4 servings); capture 01/02.
2. Tap **Cook mode**; capture 03.
3. Tap **Start 0:30 timer**; capture 04.
4. Tap the Cook header timer pill (the one that replaced "Timer totem" after the step timer started); in the Totem, tap **5 min**; capture 05.
5. Let the 30-second step timer finish while the 5-minute timer continues; tap **Clear** on the 5-minute timer so the finished step timer becomes the Totem's focus; capture 06.
6. Force-stop and cold-launch again; open Cook mode; advance **Next step** four times; tap **Finish cooking**; capture 07.

The core library/cook/totem/quick-timer/step-timer/close paths are additionally automated by [scripts/emulator_smoke.sh](../scripts/emulator_smoke.sh); its captured evidence is in [docs/verification/](verification/).

## Known visual notes

- The Timer Totem is a transparent `Form.Volumetric` window, so its 3D core, shell, satellites and dark AttachmentPanel float in front of whichever planar window is behind it. The user can move the windows with PICO's window controls.
- The 3D core/shell and panel are positioned inside the volumetric bounds after testing revealed that placing the panel too far right clipped the Close button. The final coordinates keep all three satellites and the panel with clearance inside the 1000-dp volume.
