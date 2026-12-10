"""Synthesize the encounter's mono positional cues with NumPy and SoundFile."""
from pathlib import Path
import soundfile as sf

import numpy as np

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "versions/1.20.1/src/main/resources/assets/pinkkicore/sounds/white_saint"
RATE = 44100
TAU = 2 * np.pi


def timeline(seconds):
    return np.arange(round(RATE * seconds)) / RATE


def envelope(t, attack, decay):
    return -np.expm1(-t / attack) * np.exp(-t / decay)


def glide(t, start, end, decay):
    # The integral of an exponential pitch slide gives a continuous phase.
    return np.sin(TAU * (end * t + (start - end) * decay * -np.expm1(-t / decay)))


def modes(t, fundamental, ratios, decay, attack=0.005):
    signal = np.zeros_like(t)
    for i, ratio in enumerate(ratios):
        detune = 0.0014 * (-1) ** i
        wave = np.sin(TAU * fundamental * ratio * t)
        wave += 0.25 * np.sin(TAU * fundamental * ratio * (1 + detune) * t)
        signal += wave * envelope(t, attack, decay / (1 + i / 3)) / (1 + i)
    return signal


def air(t, low, high, seed):
    rng = np.random.default_rng(seed)
    freq = np.fft.rfftfreq(len(t), 1 / RATE)
    band = (1 - np.exp(-(freq / low) ** 4)) * np.exp(-(freq / high) ** 4)
    samples = np.fft.irfft(np.fft.rfft(rng.normal(size=len(t))) * band, n=len(t))
    return samples / samples.std()


def print_cue(name, signal, peak, space=0.08):
    # Sparse early reflections suggest a single source even with positional playback.
    dry = signal.copy()
    for delay, gain in ((0.031, space), (0.071, space * 0.65), (0.109, space * 0.35)):
        offset = int(delay * RATE)
        signal[offset:] += dry[:-offset] * gain
    signal *= np.clip(timeline(len(signal) / RATE) / 0.003, 0, 1)
    signal[-1323:] *= np.linspace(1, 0, 1323) ** 2
    signal = np.tanh(signal * 0.9)
    pcm = (signal * (peak / np.max(np.abs(signal)))).astype("<f4")
    sf.write(OUT / (name + ".ogg"), pcm, RATE, format="OGG", subtype="VORBIS", compression_level=0.72)


def generate():
    OUT.mkdir(parents=True, exist_ok=True)
    # Glass latch with a tight snap. The four gates pitch this same motif down.
    t = timeline(1.0)
    latch = modes(t, 515, [1, 1.504, 2.71, 4.12], 0.22)
    print_cue("lock", latch + 0.50 * air(t, 900, 4200, 1) * envelope(t, 0.001, 0.014), 0.69)

    # A compressed inhale folds into a deep split and a long glass after-ring.
    t = timeline(1.9)
    split = np.maximum(t - 0.105, 0)
    inhale = np.exp(-((t - 0.084) / 0.038) ** 2) * air(t, 450, 2700, 2)
    burst = glide(split, 164, 47, 0.13) * envelope(split, 0.004, 0.4)
    burst += air(t, 70, 1520, 3) * envelope(split, 0.004, 0.20) * 0.8
    print_cue("transform", 0.3 * inhale + burst + modes(split, 233, [1, 1.49, 2.08, 3.04], 0.52) * 0.6, 0.85, 0.16)

    t = timeline(0.96)
    pulse = glide(t, 230, 61, 0.11) * envelope(t, 0.004, 0.22)
    print_cue("pulse", pulse + 0.55 * modes(t, 153, [1, 2.08, 3.68], 0.19)
              + 0.26 * air(t, 140, 2100, 4) * envelope(t, 0.025, 0.13), 0.80)

    t = timeline(0.42)
    print_cue("curse", modes(t, 655, [1, 1.077, 1.63, 2.94], 0.11, 0.016)
              + 0.18 * air(t, 1550, 3500, 5) * envelope(t, 0.014, 0.05), 0.57)

    t = timeline(0.59)
    launch = glide(t, 760, 162, 0.10) * envelope(t, 0.006, 0.105)
    print_cue("launch", launch + 0.58 * air(t, 350, 3250, 6) * envelope(t, 0.01, 0.075), 0.73)

    t = timeline(0.83)
    impact = air(t, 120, 2200, 7) * envelope(t, 0.002, 0.105)
    print_cue("burst", impact + 0.72 * glide(t, 147, 58, 0.08) * envelope(t, 0.003, 0.18)
              + 0.26 * modes(t, 725, [1, 1.34, 2.14], 0.14), 0.79)

    t = timeline(0.38)
    print_cue("contact", air(t, 600, 3200, 8) * envelope(t, 0.002, 0.041)
              + glide(t, 225, 80, 0.045) * envelope(t, 0.002, 0.08), 0.67)

    t = timeline(1.24)
    swell = np.sin(np.pi * t / 1.24) ** 2
    print_cue("hover", swell * (0.42 * air(t, 190, 1350, 9) + 0.34 * glide(t, 183, 142, 0.6)
              + 0.12 * np.sin(TAU * 224 * t)), 0.41, 0.035)

    t = timeline(0.62)
    rush = air(t, 160, 2450, 10) * np.exp(-((t - 0.18) / 0.12) ** 2)
    print_cue("rush", rush + 0.48 * glide(t, 325, 103, 0.16) * envelope(t, 0.04, 0.16), 0.62)

    t = timeline(1.08)
    strain = modes(t, 289, [1, 1.045, 1.52, 2.39], 0.32)
    print_cue("frenzy", strain * (0.75 + 0.25 * np.cos(TAU * (9*t+7*t*t)))
              + 0.35 * air(t, 400, 3600, 11) * envelope(t, 0.02, 0.25), 0.75)


if __name__ == "__main__":
    generate()
