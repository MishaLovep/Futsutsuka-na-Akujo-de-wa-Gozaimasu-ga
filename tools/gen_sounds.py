"""Vozes de chefes, criaturas e montarias, golpes e toques, sintetizados do zero (Vorbis mono)."""
import json, os
import numpy as np, soundfile as sf
SR = 32000; OUT = os.path.join(os.path.dirname(__file__), '../mods/core/src/main/resources/assets/akujo_core'); os.makedirs(OUT + '/sounds', exist_ok=True)
rng = np.random.default_rng(7)
def T(d): return np.arange(int(d * SR)) / SR
def noise(d): return rng.standard_normal(int(d * SR))
def curve(d, *p):
    """Curva por pontos (tempo relativo, valor)."""
    return np.interp(T(d) / d, [a for a, _ in p], [b for _, b in p])
def band(x, lo, hi, soft=.35):
    f = np.fft.rfftfreq(len(x), 1 / SR); F = np.fft.rfft(x); g = 1 / (1 + (f / max(1, hi)) ** (2 / soft)) * (1 - 1 / (1 + (f / max(1, lo)) ** (2 / soft)) if lo > 0 else 1); return np.fft.irfft(F * g, len(x))
def saw(f, d, h=24): ph = np.cumsum(np.broadcast_to(f, len(T(d)))) / SR; return sum(np.sin(2 * np.pi * ph * k) / k for k in range(1, h))
def sine(f, d): return np.sin(2 * np.pi * np.cumsum(np.broadcast_to(f, len(T(d)))) / SR)
def env(d, a=.02, r=.3): t = T(d); return np.minimum(1, t / a) * np.minimum(1, (d - t) / (r * d)).clip(0)
def form(x, *fs): return sum(band(x, f * .8, f * 1.2) * g for f, g in fs)
def echo(x, *taps, tail=.4): y = np.concatenate([x, np.zeros(int(tail * SR))]); z = y.copy(); [z.__iadd__(np.concatenate([np.zeros(int(t * SR)), y])[:len(y)] * g) for t, g in taps]; return z
def verb(x, d=1.0, g=.35): n = noise(d) * np.exp(-T(d) * 5 / d); n = band(n, 200, 4000); L = len(x) + len(n); y = np.fft.irfft(np.fft.rfft(x, L) * np.fft.rfft(n, L), L); return np.concatenate([x, np.zeros(len(n))]) + y / (np.abs(y).max() + 1e-9) * g
def growl(d, f0, f1, rough=30, forms=((420, 1), (900, .7), (1800, .4)), n=.5, bend=None):
    f = curve(d, *(bend or ((0, f0), (.25, f0 * 1.25), (1, f1)))) * (1 + .05 * band(noise(d), 0, 25) / .05 * .03); am = 1 - .5 * (np.sin(2 * np.pi * np.cumsum(rough * (1 + .3 * band(noise(d), 0, 8) * 10)) / SR) > 0)
    x = saw(f, d); return np.tanh((form(x, *forms) * 2.2 + band(noise(d), 200, 2600) * n) * am * 1.4)
def pluck(f, d=1.6, bright=.5): n = int(SR / f); b = rng.uniform(-1, 1, n); b = band(np.tile(b, 3), 0, 9000 * bright)[n:2 * n]; out = np.zeros(int(d * SR)); buf = b.copy(); i = 0
def ks(f, d=1.6, damp=.996):
    n = int(SR / f); buf = rng.uniform(-1, 1, n); out = np.empty(int(d * SR))
    for s in range(0, len(out), n): k = min(n, len(out) - s); out[s:s + k] = buf[:k]; buf = damp * .5 * (buf + np.roll(buf, 1))
    return out
def drum(f=70, d=.9, click=.4): t = T(d); return np.sin(2 * np.pi * np.cumsum(f * (1 + 1.6 * np.exp(-t * 38))) / SR) * np.exp(-t * 5.5) + band(noise(d), 80, 1400) * np.exp(-t * 45) * click
def at(L, *xs): y = np.zeros(int(L * SR)); [y.__setitem__(slice(int(t * SR), min(len(y), int(t * SR) + len(x))), y[int(t * SR):min(len(y), int(t * SR) + len(x))] + x[:max(0, len(y) - int(t * SR))] * g) for t, x, g in xs]; return y
def whoosh(d, lo, hi, p=.5): e = np.exp(-((T(d) / d - p) / .22) ** 2); x = noise(d); a, b = band(x, lo, lo * 2.4), band(x, hi, hi * 2); return (a * (1 - e) + b * e) * e * 2
def bell(fs, d=2.0, k=2.6): return sum(np.sin(2 * np.pi * f * T(d)) * np.exp(-T(d) * k * (1 + i * .5)) / (1 + i * .6) for i, f in enumerate(fs))
def call(d, pts, h=8, vib=0, vr=6, br=.1): f = curve(d, *pts) * (1 + vib * np.sin(2 * np.pi * vr * T(d))); return (saw(f, d, h) + band(noise(d), 1200, 6000) * br) * env(d, .03, .25)
S = {}
def add(n, *v, sub=None): S[n] = (v, sub)
add('lion_roar', *(verb(growl(2.0, a, a * .55, 26, ((380, 1), (760, .8), (1500, .4)), .7) * env(2, .12, .5), .8) for a in (92, 84)))
add('lion_idle', *(growl(1.1, a, a * .8, 20, ((300, 1), (650, .5)), .5) * env(1.1, .2, .5) * .6 for a in (66, 74)))
add('lion_hurt', growl(.55, 150, 90, 34, ((600, 1), (1200, .7)), .6) * env(.55, .02, .5))
add('fox_yip', *(at(.5, (0, call(.16, ((0, a), (.4, a * 1.7), (1, a * .9)), 6), 1), (.22, call(.18, ((0, a * 1.1), (.4, a * 1.9), (1, a)), 6), .9)) for a in (520, 580)))
add('fox_howl', verb(call(1.9, ((0, 420), (.25, 860), (.7, 900), (1, 520)), 7, .02, 5.5) + call(1.9, ((0, 422), (.25, 1290), (.7, 1350), (1, 780)), 4) * .3, 1.2, .5))
add('fox_hurt', call(.35, ((0, 900), (.2, 1500), (1, 700)), 7, br=.3))
yv = lambda d, p: sum(sine(curve(d, *p) * m * (1 + .012 * np.sin(2 * np.pi * 5.2 * T(d) + m)), d) * g for m, g in ((1, 1), (2, .35), (3, .12), (1.005, .6))) * env(d, .25, .5) + band(noise(d), 1500, 6000) * .12 * env(d, .3, .5)
add('yuki_idle', *(verb(yv(1.8, ((0, a), (.4, a * 1.12), (1, a * .84))), 1.4, .7) * .6 for a in (440, 523)))
add('yuki_laugh', verb(at(1.2, *((i * .17, yv(.2, ((0, 700 - i * 40), (1, 560 - i * 40))), 1 - i * .12) for i in range(6))), 1.3, .7))
add('yuki_roar', verb(yv(1.6, ((0, 520), (.15, 1240), (.7, 1100), (1, 500))) + band(noise(1.6), 900, 5000) * env(1.6, .2, .6) * .8, 1.4, .8))
add('yuki_hurt', verb(yv(.5, ((0, 900), (.2, 1100), (1, 640))), .8, .5))
add('oni_roar', *(verb(growl(1.8, a, a * .6, 22, ((520, 1), (980, .9), (2300, .3)), .5, ((0, a), (.2, a * 1.5), (.6, a * 1.3), (1, a * .6))) * env(1.8, .08, .45), .7) for a in (78, 70)))
add('oni_idle', *(growl(.9, a, a * .85, 14, ((450, 1), (900, .5)), .25) * env(.9, .1, .5) * .7 for a in (72, 82)))
add('oni_hurt', growl(.45, 130, 85, 28, ((650, 1), (1200, .6)), .4) * env(.45, .02, .5))
add('tengu_roar', verb(at(1.5, (0, call(.5, ((0, 700), (.2, 1100), (1, 620)), 14, .05, 40, .5), 1), (.5, call(.8, ((0, 760), (.2, 1200), (1, 480)), 14, .06, 38, .5), 1)), .9))
add('tengu_idle', *(call(.35, ((0, a), (.3, a * 1.3), (1, a * .8)), 14, .08, 45, .5) * .7 for a in (560, 640)))
add('tengu_hurt', call(.3, ((0, 900), (1, 600)), 14, .08, 50, .6))
hiss = lambda d, r=60: band(noise(d), 2600, 9000) * (1 - .6 * (np.sin(2 * np.pi * r * T(d)) > .2)) * env(d, .06, .5)
add('spider_roar', verb(hiss(1.5, 44) + yv(1.5, ((0, 330), (.3, 700), (1, 280))) * .8, .9)); add('spider_idle', hiss(.8) * .6, at(.7, *((i * .06, drum(700, .05, 1), .5) for i in range(9)))); add('spider_hurt', hiss(.4, 90) + call(.4, ((0, 800), (1, 500)), 9, br=.3) * .5)
add('queen_roar', verb(growl(1.7, 210, 120, 70, ((1100, 1), (2400, .9), (3800, .6)), .9) * env(1.7, .1, .5), .8)); add('queen_idle', at(.9, *((i * .045, band(noise(.04), 1800, 7000) * env(.04, .002, .5), .8) for i in range(18)))); add('queen_hurt', growl(.45, 320, 180, 90, ((1400, 1), (2900, .8)), .9) * env(.45, .02, .5))
add('dragon_roar', *(echo(verb(growl(2.6, a, a * .5, 17, ((260, 1.2), (620, 1), (1250, .6), (2500, .3)), .7, ((0, a * .8), (.2, a * 1.8), (.55, a * 1.5), (1, a * .5))) * env(2.6, .15, .5) + sine(curve(2.6, (0, 520), (.3, 1050), (1, 300)), 2.6) * env(2.6, .3, .6) * .18, 1.5, .5), (.28, .3), (.55, .16)) for a in (62, 55)))
add('dragon_idle', verb(growl(1.6, 48, 40, 12, ((220, 1), (520, .6)), .5) * env(1.6, .3, .5), 1.0) * .7); add('dragon_hurt', verb(growl(.8, 120, 70, 26, ((420, 1), (900, .8), (1900, .4)), .6) * env(.8, .03, .5), .8))
add('larva', at(.5, *((i * .05, call(.05, ((0, 900 + i * 60), (1, 600)), 5), .6) for i in range(7)))); add('rat', at(.4, (0, call(.09, ((0, 2100), (.5, 2900), (1, 2200)), 3), .6), (.14, call(.12, ((0, 2300), (.5, 3200), (1, 2100)), 3), .6)))
add('ghost_idle', *(verb(yv(2.0, ((0, a), (.5, a * 1.3), (1, a * .7))), 1.6, .9) * .6 for a in (196, 233))); add('ghost_wail', verb(yv(1.6, ((0, 392), (.3, 932), (.8, 830), (1, 350))), 1.6, .9))
add('karakasa', at(.7, (0, band(ks(180, .3, .98), 100, 3000), 1), (.12, call(.2, ((0, 300), (.5, 640), (1, 380)), 9), .7), (.4, whoosh(.25, 300, 1500), .6))); add('kappa', at(.8, *((i * .16, growl(.14, 190 + i * 15, 150, 60, ((700, 1), (1300, .7)), .2) * env(.14, .01, .4), .8) for i in range(4))))
nei = lambda a: call(1.3, ((0, a * .7), (.12, a * 1.5), (.35, a * 1.2), (1, a * .5)), 12, .07, 13, .25) * curve(1.3, (0, 1), (.4, .9), (1, .2))
add('unicorn', verb(nei(900) * .8 + bell((1568, 2093, 2637), 1.3) * .3, .9, .5), verb(nei(820) * .7 + bell((1318, 1975), 1.3) * .3, .9, .5)); add('ember_steed', verb(nei(520) + band(noise(1.3), 100, 1500) * env(1.3, .1, .6) * .8, .6)); add('kirin', verb(bell((392, 588, 784, 1176), 1.3) * .6 + nei(640) * .4, 1.1, .6))
add('wolf_howl', verb(call(2.4, ((0, 260), (.2, 520), (.75, 540), (1, 330)), 7, .012, 5), 1.4, .6)); add('wolf_growl', growl(.9, 92, 80, 34, ((480, 1), (1000, .6)), .5) * env(.9, .1, .4) * .7); add('stag', verb(growl(1.4, 170, 120, 24, ((520, 1), (1050, .7)), .35, ((0, 140), (.3, 210), (1, 120))) * env(1.4, .15, .5), .8)); add('crane', verb(at(1.1, *((i * .3, call(.26, ((0, 620), (.3, 1050), (1, 900)), 12, .03, 30, .2), 1) for i in range(3))), .9))
add('boss_taiko', verb(at(3.4, (0, drum(62, 1.3, .6), 1), (.55, drum(62, 1.2, .6), .9), (.95, drum(66, .9), .7), (1.2, drum(66, .9), .7), (1.45, drum(66, .9), .8), (1.9, drum(54, 1.5, .8), 1.3), (1.92, bell((98, 147, 233, 311, 466), 1.5, 1.8), .5)), 1.4, .4)); add('boss_win', verb(at(2.6, *((t, ks(f, 1.8), .9) for t, f in ((0, 293.7), (.14, 392), (.28, 440), (.42, 587.3), (.7, 784))), (.7, bell((784, 1174, 1568), 1.8), .4)), 1.3, .5))
add('slam', verb(drum(44, 1.1, 1.4) * 1.3 + band(noise(1.1), 40, 700) * np.exp(-T(1.1) * 7), .6)); add('whoosh', *(whoosh(.45, a, a * 4) for a in (300, 420))); add('ice', verb(at(.8, *((i * .035, bell((1900 + i * 230, 3100 + i * 170), .5, 9), .5) for i in range(8))) + band(noise(.8), 3000, 9000) * np.exp(-T(.8) * 14), .7)); add('flame', band(noise(1.0), 90, 1800) * curve(1.0, (0, 0), (.1, 1), (1, 0)) * (1 + .5 * band(noise(1.0), 0, 30) * 8)); add('gust', whoosh(1.4, 180, 900, .45) * 1.2)
add('koto', *(ks(f, 1.8) for f in (293.7, 349.2, 440, 523.3))); add('harvest', *(at(.35, (0, band(noise(.18), 700, 5200) * env(.18, .004, .8), .8), (.07, ks(a, .2, .95), .5)) for a in (240, 300, 200))); add('chop', *(at(.4, (0, drum(a, .22, 1.6), 1), (.01, ks(a * 1.9, .25, .93), .7)) for a in (150, 175, 135)))
add('parry', verb(bell((2093, 3136, 4699, 6271), 1.0, 6) + band(noise(1.0), 3000, 9000) * np.exp(-T(1.0) * 40) * 1.4 + bell((523, 1244), 1.0, 9) * .7, .8, .5), verb(bell((2349, 3520, 4978), 1.0, 6) + band(noise(1.0), 3000, 9000) * np.exp(-T(1.0) * 40) * 1.4, .8, .5))
add('critical', verb(drum(52, 1.2, 1.6) * 1.3 + band(noise(1.2), 900, 7000) * np.exp(-T(1.2) * 16) * 1.2 + bell((1046, 1568, 2489), 1.2, 5) * .5, .9, .6))
add('stagger', verb(at(1.1, (0, drum(80, .7, 1.5), 1), (.05, bell((311, 466, 740, 1108), 1.0, 5), .8), (.12, band(noise(.6), 500, 5000) * env(.6, .01, .8), .5)), .8, .5))
add('veil', verb(whoosh(2.2, 90, 900, .75) * 1.4 + sine(curve(2.2, (0, 55), (1, 150)), 2.2) * env(2.2, .6, .3) * .8 + yv(2.2, ((0, 220), (.8, 330), (1, 311))) * .4, 1.4, .7))
add('thunder', verb(band(noise(1.8), 30, 900) * np.exp(-T(1.8) * 3) * 1.6 + band(noise(1.8), 1500, 9000) * np.exp(-T(1.8) * 22) * 1.8, 1.2, .5))
add('water', verb(band(noise(1.2), 200, 2600) * curve(1.2, (0, 0), (.15, 1), (.5, .5), (1, 0)) * (1 + .4 * np.sin(2 * np.pi * 9 * T(1.2))), .7, .4)); add('roots', at(1.0, *((i * .07, band(noise(.12), 150, 1800) * np.exp(-T(.12) * 30) + drum(90, .12, .5) * .6, .7 + .3 * (i % 2)) for i in range(11))))
add('blade', verb(whoosh(.4, 900, 5200, .4) + bell((3136, 4186), .4, 12) * .5, .5, .4)); add('catfish_roar', verb(growl(1.7, 58, 40, 9, ((180, 1.3), (420, .8), (900, .3)), .5) * env(1.7, .1, .5), .9)); add('armor_roar', verb(growl(1.5, 104, 70, 40, ((700, 1), (1500, .9), (3100, .6)), .8) * env(1.5, .06, .5) + bell((392, 587, 1175), 1.5, 3) * .35, .9)); add('tree_roar', verb(growl(1.9, 50, 38, 7, ((240, 1), (520, 1), (1300, .5)), .9) * env(1.9, .2, .5), 1.0)); add('sea_roar', verb(growl(2.0, 46, 60, 5, ((160, 1.4), (330, 1), (760, .4)), .4) * env(2.0, .3, .4) + band(noise(2.0), 100, 1200) * env(2.0, .5, .4) * .5, 1.4, .7))
# Temas de batalha: koto, taiko, cordas graves e flauta numa escala japonesa. Cada volta fecha sem emenda.
def theme(bpm, root, bars, lead, bass, beat, drive, choir=0.0, seed=1):
    g = np.random.default_rng(seed); q = 60 / bpm; L = int(bars * 4 * q * SR); out = np.zeros(L); IN = [0, 1, 5, 7, 8]
    def f(n): o, d = divmod(n, 5); return root * 2 ** (o + IN[d] / 12)
    def put_(t, x, v):
        i = int(t * SR) % L; x = np.asarray(x) * v
        while len(x): k = min(len(x), L - i); out[i:i + k] += x[:k]; x = x[k:]; i = 0
    def pad(fr, d): t = T(d); return band(sum(saw(np.full(len(t), fr * m), d, 10) for m in (1, 1.005, .995)), 60, 1500) * np.minimum(1, t / .25) * np.minimum(1, (d - t) / .4).clip(0)
    def flute(fr, d): t = T(d); v = 1 + .008 * np.sin(2 * np.pi * 5.4 * t) * np.minimum(1, t / .3); return (sine(fr * v, d) + .3 * sine(2 * fr * v, d) + band(noise(d), fr, fr * 3) * .12) * np.minimum(1, t / .06) * np.minimum(1, (d - t) / .12).clip(0)
    kit = {'O': drum(56, 1.1, .7) * 1.3, 'o': drum(78, .6, .6) * .8, 'x': band(noise(.09), 1200, 6500) * np.exp(-T(.09) * 55) * .55, 'c': bell((1865, 2793), .7, 7) * .35}
    for b in range(bars):
        for i, ch in enumerate(beat[b % len(beat)]):
            if ch in kit: put_((b * 4 + i * 4 / len(beat[b % len(beat)])) * q, kit[ch], .55 * (.9 + .2 * g.random()))
        n = bass[b % len(bass)]; put_(b * 4 * q, pad(f(n - 5), 4.3 * q), .16); put_(b * 4 * q, pad(f(n - 5) * 1.5, 4.3 * q), .09)
        if choir: put_(b * 4 * q, pad(f(n + 2), 4.2 * q) + pad(f(n + 4), 4.2 * q), choir)
        for i in range(drive): put_((b * 4 + i * 4 / drive) * q, ks(f(n - 5 + (0 if i % 4 else 5)) , .35, .99), .30 if i % 4 == 0 else .2)
    t = 0
    for n, d in lead:
        if n is not None:
            fr = f(n); put_(t * q, ks(fr * 2, 1.3, .996), .42); put_(t * q, ks(fr, 1.3, .997), .3)
            if d >= 1: put_(t * q, flute(fr * 2, d * q * .95), .15)
        t += d
    w = band(np.concatenate([out, out, out]), 35, 13000); w = verb(w, .9, .22)[L:2 * L]; return np.tanh(w / np.abs(w).max() * 1.5)
_ = None
A1 = [(5, 1), (6, .5), (7, .5), (8, 1.5), (7, .5), (6, 1), (5, 1), (3, 2), (5, .5), (6, .5), (8, 1), (10, 2), (9, 1), (8, 1), (7, 1.5), (6, .5), (5, 2)]
A2 = [(10, .75), (9, .25), (8, .5), (7, .5), (8, 1), (5, 1), (6, .5), (7, .5), (8, .5), (6, .5), (5, 2), (3, .75), (5, .25), (6, 1), (8, 1), (7, 1), (6, 1), (5, .5), (6, .5), (3, 2)]
add('battle_clan', theme(132, 146.83, 12, A2 + A1 + A2, [0, 0, 3, 1, 0, 3, 4, 0], ['O.o.x.o.O.oox.o.', 'O.o.x.o.OxoOx.oo'], 16))
add('battle_legend', theme(146, 130.81, 16, A1 + [(_, 2)] + A2 + [(12, 1.5), (11, .5), (10, 1), (8, 1), (9, 2), (8, 2)] + A1, [0, 1, 3, 0, 4, 3, 1, 0], ['O.xoO.xoO.xoOoxo', 'O.xoO.xoOOxoOoxc'], 16, .05, 2))
add('battle_dragon', theme(156, 110.0, 20, [(5, 2), (8, 2), (10, 3), (9, 1), (8, 2), (7, 1), (6, 1), (5, 4)] + A2 + [(13, 1), (12, 1), (10, 2), (11, 1), (10, 1), (8, 2)] + A1 + [(10, 2), (12, 2), (15, 4)], [0, 3, 4, 1, 0, 0, 3, 1, 4, 0], ['OoxoOoxoOoxoOOxo', 'OoxoOoxoOOxcOoxc'], 16, .09, 3))
import multiprocessing as mp
def put(n, i, x):
    x = np.asarray(x, 'float64'); x = x - x.mean(); x = x / (np.abs(x).max() + 1e-9) * .84; k = min(len(x), int(.012 * SR)); x[-k:] *= np.linspace(1, 0, k); sf.write(f'{OUT}/sounds/{n}{i}.ogg', x.astype('float32'), SR, format='OGG', subtype='VORBIS')
for n, (v, _) in S.items(): [put(n, i, x) for i, x in enumerate(v)]
json.dump({n: {'sounds': [f'akujo_core:{n}{i}' for i in range(len(v))]} for n, (v, _) in S.items()}, open(OUT + '/sounds.json', 'w'), indent=1)
open(os.path.join(OUT, 'sound_names.txt'), 'w').write('\n'.join(S)); print(len(S), 'sons', sum(os.path.getsize(f'{OUT}/sounds/{f}') for f in os.listdir(OUT + '/sounds')) // 1024, 'KB')
