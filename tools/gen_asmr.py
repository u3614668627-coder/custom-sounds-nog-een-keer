"""Creates the 'Mommy ASMR' pack: 10 soft, whispered English clips (sweet and encouraging).
The voice is synthetic (espeak-ng, whisper variant), so it sounds like a computer voice, not like a real ASMR artist.
You can add your own recordings as mommy_asmr_11.ogg, mommy_asmr_12.ogg, etc. They join the pack automatically.
Needs: espeak-ng, and Python with numpy/scipy/soundfile.  Usage:  python3 tools/gen_asmr.py"""
import os, subprocess, sys, tempfile
import numpy as np
import soundfile as sf
from scipy import signal
sys.path.insert(0, os.path.dirname(__file__))
import synth

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "client", "resources", "assets", "soundswap", "defaults", "sounds")
LINES = [
    "Good job, sweetheart.",
    "I'm so proud of you.",
    "It's okay. Everything will be fine.",
    "Shh... don't be scared.",
    "You're doing amazing.",
    "Nice work, honey.",
    "Oops, be careful, sweetie.",
    "That was very clever of you.",
    "Just breathe in and out, nice and slow.",
    "Sleep well, my little hero.",
]
SR = 32000


def speak(text):
    with tempfile.TemporaryDirectory() as d:
        wav = os.path.join(d, "t.wav")
        subprocess.run(["espeak-ng", "-v", "en-us+whisperf", "-s", "100", "-p", "68", "-g", "9", "-a", "90", "-w", wav, text], check=True)
        x, sr = sf.read(wav)
    return signal.resample_poly(x, SR, sr)


def process(x):
    x = synth.hp(x, 140); x = synth.lp(x, 8500)
    # trim silence at the start and end
    env = np.abs(x); idx = np.where(env > 0.02 * env.max())[0]
    x = x[max(0, idx[0] - int(.03 * SR)): idx[-1] + int(.15 * SR)]
    # soft breath at the start
    breath = synth.lp(synth.hp(np.random.default_rng(1).standard_normal(int(.18 * SR)), 900), 5000)
    breath *= np.hanning(len(breath)) * 0.05 * np.max(np.abs(x))
    x = np.concatenate([breath, x])
    # small room + soft finish
    x = np.concatenate([x, np.zeros(int(.8 * SR))])
    return synth.reverb(x, .55, .14, 5000)


if __name__ == "__main__":
    for i, line in enumerate(LINES, start=1):
        x = process(speak(line))
        path = os.path.join(OUT, f"mommy_asmr_{i:02d}.ogg")
        d, r = synth.finish(x, path, peak=.75, fade=.2, tail_thresh=.003, target_rms_db=-22)
        print(f"mommy_asmr_{i:02d}  {d:4.1f}s  rms {r:6.1f} dBFS  | {line}")
