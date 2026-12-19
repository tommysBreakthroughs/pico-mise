# Owner upload checklist — Mise / PICO Space Program 2027

**Snapshot:** 2026-12-19. **Deadline:** 1 February 2027, 12:00 PM Pacific = **20:00 UTC = 21:00 CET** (rules last updated 16 December 2026; re-check the official page before submitting). **Winners announced:** on or around 25 February 2027. **Judging:** 1 February 12:00 PT – 15 February 5:00 PM PT.

**Entrant:** Tomas Jan Gebhardt (Dawnclerk), Prague, Czech Republic, 18+. Official rules list all EU member states as eligible; Czechia is an EU member. You must verify the current **Official Rules** yourself before entering. The assistant has not created accounts, accepted rules, published, deployed, contacted anyone, spent money, or submitted anything. All of those actions belong to you.

Official links:

- Hackathon: https://pico-space-program.devpost.com/
- Official Rules (last updated 16 Dec 2026): https://pico-space-program.devpost.com/rules
- PICO Space Program Discord (join by submission, per rules): https://discord.gg/bCFgjmjKCr
- Optional Program registration / finale eligibility: https://app.picospaceprogram.com/
- PICO Developer portal / account: https://developer.picoxr.com/
- PICO CLI docs: https://developer.picoxr.com/document/pico-cli/
- PICO Emulator docs: https://developer.picoxr.com/document/spatial-toolkit/install-pico-emulator/

## Already done and locally verified

- Complete Kotlin/PICO Spatial SDK 6.3.4 app, 8 original recipes, three containers (2 planar + 1 volumetric), shared state, chime and spatial hover.
- 27/27 JUnit tests passing (see [docs/verification/test-summary.txt](verification/test-summary.txt)).
- Release APK: `dist/Mise-1.0.0.apk` (SHA-256 in `dist/SHA256SUMS.txt`, version 1.0.0). Signed with the standard Android debug keystore so it is installable on the emulator. Clean uninstall/install verified.
- Official PICO Emulator 6.3.1 installed and run on this Mac mini M4; release APK cold-launched and driven through PICO CLI's semantic controls. Automated smoke test passed. Evidence in [docs/verification/](verification/) and [docs/VERIFICATION.md](VERIFICATION.md).
- Seven real emulator screenshots and web-sized copies in [docs/screenshots/](screenshots/).
- Architecture PNG/SVG, README, MIT LICENSE, third-party notices, submission copy, demo script + SRT, AI disclosure, agentic workflow write-up, screenshot manifest, and review transcripts.
- No accounts, rule acceptances, uploads, deployments, contacts, submissions or payments were made by the assistant.

## 1. Check rules and personal eligibility

1. Read the current Official Rules and the Devpost hackathon page yourself. The rules can change; the current version is dated 16 December 2026.
2. Confirm you are at least 18 and the age of majority in Czechia, resident in an eligible EU/EEA country, and not subject to the exclusions/eligibility restrictions in the rules.
3. Decide whether to register for the PICO Space Program at https://app.picospaceprogram.com/ (optional for hackathon entry; per the rules, program registration is needed to receive certain benefits and the finalist invitation for the top 20 prize winners). If you register, use your real identity and verify what terms you are accepting.
4. Do not enter categories you do not qualify for. Recommended: **Best Native Spatial SDK Track Submission** + **Best Use of Agentic Workflow**. Do **not** select Best Use of Frontier Models (no in-app frontier model), port categories (new project), or University Cup (unless you are a current university student/researcher and every team member qualifies).
5. Read the PICO Developer Terms, PICO Content Guidelines and applicable PICO policies. The app must be your original work; our recipes are original, and no third-party media is included. PICO SDK/template assets remain under PICO's terms.

## 2. Accounts (you must create and operate them)

- Create an active **PICO developer account** (required by the rules).
- Join the official **PICO Space Program Discord** by submission time (required by the rules).
- Create/log in to **Devpost** and join the hackathon using the "Join hackathon" button.
- Have your public **YouTube** channel ready.
- If you use the optional companion site, a GitHub/Render account is already in your infrastructure.

The assistant did not create or access any of these accounts.

## 3. Review the package

1. Read [README.md](../README.md), [docs/AI_DISCLOSURE.md](AI_DISCLOSURE.md), [docs/ARCHITECTURE.md](ARCHITECTURE.md), [docs/SCREENSHOTS.md](SCREENSHOTS.md) and [docs/SUBMISSION_FORM.md](SUBMISSION_FORM.md). Edit any personal details or claims that are not accurate for you.
2. Check the two review transcripts under [docs/reviews/](reviews/) and [docs/reviews/IMPLEMENTATION_NOTES.md](reviews/IMPLEMENTATION_NOTES.md). The second red-team run produced its critique after the wrapper's five-minute cap; details are in the notes. The full private DSH session transcript is not in the repository; provide it to the organizers only if they ask for prompt logs/chat history. The public raw opencode review traces are included in sanitized form.
3. Optionally run the app yourself on a fresh emulator and confirm the notes in [docs/VERIFICATION.md](VERIFICATION.md). If you change code or assets, rerun tests, rebuild the release APK, update `dist/`, recapture screenshots/smoke evidence, and update the hash in `dist/SHA256SUMS.txt` and the docs. Do not submit stale screenshots or an old APK.

## 4. Publish the repository

Recommended repository name: **`pico-mise`** under **`tommysBreakthroughs`**.

```bash
cd /path/to/pico-mise
git init
git add .
git status                         # verify local.properties, .venv, build outputs and APKs are not staged
git commit -m "Mise: spatial cooking copilot for PICO OS 6"
git branch -M main
git remote add origin git@github.com:tommysBreakthroughs/pico-mise.git
git push -u origin main
```

- The repository must be public, or private with **@picospaceprogram-judge** added as a read-only collaborator. Public is simplest.
- The README must stay accurate. The repo must include source, assets, build/run instructions and a relevant license. We recommend the GitHub **About → License** selector shows **MIT** (the root `LICENSE` is MIT; PICO SDK/template assets are explicitly excluded in `THIRD_PARTY_NOTICES.md`).
- The repository contents must remain accessible and unchanged until the Winner Announcement (see the rules). Make any final code changes **before** submitting; do not push later edits.
- Keep the generated PICO template launcher-icon assets; they are referenced by the manifest. Do not delete the PICO SDK/template notices.

### Before pushing / freezing the repository

- **Stage and verify the evidence logs.** The root `.gitignore` ignores `*.log`, then re-includes `docs/verification/*.log` and `docs/reviews/*.log`. After `git add .`, confirm the smoke/test/build logs and the review traces appear in `git status --short` (they should). The APK is intentionally ignored; attach it to the GitHub Release instead of committing it.
- **Check what is not staged:** `local.properties`, `.gradle/`, `.kotlin/`, `app/build/`, `dist/*.apk`, keystores and `.venv` must not appear. Run `git diff --cached --stat` before committing.
- **Review public-facing wording.** Update the README, AI disclosure, architecture and workflow docs to reflect the final submitted state. Remove this owner checklist from the public repository if you prefer not to expose handoff notes (update any README links if you remove it). The assistant's version is a submission package, not a statement that submission already happened.
- **Do not add unrelated internal notes** from the wider workspace/triage to this repository. The public docs were redacted to remove internal prioritization notes and local filesystem paths. If you publish the raw review traces, confirm that you are comfortable with their tool traces; otherwise remove the raw `.log` files and keep the distilled reviews.
- **Freeze the last build.** Confirm the screenshots, smoke evidence, APK hash and source all correspond to the same final commit. Do not change code after the submission.

## 5. Create the GitHub Release and attach the APK

1. GitHub → Releases → **Draft a new release**.
2. Tag: **`v1.0.0`**; Title: **`Mise v1.0.0 — PICO Space Program 2027`**.
3. Upload **`dist/Mise-1.0.0.apk`** as a release asset. Do not rename it to imply it is a Play Store build. The SHA-256 is in `dist/SHA256SUMS.txt`; put that hash in the release notes for reproducibility.
4. Release notes should say: "Release APK for the PICO Space Program hackathon. Signed with the Android debug keystore for emulator installation. Source is in this repository at tag v1.0.0. Verified in the official PICO Emulator 6.3.1." (Use your own wording; keep it accurate.)
5. Publish the release. The APK must stay available and unchanged until winners are announced. Do not replace the asset with a later rebuild after submitting.
6. Copy the public release URL for the Devpost form.

## 6. Record and publish the demo video

1. Follow [docs/DEMO_SCRIPT.md](DEMO_SCRIPT.md) and [docs/demo_captions.srt](demo_captions.srt). It is ≤ 2:15 and shows real emulator footage, including the AI-workflow explanation required for Best Use of Agentic Workflow. The current script has **no synthetic voice and does not claim a voice-over**.
2. If you want narration, record your **own** voice and keep the AI explanation accurate. Do not use an AI-generated voice. Do not add copyrighted music unless you have permission. `adb screenrecord` records no audio: if you want the completion chime in the video, verify it is audible on your setup and capture desktop/host audio separately; otherwise use the silent captioned cut. The captions deliberately do not claim the chime until it is recorded.
3. Record the release APK only (not the debug build), preferably the exact version in `dist/Mise-1.0.0.apk`/the GitHub Release.
4. The video must be **under three minutes**, **publicly visible on YouTube**, and clearly show the Project running in the official PICO emulator (PICO rules also allow the PICO Platform, but this build was verified in the emulator). PICO rules: judges are not required to watch beyond three minutes; lead with the best material.
5. Ensure the section explaining how the AI agent built the project is present and readable. This is required for the Best Use of Agentic Workflow category.
6. Upload to YouTube with **Public** visibility; use a descriptive title, no misleading claims, and no AI-generated app footage. Add the link to Devpost and, if desired, to `site/config.js` for the optional site.
7. Keep a local backup.

## 7. Optional companion site / Render (not required for PICO entry)

The root `Dockerfile` serves `site/` as a PORT-aware static web service. It is a project page, not the app; the PICO submission does not require a website. If you want to publish it:

1. Edit `site/config.js` and replace the placeholders with the real GitHub repo, release APK and YouTube URLs (and PICO program link if desired).
2. Create a Render Web Service from the repo using Docker (Free tier) or deploy the static `site/` folder to static hosting. Confirm it renders the screenshots and links correctly. The Dockerfile binds `$PORT` and uses Python's built-in static server; no extra build step.
3. Do not present the site as the native app. The website is optional and is **not** a substitute for the APK or the emulator test.

The assistant did not deploy or publish the site.

## 8. Submit on Devpost

1. Open https://pico-space-program.devpost.com/ → **Submit project**. Complete the required fields using [docs/SUBMISSION_FORM.md](SUBMISSION_FORM.md). Keep the top note in mind: review and personalize the copy before sending.
2. Select **Project track:** Best Native Spatial SDK Track Submission.
3. Under optional categories, select **Best Use of Agentic Workflow**. Do not select categories that do not apply.
4. Provide:
   - Public GitHub repository URL (or private with judge access);
   - APK release URL (must point to the stable `v1.0.0` asset);
   - Public YouTube demo URL;
   - Text description with AI tools/models; track and categories; future plans;
   - **Testing instructions** (also in the README/submission copy);
   - 1–5 screenshots. Choose the emulator screenshots (not the readable web copies if full-res is requested; both are in the repo);
   - If the form asks, your PICO developer account email/ID (the rules require a PICO developer account).
5. Check all links in a private/incognito window. Confirm the repo/license, release asset and video are public and accessible.
6. Re-read your entry for accuracy: no claims of physical-device testing, passthrough, hand/eye tracking, voice control, or in-app frontier models. Honest scope builds trust.
7. **Submit before 20:00 UTC / 21:00 CET on 1 February 2027.** Do not cut it close; upload problems take time. The assistant cannot submit for you and must not be given your credentials.

## 9. After submission

- Keep the repository and all materials accessible and their contents unchanged until the Winner Announcement. The rules state that repository contents must remain unchanged, except as permitted by the rules.
- Keep the APK release asset and video public.
- Monitor the Devpost page/Discord/email for finalist/judging communication; the rules say winners will be announced on or around 25 February 2027 and finalists may be invited to present at the finale in San Jose in February 2027 (selected from the highest-scoring prize winners who registered for the PICO Space Program). Travel details are in the rules; decide whether you can attend.
- Do not publicly claim a prize or finalist status before it is announced.
- If organizers request prompt logs/chat history, provide the relevant logs; keep private unrelated workspace context out of the public repo.

## 10. Final pre-submit mini-check

- [ ] PICO developer account active; Discord joined; Devpost account joined the hackathon.
- [ ] Eligibility (18+, EU/EEA) and current rules re-read by me.
- [ ] Repo public, MIT shown in About, source + README + license present.
- [ ] Release tag `v1.0.0` with the exact `dist/Mise-1.0.0.apk` attached; SHA-256 recorded.
- [ ] Video under 3:00, public YouTube, real emulator footage, AI-workflow explanation included.
- [ ] Form fields copy is accurate and links open in incognito.
- [ ] Track and category selected correctly.
- [ ] Submitted before the deadline; nothing left to upload later.

**The assistant stopped at local, verified, submission-ready packaging. Owner-only actions remain.**
