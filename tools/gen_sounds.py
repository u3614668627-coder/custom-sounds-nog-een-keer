import numpy as np, wave, os
OUT = "src/client/resources/assets/soundswap/defaults"
rng = np.random.default_rng(7)

def save(path, data, sr):
    data = np.clip(data, -1, 1)
    pcm = (data * 32767).astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr); w.writeframes(pcm.tobytes())

def norm(x, peak=0.85):
    return x / max(1e-9, np.max(np.abs(x))) * peak

def fade(x, sr, ms=8):
    n = int(sr * ms / 1000)
    x[:n] *= np.linspace(0, 1, n); x[-n:] *= np.linspace(1, 0, n)
    return x

def tone(f, t, decay, attack=0.003, harm=(1.0,)):
    env = np.exp(-t * decay) * np.minimum(1, t / attack)
    out = np.zeros_like(t)
    for i, a in enumerate(harm, start=1):
        out += a * np.sin(2 * np.pi * f * i * t)
    return out * env

sr = 44100

# shield_crack: ruis + metaalachtige ring + dreun
t = np.arange(int(sr * 0.8)) / sr
noise = rng.standard_normal(len(t)); noise = np.diff(noise, prepend=0) * np.exp(-t * 38)
ring = sum(a * np.sin(2 * np.pi * f * t) for f, a in [(310, .3), (466, .25), (731, .18), (1190, .1)]) * np.exp(-t * 9)
thud = np.sin(2 * np.pi * (50 + 60 * np.exp(-t * 25)) * t) * np.exp(-t * 16)
save(f"{OUT}/sounds/shield_crack.wav", fade(norm(0.5 * noise + ring + 0.9 * thud), sr), sr)

# totem_pop: stijgende sprankelende arpeggio
t = np.arange(int(sr * 1.4)) / sr
y = np.zeros_like(t)
for i, f in enumerate([523.25, 659.25, 783.99, 1046.5, 1318.5]):
    s = int(sr * 0.07 * i); tt = t[:len(t) - s]
    y[s:] += tone(f, tt, 4.0, harm=(1, .4, .15))
y += 0.25 * tone(1568, t, 3.0) * (0.6 + 0.4 * np.sin(2 * np.pi * 14 * t))
sparkle = rng.standard_normal(len(t)); sparkle = np.diff(sparkle, prepend=0) * np.exp(-t * 6) * 0.05
save(f"{OUT}/sounds/totem_pop.wav", fade(norm(y + sparkle), sr), sr)

# kill_ding: korte 'hit marker' ding
t = np.arange(int(sr * 0.55)) / sr
y = tone(1318.5, t, 11, harm=(1, .3))
s = int(sr * 0.09); y[s:] += 0.9 * tone(1760, t[:len(t) - s], 10, harm=(1, .3))
save(f"{OUT}/sounds/kill_ding.wav", fade(norm(y), sr), sr)

# died_sad: dalende drie noten
t = np.arange(int(sr * 1.7)) / sr
y = np.zeros_like(t)
for i, f in enumerate([440.0, 349.23, 293.66]):
    s = int(sr * 0.4 * i); tt = t[:len(t) - s]
    vib = 1 + 0.004 * np.sin(2 * np.pi * 5.5 * tt)
    y[s:] += tone(f, tt, 2.6, attack=0.01, harm=(1, .35, .1)) * vib
y += 0.2 * tone(110, t, 1.2)
save(f"{OUT}/sounds/died_sad.wav", fade(norm(y, .8), sr), sr)

# demo_ambient: rustige akkoorden (Am - F - C - G), mono 22050 Hz
sr2 = 22050; dur = 6.0
chords = [[220.0, 261.63, 329.63], [174.61, 220.0, 261.63], [261.63, 329.63, 392.0], [196.0, 246.94, 293.66]]
total = np.zeros(int(sr2 * dur * len(chords)))
for ci, ch in enumerate(chords):
    t = np.arange(int(sr2 * (dur + 1.5))) / sr2
    env = np.minimum(1, t / 1.5) * np.minimum(1, (t[-1] - t) / 1.5)
    pad = np.zeros_like(t)
    for f in ch + [ch[0] / 2]:
        for det in (-0.4, 0.0, 0.4):
            pad += np.sin(2 * np.pi * (f + det) * t) + 0.25 * np.sin(2 * np.pi * 2 * (f + det) * t)
    pad *= env * (0.85 + 0.15 * np.sin(2 * np.pi * 0.2 * t))
    s = int(sr2 * dur * ci); e = min(len(total), s + len(pad))
    total[s:e] += pad[:e - s] * 0.05
    for k in range(12):  # zachte pluk-noten
        n = ch[k % 3] * 2
        tt = np.arange(int(sr2 * 1.2)) / sr2
        p = tone(n, tt, 4.0, attack=0.01) * 0.12
        ps = s + int(sr2 * 0.5 * k)
        pe = min(len(total), ps + len(p))
        if ps < len(total): total[ps:pe] += p[:pe - ps]
save(f"{OUT}/music/demo_ambient.wav", fade(norm(total, .5), sr2, 40), sr2)

# hit_tick: heel kort tikje voor elke hit die je landt
t = np.arange(int(sr * 0.14)) / sr
click = rng.standard_normal(len(t)); click = np.diff(click, prepend=0) * np.exp(-t * 220)
y = 0.6 * click + tone(950, t, 38, attack=0.0005)
save(f"{OUT}/sounds/hit_tick.wav", fade(norm(y, .8), sr, 3), sr)

# crystal_hit: glazig tingel-geluid
t = np.arange(int(sr * 0.55)) / sr
y = sum(a * np.sin(2 * np.pi * f * t) for f, a in [(2350, .5), (3120, .35), (4180, .22), (5400, .12)]) * np.exp(-t * 11)
glass = rng.standard_normal(len(t)); glass = np.diff(glass, prepend=0) * np.exp(-t * 70) * 0.35
save(f"{OUT}/sounds/crystal_hit.wav", fade(norm(y + glass, .8), sr, 4), sr)

for r, _, fs in os.walk(OUT):
    for f in fs: print(os.path.join(r, f), os.path.getsize(os.path.join(r, f)) // 1024, "KB")
