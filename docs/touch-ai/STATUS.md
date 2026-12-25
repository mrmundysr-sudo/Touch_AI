# Touch AI project status

## Current device blocker
The 0.1.0 CPU test APK compiled successfully and was installed on Matthew's S26 Ultra. It immediately closes before any screen appears. Clearing cache did not help. No model has been loaded, so model memory/settings are not the demonstrated trigger. The cause is not yet known.

## Startup diagnostic 0.1.1
A native startup-check activity runs in a separate process without React Native/model initialization. The tester can launch the main app, reopen the startup-check screen after a crash, and copy a locally captured Java exception. Android exit metadata is shown when available if no Java stack is captured. Native crashes may still need a system bug report; this screen does not promise a complete native backtrace.
No report is uploaded automatically. The package ID and debug signing configuration are unchanged, allowing an update that preserves app data. A new attempt clears only the preceding diagnostic report.
The workflow builds the ARM64 CPU package and runs targeted Robolectric crash-capture tests. Build success does not establish device startup success. The original startup bug is not claimed fixed.

## Verified before the device failure
- GitHub run 51701134086 retry 2: native CPU APK compilation, ARM64 payload and source-build Plus gate checks passed.
- The first test release was published at https://github.com/mrmundysr-sudo/Touch_AI/releases/tag/touch-ai-test-51701134086-2 .
- Lint and TypeScript passed. 474 application suites / 10,749 tests / 310 snapshots passed; 2 tests skipped. Coverage 86.14% statements.
- Static inspection of the delivered APK found expected ARM64 libraries, no missing non-system DT_NEEDED dependencies, and LOAD segment alignment of at least 16 KiB. These do not replace runtime testing.

## Intended features, pending device acceptance
Personal offline chat/coding, Whisper input, Supertonic neural speech, hands-free conversation and a local API server. These upstream features remain in the source, with the Plus store gate disabled. Phone inference/audio behavior, downloads, offline operation, permissions, Bluetooth and performance are unverified.
Touch Reader custom voice/profile import, full Touch AI visual redesign and production release signing are not implemented.

## Upstream
Pinned PocketPal source and MIT attribution retained. Optional sign-in/PalsHub disabled in the test configuration; no Firebase configuration is required for the build.
