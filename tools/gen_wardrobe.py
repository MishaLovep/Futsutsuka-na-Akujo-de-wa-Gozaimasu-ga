"""Roupas do armário: modelos em blocos para o corpo do jogador, três tons de cada, adereços de cabeça, ícones e textos."""
import os, sys, tempfile
from pack import *
from rig import *
W = Mod('wardrobe'); SKIN = '#ffffff'
def P(**k): return k
CL = {'kou': P(a='#e8b84a', b='#b0701c', t='#8a3a1a', m='#fff0b8', d='#4a2e1a', x='#c04a26', g='#f0c860', k='feather'),
      'shu': P(a='#c8322c', b='#741018', t='#f0b040', m='#ff9a5a', d='#26161c', x='#1e1a22', g='#e8b040', k='flame'),
      'kin': P(a='#f6eedc', b='#d0b98c', t='#c8983a', m='#e8b8c8', d='#5a4a3e', x='#a8385a', g='#f0cc60', k='flower'),
      'ran': P(a='#4c72cc', b='#223888', t='#b8d8ff', m='#c0a8f4', d='#1a2244', x='#6a4ab0', g='#c8d4e8', k='feather'),
      'gen': P(a='#46506a', b='#1a1f30', t='#a8c4ec', m='#d8ecff', d='#0e1018', x='#4a7ac0', g='#b4c0d4', k='flake')}
TONES = [lambda c: c, lambda c: mix(dark(c, .3), '#1a1440', .34), lambda c: mix(light(c, .16), '#fff0f4', .3)]
def tint(p, i): return {k: (TONES[i](v) if isinstance(v, str) and v.startswith('#') else v) for k, v in p.items()}

class Outfit:
    """x negativo é o lado direito do jogador; o chão fica em y = 0 e a cabeça começa em y = 24."""
    def __init__(s, name, size=192):
        r = s.r = Rig(name, size)
        r.bone('body', None, (0, 24, 0)); r.bone('neck', None, (0, 24, 0))
        for q, x in (('R', -5), ('L', 5)):
            for v in 'ws': r.bone(f'arm{q}_{v}', None, (x, 22, 0)); r.bone(f'hand{q}_{v}', None, (x, 22, 0))
            r.bone('leg' + q, None, (-1.9 if q == 'R' else 1.9, 12, 0))
    def torso(s, m, over=None, chest='#ffffff', collar='#ffffff', deep=True):
        """Gola cruzada; o decote mostra a pele."""
        r = s.r; rows = ['CSSSSSSC', '.CSSSSC.', '..CSSC..', '...CC...', '....CC..', '.....CC.', '......CC'] if deep else ['.CCCCCC.', '...CC...', '....C...', '.....C..', '......C.']
        r.cube('body', (-4, 12, -2), (8, 12, 4), m, .02, seed=3, front=(0, 0, rows, P(C=collar, S=chest)))
        if over: r.cube('body', (-4, 12, -2), (8, 12, 4), over, .3, seed=4, front=(0, 0, [q.replace('S', '_') for q in rows], P(C=collar, _=None)))
        if deep: r.cube('neck', (-3, 21, 1.45), (6, 3, 1), solid(SKIN, .3), -.12 if over else .02)
    def arms(s, up, low, hand=3, wide=None, cuff=None, over=None):
        r = s.r
        for q in 'RL':
            for v, n in (('w', 4), ('s', 3)):
                x = 4 if q == 'L' else -4 - n; b = f'arm{q}_{v}'
                r.cube(b, (x, 18, -2), (n, 6, 4), up, .02, seed=8); r.cube(b, (x, 12 + hand, -2), (n, 6 - hand, 4), low, .02, seed=9)
                if over: r.cube(b, (x, 12 + hand, -2), (n, 12 - hand, 4), over, .28, seed=10)
                r.cube(f'hand{q}_{v}', (x, 12, -2), (n, max(1, hand), 4), solid(SKIN, .5), 0, seed=5)
                if wide: r.cube(b, (x - 1, 13, -4), (n + 2, wide[0], 7), wide[1], .05, seed=12)
                if cuff: r.cube(b, (x, 12 + hand, -2), (n, 1, 4), cuff, .5, seed=13)
    def pad(s, m, w=6, h=4, y=21, rim=None):
        for q in 'RL':
            for v, n in (('w', 4), ('s', 3)):
                x = (4 if q == 'L' else -4 - n - (w - n)) - (0 if q == 'L' else 0); s.r.cube(f'arm{q}_{v}', (x - (.4 if q == 'L' else -.4), y, -3), (w, h, 6), m, .02, seed=14)
                if rim: s.r.cube(f'arm{q}_{v}', (x - (.4 if q == 'L' else -.4), y - 1, -3), (w, 1, 6), rim, .16, seed=15)
    def legs(s, m, boot, h=3, over=None):
        for q, x in (('R', -3.9), ('L', -.1)):
            b = 'leg' + q; s.r.cube(b, (x, h, -2), (4, 12 - h, 4), m, .0, seed=20); s.r.cube(b, (x, 0, -2), (4, h, 4), boot, .16, seed=21); s.r.cube(b, (x + .5, 0, 2), (3, 2, 1), boot, .1, seed=22)
            if over: s.r.cube(b, (x, h, -2), (4, 12 - h, 4), over, .26, seed=23)
    def skirt(s, m, top=12, long=11, flare=1, low=None):
        """Quatro panos que abrem com o passo."""
        r = s.r; y = top - long
        for b in ('skF', 'skB', 'skL', 'skR'): r.bone(b, None, (0, 12, 0))
        r.cube('skF', (-4.5, y, 0), (9, long, 3), m, .05, seed=30); r.cube('skB', (-4.5, y, -3), (9, long, 3), m, .05, seed=31)
        for b, x in (('skL', 3.3), ('skR', -5.3)): r.cube(b, (x, y, -2), (2, long, 4), m, .02, seed=32)
        if flare: h = long // 2 + 1; r.cube('skF', (-5.5, y, 0), (11, h, 4), low or m, .1, seed=33); r.cube('skB', (-5.5, y, -4), (11, h, 4), low or m, .1, seed=34); [r.cube(b, (x, y, -3), (2, h, 6), low or m, .06, seed=35) for b, x in (('skL', 4.2), ('skR', -6.2))]
    def sash(s, m, knot=None, y=12, h=3, tails=None):
        s.r.cube('body', (-4, y, -2), (8, h, 4), m, .5, seed=40)
        if knot: s.r.cube('body', (-1.5, y, 2.2), (3, 2, 1), knot, .15, seed=41)
        if tails: s.r.bone('ribbon', None, (0, 12, 2.6)); [s.r.cube('ribbon', (x, 12 - h_, 3.2), (1, h_, 1), tails, -.2, seed=42) for x, h_ in ((-1.2, 8), (.4, 6))]
    def cloak(s, m, w=10, h=18, collar=None):
        s.r.bone('cloak', None, (0, 23.5, -2.4)); s.r.cube('cloak', (-w / 2, 23.5 - h, -3.5), (w, h, 1), m, .05, seed=50)
        if collar: s.r.cube('body', (-5, 22, -3), (10, 2, 6), collar, .15, seed=51)
    def shawl(s, m, h=13):
        s.r.cube('body', (-5, 21, -3), (10, 2, 1), m, .1, seed=52); s.r.bones2('band{}', None, (5, 22, 0)); s.r.pair('band{}', (4.6, 22 - h, -1), (1, h, 2), m, 0, seed=53); s.r.pair('band{}', (4.1, 21, -2.6), (2, 2, 5), m, .05, seed=54)

FN = {}
def outfit(id_, pt, en, group, how, pal):
    def deco(f): FN[id_] = (f, pt, en, group, how, pal); return f
    return deco

NM = {'kou': 'Kou', 'shu': 'Shu', 'kin': 'Kin', 'ran': 'Ran', 'gen': 'Gen'}
def simple(o, p):
    c = cloth(p['a'], p['b'], p['t']); dk = cloth(p['d'], dark(p['d'], .3)); o.torso(c, None, collar=p['t'], deep=False); o.arms(c, c, cuff=solid(p['t'])); o.legs(dk, solid(dark(p['d'], .25)), over=None); o.skirt(cloth(p['a'], p['b'], p['t'], rows=1), long=5, flare=0); o.sash(solid(p['x']), solid(light(p['x'], .15)))
def court(o, p):
    c = cloth(p['a'], p['b'], p['t'], p['k'], p['m']); s = cloth(light(p['a'], .22), p['a']); o.torso(s, c, collar=p['t']); o.arms(s, s, wide=(8, cloth(p['a'], p['b'], p['t'], p['k'], p['m'])), over=cloth(p['a'], p['b'])); o.legs(solid(p['d']), solid(p['x']))
    o.skirt(c, low=cloth(light(p['a'], .06), p['b'], p['t'], p['k'], p['m'], rows=1)); o.sash(cloth(p['x'], dark(p['x'], .3), p['g'], rows=1), metal(p['g']), tails=solid(p['m'])); o.shawl(cloth(p['m'], p['a']))
def duel(o, p):
    ar = scales(p['a'], p['b'], None, p['g']); dk = cloth(p['d'], dark(p['d'], .3), p['g'], rows=1); o.torso(dk, None, collar=p['g'], deep=False); o.r.cube('body', (-4, 15, -2), (8, 9, 4), ar, .42, seed=60, front=(2, 2, ['.GG.', 'GMMG', 'GMMG', '.GG.'], P(G=p['g'], M=p['m']))); o.arms(dk, metal(p['g']), cuff=solid(p['x'])); o.pad(ar, 6, 4, 21, metal(p['g']))
    o.legs(dk, metal(p['g']), 4); o.skirt(scales(p['a'], p['b'], None, p['g']), long=6, flare=0); o.sash(solid(p['x']), metal(p['g'])); o.cloak(cloth(p['x'], p['b'], p['g'], rows=1), 8, 14); o.r.cube('body', (4.2, 8, -4), (1, 2, 11), solid(p['d'], .4, True), .1, seed=61)
def rite(o, p):
    c = cloth(p['a'], p['b'], p['g'], p['k'], p['m'], rows=3); inner = cloth(light(p['m'], .2), p['m']); o.torso(inner, cloth(p['a'], p['b']), collar=p['g']); o.arms(inner, inner, wide=(9, c), over=cloth(p['a'], p['b'])); o.legs(solid(p['d']), metal(p['g']))
    o.skirt(c, low=c); o.sash(metal(p['g']), solid(p['x'], .3, True), h=4, tails=metal(p['g'])); o.cloak(cloth(p['x'], p['b'], p['g'], p['k'], p['g'], rows=2), 12, 22, metal(p['g'])); o.r.cube('body', (-1.5, 18, 2.2), (3, 3, 1), metal(p['g']), .1, seed=62); o.r.cube('body', (-.5, 19, 3), (1, 1, 1), solid(p['m'], .2, True), .25, seed=63); o.pad(cloth(p['x'], p['b'], p['g'], rows=1), 6, 2, 22.4)
for c, p in CL.items():
    outfit('simple_' + c, f'Veste simples de {NM[c]}', f'Plain Garb of {NM[c]}', c, 'simple', p)(simple); outfit('court_' + c, f'Hanfu de corte de {NM[c]}', f'Court Hanfu of {NM[c]}', c, 'court', p)(court)
    outfit('duel_' + c, f'Traje de duelo de {NM[c]}', f'Duelist Attire of {NM[c]}', c, 'duel', p)(duel); outfit('rite_' + c, f'Veste cerimonial de {NM[c]}', f'Ceremonial Robes of {NM[c]}', c, 'rite', p)(rite)

@outfit('travel', 'Roupa de viagem', 'Traveler Clothes', 'other', 'free', P(a='#8a7450', b='#5a4630', t='#c8a868', m='#e8d8a8', d='#3a3028', x='#a8482a', g='#c89a50', k=None))
def travel(o, p): c = cloth(p['a'], p['b'], p['t'], rows=1); o.torso(c, None, collar=p['m'], deep=False); o.arms(c, cloth(p['m'], p['t'])); o.legs(cloth(p['d'], dark(p['d'], .2)), solid(dark(p['a'], .35)), 4); o.skirt(c, long=4, flare=0); o.sash(solid(p['x']), solid(p['t'])); o.cloak(hair(p['t'], p['b'], 4), 12, 13, hair(p['t'], p['a'], 1)); o.r.cube('body', (-5.2, 11, -3), (2, 4, 5), solid(p['d'], .8), 0, seed=70)
@outfit('wedding', 'Veste de núpcias', 'Wedding Robes', 'other', 'wed', P(a='#d8202c', b='#8a0c1a', t='#f8d060', m='#ffd870', d='#4a0810', x='#f4c040', g='#ffe08a', k='flower'))
def wedding(o, p): rite(o, p); o.r.cube('body', (-2, 14, 3), (4, 4, 2), solid('#ff4a50', .5), .1, seed=71); o.r.cube('body', (-1, 15, 4.6), (2, 2, 1), metal(p['g']), 0, seed=72)
@outfit('kyuubi', 'Manto da Raposa', 'Fox Mantle', 'legend', 'boss:kyuubi', P(a='#fff8ee', b='#ecd8c0', t='#d8402c', m='#ff9a4a', d='#b02c20', x='#d8402c', g='#f8c850', k='flame'))
def kyuubi(o, p):
    c = cloth(p['a'], p['b'], p['t']); o.torso(c, None, collar=p['t']); o.arms(c, c, wide=(8, cloth(p['a'], p['b'], p['t']))); o.legs(solid(p['d']), solid(p['a'])); o.skirt(cloth(p['d'], dark(p['d'], .35), p['g'], rows=1)); o.sash(solid(p['a']), solid(p['t']), tails=solid(p['t'])); o.r.cube('body', (-5, 21, -3), (10, 3, 6), fur('#ffffff', p['b'], tip=p['m']), .2, seed=80)
    for i, (x, a) in enumerate(((-2.5, 28), (0, 0), (2.5, -28))): o.r.bone(f'tail{i}', None, (x, 14, -3), (38, a, 0)); o.r.cube(f'tail{i}', (x - 1.5, 3, -5), (3, 11, 3), fur('#ffffff', p['b']), 0, seed=81 + i); o.r.cube(f'tail{i}', (x - 2, -6, -5.5), (4, 9, 4), fur('#ffffff', '#ffc890', tip=p['t']), .1, seed=84 + i)
@outfit('shuten', 'Pele do Rei Oni', 'Oni King Hide', 'legend', 'boss:shuten', P(a='#a82820', b='#4a0e12', t='#e8a030', m='#ff7a3a', d='#201014', x='#5a3a8a', g='#e8b848', k='flame'))
def shuten(o, p):
    TG = lambda s, x, y, W_, H, z: tone(dark(p['t'], .82) if (x + int(h2(y // 2, z) * 3) + (y // 3) * 2) % 6 < 2 else p['t'], SIDE[s]); o.torso(cloth(p['d'], '#0c0608'), None, collar=p['a'], deep=False); o.r.cube('body', (-4, 16, -2), (8, 8, 4), cloth(p['a'], p['b'], p['g'], 'flame', p['m'], rows=1), .4, seed=90); o.arms(cloth(p['a'], p['b']), metal('#6a6a78'), cuff=solid(p['t'])); o.pad(fur('#3a2018', '#1a0c08', tip='#8a5a3a'), 6, 4, 21); o.legs(cloth(p['d'], '#0c0608'), fur('#4a2a1a', '#2a140c'), 4); o.skirt(TG, long=7, flare=0); o.sash(cloth(p['x'], dark(p['x'], .3)), metal(p['g']))
    [o.r.cube('body', (x - 1, y, 2.3), (2, 2, 1), solid(c, .3, True), .1, seed=91 + i) for i, (x, y, c) in enumerate(((-3, 21, p['x']), (-1.6, 19, p['g']), (0, 18, p['x']), (1.6, 19, p['g']), (3, 21, p['x'])))]; o.cloak(fur('#3a2018', '#1a0c08', tip='#6a4028'), 10, 16)
@outfit('jorogumo', 'Seda da Tecelã', "Weaver's Silk", 'legend', 'boss:jorogumo', P(a='#3a1a4a', b='#160a22', t='#f0c040', m='#ff5a80', d='#1a0a20', x='#b81e48', g='#f8d060', k='web'))
def jorogumo(o, p):
    court(o, p); [(o.r.bones2(f'spider{i}' + '{}', None, (3, 20 - i * 3, -2.5), (0, 0, 24 - i * 34)), o.r.pair(f'spider{i}' + '{}', (3, 19.5 - i * 3, -4), (9, 1, 1), solid('#241028', .5), .1, seed=95 + i), o.r.pair(f'spider{i}' + '{}', (11, 13.5 - i * 3, -4), (1, 7, 1), solid(p['g'], .4), .0, seed=97 + i)) for i in range(2)]
@outfit('tengu', 'Hábito do Tengu', 'Tengu Habit', 'legend', 'boss:tengu', P(a='#f4ecdc', b='#d0c09a', t='#3a3a5e', m='#f0a030', d='#2a2a48', x='#c83a2a', g='#e8b040', k='feather'))
def tengu(o, p):
    c = cloth(p['a'], p['b'], p['t'], rows=1); o.torso(c, None, collar=p['t'], deep=False); o.arms(c, solid(p['d']), wide=(7, cloth(p['a'], p['b'], p['t']))); o.legs(cloth(p['d'], dark(p['d'], .3)), solid(p['a']), 4); o.skirt(cloth(p['d'], dark(p['d'], .35), p['g'], 'feather', '#8a8ac0'), long=8, flare=1); o.sash(solid(p['g']), solid(p['x'])); [o.r.cube('body', (x, y, 1.9), (2, 2, 2), solid(p['m'], .8), .1, seed=100 + y) for x in (-3.4, 1.4) for y in (16, 20)]
    FT = feather('#3a3a50', '#12121c', '#7a4ab0'); o.r.bones2('wing{}', None, (2, 21, -2.4), (0, -34, 14)); o.r.pair('wing{}', (2, 12, -3.4), (9, 10, 1), FT, 0, seed=110); o.r.bones2('tip{}', 'wing{}', (11, 21, -3), (0, 26, -10)); o.r.pair('tip{}', (11, 8, -3.4), (8, 13, 1), FT, -.05, seed=111)
@outfit('yuki_onna', 'Quimono da Nevasca', 'Blizzard Kimono', 'legend', 'boss:yuki_onna', P(a='#ffffff', b='#b4d2f8', t='#6aa8ec', m='#8ac4f8', d='#4a7ac8', x='#4a7ac8', g='#e0f4ff', k='flake'))
def yuki(o, p):
    court(o, p); o.r.cube('body', (-3, 13, -4.4), (6, 5, 2), cloth(p['x'], dark(p['x'], .25)), 0, seed=120); o.r.bone('orbit', None, (0, 18, 0)); [o.r.cube('orbit', (x, y, z), (1, 4, 1), ice('#eafcff', '#6ac4f4'), .2, seed=121 + i) for i, (x, y, z) in enumerate(((9, 17, 0), (-10, 15, 1), (0, 18, -10), (-1, 14, 9)))]
@outfit('celestial_dragon', 'Vestes do Firmamento', 'Robes of the Firmament', 'legend', 'boss:celestial_dragon', P(a='#2a8ec0', b='#123a7a', t='#ffd870', m='#8af4ff', d='#0e2450', x='#e8a83a', g='#ffe08a', k='flower'))
def dragon(o, p):
    sc = scales(p['a'], p['b'], None, p['m']); rite(o, p); o.pad(sc, 7, 4, 21, metal(p['g'])); o.r.cube('body', (-4, 17, -2), (8, 7, 4), sc, .5, seed=130, front=(2, 2, ['GMMG', 'MWWM', 'GMMG'], P(G=p['g'], M=p['m'], W='#ffffff'))); o.r.bone('tail1', None, (0, 13, -3), (48, 0, 0)); o.r.cube('tail1', (-2, 2, -5), (4, 11, 4), sc, .1, seed=131); o.r.bone('tail1b', 'tail1', (0, 2, -3), (24, 0, 0)); o.r.cube('tail1b', (-1.5, -7, -4.5), (3, 9, 3), sc, 0, seed=132); o.r.cube('tail1b', (-3, -12, -3.5), (6, 6, 1), hair('#fff0c0', '#ff9a4a', 3), 0, seed=133)

# ---------- Adereços de cabeça (cabeça: x e z de -4 a 4, y de 24 a 32)
AC = {}
def acc(id_, pt, en, how):
    def deco(f): AC[id_] = (f, pt, en, how); return f
    return deco
GO = metal('#f0c850')
@acc('flower', 'Peônia no cabelo', 'Peony in Hair', 'free')
def a1(r): [r.cube('head', q, s, solid(c, .8), 0, seed=i) for i, (q, s, c) in enumerate((((-5.6, 28, -1), (2, 4, 4), '#f0708e'), ((-6, 29, 0), (2, 2, 2), '#ffd0dc'), ((-5.4, 25, 0), (1, 3, 1), '#f0c850'), ((-5.4, 26, 2), (1, 2, 1), '#f0c850')))]
@acc('hairpin', 'Grampos de ouro', 'Golden Hairpins', 'level:5')
def a2(r): r.cube('head', (-7, 30, -2), (14, 1, 1), GO, 0); r.pair('head', (6, 29, -2.5), (2, 3, 2), solid('#d8304a', .4, True)); r.pair('head', (6.5, 25, -2), (1, 4, 1), GO, -.2)
@acc('crown', 'Diadema da corte', 'Court Diadem', 'noble')
def a3(r): r.cube('head', (-4, 30, 3), (8, 2, 1), GO, .45); [r.cube('head', (x - .5, 32, 3.4), (1, h, 1), GO, .05, seed=x + 9) for x, h in ((-3, 2), (-1, 3), (1, 3), (3, 2))]; r.cube('head', (-1, 32, 3.2), (2, 5, 1), GO, .1); r.cube('head', (-1, 33, 3.6), (2, 2, 1), solid('#4ad8c8', .3, True), 0)
@acc('straw_hat', 'Chapéu de palha', 'Straw Hat', 'free')
def a4(r): ST = lambda s, x, y, W_, H, z: tone('#d8b868' if (x + y) % 3 else '#a88440', SIDE[s] * .6); r.cube('head', (-8, 30, -8), (16, 1, 16), ST, 0); r.cube('head', (-5, 31, -5), (10, 2, 10), ST, .1); r.cube('head', (-3, 33, -3), (6, 2, 6), ST, 0); r.pair('head', (4, 24, -1), (1, 7, 1), solid('#a83a2a'), -.2)
@acc('fox_mask', 'Máscara de raposa', 'Fox Mask', 'boss:kyuubi')
def a5(r):
    r.bone('mask', 'head', (0, 31, 4), (-34, 0, 14)); r.cube('mask', (-4, 27, 4.4), (8, 7, 1), solid('#fff8ee', .4), .1, front=(0, 0, ['R......R', 'RR....RR', '.R.YY.R.', 'KKR..RKK', '..K..K..', '.R....R.', '...KK...'], P(R='#d8402c', K='#2a1410', Y='#f8c850'))); r.cube('mask', (-1, 27, 5.4), (2, 2, 2), solid('#fff8ee', .4), 0); r.pair('mask', (2, 34, 4.4), (2, 3, 1), solid('#fff8ee', .4), .05, front=(0, 1, ['RR', 'RR'], P(R='#d8402c')))
@acc('fox_ears', 'Orelhas de raposa', 'Fox Ears', 'boss:kyuubi')
def a6(r): r.bones2('ear{}', 'head', (2.8, 32, 0), (0, 0, -12)); r.pair('ear{}', (1.4, 31.5, -1), (3, 4, 2), fur('#fff4e4', '#f0c890'), 0, front=(1, 1, ['R', 'R', 'R'], P(R='#e8806a'))); r.pair('ear{}', (2, 35.4, -.6), (2, 1, 1), solid('#d8503a'), .1)
@acc('oni_horns', 'Chifres de oni', 'Oni Horns', 'boss:shuten')
def a7(r): r.pair('head', (1.5, 31, 1.4), (2, 3, 2), horn('#ffe0a0', '#b0502a'), 0); r.pair('head', (2, 34, .8), (1, 3, 1), horn('#fff6d8', '#e0a050'), .2)
@acc('spider_comb', 'Pente da tecelã', "Weaver's Comb", 'boss:jorogumo')
def a8(r): r.cube('head', (-3, 31, -3), (6, 3, 1), solid('#2a1230', .4, True), .1); [r.cube('head', (x, 34, -3), (1, h, 1), GO, -.1, seed=x + 9) for x, h in ((-3, 2), (-1, 3), (0, 3), (2, 2))]; r.pair('head', (4, 26, -1), (1, 5, 1), solid('#d82850', .4, True), -.1)
@acc('tengu_mask', 'Máscara de tengu', 'Tengu Mask', 'boss:tengu')
def a9(r): r.bone('mask', 'head', (0, 31, 4), (-34, 0, -14)); r.cube('mask', (-4, 26, 4.4), (8, 8, 1), solid('#d0402e', .5), .1, front=(0, 0, ['WWW..WWW', 'KWW..WWK', '.YK..KY.', '........', '........', 'WW....WW', '.WWWWWW.', '..KKKK..'], P(W='#ffffff', K='#200808', Y='#ffe040'))); r.cube('mask', (-1, 29, 5.4), (2, 2, 6), solid('#e04a34', .5), 0)
@acc('ice_crown', 'Coroa de gelo', 'Ice Crown', 'boss:yuki_onna')
def a10(r): [r.cube('head', (x - .5, 31.4, z), (1, h, 1), ice('#e8fcff', '#6ac4f4'), .12, seed=x + 9) for x, z, h in ((-4, 1, 3), (-3, 3, 4), (-1, 3.4, 6), (0, 3.4, 8), (2, 3.4, 6), (3, 3, 4), (4, 1, 3))]
@acc('dragon_horns', 'Galhada do dragão', 'Dragon Antlers', 'boss:celestial_dragon')
def a11(r): AN = horn('#fff4c8', '#c88a30'); r.pair('head', (2, 31, -2), (2, 5, 2), AN); r.pair('head', (3, 35, -4), (1, 6, 1), AN, .2); r.pair('head', (4, 34, -2), (3, 1, 1), AN, .1); r.pair('head', (6, 35, -2), (1, 3, 1), AN, .1)
@acc('veil', 'Véu de núpcias', 'Wedding Veil', 'wed')
def a12(r): r.cube('head', (-4, 31, -4), (8, 1, 8), GO, .5); r.bone('veil', 'head', (0, 32, -4)); r.cube('veil', (-5, 14, -5.4), (10, 18, 1), cloth('#e8303a', '#a01020', '#ffd870', 'flower', '#ffd870'), 0); r.cube('head', (-1, 32, 2), (2, 3, 1), GO, .1); r.pair('head', (4.4, 26, 2), (1, 5, 1), solid('#ffd870', .4, True), -.2)

def build(id_, tn):
    f, pt, en, grp, how, pal = FN[id_]; o = Outfit(id_ if tn == 0 else f'{id_}_{tn}', 192); f(o, tint(pal, tn)); return o.r
def thumb(r, box=(26, 40), skin='#f0c8a0'):
    """Miniatura do modelo, com fundo transparente."""
    f = tempfile.mktemp('.png'); preview([r], f, W, scale=9, yaw=24, pitch=8, cols=1, cell=460); im = Image.open(f).convert('RGBA'); os.remove(f); bg = im.getpixel((0, 0)); im.putdata([(0, 0, 0, 0) if q == bg else q for q in im.getdata()]); im = im.crop(im.getbbox()); k = min(box[0] / im.width, box[1] / im.height); im = im.resize((max(1, int(im.width * k)), max(1, int(im.height * k))), Image.LANCZOS); im.putalpha(im.getchannel('A').point(lambda v: 255 if v > 110 else 0)); out = Image.new('RGBA', box); out.paste(im, ((box[0] - im.width) // 2, box[1] - im.height)); return out
if __name__ == '__main__':
    show = []; meta = []
    for id_, (f, pt, en, grp, how, pal) in FN.items():
        for t in range(3):
            r = build(id_, t); r.export(W)
            if t: os.remove(W.path(f'assets/{W.id}/rigs/{r.name}.json'))
            else: r0 = r
        # no ícone só entra um tipo de braço
        SKIN = '#f0c49c'; q = build(id_, 0); SKIN = '#ffffff'; keep = [c for c in q.cubes if not c['b'].endswith('_s')]; q.cubes = keep; q.name = 'icon_tmp'; q.export(W); W.tex(f'gui/outfit/{id_}', thumb(q)); show.append(r0); W.tr('outfit.akujo.' + id_, pt, en); meta.append(f'outfit {id_} {grp} {how}')
    for id_, (f, pt, en, how) in AC.items():
        r = Rig('acc_' + id_, 128); r.bone('head', None, (0, 24, 0)); f(r); r.export(W); W.tex(f'gui/outfit/acc_{id_}', thumb(r, (26, 26))); W.tr('accessory.akujo.' + id_, pt, en); meta.append(f'acc {id_} {how}')
    for x in ('rigs/icon_tmp.json', 'textures/entity/icon_tmp.png'): os.remove(W.path(f'assets/{W.id}/{x}'))
    for l in '''block.akujo_wardrobe.closet|Armário|Wardrobe
screen.akujo.wardrobe|Armário|Wardrobe
screen.akujo.closet.my_skin|Usar minha skin|Use my skin
screen.akujo.closet.my_skin_on|Minha skin|My skin
screen.akujo.closet.body0|Corpo: igual à skin|Body: same as skin
screen.akujo.closet.body1|Corpo: clássico|Body: classic
screen.akujo.closet.body2|Corpo: slim|Body: slim
screen.akujo.closet.armor_on|Armadura: aparece|Armor: shown
screen.akujo.closet.armor_off|Armadura: escondida|Armor: hidden
screen.akujo.closet.done|Pronto|Done
screen.akujo.closet.trial|Provando|Trying on
screen.akujo.closet.locked|Ainda não é sua. Clique para provar|Not yours yet. Click to try on
screen.akujo.closet.tone0|Tom original|Original tone
screen.akujo.closet.tone1|Tom da noite|Night tone
screen.akujo.closet.tone2|Tom da aurora|Dawn tone
msg.akujo.closet_gift|Você ganhou um armário. Coloque-o no chão e toque nele para trocar de roupa|You received a wardrobe. Place it and use it to change clothes
msg.akujo.new_piece|Nova peça no armário: %s|New piece in your wardrobe: %s
need.akujo.free|Disponível para todos|Available to everyone
need.akujo.simple|Seja do %s ou alcance 25 de amizade com %s|Belong to the %s or reach 25 friendship with %s
need.akujo.court|Seja da corte do %s (ou nível 6), ou alcance 50 de amizade com %s|Belong to the court of the %s (or level 6), or reach 50 friendship with %s
need.akujo.rite|Seja do %s e vença %s, ou alcance 80 de amizade com %s|Belong to the %s and defeat %s, or reach 80 friendship with %s
need.akujo.boss|Vença %s|Defeat %s
need.akujo.wed|Case-se|Get married
need.akujo.noble|Nasça nobre ou alcance o nível 15|Be born noble or reach level 15
need.akujo.level|Alcance o nível %s|Reach level %s'''.splitlines(): W.tr(*l.split('|'))
    # O bloco: laca, portas de treliça e puxadores de ouro
    def px(n, f): im = Image.new('RGBA', (16, 16)); [im.putpixel((x, y), rgb(f(x, y)) + (255,)) for x in range(16) for y in range(16)]; W.tex('block/' + n, im)
    def wd(x, y, c='#6e1c20'): return light(c, ((x * 7 + y // 3 * 11) % 5) * .035 + (.1 if x % 5 == 0 else 0)) if (x * 13 + y * 5) % 11 else dark(c, .12)
    def door(x, y, up):
        if x in (0, 15) or (up and y == 0) or (not up and y == 15): return '#3a1014'
        if x in (7, 8): return '#d8a840' if (y in (13, 14, 15) if up else y in (0, 1)) else '#2a0a0e'
        i = x if x < 7 else 15 - x
        if up and 2 <= y <= 11 and 2 <= i <= 5: return '#f4e4c0' if (i - 2) % 3 and (y - 2) % 3 else '#a83028'
        if not up and 4 <= y <= 12 and 2 <= i <= 5: return '#d8a840' if (i in (2, 5) or y in (4, 12)) else light('#8a2428', .08 if (i + y) % 2 else 0)
        return wd(x, y, '#8a2428')
    px('closet_top', lambda x, y: door(x, y, True)); px('closet_bottom', lambda x, y: door(x, y, False)); px('closet_side', lambda x, y: '#3a1014' if x in (0, 15) else wd(x, y)); px('closet_gold', lambda x, y: light('#d8a840', ((x + y) % 5) * .06))
    def el(a, b, t, **k): return {'from': a, 'to': b, 'faces': {f: {'texture': k.get(f, t)} for f in ('up', 'down', 'north', 'south', 'east', 'west')}}
    B = W.id + ':block/'
    for half in ('top', 'bottom'):
        e = [el([0, 0 if half == 'top' else 1, 2], [16, 14 if half == 'top' else 16, 15], '#s', north='#d'), el([6, 0, 1.4], [7, 3, 2], '#g') if half == 'bottom' and 0 else el([6, 1, 1.4], [7, 4, 2], '#g') if half == 'top' else el([6, 13, 1.4], [7, 15, 2], '#g'), el([9, 1, 1.4], [10, 4, 2], '#g') if half == 'top' else el([9, 13, 1.4], [10, 15, 2], '#g')]
        e.append(el([-.5, 13.5, 1], [16.5, 16, 15.5], '#s', north='#g') if half == 'top' else el([0, 0, 1.5], [16, 1.5, 15], '#g'))
        W.asset('models/block/closet_' + half, {'parent': 'minecraft:block/block', 'textures': {'particle': B + 'closet_side', 's': B + 'closet_side', 'd': B + 'closet_' + half, 'g': B + 'closet_gold'}, 'elements': e})
    W.asset('blockstates/closet', {'variants': {f'facing={d},half={hf}': {'model': B + 'closet_' + m_, **({'y': r_} if r_ else {})} for d, r_ in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for hf, m_ in (('upper', 'top'), ('lower', 'bottom'))}})
    i = Icon(); i.rect(6, 1, 26, 31, [(0, '#a83030'), (1, '#5a1418')], 1); i.rect(4, 0, 28, 4, [(0, '#f8d878'), (1, '#a8742a')], 1); [i.rect(x, 7, x + 7, 17, [(0, '#fff0d0'), (1, '#e8cc98')], .5) for x in (8, 17)]; [i.line([(x, 7), (x, 17)], '#a83028', .8) for x in (10.4, 12.8, 19.4, 21.8)]; [i.line([(8 + q, 12), (15 + q, 12)], '#a83028', .8) for q in (0, 9)]; i.line([(16, 4), (16, 30)], '#3a0c10', 1); [i.rect(x, 18, x + 1.6, 22, [(0, '#fff0a8'), (1, '#c8902a')], .5) for x in (13.6, 16.8)]
    W.tex('item/closet', i.out('#2a0a0e')); W.asset('models/item/closet', {'parent': 'minecraft:item/generated', 'textures': {'layer0': W.id + ':item/closet'}}); W.data('loot_table/blocks/closet', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': W.id + ':closet', 'conditions': [{'condition': 'minecraft:block_state_property', 'block': W.id + ':closet', 'properties': {'half': 'lower'}}]}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    W.tag('block', 'mineable/axe', [W.id + ':closet']); W.shaped('closet', ['PGP', 'PCP', 'PWP'], {'P': '#minecraft:planks', 'G': 'gold_ingot', 'C': 'chest', 'W': '#minecraft:wool'}, 'closet'); W.done(('#a83050', '#4a1030', 'flower', '#ffe898', '#ffffff'))
    open(W.path(f'assets/{W.id}/catalog.txt'), 'w').write('\n'.join(meta) + '\n')
    if len(sys.argv) > 1:
        for r in show: r.cubes = [c for c in r.cubes if not c['b'].endswith('_s')]
        preview(show, sys.argv[1], W, scale=6, cols=7, cell=230)
    print(len(FN), 'roupas,', len(AC), 'adereços')
