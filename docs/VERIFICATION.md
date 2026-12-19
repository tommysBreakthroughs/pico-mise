# Verification report

**Date:** 2026-12-19  
**Build under test:** Mise 1.0.0, package `com.dawnclerk.mise`, release APK SHA-256 `417114ce908f85a39f2281880a18e8067ea24440bcd3f6801fb6c6e655f86457` (27,290,723 bytes)  
**Claim scope:** local build and unit tests; official PICO Emulator 6.3.1 on this Mac mini; static companion page previewed locally. **No physical PICO headset, Render deployment, account creation, rule acceptance, upload or submission was performed.**

## Environment

| Component | Version / detail |
|---|---|
| Host | Mac mini (M4, 24 GB RAM), macOS 27.2 |
| PICO Emulator | 6.3.1, managed AVD `Pico_Emulator_6_3`; official OS 6 image |
| PICO CLI | 1.0.0 (public, darwin-arm64) |
| PICO Spatial SDK | 6.3.4 (BOM), Spatial UI 6.3.4 |
| Kotlin / AGP / Gradle | Kotlin 2.1.20 / AGP 8.13.2 / Gradle 8.13 |
| JDK | OpenJDK 17.0.21.1 (Homebrew) |
| Android SDK | Platform 35, Sources 35, Build-Tools 35.0.0 and 36.0.0, Platform-Tools 37.0.3 |
| Node.js | v26.3.1 (PICO CLI requirement: 20+) |
| PICO Emulator host requirement | PICO documents macOS 14+, 16 GB RAM, 32 GB disk, M1 Pro or higher. This host exceeds those; disk space was available. |
| Tooling setup | JDK 17 and Android SDK 35 installed via Homebrew; PICO CLI 1.0.0 installed in a local prefix for the session. `pico-cli emulator install` / `emulator start` and `pico-cli knowledge pull` succeeded. Full `pico-cli doctor` still reports user-level setup items (no `.pico-env.json`, optional Unity CLI, region services, a knowledge dependency) because the agent did not run the broad `pico-cli setup` flow; those were not needed for the CLI build/emulator path used. |

## Unit tests

Command:

```bash
./gradlew testDebugUnitTest --rerun-tasks --no-daemon
```

Result: **BUILD SUCCESSFUL — 27 tests, 0 failures, 0 errors, 0 skipped.**

| Test class | Tests | Scope |
|---|---:|---|
| `RecipeCatalogTest` | 5 | unique IDs, required data, ingredient/step/timer validity, at least one real timer and a short timer, ID lookup |
| `RecipeScalerTest` | 9 | double and 1.5× scaling, invalid servings fallback, kitchen fractions, gram/ml rounding, ingredient text, litre wording, every recipe × servings 1–12 |
| `CookTimerTest` | 9 | countdown, pause/resume without time loss, finish detection, restart, progress/urgency, clock formats, focus selection, pause/finish fallbacks, tone mapping |
| `CookNavigatorTest` | 4 | next/previous clamping, last-step detection, stale index clamp |

Evidence: [test-summary.txt](verification/test-summary.txt), [testDebugUnitTest.log](verification/testDebugUnitTest.log), and the XML reports under `app/build/test-results/testDebugUnitTest/` (local).

## APK build and metadata

```bash
./gradlew testDebugUnitTest assembleRelease --no-daemon
```

- **Result:** BUILD SUCCESSFUL.
- **Artifact:** `app/build/outputs/apk/release/app-release.apk`, staged locally as `dist/Mise-1.0.0.apk`; signed with the standard Android debug keystore so it installs directly on the emulator. The APK is intentionally not committed (`*.apk` in `.gitignore`); it is attached to the GitHub Release, and a clone can also rebuild it from the same commit.
- **Size:** 27,290,723 bytes.
- **SHA-256:** `417114ce908f85a39f2281880a18e8067ea24440bcd3f6801fb6c6e655f86457`.
- **Manifest:** package `com.dawnclerk.mise`, versionCode 1, versionName 1.0.0, minSdk 35, targetSdk 35, compileSdk 35.
- **Permissions:** aapt2 reports only the AndroidX-generated self-permission `com.dawnclerk.mise.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. There is **no INTERNET, CAMERA, RECORD_AUDIO, ACCESS_FINE_LOCATION, BLUETOOTH or storage permission**.

Evidence: [release-build.txt](verification/release-build.txt), [apk-badging.txt](verification/apk-badging.txt), [apk-permissions.txt](verification/apk-permissions.txt), [dist-sha256.txt](verification/dist-sha256.txt), [dist/SHA256SUMS.txt](../dist/SHA256SUMS.txt).

## PICO Emulator smoke test

The script [scripts/emulator_smoke.sh](../scripts/emulator_smoke.sh) installs the release APK, force-stops and cold-launches it, then uses PICO CLI's semantic `interact query` / `interact perform` API to verify real controls, not mocks:

1. Library launch: `Cook mode`, `Start cooking`, `Timer totem` present.
2. Open Cook Mode: `Start 0:30 timer` and `Next step` present.
3. Open the volumetric Timer totem from the Cook header: `5 min` and `10 min` quick-timer buttons present.
4. Start a 5-minute quick timer: `Pause`, `Restart`, `Clear` present.
5. Close the Timer totem from its own panel; verify the 5-minute controls disappear.
6. Start the real 30-second step timer; `Restart timer` and `Pause` are present.
7. Capture a screenshot; close Cook Mode; verify the Library returns.

**Result: `SMOKE TEST PASSED` on the final release APK.** The full run log is [emulator_smoke.log](verification/emulator_smoke.log); the script's captured screenshot is [emulator_smoke.png](verification/emulator_smoke.png). Machine-readable evidence: [emulator_controls_current.json](verification/emulator_controls_current.json), [emulator_last_action.json](verification/emulator_last_action.json), [emulator_install.txt](verification/emulator_install.txt).

Reproduce on a booted emulator:

```bash
export PICO_CLI="$(command -v pico-cli)"
APK="${APK:-app/build/outputs/apk/release/app-release.apk}"   # or the downloaded Mise-1.0.0.apk release asset
scripts/emulator_smoke.sh "$APK"
```

### Additional manual interaction evidence

- The seven screenshots in [docs/screenshots/](screenshots/) were captured from the release APK in the same emulator. They cover onboarding, serving scaling, Cook Mode, a running step timer, two active timers in the Totem, a finished timer, and the completion screen. See [SCREENSHOTS.md](SCREENSHOTS.md) for capture conditions.
- The Timer Totem's **Close** button in the AttachmentPanel was clicked through PICO CLI; the window closed and the 5-minute controls disappeared.
- The 30-second step timer was allowed to reach zero in the capture sequence; the finished state rendered without a crash. The chime code path is wired to that transition, but **audibility through the host audio output was not independently verified**. The owner should confirm it when recording.
- The Windows-only PICO emulator path, physical PICO hardware, and any scenario requiring camera/passthrough/hand/eye tracking or multiple users were **not tested**.

## Static companion site

- The site was served locally with `python3 -m http.server 18080 --bind 127.0.0.1 --directory site` and previewed at `http://127.0.0.1:18080/`. The page title, hero, eight images (with lazy loading), and asset paths were checked in a browser. The local preview server was stopped afterwards.
- The root `Dockerfile` uses `python:3.12-slim`, copies `site/`, and runs `python3 -m http.server ${PORT:-8080} --bind 0.0.0.0`. **Docker itself was not available on this host** (no daemon running), so the image was not built or run here. The same static-server command was tested directly with the environment/PORT mechanism; Render deployment remains an owner action.
- Render was not touched, and no public site URL exists yet. [site/config.js](../site/config.js) currently contains the expected owner GitHub/release URLs and an empty video URL, so the video button is hidden until the owner records and adds it.

## Documentation and packaging checks

- **Internal link check (2026-12-19):** all relative Markdown image/link targets and all site `src`/`href`/`data-doc` targets were checked after the final red-team edits: **152 links checked, 0 missing**.
- **Ignore-rule check:** a temporary git repository using the project's `.gitignore` confirmed that `docs/verification/*.log` and `docs/reviews/*.log` are staged while `*.apk` and an ordinary `app.log` are ignored.
- **Schema/claim checks:** all public docs were scanned for internal workspace/strategy references, local filesystem paths, unverified hand/eye input claims, the nonexistent Settings/About screen and unverified chime-audio claims; the remaining review-quote occurrences are historical red-team findings that the notes record as fixed.
- **Red-team run:** the second and final opencode plan run produced the critique recorded in [reviews/opencode_redteam_review.md](reviews/opencode_redteam_review.md) but hit the wrapper's five-minute cap while word-counting; the critique was recovered from the raw trace and its findings were addressed. No additional opencode run was made after the two-run cap.

## Known verification limits

- No physical PICO device. The rules allow the official emulator and no headset; the app was designed and verified for that path.
- No automated UI screenshot-diff tests; the smoke test asserts the presence of controls and the successful execution of actions via PICO CLI.
- No automated audio assertion for the ToneGenerator chime.
- The release APK is debug-signed for installation; it is not a store-ready signed artifact.
- Recipe correctness (cooking times, ingredient quantities) is hand-authored and not lab-tested; they are hackathon content.
