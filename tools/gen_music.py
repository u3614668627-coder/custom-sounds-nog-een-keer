"""Creates the 10 bundled soundtracks (10 genres) and 10 matching event sounds (stingers).
Everything is synthesized from scratch with numpy, so it is free of copyright.  Usage:  python3 tools/gen_music.py"""
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
from synth import *  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "client", "resources", "assets", "soundswap", "defaults")
MUSIC = os.path.join(ROOT, "music"); SOUNDS = os.path.join(ROOT, "sounds")
LEVELS = {}


def stems(**kw):
    LEVELS.update({k: round(float(20 * np.log10(np.sqrt(np.mean(v ** 2)) + 1e-9)), 1) for k, v in kw.items()})


# ======================= 1. LO-FI =======================
def lofi():
    beat = 60 / 78; bar = 4 * beat; bars = 8; total = bars * bar
    chords = [[53, 57, 60, 64], [52, 55, 59, 62], [50, 53, 57, 60], [48, 52, 55, 59]]; roots = [41, 40, 38, 36]
    keys, bass, drums, mel = (Buf(total) for _ in range(4)); scale = [65, 67, 69, 72, 74, 77, 79]
    for b in range(bars):
        t0 = b * bar; c = chords[b % 4]
        for m in c:
            keys.add(rhodes(midi(m), beat * 3.6), t0 + rng.uniform(0, .015), .3)
            keys.add(rhodes(midi(m), beat * 1.2), t0 + beat * 2.5 + rng.uniform(0, .015), .2)
        bass.add(sub(midi(roots[b % 4]), beat * 1.6), t0, .9); bass.add(sub(midi(roots[b % 4]), beat * .9), t0 + beat * 2.5, .7)
        for kb in (0, 1.75, 2.5): drums.add(kick(.35, 120, 50, 10), t0 + beat * kb, .8 if kb == 0 else .5)
        for sb in (1, 3):
            drums.add(clap(), t0 + beat * sb + .01, .3); drums.add(snare(.2, 180, .4, .6), t0 + beat * sb + .01, .22)
        for k in range(8): drums.add(hat(), t0 + beat * (k * .5 + (.09 if k % 2 else 0)), rng.uniform(.12, .3))
        if b >= 4:
            for p in sorted(rng.choice([0, .75, 1.5, 2.5, 3.25], 3, replace=False)):
                mel.add(rhodes(midi(int(rng.choice(scale))), beat * 1.1), t0 + beat * p, .22)
    stems(keys=keys.x, bass=bass.x, drums=drums.x, mel=mel.x)
    mix = lp(keys.x + bass.x * .4 + drums.x * 1.4 + mel.x * 1.3, 5200)
    mix = reverb(mix, 1.4, .18)
    return mix + crackle(len(mix) / SR, 22, .03)


# ======================= 2. SYNTHWAVE =======================
def synthwave():
    beat = .6; bar = 2.4; bars = 12; total = bars * bar; step = beat / 4
    prog = [[57, 60, 64], [53, 57, 60], [60, 64, 67], [55, 59, 62]]; roots = [45, 41, 48, 43]
    padb, bass, arp, lead, dr, sn = (Buf(total) for _ in range(6))
    for b in range(bars):
        t0 = b * bar; c = prog[b % 4]
        for m in c: padb.add(pad(midi(m), bar * 1.05, .3, .6, 1800), t0, .3)
        for k in range(8): bass.add(pluck(midi(roots[b % 4]), beat * .5 * .9, "saw", 900, 12), t0 + k * beat / 2, .55)
        for k in range(16): arp.add(pluck(midi(c[[0, 1, 2, 1][k % 4]] + 12), step * .9, "saw", 3500, 9), t0 + k * step, .2)
        if b >= 4:
            for p, off, ln in [(0, 24, 1.5), (1.5, 24 + [0, 4, 4, 2][b % 4], .5), (2, 24 + [7, 7, 7, 5][b % 4], 2)]:
                n = N(beat * ln); f = midi(c[0] + off if off == 24 else c[0] + off)
                x = lp(osc(f * (1 + .004 * np.sin(2 * np.pi * 5.5 * np.arange(n) / SR)), n, "saw") + .5 * osc(f, n, "square"), 3200)
                lead.add(x * adsr(n, .02, .1, .7, .15), t0 + p * beat, .25)
        for k in range(4): dr.add(kick(.4, 140, 50, 8), t0 + k * beat, .8)
        for k in (1, 3): sn.add(snare(.35, 200, .5, 1.0, 16), t0 + k * beat, .6)
        for k in range(8): dr.add(hat(k % 2 == 1), t0 + k * beat / 2, .16 if k % 2 == 0 else .22)
    sn.x = reverb(sn.x, .9, .45)
    stems(pad=padb.x, bass=bass.x, arp=arp.x, lead=lead.x, drums=dr.x, snare=sn.x)
    syn = echo(arp.x * 1.6 + lead.x * 1.6, beat * .75, .4, .35)
    return reverb(padb.x * 1.2 + bass.x * 1.6 + syn + dr.x * .6 + sn.x * .6, 1.6, .18)


# ======================= 3. CHIPTUNE =======================
def chiptune():
    beat = 60 / 140; bar = 4 * beat; bars = 16; total = bars * bar; step = beat / 4
    prog = [[60, 63, 67], [56, 60, 63], [58, 62, 65], [55, 59, 62]]; roots = [48, 44, 46, 43]
    lead, bass, dr, mel = (Buf(total) for _ in range(4)); pent = [72, 75, 77, 79, 82, 84]
    for b in range(bars):
        t0 = b * bar; c = prog[b % 4]
        for k in range(16): lead.add(pulse_lead(midi(c[[0, 1, 2, 1][k % 4]] + 12), step * .9, .25, 14), t0 + k * step, .22)
        for k in range(8):
            bass.add(pluck(midi(roots[b % 4] + (12 if k % 2 else 0)), beat * .5 * .9, "tri", 6000, 6), t0 + k * beat / 2, .6)
        for k in (0, 2): dr.add(kick(.15, 110, 40, 25), t0 + k * beat, .9)
        for k in (1, 3): dr.add(hp(noise(N(.12)), 2000) * dec(N(.12), 38), t0 + k * beat, .5)
        for k in range(16): dr.add(hp(noise(N(.03)), 6000) * dec(N(.03), 120), t0 + k * step, .15)
        if b >= 8:
            for k in range(8):
                if rng.random() < .8: mel.add(pulse_lead(midi(int(rng.choice(pent))), beat * .5, .5, 5), t0 + k * beat / 2, .2)
    stems(lead=lead.x, bass=bass.x, drums=dr.x, mel=mel.x)
    mix = lead.x * 1.4 + bass.x * .9 + dr.x * 1.1 + mel.x * 1.4
    m = np.max(np.abs(mix)); return np.round(mix / m * 20) / 20 * m  # retro 'bitcrush'


# ======================= 4. AMBIENT =======================
def ambient():
    bar = 4.0; bars = 8; total = bars * bar
    prog = [[57, 60, 64, 67, 71], [53, 57, 60, 64, 67], [48, 55, 59, 62, 64], [55, 59, 62, 66, 69]]
    padb, bells, wind = Buf(total), Buf(total), Buf(total)
    for b in range(bars):
        for m in prog[b % 4]: padb.add(pad(midi(m), bar + 2.5, 1.6, 2.0, 1500), b * bar, .2)
    padb.add(pad(midi(33), total, 3, 3, 300), 0, .35)
    for _ in range(14): bells.add(bell(midi(int(rng.choice([81, 84, 86, 88, 91, 93]))), 4), rng.uniform(2, total - 3), .1)
    t = np.arange(len(wind.x)) / SR
    wind.x = bp(noise(len(t)), 300, 1200) * (.5 + .5 * np.sin(2 * np.pi * t / 9)) * .05
    stems(pad=padb.x, bells=bells.x, wind=wind.x)
    return reverb(padb.x + bells.x * 3 + wind.x * 2, 3.5, .4)


# ======================= 5. TRAP =======================
def trap():
    beat = 60 / 140; bar = 4 * beat; bars = 16; total = bars * bar
    roots = [36, 32, 39, 34]; ct = [[60, 63, 67], [56, 60, 63], [63, 67, 70], [58, 62, 65]]
    b808, dr, bl, pd = (Buf(total) for _ in range(4))
    for b in range(bars):
        t0 = b * bar; r = roots[b % 4]
        b808.add(sub808(midi(r), beat * 1.6), t0, .9); b808.add(sub808(midi(r), beat * .4), t0 + beat * 2.5, .7); b808.add(sub808(midi(r + 12 if b % 2 else r), beat * .5), t0 + beat * 3.25, .6)
        dr.add(kick(.25, 160, 55, 14), t0, .8); dr.add(kick(.25, 160, 55, 14), t0 + beat * 2.5, .6)
        dr.add(snare(.3, 200, .5, 1.2, 18), t0 + beat * 2, .8); dr.add(clap(), t0 + beat * 2, .6)
        for k in range(8): dr.add(hat(), t0 + k * beat / 2, rng.uniform(.18, .32))
        dr.add(hat(True), t0 + beat * 3.5, .25)
        if b % 4 == 3:
            for k in range(6): dr.add(hat(), t0 + beat * (3 + k / 6), .15 + .05 * k)
        for k in range(8): bl.add(bell(midi(ct[b % 4][[0, 1, 2, 1, 0, 2, 1, 2][k]] + 24), 1.2), t0 + k * beat / 2, .16)
        pd.add(pad(midi(ct[b % 4][0]), bar * 1.02, .3, .5, 1200), t0, .15)
    stems(b808=b808.x, drums=dr.x, bells=bl.x, pad=pd.x)
    return reverb(b808.x * .7 + dr.x * 1.1 + reverb(bl.x * 1.2, 1.5, .35) + pd.x * 3, .8, .08)


# ======================= 6. HOUSE =======================
def house():
    beat = 60 / 124; bar = 4 * beat; bars = 16; total = bars * bar; step = beat / 4
    prog = [[57, 60, 64, 67], [50, 53, 57, 60], [52, 55, 59, 62], [53, 57, 60, 64]]; roots = [45, 38, 40, 41]
    st, bs, pd, dr, ld = (Buf(total) for _ in range(5)); ktimes = []
    for b in range(bars):
        t0 = b * bar; c = prog[b % 4]
        for k in range(4): dr.add(kick(.35, 150, 50, 10), t0 + k * beat, .9); ktimes.append(t0 + k * beat)
        for k in (1, 3): dr.add(clap(), t0 + k * beat, .45)
        for k in range(4): dr.add(hat(True), t0 + k * beat + beat / 2, .16)
        for k in range(16): dr.add(hat(), t0 + k * step, .07)
        for s_ in (3, 6, 11, 14): st.add(stab([m + 12 for m in c], .2, "saw", 2600, 14), t0 + s_ * step, .35)
        for k in range(4): bs.add(pluck(midi(roots[b % 4]), beat * .4, "saw", 500, 9), t0 + k * beat + beat / 2, .7)
        if b >= 4: pd.add(pad(midi(c[2] + 12), bar * 1.02, .2, .3, 1600), t0, .12)
        if b >= 8:
            for k in range(8): ld.add(pluck(midi(c[[0, 1, 2, 3, 2, 1, 2, 0][k]] + 24), beat * .4, "square", 3000, 12), t0 + k * beat / 2, .12)
    sc = sidechain(len(st.x), ktimes, .7, .16)
    stems(stab=st.x, bass=bs.x, drums=dr.x, pad=pd.x, lead=ld.x)
    return reverb((st.x * 4 + bs.x * 1.5 + pd.x * 9 + ld.x * 7) * sc + dr.x, 1.0, .12)


# ======================= 7. DRUM & BASS =======================
def dnb():
    beat = 60 / 174; bar = 4 * beat; bars = 20; total = bars * bar; step = beat / 4
    roots = [40, 36, 38, 35]; ct = [[64, 67, 71], [60, 64, 67], [62, 66, 69], [59, 62, 66]]
    bs, dr, pd, ml = (Buf(total) for _ in range(4)); pent = [76, 79, 81, 83, 86]
    for b in range(bars):
        t0 = b * bar
        bs.add(reese(midi(roots[b % 4]), bar * .98), t0, .5)
        for s_ in (0, 10): dr.add(kick(.3, 150, 50, 12), t0 + s_ * step, .9)
        for s_ in (4, 12): dr.add(snare(.25, 200, .5, 1.1, 22), t0 + s_ * step, .7)
        for s_ in (7, 15): dr.add(snare(.12, 220, .3, .8, 40), t0 + s_ * step, .22)
        for s_ in range(0, 16, 2): dr.add(hat(s_ == 14), t0 + s_ * step, .16)
        for m in ct[b % 4]: pd.add(pad(midi(m), bar, .5, .5, 2000), t0, .1)
        if b >= 8:
            for s_ in (0, 6, 12): ml.add(bell(midi(int(rng.choice(pent))), .8), t0 + s_ * step, .13)
    stems(bass=bs.x, drums=dr.x, pad=pd.x, mel=ml.x)
    return reverb(bs.x * .4 + dr.x * 1.1 + pd.x * 3.5 + ml.x * 3, 1.0, .12)


# ======================= 8. JAZZ =======================
def jazz():
    beat = 60 / 112; bar = 4 * beat; bars = 12; total = bars * bar
    comp = [[53, 57, 60, 64], [53, 59, 62, 64], [52, 55, 59, 62], [55, 61, 64, 67]]
    walk = [[38, 41, 45, 42], [43, 47, 50, 48], [36, 40, 43, 45], [45, 49, 52, 50]]
    scales = [[62, 64, 65, 67, 69, 71, 72, 74, 76], [67, 69, 71, 72, 74, 76, 77], [64, 65, 67, 69, 71, 72, 74, 76], [69, 70, 73, 74, 76, 77, 79]]
    pn, bs, dr, so = (Buf(total) for _ in range(4)); idx = 4
    for b in range(bars):
        t0 = b * bar; c = comp[b % 4]
        for m in c:
            pn.add(piano(midi(m), beat * .7), t0, .12); pn.add(piano(midi(m), beat * .6), t0 + beat * 5 / 3, .1)
            if b % 2: pn.add(piano(midi(m), beat * .5), t0 + beat * 3 + beat * 2 / 3, .08)
        for k in range(4): bs.add(sub(midi(walk[b % 4][k]), beat * .85, .5), t0 + k * beat, .8)
        for p in (0, 1, 1 + 2 / 3, 2, 3, 3 + 2 / 3): dr.add(ride(.5), t0 + p * beat, .22)
        for k in (1, 3): dr.add(hat(False, 4500), t0 + k * beat, .22)
        dr.add(kick(.3, 100, 50, 14), t0, .18)
        if b >= 4:
            sc = scales[b % 4]
            for k in range(8):
                if rng.random() < .25: continue
                idx = int(np.clip(idx + rng.choice([-2, -1, -1, 1, 1, 2]), 0, len(sc) - 1))
                pos = k // 2 + (2 / 3 if k % 2 else 0)
                so.add(piano(midi(sc[idx]), beat * .45), t0 + pos * beat, .2)
    stems(piano=pn.x, bass=bs.x, drums=dr.x, solo=so.x)
    return reverb(pn.x * 2.5 + bs.x * .35 + dr.x * 1.8 + so.x * 2.3, .9, .15)


# ======================= 9. CINEMATIC =======================
def cinematic():
    beat = 60 / 76; bar = 4 * beat; bars = 10; total = bars * bar
    prog = [[57, 60, 64], [53, 57, 60], [60, 64, 67], [55, 59, 62]] * 2 + [[57, 60, 64], [52, 56, 59]]
    roots = [45, 41, 48, 43] * 2 + [45, 40]
    mel = {4: [(0, 69, 2), (2, 72, 1), (3, 76, 1)], 5: [(0, 77, 2), (2, 76, 1), (3, 72, 1)], 6: [(0, 72, 2), (2, 76, 1), (3, 79, 1)],
           7: [(0, 79, 1.5), (1.5, 76, .5), (2, 74, 2)], 8: [(0, 81, 2), (2, 79, 1), (3, 76, 1)], 9: [(0, 80, 2), (2, 76, 2)]}
    st, ce, ti, br, cy = (Buf(total) for _ in range(5))
    for b in range(bars):
        t0 = b * bar
        for m in prog[b]:
            for o in (-12, 0, 12): st.add(strings(midi(m + o), bar * 1.05), t0, .1)
        if b >= 2:
            for k in range(8): ce.add(pluck(midi(roots[b] + (0 if k % 2 == 0 else 7)), beat * .45, "saw", 1100, 6), t0 + k * beat / 2, .3)
        ti.add(timpani(55, 1.6), t0, .8)
        if b >= 4: ti.add(timpani(55, 1.2), t0 + 2 * beat, .5)
        for p, n, ln in mel.get(b, []): br.add(brass(midi(n), beat * ln), t0 + p * beat, .3)
    cy.add(cymbal_swell(bar * 1.0), 3 * bar, .5); cy.add(cymbal_swell(bar * 1.0), 7 * bar, .5)
    stems(strings=st.x, cello=ce.x, timp=ti.x, brass=br.x)
    return reverb(st.x * 1.5 + ce.x * 1.2 + ti.x + br.x * 1.2 + cy.x, 3.0, .32)


# ======================= 10. REGGAE =======================
def reggae():
    beat = 60 / 78; bar = 4 * beat; bars = 10; total = bars * bar
    prog = [[57, 60, 64], [62, 65, 69], [57, 60, 64], [56, 59, 64]]; roots = [45, 38, 45, 40]; fifths = [52, 45, 52, 47]
    gt, og, bs, dr = (Buf(total) for _ in range(4))
    for b in range(bars):
        t0 = b * bar; c = prog[b % 4]; r = midi(roots[b % 4]); f5 = midi(fifths[b % 4])
        for k in range(4):
            gt.add(stab(c, .14, "saw", 2800, 18), t0 + k * beat + beat / 2, .32)
            og.add(sum(np.sin(2 * np.pi * midi(m + 12) * h * np.arange(N(.2)) / SR) / h for m in c for h in (1, 2, 3)) * adsr(N(.2), .005, .05, .6, .08) / 6, t0 + k * beat + beat / 2, .35)
        bs.add(sub(r, beat * 1.4, .4), t0, .85); bs.add(sub(f5, beat * .4, .4), t0 + beat * 1.5, .7)
        bs.add(sub(r, beat * .4, .4), t0 + beat * 2, .7); bs.add(sub(r * 2, beat * .9, .4), t0 + beat * 3, .6)
        dr.add(kick(.3, 110, 50, 11), t0 + beat * 2, .8); dr.add(rim(), t0 + beat * 2, .5)
        for k in range(8): dr.add(hat(), t0 + k * beat / 2, .14 if k % 2 == 0 else .22)
    stems(guitar=gt.x, organ=og.x, bass=bs.x, drums=dr.x)
    dub = echo(gt.x * 5 + og.x * 5, beat * .75, .4, .35)
    return reverb(dub + bs.x * .4 + dr.x * 2, .9, .15)


TRACKS = [("lofi", "lofi_chill", lofi, 24, "Lo-fi hip hop"), ("synthwave", "synthwave_drive", synthwave, 29, "Synthwave"),
          ("chiptune", "chiptune_arcade", chiptune, 27, "Chiptune / 8-bit"), ("ambient", "ambient_drift", ambient, 32, "Ambient"),
          ("trap", "trap_dark", trap, 27, "Trap"), ("house", "house_club", house, 31, "House"),
          ("dnb", "dnb_rush", dnb, 28, "Drum & Bass"), ("jazz", "jazz_swing", jazz, 26, "Jazz"),
          ("cinematic", "cinematic_epic", cinematic, 32, "Cinematisch / orkest"), ("reggae", "reggae_island", reggae, 31, "Reggae")]


# ======================= STINGERS (event sounds per genre) =======================
def st_lofi():
    b = Buf(1.5)
    for m in [53, 57, 60, 64]: b.add(rhodes(midi(m), 1.3), 0, .35)
    return fade_out((lp(b.x, 4200) + crackle(len(b.x) / SR, 40, .04))[:N(1.8)], .3)

def st_synthwave():
    b = Buf(1.2); b.add(stab([57, 60, 64, 69], .6, "saw", 3000, 6), 0, .5); b.add(snare(.4, 200, .5, 1, 14), 0.02, .5)
    return reverb(echo(b.x, .18, .4, .4), 1.0, .3)

def st_chiptune():
    b = Buf(.6)
    for i, m in enumerate([72, 76, 79, 84]): b.add(pulse_lead(midi(m), .12, .25, 8), i * .06, .5)
    b.add(hp(noise(N(.05)), 5000) * dec(N(.05), 80), 0, .3)
    return np.round(b.x / np.max(np.abs(b.x)) * 16) / 16

def st_ambient():
    b = Buf(2.2); b.add(bell(midi(88), 2.5), 0, .5); b.add(bell(midi(93), 2.5), .12, .3)
    return reverb(b.x, 3.0, .5)

def st_trap():
    b = Buf(1.0); b.add(sub808(midi(36), .9), 0, .9); b.add(bell(midi(75), .8), 0, .25)
    for k in range(6): b.add(hat(), .3 + k * .04, .12 + .04 * k)
    return b.x

def st_house():
    b = Buf(.9); b.add(stab([57, 60, 64, 69], .25, "saw", 2600, 12), 0, .5); b.add(clap(), 0, .5); b.add(kick(.3), 0, .6)
    return reverb(b.x, .6, .15)

def st_dnb():
    b = Buf(.9); b.add(snare(.3, 200, .5, 1.2, 18), 0, .7); b.add(kick(.3), 0, .8); b.add(reese(midi(40), .6), 0, .5)
    return b.x

def st_jazz():
    b = Buf(1.8)
    for m in [48, 52, 55, 59, 62]: b.add(piano(midi(m), 1.5), 0, .18)
    b.add(ride(1.2), 0, .22)
    return reverb(b.x, .9, .18)

def st_cinematic():
    b = Buf(2.2); b.add(timpani(55, 2.0), 0, .8); b.add(brass(midi(69), 1.4), 0, .35); b.add(brass(midi(76), 1.4), 0, .25)
    return reverb(b.x, 2.5, .35)

def st_reggae():
    b = Buf(1.4); b.add(stab([57, 60, 64], .14, "saw", 2800, 18), 0, .5); b.add(rim(), 0, .4); b.add(sub(midi(45), .5, .4), 0, .6)
    return echo(b.x, .38, .45, .45)

STINGERS = [("stinger_lofi", st_lofi, "Lo-fi"), ("stinger_synthwave", st_synthwave, "Synthwave"), ("stinger_chiptune", st_chiptune, "Chiptune"),
            ("stinger_ambient", st_ambient, "Ambient"), ("stinger_trap", st_trap, "Trap"), ("stinger_house", st_house, "House"),
            ("stinger_dnb", st_dnb, "Drum & Bass"), ("stinger_jazz", st_jazz, "Jazz"), ("stinger_cinematic", st_cinematic, "Cinematisch"),
            ("stinger_reggae", st_reggae, "Reggae")]

if __name__ == "__main__":
    os.makedirs(MUSIC, exist_ok=True); os.makedirs(SOUNDS, exist_ok=True)
    for key, fname, fn, want, label in TRACKS:
        LEVELS.clear(); x = fn(); d, r = finish(x, os.path.join(MUSIC, fname + ".ogg"), peak=.8, target_rms_db=-17)
        print(f"{fname:18s} {d:5.1f}s (target ~{want}s)  rms {r:6.1f} dBFS  stems {LEVELS}")
    for fname, fn, label in STINGERS:
        x = fn(); d, r = finish(x, os.path.join(SOUNDS, fname + ".ogg"), peak=.78, fade=.15)
        print(f"{fname:18s} {d:5.2f}s rms {r:6.1f} dBFS")
