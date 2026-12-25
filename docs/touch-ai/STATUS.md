# Touch AI project status

## Goal
Personal offline chat and coding assistance on Matthew's Galaxy S26 Ultra, with Whisper listening, neural spoken replies, hands-free conversation and optional local API access.

## Initial adaptation
- Pinned PocketPal source, retaining MIT license and attribution.
- Touch AI display name and separate Android application ID.
- Source-build Plus features included; no purchase required.
- PalsHub and sign-in disabled through build configuration.
- Firebase Google Services plugin optional when no configuration exists.
- Android build/check workflow and setup instructions.

## Unverified until CI/device results exist
- APK compilation, installation and startup.
- GitHub coverage/check workflow result (local application tests passed; see validation below).
- S26 Ultra CPU/GPU/NPU performance and temperature.
- Specific DeepSeek/Qwen 4B community model chat template and quality.
- Whisper and speech model downloads, full offline conversation, Bluetooth and interruption handling.
- Supertonic's model license and UI acceptance flow for this distribution.

## Not implemented
- Touch Reader custom voice/profile import.
- Touch-specific icon and full visual redesign.
- Production release signing and Play Store distribution.
- Removal of every optional upstream online integration.

## Device acceptance checklist
- Install alongside PocketPal without replacing either app.
- Download/load/unload a model; send a coding question and copy formatted code.
- Download Whisper and Supertonic; hold a multi-turn voice conversation.
- Repeat after airplane mode and a cold launch; verify no fallback to a cloud service.
- Test stop, interrupt, background/resume, Bluetooth and microphone permissions.
- Confirm hands-free and API server features are usable without purchase.
- Confirm API server defaults and authentication before any network exposure.
- Measure memory/speed with the language model and voice models loaded together.

Do not mark device checks complete from mocked unit tests or a successful compile alone.

## Test scope
Upstream publishing-workflow tests (`release-plus-mode` and `ios-llama-metal`) are excluded because this fork replaces upstream publishing workflows with its own Android workflow. Application tests remain enabled. The APK job verifies the compiled bundle has no Plus store gate.

## Local validation on 2026-12-24
- ESLint: passed, 0 errors, 49 inherited warnings.
- TypeScript: passed.
- Application unit tests: clean exit 0; 474 suites passed; 10,749 tests passed; 2 skipped; 310 snapshots passed. Three unrelated startup suites now mock their device-rule network/probing boundaries to prevent late imports after teardown. Run with `yarn test --runInBand --coverage=false --silent` after preserving the emulator exclusions.
- Focused About, Plus source gate, Supertonic, local API, ASR, Whisper and hands-free suites: 276 tests passed (included in the full total).
- Android identity/source-build Babel configuration and XML parsing: passed.
- Locale integrity and adaptation-script syntax: passed.
- No handset or emulator execution has been performed; mocked tests do not verify actual audio/model inference.

## GitHub validation
The corrected checks workflow passed lint, type checking, all 474 unit suites (10,749 passed tests; 2 skipped), and all 310 snapshots. Coverage: 86.14% statements, 82.57% branches, 83.29% functions, 86.10% lines. Native APK compilation remains pending. Future APK artifacts include the upstream license, and native build logs are retained separately.

## Native build configuration
The initial broad native build reached its 90-minute time limit during native compilation/linking; its log contained compiler warnings and no reported source compilation error before cancellation. A focused S26 build is in progress with a generic fallback plus the combined accelerated backend, ARM64-only APK packaging, license inclusion and retained build logs. The focused workflow is now the default for application changes; the broader workflow is available manually with a larger limit. No APK or device execution has yet been verified.

## Current blocker and delivery state
- Broad native build: cancelled at its 90-minute limit during compilation/linking.
- Accelerated S26 native build: cancelled at its 60-minute limit; its diagnostic upload failed with `Artifact storage quota has been hit`.
- Actions artifact uploads have been replaced with private draft-release ZIP delivery, including LICENSE and README. The route is configured but not yet validated because the next job never started.
- CPU build restarted with the draft-release preflight: failed before any steps executed. Run: https://github.com/mrmundysr-sudo/Touch_AI/actions/runs/51701134086. The job has one failure annotation and no logs. Its annotation endpoint is not exposed by the connected GitHub tool; the owner must provide the error text.
- No APK, private draft release or device execution has been verified. Do not describe the app as finished or ready to install.
- All application source changes and the passing checks are saved in this repository. No other repository artifacts or account billing settings were changed.

## Public-repository retry
The owner made Touch_AI public and requested another attempt. The CPU job retry now starts. Its private draft-release preflight succeeded and attached LICENSE, verifying the output route before native compilation. Draft: https://github.com/mrmundysr-sudo/Touch_AI/releases/tag/untagged-6096dae6405ae16e3e29. The APK is still compiling and is not ready to install; no handset or model/audio runtime test is claimed. The prior request for the startup annotation is no longer required for this retry.
