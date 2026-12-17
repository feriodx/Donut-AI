# Donut AI — creator-recorded English voice-over

The current build intentionally contains no text-to-speech or speech-recognition implementation. It does not synthesize speech or use an online voice service.

When the creator is ready to record narration:
1. Record clean English narration in a quiet room.
2. Export clips as mono WAV or high-quality MP3; keep each clip short and map it to a stable guide-topic ID.
3. Use stable filenames such as `water_make_safe.mp3` and `first_aid_bleeding.mp3`.
4. Store approved files under `app/src/main/assets/voice/en/`.
5. Add a local audio player that maps guide-topic IDs to bundled clips. Unknown/free-form questions must not pretend to have a matching narration clip.
6. Add pause/resume/stop, audio focus, headset/Bluetooth handling, and real-device tests.

Do not add recordings until scripts, pronunciation, recording rights, and file names are approved. No recording assets are included yet.
