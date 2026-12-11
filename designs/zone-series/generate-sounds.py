"""Render the three mono cues for the Ouroboros encounter."""
from pathlib import Path
import numpy as np
import soundfile as sf

RATE = 44100
DEST = Path(__file__).resolve().parents[2] / "versions/1.20.1/src/main/resources/assets/pinkkicore/sounds/zone"
DEST.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(304)


def render(name, duration, start, end, shimmer):
    t = np.arange(int(duration * RATE)) / RATE
    phase = 2 * np.pi * (start * t + (end - start) * t**2 / (2 * duration))
    env = np.minimum(t / 0.08, 1) * np.minimum((duration - t) / 0.4, 1)
    bass = np.sin(phase) + 0.38 * np.sin(2.02 * phase)
    glass = np.sin(5.0 * phase + np.sin(2 * np.pi * shimmer * t))
    hiss = np.convolve(rng.normal(0, 1, t.shape), np.ones(9) / 9, mode="same")
    mix = (bass * 0.48 + glass * 0.27 + hiss * (0.15 + 0.3 * t / duration)) * env
    sf.write(DEST / (name + ".ogg"), mix * (0.85 / np.max(np.abs(mix))), RATE, format="OGG", subtype="VORBIS")


render("coil", 1.2, 75, 220, 9)
render("shift", 2.8, 46, 260, 4)
render("howl", 2.5, 220, 65, 6)
