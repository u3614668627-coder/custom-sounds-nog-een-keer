"""Small synthesizer toolbox (numpy/scipy) for the bundled music and sounds of Sound Swap."""
import numpy as np
from scipy import signal
import soundfile as sf

SR = 32000
rng = np.random.default_rng(42)


def midi(n):
    return 440.0 * 2 ** ((np.asarray(n, float) - 69) / 12)


def N(sec):
    return int(round(sec * SR))


def noise(n):
    return rng.standard_normal(n)


def dec(n, rate):
    return np.exp(-np.arange(n) / SR * rate)


def adsr(n, a=0.01, d=0.1, s=0.7, r=0.1):
    na = min(n, N(a)); nd = min(n - na, N(d)); nr = min(n - na - nd, N(r)); ns = n - na - nd - nr
    return np.concatenate([np.linspace(0, 1, na, endpoint=False), np.linspace(1, s, nd, endpoint=False),
                           np.full(ns, s), np.linspace(s, 0, nr)])


def fade_out(x, sec=0.02):
    n = min(len(x), N(sec))
    if n > 0:
        x = x.copy(); x[-n:] *= np.linspace(1, 0, n)
    return x


def _sos(kind, fc, order=2):
    nyq = SR / 2
    if kind == "bp":
        lo, hi = fc
        return signal.butter(order, [max(20, lo) / nyq, min(hi, nyq * 0.95) / nyq], "band", output="sos")
    return signal.butter(order, min(max(fc, 20), nyq * 0.95) / nyq, kind, output="sos")


def lp(x, fc, order=2): return signal.sosfilt(_sos("low", fc, order), x)
def hp(x, fc, order=2): return signal.sosfilt(_sos("high", fc, order), x)
def bp(x, lo, hi, order=2): return signal.sosfilt(_sos("bp", (lo, hi), order), x)


def osc(f, n, kind="saw", duty=0.5):
    f = np.broadcast_to(np.asarray(f, float), (n,))
    ph = 2 * np.pi * np.cumsum(f) / SR
    if kind == "sine": return np.sin(ph)
    if kind == "saw": return signal.sawtooth(ph)
    if kind == "tri": return signal.sawtooth(ph, 0.5)
    if kind == "square": return signal.square(ph, duty)
    raise ValueError(kind)


class Buf:
    def __init__(self, sec, tail=2.5):
        self.x = np.zeros(N(sec + tail))

    def add(self, sig, t, g=1.0):
        i = N(t); e = min(len(self.x), i + len(sig))
        if 0 <= i < len(self.x) and e > i:
            self.x[i:e] += g * sig[: e - i]


# ---------- effects ----------
def reverb(x, rt=1.5, mix=0.2, damp=6000):
    n = N(rt)
    ir = noise(n) * np.exp(-6.9 * np.arange(n) / SR / rt)
    ir = lp(ir, damp)
    ir /= np.sqrt(np.sum(ir ** 2)) + 1e-9
    wet = signal.fftconvolve(x, ir)[: len(x)]
    wet *= np.sqrt(np.mean(x ** 2) + 1e-12) / (np.sqrt(np.mean(wet ** 2)) + 1e-12)
    return (1 - mix) * x + mix * wet


def echo(x, delay, fb=0.35, mix=0.3, reps=5):
    out = x.copy(); d = N(delay)
    for k in range(1, reps + 1):
        sh = np.zeros_like(x); sh[k * d:] = x[: len(x) - k * d] if k * d < len(x) else 0
        out += mix * (fb ** (k - 1)) * lp(sh, 4500)
    return out


def sidechain(length, times, depth=0.7, rel=0.16):
    env = np.ones(length)
    for t in times:
        i = N(t); m = min(length - i, N(0.6))
        if m > 0:
            env[i:i + m] *= 1 - depth * np.exp(-np.arange(m) / SR / rel)
    return env


# ---------- drums ----------
def kick(dur=0.4, f0=150, f1=48, decay=9, click=0.25):
    n = N(dur); t = np.arange(n) / SR
    f = f1 + (f0 - f1) * np.exp(-t * 35)
    return np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * decay) + hp(noise(n), 1500) * np.exp(-t * 300) * click


def snare(dur=0.3, tone=190, body=0.6, bright=1.0, decay=20):
    n = N(dur); t = np.arange(n) / SR
    return bp(noise(n), 1500, 9000) * np.exp(-t * decay) * bright + np.sin(2 * np.pi * tone * t) * np.exp(-t * 28) * body


def hat(open_=False, tone=7500):
    n = N(0.3 if open_ else 0.07); t = np.arange(n) / SR
    return hp(noise(n), tone) * np.exp(-t * (14 if open_ else 70))


def clap():
    n = N(0.3); t = np.arange(n) / SR
    env = np.zeros(n)
    for d in (0, .011, .023):
        env += np.where(t >= d, np.exp(-np.maximum(t - d, 0) * 90), 0)
    env += np.where(t >= .035, np.exp(-np.maximum(t - .035, 0) * 25) * .6, 0)
    return bp(noise(n), 900, 6500) * env


def rim():
    n = N(0.08); t = np.arange(n) / SR
    return (np.sin(2 * np.pi * 1700 * t) + 0.6 * np.sin(2 * np.pi * 480 * t)) * np.exp(-t * 90) + hp(noise(n), 3000) * np.exp(-t * 120) * .3


def ride(dur=0.6):
    n = N(dur); t = np.arange(n) / SR
    x = sum(np.sin(2 * np.pi * f * t + i) for i, f in enumerate([2900, 3700, 4900, 5600, 7100])) * 0.15
    return (x + hp(noise(n), 6000) * 0.5) * np.exp(-t * 7)


def timpani(f=70, dur=1.6):
    n = N(dur); t = np.arange(n) / SR
    fr = f * (1 + 0.4 * np.exp(-t * 20))
    return np.sin(2 * np.pi * np.cumsum(fr) / SR) * np.exp(-t * 3.2) + lp(noise(n), 400) * np.exp(-t * 30) * 0.4


def cymbal_swell(dur=2.0):
    n = N(dur); t = np.arange(n) / SR
    return hp(noise(n), 4000) * (t / dur) ** 2 * 0.5


# ---------- instruments ----------
def sub(f, dur, harm=0.25):
    n = N(dur); ph = 2 * np.pi * f * np.arange(n) / SR
    return (np.sin(ph) + harm * np.sin(2 * ph)) * adsr(n, .01, .15, .6, .08)


def sub808(f, dur, drive=2.0):
    n = N(dur); t = np.arange(n) / SR
    fr = f * (1 + 0.8 * np.exp(-t * 60))
    s = np.tanh(np.sin(2 * np.pi * np.cumsum(fr) / SR) * drive)
    return fade_out(s * np.minimum(1, t / 0.003) * np.exp(-t * 2.2), 0.03)


def rhodes(f, dur):
    n = N(dur); t = np.arange(n) / SR
    s = (np.sin(2 * np.pi * f * t) + .45 * np.sin(2 * np.pi * 2 * f * t) * np.exp(-t * 5)
         + .12 * np.sin(2 * np.pi * 3 * f * t) * np.exp(-t * 9) + .08 * np.sin(2 * np.pi * 7 * f * t) * np.exp(-t * 40))
    return fade_out(s * np.minimum(1, t / 0.004) * np.exp(-t * 1.8), 0.05)


def piano(f, dur):
    n = N(dur); t = np.arange(n) / SR
    base = 1.2 + f / 500
    s = sum(a * np.sin(2 * np.pi * k * f * (1 + 0.0004 * k * k) * t) * np.exp(-t * (base + 0.9 * k))
            for k, a in enumerate([1, .55, .4, .25, .15, .1], start=1))
    s = s + lp(noise(n), 3000) * np.exp(-t * 90) * 0.12
    return fade_out(s * np.minimum(1, t / 0.003), 0.04)


def pad(f, dur, a=0.4, r=0.5, bright=2500, voices=3, detune=0.006):
    n = N(dur)
    ds = np.linspace(-detune, detune, voices)
    x = sum(osc(f * (1 + d), n, "saw") for d in ds) / voices
    return lp(x, bright) * adsr(n, a, 0.3, 0.8, r)


def pluck(f, dur, kind="saw", cut=3000, decay=8):
    n = N(dur)
    return lp(osc(f, n, kind), cut) * dec(n, decay) * np.minimum(1, np.arange(n) / SR / 0.003)


def stab(notes, dur, kind="saw", cut=3000, decay=9):
    n = N(dur)
    x = sum(osc(midi(m), n, kind) for m in notes) / len(notes)
    return lp(x, cut) * dec(n, decay) * np.minimum(1, np.arange(n) / SR / 0.003)


def bell(f, dur):
    n = N(dur); t = np.arange(n) / SR
    parts = [(1, 1, 2.2), (2.76, .6, 3.5), (5.4, .4, 5), (8.93, .25, 7), (11.34, .15, 9)]
    s = sum(g * np.sin(2 * np.pi * f * m * t) * np.exp(-t * d) for m, g, d in parts)
    return fade_out(s * np.minimum(1, t / 0.002), 0.05)


def reese(f, dur):
    n = N(dur)
    x = osc(f * 0.994, n, "saw") + osc(f * 1.006, n, "saw") + 1.2 * osc(f / 2, n, "sine")
    return lp(x, 650, 3) * adsr(n, .01, .1, .9, .05)


def brass(f, dur, cut=1800):
    n = N(dur)
    x = osc(f, n, "saw") + osc(f * 1.003, n, "saw")
    return lp(x, cut) * adsr(n, dur * 0.35, dur * 0.2, 0.8, dur * 0.25)


def strings(f, dur, a=0.7, r=0.9):
    return pad(f, dur, a, r, 3200, voices=3, detune=0.008)


def pulse_lead(f, dur, duty=0.25, decay=2.0):
    n = N(dur)
    return osc(f, n, "square", duty) * np.minimum(1, np.arange(n) / SR / 0.002) * dec(n, decay)


def crackle(sec, density=25, level=0.05):
    n = N(sec); out = np.zeros(n)
    for _ in range(int(sec * density)):
        i = rng.integers(0, max(1, n - 200)); out[i:i + 150] += rng.uniform(.3, 1) * level * np.exp(-np.arange(150) / 25) * rng.choice([-1, 1])
    return out + lp(noise(n), 6000) * 0.004


# ---------- finishing ----------
def finish(x, path, peak=0.8, fade=0.35, tail_thresh=0.004, target_rms_db=None):
    x = hp(x, 25, 1)
    x = np.tanh(1.15 * x / (np.max(np.abs(x)) + 1e-9))
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    if target_rms_db is not None:  # make all tracks equally loud
        x = x * 10 ** (target_rms_db / 20) / (np.sqrt(np.mean(x ** 2)) + 1e-9)
        a = np.abs(x); x = np.where(a > .55, np.sign(x) * (.55 + .27 * np.tanh((a - .55) / .27)), x)  # soft limiting, leaves headroom for OGG overshoot
        x = x * min(1.0, .70 / (np.max(np.abs(x)) + 1e-9))
    env = np.abs(x)
    idx = np.where(signal.sosfilt(_sos("low", 20, 1), env) > tail_thresh)[0]
    if len(idx): x = x[: min(len(x), idx[-1] + N(0.3))]
    x[: N(0.004)] *= np.linspace(0, 1, N(0.004))
    x = fade_out(x, fade)
    sf.write(path, x.astype(np.float32), SR, format="OGG", subtype="VORBIS")
    rms = 20 * np.log10(np.sqrt(np.mean(x ** 2)) + 1e-9)
    return len(x) / SR, rms
