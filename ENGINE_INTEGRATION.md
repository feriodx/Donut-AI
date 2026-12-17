# Donut AI — Offline engine integration

## Current stage

The Android app structure is being prepared. The local AI model is **not connected** yet. There are no model weights, tokenizer files, or inference runtime in this repository at this stage. The UI/native bridge must not pretend that a model response is real.

## Architecture boundary

- Web UI: `app/src/main/assets/Donut AI_ui.html`
- Android host and JavaScript bridge: `MainActivity.kt`
- Future local model contract: `OfflineEngineContract.kt`
- Device/thermal information: exposed through `getDeviceSafetyStatus()`

Implement the future model behind `OfflineEngine`. Do not put model inference inside a `@JavascriptInterface` method or on the main/UI thread. The bridge should validate input, dispatch work to a bounded background executor, and return results on the main thread.

## Thermal and memory policy

The current bridge reports Android thermal status, available memory, low-memory state, low-RAM-device status, and a conservative recommended thread hint. It does not control CPU frequency or guarantee a device temperature.

When the model is integrated:

1. Start with one inference thread on low-RAM devices or when Android reports moderate-or-higher thermal status.
2. Use at most two inference threads by default; do not automatically use every CPU core.
3. Keep context and output token limits conservative (defaults in `OfflineEngineConfig`).
4. Stop or pause generation on severe thermal status, low-memory callbacks, app backgrounding, or explicit cancellation.
5. Release KV cache and temporary tensors after a request; unload the model on memory pressure.
6. Never run inference continuously in the background.
7. Measure temperature/thermal status and memory on real target phones before raising limits.

## Offline guarantee

The manifest currently removes the INTERNET permission and disables cleartext traffic. Any future model runtime must load model files from app-private/local storage and must not add analytics, telemetry, cloud inference, or remote fallback without an explicit product decision.

## Important limitation

Android thermal status is a system-level signal, not a direct CPU temperature sensor. A phone may still warm during sustained work even with conservative settings. Thermal safeguards reduce risk; they cannot promise zero heating.
