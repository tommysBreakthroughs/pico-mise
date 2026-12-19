# Final red-team review

- **Reviewer:** opencode 1.4.0, `--model venice/gemini-4-neon --variant xhigh --agent plan`
- **Date:** 2026-12-19 (CET). This was the second and final review run, respecting the two-run limit.
- **Run note:** The reviewer produced the critique below, but the wrapper's 5-minute cap fired while it was counting words in its answer (exit 124). The final critique was recovered from the raw trace; internal workspace/strategy references and local filesystem paths have been redacted in this public copy. It contains no credentials.
- **Raw trace:** [opencode_redteam_review.raw.log](opencode_redteam_review.raw.log).
- **Disposition:** Every finding that applied to the public package was addressed; see the Review 2 outcome table in [IMPLEMENTATION_NOTES.md](IMPLEMENTATION_NOTES.md).

---

### 1. Verdict
**CONDITIONAL** — App code, 27/27 tests, `dist/Mise-1.0.0.apk` (SHA-256 verified), MIT license, and emulator evidence meet official rules, but 6 repo/doc defects must be fixed **before** `git init`/push (repo and APK must remain unchanged after submission).

### 2. Top Issues (Severity + Quick Fix)

1. **Internal workspace/strategy references [HIGH — Judge Optics]**
   - A public workflow section contained internal prioritization notes and a local workspace path (redacted here).
   - **Fix:** Rewrite the section to cover only PICO rules, eligibility and toolchain validation; remove internal paths and strategy notes.

2. **`.gitignore` drops linked `.log` evidence & clone APK commands fail [HIGH — Broken Evidence]**
   - `.gitignore:9` (`*.log`) excludes `docs/verification/{emulator_smoke,testDebugUnitTest}.log` and `docs/reviews/*.raw.log` during `git add .`, creating 404s from `README.md`, `VERIFICATION.md`, and `IMPLEMENTATION_NOTES.md`. `.gitignore:16` (`*.apk`) excludes `dist/Mise-1.0.0.apk`, breaking clone commands in `README.md:76,86`, `VERIFICATION.md:74`, and `site/index.html:154`.
   - **Fix:** Add `!docs/verification/*.log` and `!docs/reviews/*.log` to `.gitignore` (or rename to `.txt`); point judge commands to the GitHub Release APK or `app/build/outputs/apk/release/app-release.apk`.

3. **Broken Markdown links & unfinished placeholders [HIGH — Judge Quality]**
   - `docs/SCREENSHOTS.md:14–22,33` has 11 broken relative links (`01_library.png`, `web/`, `../../site/`, `../../scripts/emulator_smoke.sh`, `../verification/`). `THIRD_PARTY_NOTICES.md:3` links `../LICENSE`. `AGENTIC_WORKFLOW.md:77` and `IMPLEMENTATION_NOTES.md:13,35,39` link missing `opencode_redteam_review.md` and leave `Review 2 outcome` blank.
   - **Fix:** Fix relative paths in `SCREENSHOTS.md` and `THIRD_PARTY_NOTICES.md` (`LICENSE`); save `docs/reviews/opencode_redteam_review.md` and complete `Review 2 outcome`.

4. **Demo script overclaims unverified audio & nonexistent UI [HIGH — Overclaim]**
   - `docs/DEMO_SCRIPT.md:25` and `demo_captions.srt:19` claim `"colour, readout and chime agree"`, yet chime audibility is unverified (`VERIFICATION.md:81`) and `adb shell screenrecord` (line 12) records no audio. Line 28 suggests showing a nonexistent `"Settings/About screen"`.
   - **Fix:** Delete `"Settings/About screen"`; either verify audible chime with desktop audio capture or drop `"and chime"` from caption #5. Record only `dist/Mise-1.0.0.apk` (not debug, line 51).

5. **Form omits coding model name & pre-submit banners remain [MEDIUM — Compliance/Polish]**
   - `docs/SUBMISSION_FORM.md:43` omits `deepseek-flash` (form must state AI models used). `README.md:9`, `AI_DISCLOSURE.md:6,43`, and `site/index.html:220` retain unsubmitted handoff text (`"Nothing has been uploaded..."`, `"Owner checklist"` button). `README.md:124` cites `release-build.txt` for `assembleDebug` (not logged there).
   - **Fix:** Add `deepseek-flash` to `SUBMISSION_FORM.md:43`; update handoff lines, remove the site's `Owner checklist` button before committing, and fix `README.md:124`.

6. **Local paths leaked [LOW — Privacy/Portability]**
   - An internal screenshot-capture script and the raw architecture trace exposed user-specific local paths (redacted here).
   - **Fix:** Remove the internal script; sanitize user paths from committed logs.

### 3. Missing Deliverables & Checklist Gaps
- **Repo-side:** `docs/reviews/opencode_redteam_review.md` and completed `Review 2 outcome`.
- **Owner-only (covered by checklist):** PICO developer account, Discord, Devpost, public GitHub repo + `v1.0.0` Release APK, public <3:00 YouTube emulator demo explaining the agentic workflow.
- **Checklist gaps (`OWNER_UPLOAD_CHECKLIST.md`):** Add pre-commit steps to fix `.gitignore`, remove handoff banners before repo freeze, and capture desktop audio (or remove chime caption) since `adb screenrecord` is silent.

### 4. Must Not Claim or Select
- **Do not select:** *Best Use of Frontier Models*, *Mobile/XR Port*, or *University Cup* (unless eligible). Enter only **Best Native Spatial SDK Track** + **Best Use of Agentic Workflow**.
- **Do not claim:** headset testing; camera, passthrough, hand/eye tracking, or voice control (replace `"pointer/hand-ray"` in `README.md:27`, `SUBMISSION_FORM.md:89`, `DEMO_SCRIPT.md:10` with `"PICO OS pointer/ray"`); in-app frontier AI; audible chime (unless verified/recorded); Settings/About screen; state persistence; or store signing.
