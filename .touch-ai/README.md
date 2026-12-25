# Touch AI

Mundy Morning Studios' Android adaptation of [PocketPal AI](https://github.com/a-ghorbani/pocketpal-ai), for a personal offline assistant on the Galaxy S26 Ultra.

## Included from upstream

- Local GGUF chat, saved conversations, Markdown and code display.
- Downloadable Whisper speech recognition.
- Downloadable neural speech, including Supertonic 3 (the same engine family used by Touch Reader).
- Hands-free voice conversation and local API server, included through upstream's source-build configuration without a purchase.
- CPU and supported GPU/NPU backends, subject to device testing.

Android app ID: `com.mundymorning.touchai`. It installs separately from PocketPal. Internal native module names retain PocketPal to minimize integration risk. License, original project links and third-party notices are retained.

## Install a test build

Test ZIP packages are configured to upload to private draft releases in Touch_AI → Releases. No APK has been produced yet. A draft marked as building has no installable package until a verified ZIP asset is attached. After a successful build, download that ZIP and extract the APK. This is a sideloadable test build signed with the upstream debug test key, not a Play Store release. Do not use this key for public production distribution. Models are downloaded separately, not bundled.

1. Download a compatible 4B Q4 GGUF model in Models and load it. The previously discussed community DeepSeek/Qwen model is a candidate, not a verified recommendation.
2. Download an English Whisper model in voice settings (start with a small model).
3. Download Supertonic 3 and select a voice for spoken replies.
4. Enable hands-free voice, then test text and voice with airplane mode on.
5. Keep the local API server off unless you need it. Review its binding and access settings before enabling it.

Model downloads need internet; local inference can run offline. Optional web search, remote inference, online system voices, community integrations, device-rule refreshes and reports can use the network. Authentication and PalsHub are disabled in this build configuration. This is not yet a completely network-isolated app.

## Build

Use Node from `.nvmrc`, Yarn Classic, JDK 17 and the Android SDK/NDK versions in `android/build.gradle`.

```sh
cp .env.example .env
corepack yarn install --frozen-lockfile
corepack yarn lint
corepack yarn typecheck
corepack yarn test --runInBand
cd android
./gradlew assembleProdRelease -PreactNativeArchitectures=arm64-v8a
```

The checked-in workflow imports pinned upstream source once and builds the APK. It does not automatically update upstream. Source pin: `ae0e943826e4fb50248a78fab2707c66bf660ac5`.

## Status and limits

This is an initial adaptation, not a verified phone release. CI status is authoritative for build/check results. Device-level performance, model compatibility, microphone behavior, interruptions and offline operation must be tested on the S26 Ultra. Touch Reader custom voice profiles/import are not implemented; its app-private downloaded files are not shared automatically. Upstream's Supertonic support is retained rather than duplicating Touch Reader's Kotlin engine in React Native.

See [project status](docs/touch-ai/STATUS.md) and [upstream documentation](UPSTREAM_README.md). Keep all upstream notices; model licenses apply separately.

## Phone-focused native build

The default APK workflow targets the Galaxy S26 Ultra with ARM64 libraries, a generic CPU fallback, and the combined accelerated backend. Application features are unchanged. The broader multi-backend Android workflow is manual-only; its initial 90-minute run exhausted the build limit while compiling/linking the additional variants. The S26 workflow verifies its native library payload and the absence of the Plus purchase gate. Models and voices remain separate downloads.

## Current build blocker

Application checks are green: 474 suites, 10,749 tests and 310 snapshots passed; 2 tests are skipped. Native APK compilation has not completed. The broad build reached 90 minutes and the accelerated S26 build reached 60 minutes. Actions artifact storage is also full, so workflows now use a private draft-release output route with an early license-file upload preflight. The restarted CPU build was rejected before any runner steps executed; its single failure annotation must be read in the GitHub Actions UI to determine the startup cause. The connector cannot retrieve that annotation. No draft release or APK is currently available, and handset behavior remains unverified.
