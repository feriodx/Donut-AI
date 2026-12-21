# Donut offline English voice prototype
Status: planning only; no runtime integration or device tests completed.

## Goal
Generate English speech for arbitrary Donut answers offline on Android and iOS. Use the creator's approved voice reference. Other languages are out of scope for the initial release.

## Candidate
Chatterbox-Turbo (English, 350M). Upstream is archived; pin versions and review code, weights, dependencies and licenses before shipping. A demo output WAV is not a voice model. The exact demo settings and checkpoint must be identified before claiming a match.

## Prototype steps
1. Keep the original reference and approved generated sample private. Obtain explicit approval before distributing a voice reference or derived voice assets.
2. Verify an inference export and reference-conditioning pipeline against the upstream model. Prefer testing a fixed, precomputed voice profile if supported; do not assume it reproduces the demo.
3. Evaluate ONNX Runtime on Android and iOS; investigate Core ML on iOS if needed. These are candidate paths, not validated builds.
4. Build a standalone English text-to-speech prototype on each platform before connecting to Donut. Python can be used for conversion and desktop experiments, not assumed to run directly in the mobile app.
5. Compare voice quality, latency, memory, battery, heat and offline operation on real devices. Verify licenses and app store requirements before release.
6. Integrate a local speak/stop interface with Donut only after validation. Provide text-only fallback on unsupported devices.

## Acceptance
Airplane-mode speech from new English text on both platforms, acceptable voice similarity and intelligibility, no cloud calls, no crashes, and measured resource use. No guarantee of identical voice or device support until tested.
