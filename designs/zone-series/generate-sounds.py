"""Import supplied recordings into the corresponding Ouroboros combat cues."""
import argparse
from pathlib import Path
import subprocess

import numpy as np
import soundfile as sf

HERE = Path(__file__).resolve().parent
DEST = HERE.parents[1] / "versions/1.20.1/src/main/resources/assets/pinkkicore/sounds/zone"
RATE = 48000


def import_audio(source, names, split_time=None, peak_db=-3):
    """Keep original timing and use one gain for both sides of the game event."""
    raw = subprocess.check_output([
        "ffmpeg", "-v", "error", "-i", str(source), "-map", "0:a:0",
        "-ac", "1", "-ar", str(RATE), "-f", "f32le", "pipe:1",
    ])
    wave = np.frombuffer(raw, dtype="<f4").copy()
    split = round(split_time * RATE) if split_time is not None else 0
    if len(wave) <= split or not np.all(np.isfinite(wave)):
        raise ValueError(f"{source} has no usable audio after sample {split}")
    wave *= min(1.0, 10 ** (peak_db / 20) / max(np.max(np.abs(wave)), 1e-9))
    DEST.mkdir(parents=True, exist_ok=True)
    parts = (wave[:split], wave[split:]) if split else (wave,)
    for name, part in zip(names, parts, strict=True):
        fade = min(96, len(part) // 2)
        if fade:
            part[:fade] *= np.linspace(0, 1, fade)
            part[-fade:] *= np.linspace(1, 0, fade)
        sf.write(DEST / (name + ".ogg"), part, RATE, subtype="VORBIS", compression_level=0.05)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--transition", type=Path, help="Source for the shift and landing cues")
    parser.add_argument("--rush", type=Path, help="Source for the coil and lunge cues")
    parser.add_argument("--howl", type=Path, help="Source for the howl cue")
    parser.add_argument("--blades", type=Path, help="Source for the whirl and summon cues")
    parser.add_argument("--bolt", type=Path, help="Source for projectile launch and impact")
    parser.add_argument("--mend", type=Path, help="Source for the healing cue")
    args = parser.parse_args()
    if not any(vars(args).values()):
        parser.print_help()
    if args.transition:
        import_audio(args.transition, ("shift", "shatter"), 3.0)
    if args.rush:
        import_audio(args.rush, ("coil", "lunge"), 1.25)
    if args.howl:
        import_audio(args.howl, ("howl",))
    if args.blades:
        import_audio(args.blades, ("whirl", "cast"), 1.1)
    if args.bolt:
        # The second attack transient in Banks4_238 becomes the collision cue.
        import_audio(args.bolt, ("bolt", "impact"), 2.29, peak_db=-6)
    if args.mend:
        import_audio(args.mend, ("mend",))
