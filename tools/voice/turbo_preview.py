"""Local desktop preview only; not a mobile engine or app integration.
Install chatterbox-tts and compatible torch/torchaudio in a Python environment.
First run downloads model weights. Keep voice references outside the repository.
Usage: python tools/voice/turbo_preview.py --reference /path/to/reference.wav --output preview.wav
"""
import argparse
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description="Preview English speech with Chatterbox Turbo")
    parser.add_argument("--reference", required=True, type=Path)
    parser.add_argument("--output", type=Path, default=Path("preview.wav"))
    parser.add_argument("--text", default="Welcome to Donut. Check your supplies before travelling.")
    args = parser.parse_args()
    if not args.reference.is_file():
        parser.error("Reference audio file not found.")
    if not args.text.strip():
        parser.error("Text must not be empty.")
    if args.output.exists() or args.output.resolve() == args.reference.resolve():
        parser.error("Choose a new output path; existing files will not be overwritten.")
    import torchaudio
    from chatterbox.tts_turbo import ChatterboxTurboTTS
    model = ChatterboxTurboTTS.from_pretrained(device="cpu")
    audio = model.generate(args.text, audio_prompt_path=str(args.reference))
    torchaudio.save(str(args.output), audio.cpu(), model.sr)
    print(f"Saved {args.output}")


if __name__ == "__main__":
    main()
