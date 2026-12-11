"""Mix the Ouroboros encounter from the bundled CC0 source takes."""
from pathlib import Path

import numpy as np
import soundfile as sf

HERE = Path(__file__).resolve().parent
DEST = HERE.parents[1] / "versions/1.20.1/src/main/resources/assets/pinkkicore/sounds/zone"
RATE = 48000


def take(name, speed=1, low=50, high=11000, reverse=False):
    samples, rate = sf.read(HERE / "sound-sources" / (name + ".ogg"), always_2d=True)
    wave = samples.mean(axis=1)
    active = np.flatnonzero(np.abs(wave) > np.max(np.abs(wave)) * 0.012)
    wave = wave[max(0, active[0] - rate // 100):active[-1] + rate // 40]
    if reverse:
        wave = wave[::-1]
    # Pad before equalizing so the transient and tail do not wrap around.
    wave = np.interp(np.arange(0, len(wave), rate * speed / RATE), np.arange(len(wave)), wave)
    pad = RATE // 30
    padded = np.pad(wave, (pad, pad))
    freq = np.fft.rfftfreq(len(padded), 1 / RATE)
    eq = (1 - np.exp(-(freq / low)**2)) / (1 + (freq / high)**6)
    wave = np.fft.irfft(np.fft.rfft(padded) * eq, n=len(padded))[pad:-pad]
    wave /= max(0.001, np.max(np.abs(wave)))
    wave[:96] *= np.linspace(0, 1, 96)
    wave[-480:] *= np.linspace(1, 0, 480)
    return wave


class Cue:
    def __init__(self, seconds):
        self.dry = np.zeros(round(RATE * seconds))

    def layer(self, at, name, gain, speed=1, **tone):
        wave = take(name, speed, **tone)
        start = round(at * RATE)
        count = min(len(wave), len(self.dry) - start)
        self.dry[start:start + count] += gain * wave[:count]

    def finish(self, name, reflections, peak_db):
        mix = self.dry.copy()
        for delay, gain in reflections:
            offset = round(delay * RATE)
            mix[offset:] += self.dry[:-offset] * gain
        # Leave headroom for overlapping combat cues and for Vorbis overshoot.
        mix = np.tanh(1.25 * mix)
        mix *= 10 ** (peak_db / 20) / max(np.abs(mix))
        fade = min(RATE // 8, len(mix))
        mix[-fade:] *= np.linspace(1, 0, fade)
        end = np.flatnonzero(np.abs(mix) > 0.0003)[-1]
        sf.write(DEST / (name + ".ogg"), mix[:end + 240], RATE, subtype="VORBIS",
                 compression_level=0.8)


CLOSE = [(0.017, 0.12), (0.039, -0.07)]
OPEN = [(0.037, 0.16), (0.083, 0.10), (0.157, -0.06), (0.253, 0.035)]


def build():
    DEST.mkdir(parents=True, exist_ok=True)
    coil = Cue(1.22)
    coil.layer(0, "clothBelt", .44, .88)
    coil.layer(.11, "creak2", .52, .83, high=3800)
    coil.layer(.33, "breath", .66, .78, low=290)
    coil.layer(.81, "drawKnife3", .34, .96)
    coil.finish("coil", CLOSE, -5)

    lunge = Cue(.78)
    lunge.layer(0, "knifeSlice2", .8, 1.12, low=160)
    lunge.layer(.025, "grunt_02", .42, .73, high=1700)
    lunge.layer(.08, "cloth1", .38, .90)
    lunge.finish("lunge", CLOSE, -4)

    shift = Cue(2.94)
    shift.layer(0, "rock_breaking_02", .66, .61, high=3600)
    shift.layer(.22, "creak1", .46, .61)
    shift.layer(.40, "glass_falling_02", .32, .76, low=900)
    shift.layer(.50, "monster_04", .65, .78, high=2800)
    shift.layer(1.22, "metal_hit_04", .35, .63, reverse=True)
    shift.layer(1.70, "rock_hit_01", .80, .58)
    shift.layer(1.77, "glass_breaking_04", .46, .85)
    shift.layer(2.02, "rock_falling_03", .26, .81)
    shift.finish("shift", OPEN, -2.8)

    shatter = Cue(2.38)
    shatter.layer(0, "rock_hit_01", .99, .44, high=1800)
    shatter.layer(.007, "glass_breaking_02", .90, .90)
    shatter.layer(.07, "rock_breaking_02", .68, .66)
    shatter.layer(.21, "rock_falling_03", .46, .83)
    shatter.layer(.38, "metal_hit_04", .22, 1.06, low=650)
    shatter.layer(.69, "glass_falling_02", .38, 1.12)
    shatter.finish("shatter", OPEN, -2.3)

    whirl = Cue(1.12)
    for time, speed, gain in [(0, .68, .40), (.34, .86, .46), (.58, 1.01, .50),
                              (.76, 1.19, .53), (.90, 1.39, .55)]:
        whirl.layer(time, "drawKnife3", gain, speed, low=360)
    whirl.finish("whirl", CLOSE, -5)

    cast = Cue(1.1)
    cast.layer(0, "metal_hit_04", .70, .76)
    cast.layer(.018, "knifeSlice2", .64, .71)
    cast.layer(.054, "glass_breaking_04", .42, 1.21, low=1100)
    cast.layer(.07, "rock_hit_01", .55, .72, high=1500)
    cast.finish("cast", OPEN, -3.5)

    mend = Cue(1.55)
    mend.layer(0, "glass_falling_02", .47, .76, reverse=True)
    mend.layer(.22, "breath", .34, .73, reverse=True)
    mend.layer(.72, "metal_hit_04", .55, 1.21, low=500, high=5500)
    mend.finish("mend", OPEN, -7)

    howl = Cue(2.60)
    howl.layer(0, "roar_02", .85, .72, high=4200)
    howl.layer(.022, "monster_04", .74, .62, high=2200)
    howl.layer(.15, "howl", .43, .78, low=590)
    howl.layer(.91, "roar_02", .33, .57, high=2300)
    howl.layer(1.62, "breath", .26, .78, low=330)
    howl.finish("howl", OPEN, -3)

    bolt = Cue(.58)
    bolt.layer(0, "metalLatch", .72, 1.20)
    bolt.layer(.018, "knifeSlice2", .61, 1.50)
    bolt.layer(.033, "rock_hit_01", .38, .87, high=1100)
    bolt.finish("bolt", CLOSE, -5)

    impact = Cue(.82)
    impact.layer(0, "rock_breaking_02", .78, .89)
    impact.layer(.009, "glass_breaking_04", .56, 1.38, low=450)
    impact.layer(.023, "rock_hit_01", .60, .61, high=1600)
    impact.finish("impact", CLOSE, -4.5)


if __name__ == "__main__":
    build()
