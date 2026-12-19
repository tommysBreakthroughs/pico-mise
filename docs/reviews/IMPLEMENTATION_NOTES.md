# Review implementation notes

This file records how the two opencode plan-review runs were used. The first is the architecture/differentiation review that ran after the first working emulator build and before final polish. The second is the final red-team critique; it produced its findings, but the wrapper's five-minute cap fired while it was checking its word count, so the critique was recovered from the raw trace. Two runs total were made. Both used the command shape:

```bash
opencode run --model venice/gemini-4-neon --variant xhigh --agent plan "<review prompt>"
```

- Tool: opencode 1.4.0
- Reviewer model: `venice/gemini-4-neon` (xhigh variant)
- Agent: `plan`
- Raw traces: [opencode_architecture_review.raw.log](opencode_architecture_review.raw.log), [opencode_redteam_review.raw.log](opencode_redteam_review.raw.log) — public copies have user-specific local paths and internal workspace/strategy references redacted.
- Distilled transcripts: [opencode_architecture_review.md](opencode_architecture_review.md), [opencode_redteam_review.md](opencode_redteam_review.md) — the red-team public copy is redacted in the same way.

## Review 1 — architecture and differentiation

**Reviewer's strongest honest positioning:** "ambient physicalization of time across a decoupled spatial workbench" rather than AR kitchen overlays. This framing is used in the README and submission copy.

| Recommendation | Disposition | What changed |
|---|---|---|
| Add `Placement` to place Cook/Timer beside the Library; right-size all three windows | **Rejected after testing** | Added `Placement.right` for both non-default containers, rebuilt, installed and tested in the emulator. The new window landed outside the initial viewport and was not discoverable without turning. Reverted. The foreground-window behaviour is documented as a deliberate trade-off. |
| Gate the idle ticker and drive the 3D orbit more smoothly | **Adopted (partly)** | The ticker now updates Compose state only while a timer is running and writes at 10 Hz while active. Orbit is driven by timer progress (no 60-second wrap jump). The entity lookups per update are still used (four ECS entities; negligible), and a frame-driven 30–60 fps orbit was not necessary. |
| Show multi-timer priority with a `1 of N` style badge | **Adopted** | The Totem title displays `TIMER TOTEM · N ACTIVE` whenever more than one timer is running or paused. Focus selection remains `TimerFocus.focus(...)`. |
| Add `spatialHoverEffect` to interactive controls | **Adopted** | Applied to `MiseButton`, recipe rows, the Cook/Library timer pills and the Cook step-timer Clear chip. |
| Remove template leftovers and unused dependencies | **Adopted** | Removed the generated `ExampleUnitTest`, `assets/box.usdz`, `res/drawable/sci_fi_box.xml`, and the unused direct `spatial-ui-sense`/`spatial-ui-tracking` dependencies. The clean build still passes. |
| Remove/adjust the "27 tests" claim while the placeholder test exists | **Adopted** | `ExampleUnitTest.kt` was removed and replaced with an exhaustive scaling test covering every recipe across 12 serving counts. The suite still has 27 meaningful tests. |
| Capture a 60–90 s captioned demo and write the verifiable workflow section | **Partly done** | [DEMO_SCRIPT.md](../DEMO_SCRIPT.md) and [demo_captions.srt](../demo_captions.srt) provide a 2:15 shot list and captions, with the Agentic Workflow explanation. The owner records/uploads the final video; no video was fabricated or uploaded by the assistant. |
| Verify the release APK on a fresh emulator and check the chime | **Done (chime audibility caveat)** | The final release APK was clean-installed and the automated smoke test passed. The 30-second timer was allowed to finish without a crash; the chime is wired but its audibility through the host audio was not independently verified. |
| Consider stage-only minimize and caching entity references | **Deferred/not adopted** | `minimizeWindowContainer` is documented as usable only with an open Stage; Mise has no Stage. Caching four entity references is negligible, so the simpler `.find` code remains. |

The reviewer's suggested positioning statement was paraphrased into the submission copy: Mise pairs prep and scaling with large-type steps and a live-synced volumetric timer totem that makes urgency glanceable in 3D space.

## Review 2 — final red team

See [opencode_redteam_review.md](opencode_redteam_review.md) for the final critique and [the red-team section of this file](#review-2-outcome) for the outcome table once it has run. The raw tool trace is kept alongside for transparency.

## Review 2 outcome

The final red-team run produced the critique in [opencode_redteam_review.md](opencode_redteam_review.md) (verdict: **CONDITIONAL**). The wrapper's five-minute cap fired while the reviewer was word-counting its answer; the critique was recovered from [the raw trace](opencode_redteam_review.raw.log). Its findings were addressed as follows:

| Red-team finding | Severity | Disposition |
|---|---|---|
| Internal workspace/strategy references in the public workflow doc | High | Rewrote the scope section to cover only the PICO rules, eligibility and toolchain; removed other-event/prize-strategy language and the internal directory path. |
| `.gitignore` dropped linked log evidence; clone commands referenced an ignored APK | High | Added `!docs/verification/*.log` and `!docs/reviews/*.log` exceptions. Kept APKs untracked by design and clarified that the repository/README commands use the GitHub Release asset or Gradle output; the locally delivered package still includes `dist/Mise-1.0.0.apk`. |
| Broken relative links and unfinished review placeholders | High | Fixed the screenshot, verification, site, script and license link paths; added the recovered red-team transcript; completed this outcome table. Final link check is in the verification notes. |
| Demo script claimed unverified chime audio and a Settings/About screen | High | Removed the chime from the caption and SRT, removed the nonexistent screen suggestion, required release-APK-only recording, and documented that `adb screenrecord` is silent and that the chime is not claimed unless the owner verifies/captures it. |
| Form omitted the coding model name; pre-submit banners remained; debug-build evidence was mislinked | Medium | Added **deepseek-flash** to the submission copy; removed the stale disclosure-status line and stale review bullet; removed the site's Owner checklist button; removed the README status banner; added and linked `assembleDebug.log`; made roles/responsibilities timeless. Owner checklist now includes pre-push checks. |
| Local filesystem paths in raw logs and the internal capture script | Low | Deleted the internal screenshot-capture script; sanitized user-specific local paths, the temporary CLI path and internal workspace references from the published raw review traces; the private DSH transcript remains private. |

**Outcome:** Every actionable finding in the red-team critique was fixed in the public package; only the owner-only account/upload/submission steps remain. No further opencode run was made after the two-run limit. The application code and release APK were unchanged by these documentation fixes, so the final release-APK smoke result and 27-test result still apply.