# Donut voice work
## Status
The preview script is a desktop Python experiment, not an integrated or tested app engine. No recordings or model weights are committed. Do not commit private voice recordings or derived voice profiles without explicit approval.

## Preview
On a supported computer with Python and a compatible PyTorch/torchaudio environment, install the upstream chatterbox-tts package. First run downloads model weights. Use a local reference file supported by the audio loader (convert to WAV if needed):
`python tools/voice/turbo_preview.py --reference /path/to/reference.wav --output preview.wav`
This generates a new sentence, not a guaranteed exact match to the demo. Script has not been executed here.

## Platform targets
Android, iOS, Windows and macOS. Shared target: offline English text-to-speech, with speak, stop, cancellation and text-only fallback. Native integration and packaging remain to be implemented and validated per platform. The existing Android WebView app is not a desktop or iOS build.
The upstream ONNX export is a candidate, not a drop-in mobile engine. It requires tokenizer, reference conditioning, autoregressive generation and decoder orchestration, plus model asset delivery. Check licenses, memory, speed, heat and offline behavior on each target before shipping. Do not claim GPU support or voice similarity without tests.
