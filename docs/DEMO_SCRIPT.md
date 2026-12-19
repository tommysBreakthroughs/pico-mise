# Demo video script — Mise (target 2:15, hard limit under 3:00)

**Format:** real screen capture of the release APK in the official PICO Emulator 6.3.1, with title cards and burned-in captions. **No synthetic voice, no AI-generated app footage and no third-party music.** This package does not claim a voice-over. The owner may add their own narration; if they do, keep the AI explanation below.

PICO is an Android/XR surface, so this script uses **ADB screen capture or PICO CLI capture** rather than Playwright. Playwright is not applicable to the PICO window; it could record the optional companion web page only.

## Pre-recording setup

1. Use the release APK matching the submitted repository (see `docs/SCREENSHOTS.md` for the captured build hash) and a clean cold launch.
2. Set the emulator to a comfortable PICO OS pointer/ray position; the Library window should be front and centre.
3. Start a screen recorder:
   - `adb shell screenrecord --time-limit 180 /sdcard/mise_demo.mp4` (silent video; pull with `adb pull /sdcard/mise_demo.mp4`), or
   - PICO CLI capture recording, if you prefer its framing.
4. Record in at least two passes if needed: (a) the app interaction pass, (b) a terminal/desktop pass for the AI-workflow segment. Edit them into the timeline below.
5. Keep everything in English, use no copyrighted music, and keep the total under **3:00**. The timeline below is 2:15.

**Audio:** `adb screenrecord` records no audio, and the chime's audibility was not independently verified by the assistant. The captions below do not claim it. If you want the chime in the video, confirm it is audible on your setup and capture host/desktop audio separately; otherwise keep the video silent with captions.

## Timeline and shot actions

| Time | Visual | Action / source | Caption (burn in) |
|---|---|---|---|
| 0:00–0:06 | Title card over the Library or the 3D Totem | Static title + a short cut to the live app | **Mise — a spatial cooking copilot for PICO OS 6** |
| 0:06–0:20 | Library, real emulator | Cold-launch Mise; tap **Got it** to dismiss onboarding; tap **+** twice (2 → 4 servings); ingredients and the selected recipe row update | **Eight recipes. Scale servings and every ingredient follows.** |
| 0:20–0:33 | Cook Mode, real emulator | Tap **Cook mode**; show step 1 of 5; tap **Start 0:30 timer**; the timer row and Cook header pill appear | **Cook Mode turns the current step into one large, glanceable card.** |
| 0:33–0:50 | Timer Totem, real emulator | Tap the Cook header timer pill to open the Totem; tap **5 min** to add a second timer; show **TIMER TOTEM · 2 ACTIVE**, the urgent 0:17 step timer in focus and the coral cube/satellites | **Timer Totem: a real 3D ECS object. Two timers active; focus follows the most urgent one.** |
| 0:50–1:06 | Same view, real emulator, jump cut | Let the 30-second timer finish (use a "30 seconds later" title card for the jump); show **Time is up** and the coral totem; tap **Clear** on the 5-minute timer so the finished step timer becomes focus | **When time is up, the colour and readout agree — then clear it and move on.** |
| 1:06–1:22 | Cook Mode, real emulator | Close the Totem; advance **Next step** to the last step; tap **Finish cooking**; show **Dinner is served** | **Finish all steps; Mise closes the loop with a completion screen.** |
| 1:22–1:47 | Terminal/desktop capture or a clean title card with the actual commands | Show the real loop: `pico-cli project create`, `./gradlew testDebugUnitTest` (27 tests, 0 failures), PICO Emulator install/launch, `scripts/emulator_smoke.sh` output, and the opencode review traces. Optionally cut to the real test output. | **Built with an AI agent: PICO CLI scaffold, DeepSeek Harness coding, Gradle + 27 JUnit tests, emulator semantic checks, two opencode plan runs.** |
| 1:47–2:03 | Library or Totem, subtle slow push-in | Show the live app again; optionally show the architecture or verification docs | **Honest scope: verified on the official PICO Emulator; no camera, passthrough or hand tracking claimed.** |
| 2:03–2:15 | End card with project name, track/category and links | Title card over the Totem | **Mise · Native Spatial SDK · Best Use of Agentic Workflow. Repo and APK links below.** |

## Agentic Workflow requirement (do not omit)

For the **Best Use of Agentic Workflow** category, the video must explain how the AI agent was used. The 1:22–1:47 segment does this with actual commands and outputs. If the owner adds narration, say explicitly:

> "PICO CLI scaffolded and drove the emulator. A DeepSeek Harness AI coding agent wrote the Kotlin app, tests and docs; Gradle and the PICO Emulator verified them; two opencode plan runs checked the work, and the fixes are in the repository."

Do not claim that the app embeds a frontier LLM — it does not. Do not claim voice/hand-free control — it was not implemented or tested. Do not claim physical-headset verification — this build was verified in the official emulator only.

## Suggested title cards (all text, no stock footage)

- **Mise** — *spatial cooking copilot* · **Build with AI — PICO Space Program 2027**
- **30 seconds later** (for the timer jump cut)
- **27 tests · release APK · real emulator smoke test**
- **Emulator-tested · offline · no API keys**
- **github.com/tommysBreakthroughs/pico-mise · release v1.0.0**

## Post-recording checklist

- Trim title-card and loading dead time; total under 3:00.
- Burn in the captions with high contrast, and keep the AI explanation on screen long enough to read.
- Ensure the recording shows the release APK only (not a debug build).
- Upload to YouTube with **Public** visibility; don't use copyrighted music.
- Paste the YouTube URL into the Devpost submission and (if desired) the optional site's `site/config.js`.
- Save a backup copy of the video locally; the rules require the video link on the submission form.
