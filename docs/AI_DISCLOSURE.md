# AI-use disclosure

**Project:** Mise — spatial cooking copilot  
**Entrant:** Tomas Jan Gebhardt (Dawnclerk), Prague, Czech Republic (EU/EEA), 18+  
**Event:** Build with AI — PICO Space Program 2027 (Devpost) · Native Spatial SDK track · Best Use of Agentic Workflow

## In one paragraph

Mise's source code, unit tests, original recipe data, documentation, architecture diagram, companion site and submission copy were drafted by an AI coding agent working from the owner's brief. The owner is the entrant and remains responsible for reviewing the facts, accepting the official rules, creating the required accounts, recording/uploading the video, publishing the repository, attaching the APK and submitting. The assistant did not create any accounts, accept any hackathon rules, publish or deploy anything, contact anyone, or submit anything. The full private coding-agent transcript is retained by the owner and is not in the public repository because it contains private workspace context; the raw opencode review logs are included.

## Tools and models

| Tool / model | Role in this project | Evidence |
|---|---|---|
| **DeepSeek Harness coding agent** (deepseek-flash model) | Primary AI coding agent: architecture, Kotlin/Compose/ECS implementation, recipe data, tests, docs, SVG diagram, site, submission copy, verification orchestration. | Owner's DSH session transcript (private; available to the owner for organizer requests). The code and docs themselves are in this repository. |
| **PICO CLI 1.0.0** | Official PICO developer tooling. Used for the Spatial SDK project scaffold, SDK knowledge pull, PICO Emulator installation/diagnosis, app install/launch, and semantic `interact query/perform` interactions. PICO CLI is not a language model. The optional PICO agent-host plugin was not installed; the coding agent invoked the CLI directly. | Commands and outputs described in [AGENTIC_WORKFLOW.md](AGENTIC_WORKFLOW.md), [VERIFICATION.md](VERIFICATION.md), and the raw opencode logs. |
| **opencode 1.4.0** with model **venice/gemini-4-neon**, variant **xhigh**, agent **plan** | Independent reviewer, used twice per the run limit: (1) architecture/differentiation review against the official judging criteria; (2) final red-team critique of the package. The second run produced its critique, but the wrapper's five-minute cap fired while it was checking its word count; the findings were recovered from the raw trace and addressed. It reviewed code and docs; it did not edit files. | Raw and distilled transcripts in [docs/reviews/](reviews/): `opencode_architecture_review.*`, `opencode_redteam_review.*`, and [IMPLEMENTATION_NOTES.md](reviews/IMPLEMENTATION_NOTES.md). |
| **Gradle 8.13 / AGP 8.13.2 / Kotlin 2.1.20 / JUnit 4** | Non-AI build and test tools used to verify the generated code. | [test-summary.txt](verification/test-summary.txt), [release-build.txt](verification/release-build.txt). |
| **PICO Emulator 6.3.1** | Non-AI official emulator used for the APK interaction, screenshot and smoke-test evidence. | [emulator_smoke.log](verification/emulator_smoke.log), [docs/screenshots/](screenshots/). |

No in-app AI model, LLM API, image-generation model, voice-synthesis model, or external model service is used by Mise. All screenshots are real PICO Emulator captures; no AI-generated imagery is presented as app footage. The architecture SVG/PNG and site were authored as code/text by the coding agent, not by an image-generation model. No synthetic voice-over was produced.

## What the AI did and what remains with the entrant

**AI-assisted:** the draft implementation and tests; the original recipe texts; the UI copy; architecture and verification docs; the architecture diagram; the optional static site; the submission-form draft; the demo script and captions; the review runs; and local test/emulator evidence collection.

**Owner-only responsibilities:**

1. Review the code, recipes, copy, AI disclosure and all claims; edit anything that would not be accurate for you.
2. Read and accept the official rules and PICO developer terms yourself; confirm eligibility.
3. Create and operate the PICO developer account, join the PICO Discord, use Devpost, create the public GitHub repository/release, record/upload the demo video and submit before the deadline. The assistant did not perform these actions.
4. Decide the final category selections, whether to publish the optional site, and whether to add your own voice narration. No synthetic voice was used.
5. Confirm the chime is audible on your audio setup and test on a physical PICO device if you have access to one; this package was verified in the official emulator only.

## Verification honesty

- 27/27 JUnit tests passed locally; the release APK was cold-installed, launched and exercised through PICO CLI's real semantic controls on the official PICO Emulator 6.3.1; the automated smoke test passed.
- No physical PICO headset was available. Mise does **not** claim passthrough, camera, hand tracking, eye tracking, voice control, or an in-app frontier model.
- The timer chime implementation is present; its audibility through a host audio device was not independently verified by the assistant.
- The optional site was previewed locally; the Docker image was not built on this host because no Docker daemon was running. Render deployment was not performed.
- The release APK is signed with the standard Android debug keystore for emulator installation, not a store key.

## Prompt-log availability

PICO's rules state that prompt logs or chat history may be requested for AI-assisted entries. The two opencode review traces are in `docs/reviews/` (tool traces included; local paths and unrelated internal workspace notes redacted; no credentials). The owner retains the full DSH coding-agent transcript and can share relevant excerpts with the organizers if requested. Personal workspace context unrelated to the submission is intentionally not published.

## Declaration

These tools were used to build Mise, as described above. The entrant has final responsibility for reviewing this disclosure and the package before submitting. No part of this disclosure claims that the app itself contains or calls a frontier model.
