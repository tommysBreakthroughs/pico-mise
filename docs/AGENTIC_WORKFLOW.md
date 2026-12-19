# Agentic workflow — how Mise was built and checked

This is the detailed record behind the **Best Use of Agentic Workflow** entry. The short version: an AI coding agent built Mise inside a closed loop of PICO tooling, Gradle tests, real-emulator semantic interactions and two independent plan reviews. The owner remains the entrant and final reviewer.

## Tools and roles

| Tool / model | Role |
|---|---|
| **DeepSeek Harness coding agent** (deepseek-flash model) | Wrote the Kotlin app, pure logic, recipe data, JUnit tests, UI copy, docs, architecture SVG, site and submission draft; ran the verification loop. Full session transcript is retained privately by the owner. |
| **PICO CLI 1.0.0** | Official scaffolding (`project create`), SDK knowledge pull, emulator install/start/diagnostics, and semantic UI access (`interact query` / `interact perform`). Not an AI model. Its optional agent-host plugin was not installed; the coding agent invoked the CLI directly. |
| **Gradle 8.13 / Android Gradle Plugin 8.13.2 / Kotlin 2.1.20** | Built the APK and ran the JUnit suite after each change. |
| **PICO Emulator 6.3.1** | Official emulator used for clean install, cold launch, real control interactions, screenshots and the automated smoke test. |
| **opencode 1.4.0**, model **venice/gemini-4-neon**, variant **xhigh**, agent **plan** | Two independent review runs, capped at two per the brief: (1) architecture, differentiation and judging-criteria review; (2) final red-team critique before packaging. The reviewer did not edit files. |
| **JUnit 4 / Android SDK 35 / JDK 17** | Non-AI verification tools. |

## The loop

### 1. Rules and scope gate (before coding)

The live PICO Space Program Official Rules were read and checked for eligibility, required accounts, deliverables, the official-emulator path, the new-project requirement and the AI-assisted category rules. The build was scoped to the PICO Space Program and its Native Spatial SDK + Best Use of Agentic Workflow categories. The owner-only account setup is in [OWNER_UPLOAD_CHECKLIST.md](OWNER_UPLOAD_CHECKLIST.md).

### 2. Scaffold and environment

Commands used (paths and environment vary by machine):

```bash
pico-cli project create --sdk-type spatial --template planar \
  --name Mise --package com.dawnclerk.mise --dir pico-mise
pico-cli knowledge pull --projectRoot <project>
pico-cli emulator install -y
pico-cli emulator start -y --format json
```

The agent installed JDK 17 and Android SDK 35, pulled the PICO 6.3 knowledge base, and installed the official PICO Emulator 6.3.1. The full `pico-cli setup` flow was intentionally not used; it also installs agent plugins, Unity, region services and optional extras. The CLI-only build/emulator path worked without them. The final environment gaps are recorded in [VERIFICATION.md](VERIFICATION.md).

### 3. SDK discovery and implementation

The coding agent read the captured SDK knowledge and API surface (including `Placement`, `minimizeWindowContainer`, ECS material APIs and `AttachmentPanel` builder types) before writing or changing UI code. Implementation was kept in three layers:

1. **Pure Kotlin domain** — `CookTimer`, `RecipeScaler`, `CookNavigator`, `TimerFocus` and the recipe catalog. These are Android-free and unit-tested first.
2. **State** — `MiseState`, a Compose snapshot-state singleton with a ticker that only runs while timers are running.
3. **Spatial UI** — Library and Cook Mode (`WindowContainer(Form.Planar)`), and the volumetric Timer Totem (`WindowContainer(Form.Volumetric)` with `SpatialView`, ECS entities, PBR materials and an `AttachmentPanel`).

The architecture diagram is available as [PNG](architecture.png) and [SVG](architecture.svg); [ARCHITECTURE.md](ARCHITECTURE.md) explains the decisions and rejected alternatives.

### 4. Verification loop

After each meaningful change:

```bash
./gradlew testDebugUnitTest assembleRelease --no-daemon
adb install -r dist/Mise-1.0.0.apk
pico-cli interact query --package com.dawnclerk.mise --format json
pico-cli interact perform --package com.dawnclerk.mise --node <node> --action-id 16 --format json
```

Then, once the controls were stable:

```bash
PICO_CLI="$(command -v pico-cli)" scripts/emulator_smoke.sh dist/Mise-1.0.0.apk
```

The loop caught and fixed real issues rather than just compiling:

- The Timer Totem's AttachmentPanel was initially clipped at the right edge of the volumetric WindowContainer; moving it to x = 0.25 m and narrowing it to 350 dp brought the Close button and all controls inside the volume.
- Orbit animation used a 60-second modulo, which caused a wrap jump; the orbit now follows timer progress and the ticker only updates while a timer runs.
- The selected recipe row still showed the base servings after scaling; the row now uses the current per-recipe servings.
- Adding a 30-second step timer and a 5-minute quick timer exposed the focus-switching case; `TIMER TOTEM · N ACTIVE` and `TimerFocus` now make it legible.
- Window `placement` to the right of the focused window was prototyped and **reverted** because the new window landed outside the initial emulator viewport. `minimizeWindowContainer` is documented as stage-only. Both decisions are recorded in [ARCHITECTURE.md](ARCHITECTURE.md) and [IMPLEMENTATION_NOTES.md](reviews/IMPLEMENTATION_NOTES.md).
- The OpenCode/PICO SDK API checks (for example, discovering the `placement` parameter and the stage-only minimize semantics) were driven by the agent's tool use and captured in the SDK knowledge, not guessed.

### 5. Independent review loop

Two opencode plan runs against the official criteria:

1. **Architecture/differentiation review** ([transcript](reviews/opencode_architecture_review.md)). This recommended a side-by-side triptych via `Placement`, idle-ticker gating with smoother 3D motion, a multi-timer badge, `spatialHoverEffect`, template cleanup, an extra meaningful test and a verifiable agentic-workflow story. Placement was tested and rejected in the emulator; the other high-leverage items were adopted. See [IMPLEMENTATION_NOTES.md](reviews/IMPLEMENTATION_NOTES.md).
2. **Final red-team critique** ([transcript](reviews/opencode_redteam_review.md)). A last pass for disqualification risks, overclaims, missing deliverables and judge-facing issues. The reviewer produced its critique, but the wrapper's five-minute cap fired while it was checking its word count; the critique was recovered from the raw trace and its findings were addressed. Its outcome is recorded in the same notes file.

The full raw traces are included in `docs/reviews/*.raw.log`. The raw DSH coding-agent transcript is not public because it contains private workspace context; the owner can provide it to organizers if prompt logs/chat history are requested.

### 6. Packaging

The final package includes the release APK, 27-test evidence, real emulator captures, the release-APK smoke log, architecture diagram, MIT license and third-party notices, PICO submission copy, a ≤2:15 captioned demo script and SRT, AI disclosure, this workflow record, an optional Render-ready companion site/Dockerfile, and an owner-only upload checklist. No accounts, rules acceptances, uploads, deployments, contacts or submissions were performed by the assistant.

## What the AI did not do (and what remains owner-only)

- Did **not** create the PICO developer account, join the Discord, create a Devpost account, join the hackathon, create the GitHub repository/release, upload the APK, record/upload the YouTube video, or submit anything.
- Did **not** accept the official rules or PICO developer terms.
- Did **not** deploy or publish the optional site.
- Did **not** contact the organizers or other people.
- Did **not** use any in-app frontier model or paid API. Mise is offline by construction.
- Did **not** test on physical PICO hardware. The submission is emulator-tested, as the rules allow and as documented.

The owner must review this package, confirm eligibility and rules, complete the account/upload steps in [OWNER_UPLOAD_CHECKLIST.md](OWNER_UPLOAD_CHECKLIST.md), and decide whether to add their own voice narration to the video. No synthetic voice-over is included or claimed.

## Verification evidence index

- [VERIFICATION.md](VERIFICATION.md) — environment, tests, builds, APK metadata, smoke test and known limits.
- [test-summary.txt](verification/test-summary.txt) — 27 tests, 0 failures, 0 errors, 0 skipped.
- [emulator_smoke.log](verification/emulator_smoke.log) — final release APK smoke test.
- [docs/screenshots/](screenshots/) — seven real emulator captures.
- [SCREENSHOTS.md](SCREENSHOTS.md) — capture conditions and APK hash.
- [docs/reviews/](reviews/) — both review transcripts and implementation notes.
- [AI_DISCLOSURE.md](AI_DISCLOSURE.md) — concise disclosure for the submission form/organizers.
