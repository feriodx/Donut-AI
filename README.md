# Donut

Donut is an offline-first Android guide app by Feriodx.

Donut is an offline-first Android guide app. This repository currently contains the Android shell, bundled HTML/CSS/JavaScript interface, local guide content, and a placeholder contract for a future on-device AI engine.

## Current scope

- Works without the Android INTERNET permission.
- Bundled travel and survival reference topics.
- Local chat history and settings.
- English-only voice-over plan using the creator's own recorded audio.
- No synthetic speech, speech recognition, cloud inference, or PocketPal/QnA runtime is included in this build.
- The local AI engine is intentionally not connected yet.

## Build

The GitHub Actions workflow builds and uploads an installable **debug APK** for device testing. The release variant is compile-checked but is not signed for Play Store submission.

1. Open **Actions** in this repository.
2. Open the latest successful **Build Donut APK** run.
3. Download the `donut-debug-apk` artifact and extract the APK.
4. Install it on a test device. A debug APK signed by a different CI run may require uninstalling the previous debug build first.

## Before public release

- Complete the device test checklist in `LAUNCH_QA.md`.
- Add and test the creator's recorded English voice-over assets.
- Publish the privacy policy at a stable public URL and add that URL in Play Console.
- Create a protected release signing key and configure it as GitHub Actions secrets; never commit the keystore or passwords.
- Build and verify a signed Android App Bundle (AAB).
- Complete Play Console declarations, screenshots, content rating, data safety form, and store listing.

## Engine integration

See `ENGINE_INTEGRATION.md`. The future model must run fully on-device, off the main thread, with cancellation and thermal/memory safeguards. No model runtime or weights are included yet.
