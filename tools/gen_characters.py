"""Pinta, pixel a pixel, as texturas 256x256 dos personagens (atlas 128x128 em densidade 2, como os blocos do pacote)."""
import math, os, random, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from art import *
OUT = os.path.join(os.path.dirname(__file__), '../mods/characters/src/main/resources/assets/akujo_characters/textures/entity')

# Cores: pele, cabelo (raiz, ponta), olhos, veste (topo, meio, barra), manga, faixa, fita, detalhe, forro, motivo
def C(hair, eye, robe, sash, ribbon, trim, mot, motc, inner='#fff6ea', sleeve=None, skin='#ffe6d3', gem='#d8414a', petal=('#ffd3df', '#ff8fb0'),
      hat=('#2b2430', '#5a4a3a'), male=False, **k):
    return dict(hair=hair, eye=eye, robe=robe, sash=sash, ribbon=ribbon, trim=trim, mot=mot, motc=motc, inner=inner, sleeve=sleeve or robe,
                skin=skin, gem=gem, petal=petal, hat=hat, male=male, **k)
CAST = {
 'reirin': C(('#17141f', '#3d3550'), '#d79a1f', ('#fff1c4', '#f6cf6a', '#e59a3c'), '#c9682f', ('#fff3d6', '#f7c98a'), '#d9a53a', 'butterfly', ('#fffaf0', '#f08a5a'), brow='soft', skin='#fff0e6'),
 'keigetsu': C(('#231318', '#5a2a2e'), '#c4702a', ('#f0563f', '#c9242c', '#6e0f22'), '#2b1a2a', ('#ffb27a', '#d8362f'), '#e8b04a', 'flame', ('#ffb347', '#ffe39a'), brow='sharp', freckles=True, skin='#fbdcc6', petal=('#ff8a6a', '#c9242c'), gem='#f0a030'),
 'gyoumei': C(('#12121c', '#30304a'), '#8a6a2a', ('#2f3560', '#20264a', '#101430'), '#b8862b', ('#e8c46a', '#a8762a'), '#e0b24a', 'dragon', ('#e8bf57', '#fff0b8'), male=True, brow='firm', skin='#fbdfca', gem='#3a6fc0'),
 'shinu': C(('#141a2e', '#33466e'), '#4f9ee0', ('#3b4f7a', '#2a3a5e', '#161f38'), '#6e7f9e', ('#9fc0e8', '#4a6ea8'), '#a9b6c8', 'cloud', ('#6f8fc0', '#c8d8ee'), male=True, brow='firm', skin='#f6dac6', hat=('#1c2338', '#3f5078'), gem='#6fc0f0'),
 'leelee': C(('#8e2f16', '#e07a3a'), '#5f8a3a', ('#ffe9d2', '#f0b48a', '#d9754a'), '#8a3a2a', ('#fff0dc', '#f0a070'), '#b5523a', 'flower', ('#fff4e4', '#d8484a'), brow='sharp', skin='#ffe2cc'),
 'tousetsu': C(('#1a1e30', '#46506e'), '#5a6fa0', ('#ffe6a4', '#e3b548', '#a8762a'), '#3a4668', ('#e4ecff', '#8fa3d0'), '#4a5a88', 'cloud', ('#fff4cc', '#c98a2a'), brow='firm', skin='#fff0ea', gem='#8fb4f0', petal=('#e8f0ff', '#a8c0f0')),
 'seika': C(('#6a4522', '#d6a45a'), '#b98a2a', ('#ffffff', '#f3e6c2', '#cfa24a'), '#a8752a', ('#fffbe8', '#ecd08a'), '#d0a040', 'peony', ('#f0cf7a', '#fffdf2'), brow='sharp', gem='#f0d060', petal=('#fff8e0', '#e8c060')),
 'houshun': C(('#7a6aa8', '#d8c6f2'), '#7a6ad0', ('#e6ecff', '#9fb6ee', '#5a72c4'), '#7a5ab0', ('#f4eaff', '#b8a0e8'), '#5f7ad0', 'flower', ('#ffffff', '#ffd6f0'), brow='soft', gem='#8a7af0', petal=('#f0e4ff', '#b090e8')),
 'kasui': C(('#0f1118', '#2c3444'), '#6a8aa8', ('#5a647c', '#2f3546', '#14161f'), '#8fa3bc', ('#dce8f4', '#7a90ac'), '#a8b8cc', 'wave', ('#8fa8c4', '#dfeaf4'), brow='firm', skin='#fff2ec', gem='#a8d0f0', petal=('#eaf4ff', '#a0bcd8')),
 'kenshuu': C(('#2a1c18', '#5a4030'), '#a8701a', ('#f8d880', '#d89a2a', '#8a4f12'), '#8a1f24', ('#ffe9b0', '#e0a030'), '#fff0b8', 'peony', ('#ffe9a0', '#c8402a'), brow='firm', gem='#d03030', petal=('#ffdf90', '#e08a20')),
 'gabi': C(('#20121a', '#5a2438'), '#a83a3a', ('#d84a50', '#9e1c2b', '#4a0a20'), '#e0a050', ('#ffd0a0', '#c04040'), '#f0b45a', 'peony', ('#f08a70', '#ffd890'), brow='soft', gem='#e03a50', petal=('#ff9a90', '#b01830')),
 'unran': C(('#241a16', '#5e4030'), '#c06a2a', ('#c08a5a', '#8a5a3a', '#5a3826'), '#a83a26', ('#e0a070', '#a84a30'), '#6a3a26', 'bamboo', ('#d8a878', '#5f3a22'), male=True, brow='sharp', skin='#e6b48c', inner='#e8d8b8', legs=True),
 'keikou': C(('#1c1614', '#4e3a2a'), '#a8761f', ('#f0c050', '#c98a24', '#7a4a14'), '#5a2a1a', ('#ffe0a0', '#c07a2a'), '#6a3a1a', 'cloud', ('#ffe08a', '#a8621a'), male=True, brow='firm', skin='#efc6a4', hat=('#5a3a1e', '#a8762e')),
 'keishou': C(('#26304e', '#7a90c4'), '#b8882f', ('#fff0c0', '#ecc868', '#b88a34'), '#4a5f8f', ('#e0eaff', '#8fa8d8'), '#4a5f8f', 'cloud', ('#ffffff', '#7a94c8'), male=True, brow='soft', skin='#ffe8d8', gem='#7aa0e8'),
}
def lady(a, b, c, s, m, h): return C(h, '#6a4a3a', (a, b, c), s, (light(b, .6), b), dark(b, .3), m, (light(a, .6), c), brow='soft')
CAST.update({
 'court_lady_0': lady('#f8dfe4', '#dba3b2', '#a86478', '#6a8f86', 'flower', ('#1c1418', '#443038')),
 'court_lady_1': lady('#dff0ea', '#9cc4b8', '#5a8a80', '#a8607a', 'bamboo', ('#20180f', '#55402a')),
 'court_lady_2': lady('#efe6f8', '#b9a4d4', '#77609c', '#d0a050', 'butterfly', ('#141420', '#3a3a58')),
})
for i, (r, h) in enumerate(((('#46597e', '#33415e', '#1b2438'), ('#1c2338', '#4a5f8a')), (('#5a4a6a', '#40344e', '#221a2c'), ('#241a30', '#5f4a78')), (('#3f5f5e', '#2c4645', '#162827'), ('#142a2a', '#3f706c')))):
    CAST[f'eagle_guard_{i}'] = C(('#15131a', '#38303c'), ('#5a4030', '#4a5a6a', '#6a5020')[i], r, '#a8843a', ('#e0c070', '#8a6a2a'), '#b08d3c', 'cloud', (light(r[0], .3), '#c8a850'), male=True, brow='firm', skin=('#f0cdb0', '#e2b590', '#f6dac6')[i], hat=h)
for i, r in enumerate((('#c8a878', '#9c7a52', '#6a4e32'), ('#a8b088', '#77865a', '#4c5838'), ('#b89a90', '#8a665c', '#5a4038'))):
    CAST[f'southern_villager_{i}'] = C(('#231a14', '#5a4430'), '#5a3a22', r, dark(r[2], .2), (light(r[0], .4), r[1]), r[2], 'bamboo', (light(r[0], .3), r[2]), male=True, brow='soft', skin=('#e0ae86', '#d6a078', '#ebc09c')[i], inner='#efe2c8', hat=('#a8843e', '#ecd08a'), straw=True)
for i, r in enumerate((('#8ec0a4', '#5e8a72', '#365a48'), ('#c8a0c0', '#8a5f84', '#573a55'), ('#e0b070', '#b07a38', '#70481c'))):
    CAST[f'merchant_{i}'] = C(('#2a2020', '#5a4a44'), '#6a4a2a', r, '#7a3a20', ('#ffe6b0', '#d09a40'), '#d9a53a', 'coin', ('#f0d070', '#fff0c0'), male=True, brow='soft', skin='#f0cdb0', hat=(dark(r[2], .3), r[1]))


# Gente das estradas e das vilas
for i, (r, h) in enumerate(((('#f0d8a8', '#b8743a', '#6e3a1e'), ('#2a1a14', '#5a3a28')), (('#dce8d0', '#7a9a6a', '#3e5a3a'), ('#1e1814', '#4a3628')), (('#e8d0dc', '#a86a86', '#5e3048'), ('#241420', '#543848')))):
    CAST[f'innkeeper_{i}'] = C(h, '#6a4a2a', r, '#8a2a1e', ('#fff0d8', '#e0b080'), '#7a3a20', 'flower', (light(r[0], .4), r[2]), brow='soft', skin='#fbe0c8')
for i, r in enumerate((('#a8b0b8', '#6e7a88', '#3a434e'), ('#c0a888', '#86694c', '#4e3a28'), ('#98a890', '#5e7058', '#333f32'))):
    CAST[f'traveler_{i}'] = C(('#1e1a1a', '#4a4040'), '#5a4a3a', r, dark(r[2], .2), (light(r[0], .4), r[1]), '#8a5a34', 'cloud', (light(r[0], .3), r[2]), male=True, brow='firm', skin='#e8c09c', inner='#e8dcc4', hat=('#9a7a3c', '#e0c480'), straw=True)
CLANS = [('kou', ('#ffe9a8', '#dca43a', '#8a5a18'), '#8a3a1e', 'coin'), ('shu', ('#f08a70', '#b8303a', '#5e1220'), '#2a1a22', 'flame'), ('kin', ('#fffaea', '#e0cc98', '#a88440'), '#9a6a24', 'peony'), ('ran', ('#a8c4f0', '#4a70b8', '#22386e'), '#6a4a9a', 'bamboo'), ('gen', ('#9aa8c0', '#4a566e', '#1e2432'), '#8a9ab4', 'wave')]
for i, (k, r, sash, mt) in enumerate(CLANS):
    CAST[f'clan_man_{i}'] = C((('#1c1614', '#4a3a30'), ('#241414', '#5a3030'), ('#3a2818', '#7a5630'), ('#1a1c28', '#424a66'), ('#121418', '#3a404c'))[i], '#5a4028', r, sash, (light(r[0], .3), r[1]), dark(r[2], .1), mt, (light(r[0], .3), r[2]), male=True, brow='firm', skin=('#efcaa6', '#e6b490', '#f4d8bc', '#ecc8a8', '#f2d6c4')[i])
    CAST[f'clan_woman_{i}'] = C((('#201814', '#54402e'), ('#2a1416', '#6a2e2c'), ('#5a3c1e', '#b08848'), ('#262440', '#6a68a0'), ('#14161c', '#3c4452'))[i], ('#8a5a20', '#a04a2a', '#a07a2a', '#5a6ac0', '#5a7a94')[i], (light(r[0], .3), light(r[1], .15), r[2]), sash, (light(r[0], .6), r[0]), r[2], mt, ('#ffffff', r[2]), brow='soft', skin=('#ffe6d0', '#fcdcc4', '#fff0e4', '#ffeadc', '#fff2ec')[i])

SUIT_M = [(('#3a2414', '#8a5a2c'), '#c08a2a', ('#fff0b8', '#e8a83a', '#8a4a12'), '#5a7a3a', 'coin', '#f2cca8'), (('#1c0e12', '#7a1e22'), '#e05a2a', ('#5a2028', '#8a1a22', '#2a0a12'), '#e8a040', 'flame', '#eebc98'),
          (('#8a6a3a', '#f0dca0'), '#a87a2a', ('#ffffff', '#efe0b4', '#c09440'), '#8a2a3a', 'peony', '#ffe8d8'), (('#1e2a4a', '#5a7ac0'), '#3a8a6a', ('#c8dcfa', '#3a62b0', '#1a2c60'), '#7a5ab0', 'bamboo', '#ffe4d2'), (('#c8d4e4', '#ffffff'), '#5aa0d0', ('#5a6a86', '#2a3448', '#10141f'), '#a8c4e0', 'wave', '#f6e0d4')]
SUIT_F = [(('#4a2a16', '#b8783a'), '#8a6a1a', ('#fff4c8', '#f0b84a', '#b86a1e'), '#7a3a1e', 'flower', '#f4d0ac'), (('#5a1418', '#e05a34'), '#d87a2a', ('#ffd0a0', '#e0482e', '#7a1020'), '#2a1a2a', 'flame', '#ffe0cc'),
          (('#6a4a2a', '#f2d68a'), '#b8862a', ('#fffdf4', '#f4dca0', '#d09a3a'), '#c04a5a', 'peony', '#fff0e6'), (('#2a2450', '#8a7ad0'), '#6a5ad0', ('#dfe8ff', '#6a8ae0', '#3a3a8a'), '#4a8a6a', 'butterfly', '#ffeadc'), (('#a8b8d0', '#f4faff'), '#4a90c0', ('#e8f4ff', '#7a94bc', '#2a3a58'), '#c8e0f4', 'wave', '#fff4f0')]
for i, (k, r, sash, mt) in enumerate(CLANS):
    H = (('#2a1c14', '#6a4a30'), ('#241012', '#6a2624'), ('#4a3418', '#a88040'), ('#1c2038', '#4a5a90'), ('#1a1e28', '#4a566a'))[i]; sk = ('#f0caa6', '#eab894', '#f8dcc2', '#f0ceb0', '#f4dcce')[i]; E_ = ('#7a5a20', '#9a4a2a', '#9a7428', '#4a5ab0', '#4a7a9a')[i]
    CAST[f'father_{i}'] = C((mix(H[0], '#6a6a6a', .25), mix(H[1], '#9a9a9a', .35)), E_, (r[1], dark(r[1], .2), dark(r[2], .2)), sash, (light(r[0], .3), r[1]), dark(r[2], .1), mt, (light(r[0], .2), r[2]), male=True, brow='firm', skin=dark(sk, .06))
    CAST[f'mother_{i}'] = C(H, E_, (light(r[0], .2), r[1], r[2]), dark(r[2], .1), (light(r[0], .5), r[0]), r[2], 'flower', ('#ffffff', light(r[0], .3)), brow='soft', skin=light(sk, .3))
    CAST[f'brother_{i}'] = C(H, E_, (r[0], mix(r[0], r[2], .4), r[2]), sash, (light(r[0], .3), r[1]), dark(r[2], .2), mt, (light(r[0], .5), r[2]), male=True, brow='sharp', skin=sk)
    CAST[f'sister_{i}'] = C(H, E_, (light(r[0], .5), light(r[1], .25), r[1]), r[2], (light(r[0], .6), r[1]), r[1], 'butterfly', ('#ffffff', r[2]), brow='soft', skin=light(sk, .4))
    CAST[f'grandmother_{i}'] = C(('#8a8a90', '#e0e0e4'), E_, (mix(r[0], '#b0a8a8', .4), mix(r[1], '#8a8088', .45), mix(r[2], '#4a4450', .4)), dark(r[2], .2), (r[0], r[1]), dark(r[1], .3), mt, (light(r[0], .2), r[2]), brow='soft', skin=mix(sk, '#d8b8a0', .4))
    a, e, q, sa, mm, z = SUIT_M[i]; CAST[f'suitor_man_{i}'] = C(a, e, q, sa, (light(q[0], .3), sa), light(q[1], .4), mm, (light(q[0], .5), q[2]), male=True, brow='firm', skin=z, gem=e)
    a, e, q, sa, mm, z = SUIT_F[i]; CAST[f'suitor_woman_{i}'] = C(a, e, q, sa, (light(q[0], .5), q[1]), dark(q[1], .1), mm, ('#ffffff', q[2]), brow='soft', skin=z, gem=e, petal=(light(q[0], .3), q[1]))

import colorsys
Z = 2  # pixels por unidade
def shade(c, k):
    """k < 0 escurece puxando para o violeta, k > 0 clareia puxando para o amarelo."""
    r, g, b = (v / 255 for v in rgb(c)); h, s, v = colorsys.rgb_to_hsv(r, g, b)
    if k < 0: v *= 1 + k * .15; s = min(1, s * (1 - k * .06)); t = .74
    else: v = min(1, v * (1 + k * .10) + k * .012); s *= 1 - k * .10; t = .13
    d = ((t - h + .5) % 1) - .5; h = (h + d * min(.05 * abs(k), abs(d) and .05 * abs(k))) % 1 if s > .05 else h
    return tuple(int(round(x * 255)) for x in colorsys.hsv_to_rgb(h, s, v))
BAYER = ((0, 2), (3, 1))
BIT = {'flower': ('.#.#.', '##o##', '.ooo.', '##o##', '.#.#.'), 'peony': ('.###.', '#o#o#', '##o##', '#o#o#', '.###.'), 'butterfly': ('#...#', '##o##', '.#o#.', '##o##', '.....'), 'flame': ('..#..', '.##..', '.#o#.', '#oo#.', '.##..'), 'cloud': ('.##..', '#..#.', '##.##', '#####', '.....'), 'wave': ('.###.', '#...#', '#.#.#', '#.#.#', '.....'), 'coin': ('.###.', '#o.o#', '#...#', '#o.o#', '.###.'), 'bamboo': ('#...#', '.#.#.', '#.#.#', '.###.', '..#..'), 'dragon': ('.##.#', '#..##', '#.o..', '.##..', '...##')}

class Skin:
    def __init__(self, seed): self.im = Image.new('RGBA', (256, 256), (0, 0, 0, 0)); self.px = self.im.load(); self.r = random.Random(seed)
    def set(self, x, y, c, a=255): self.px[x, y] = tuple(c[:3]) + (a,)
    def faces(self, u, v, w, h, d):
        """Retângulos (x, y, largura, altura) de cada face no desdobramento padrão."""
        q = lambda a, b, c, e: (int(a * Z), int(b * Z), int(c * Z), int(e * Z))
        return dict(front=q(u + d, v + d, w, h), right=q(u, v + d, d, h), left=q(u + d + w, v + d, d, h), back=q(u + 2 * d + w, v + d, w, h), top=q(u + d, v, w, d), bottom=q(u + d + w, v, w, d))
    def tone(self, rect, col, level, dither=True):
        """col(x, y) devolve a cor base; level(x, y) o tom. O meio-tom é resolvido em xadrez, como em pixel art."""
        X, Y, W, H = rect
        for y in range(H):
            for x in range(W):
                k = level(x, y); f = math.floor(k); k = f + (1 if (k - f) * 4 > BAYER[y % 2][x % 2] + .5 else 0) if dither else round(k); self.set(X + x, Y + y, shade(col(x, y), k))
    def stamp(self, rect, kind, x, y, a, b):
        X, Y, W, H = rect
        for j, row in enumerate(BIT[kind]):
            for i, ch in enumerate(row):
                if ch != '.' and 0 <= x + i < W and 0 <= y + j < H: self.set(X + x + i, Y + y + j, rgb(a) if ch == '#' else rgb(b))
SIDE = dict(front=0, right=-.7, left=-.7, back=-.4, top=1, bottom=-2.5)

def ramp(stops, t):
    t = min(1, max(0, t)) * (len(stops) - 1); i = min(len(stops) - 2, int(t)); return mix(stops[i], stops[i + 1], t - i)

def cloth(k, box, c, t0, t1, seed, motifs=0, hem=0, folds_=True, stops=None):
    """Tecido em degradê com dobras, bordado e barra."""
    f = k.faces(*box); stops = stops or c['robe']; r = random.Random(seed)
    for side, rect in f.items():
        W, H = rect[2:]
        if not W or not H: continue
        fold = [0] * W
        if folds_:
            x = r.randint(0, 2)
            while x < W: fold[x] = -1.1; fold[min(W - 1, x + 1)] = .8; x += r.randint(4, 6)
        flat = side in ('top', 'bottom')
        k.tone(rect, lambda x, y: ramp(stops, t0 if side == 'top' else t1 if side == 'bottom' else t0 + (t1 - t0) * y / max(1, H - 1)), lambda x, y: SIDE[side] + (0 if flat else fold[x] * (.4 + .6 * y / H)) - (.8 if x in (0, W - 1) and not flat else 0))
        if not flat:
            for _ in range(motifs * W // 10):
                k.stamp(rect, c['mot'], r.randint(0, max(0, W - 5)), r.randint(1, max(1, H - 6 - hem)), *c['motc'])
            for y in range(H - hem, H):
                for x in range(W): k.set(rect[0] + x, rect[1] + y, shade(c['trim'], 2 if y == H - hem else (-1 if (x // 2 + y) % 2 else .5)))

def hairy(k, rect, c, seed, side=0, tip=False, shine=True, tips=0):
    X, Y, W, H = rect; r = random.Random(seed); col = [r.choice((-1.3, -.5, 0, 0, .6)) for _ in range(W)]
    k.tone(rect, lambda x, y: mix(c['hair'][0], c['hair'][1], .15 + .7 * y / max(1, H - 1) if tip else .3), lambda x, y: side + col[x] + (2.2 if shine and abs(y - H * .28 - (x % 3) * .6) < 1.1 else 0))
    for x in range(W):  # pontas irregulares
        for y in range(H - r.randint(0, tips) if tips else H, H): k.px[X + x, Y + y] = (0, 0, 0, 0)

BANGS = {'parted': (3, 9, 7, 6, 5, 4, 3, 3, 3, 3, 4, 5, 6, 7, 9, 3), 'full': (8, 6, 7, 5, 6, 6, 5, 6, 5, 6, 6, 5, 6, 7, 6, 8), 'swept': (9, 7, 6, 6, 5, 5, 4, 5, 4, 4, 3, 4, 5, 6, 7, 8), 'short': (6, 5, 5, 4, 5, 4, 4, 5, 4, 4, 5, 4, 4, 5, 5, 6)}
STYLE = dict(reirin='parted', keigetsu='full', gyoumei='parted', shinu='swept', leelee='swept', tousetsu='parted', seika='full', houshun='full', kasui='parted', kenshuu='parted', gabi='parted', unran='swept', keikou='short', keishou='parted')

def head(k, c, name, seed):
    f = k.faces(0, 0, 8, 8, 8); skin = c['skin']; fem = not c['male']
    for side in ('front', 'right', 'left', 'back', 'bottom', 'top'): k.tone(f[side], lambda x, y: skin, lambda x, y: SIDE[side] * .5 + (-.9 if y > 14 and side != 'top' else 0), False)
    for side in ('back', 'top'): hairy(k, f[side], c, seed + len(side), SIDE[side] * .4, shine=side != 'top')
    X, Y = f['front'][:2]; P = lambda x, y, col: k.set(X + x, Y + y, rgb(col))
    for side in ('right', 'left'):  # costeleta e orelha
        x0, y0 = f[side][:2]
        for y in range(16):
            for x in range(16):
                near = x if side == 'left' else 15 - x
                if y < 5 or near > 7 or (near > 5 and y < 9): k.set(x0 + x, y0 + y, shade(c['hair'][0], -.5 if (x + y) % 3 else .4))
        for y in (8, 9, 10): ex = 5 if side == 'left' else 10; k.set(x0 + ex, y0 + y, shade(skin, -1.5 if y != 9 else -.4))
    for x in range(16):  # raiz do cabelo e sombra da franja
        for y in range(3): P(x, y, shade(c['hair'][0], 0))
        P(x, 5, shade(skin, -1)) if 1 < x < 14 else None
    iris = c['eye']; lash = shade(c['hair'][0], -2); white = (252, 250, 252); brow = mix(c['hair'][0], skin, .15)
    for s_ in (0, 1):
        m_ = (lambda x: x) if s_ == 0 else (lambda x: 15 - x)
        if fem:
            for x in (2, 3, 4, 5): P(m_(x), 7, lash)
            P(m_(2), 8, lash); 
            for y in (8, 9, 10): P(m_(3), y, white); P(m_(4), y, shade(iris, (-3, -1, 1)[y - 8])); P(m_(5), y, shade(iris, (-2, 0, 2)[y - 8]))
            P(m_(4) if s_ == 0 else m_(5), 8, white); P(m_(3), 10, shade(skin, -.8)); [P(m_(x), 11, shade(skin, -1.2)) for x in (4, 5)]
            for x in ((3, 4, 5) if c['brow'] != 'soft' else (3, 4)): P(m_(x), 5 if c['brow'] == 'soft' else (4 if x == 3 else 5), brow)
            for x in (2, 3): P(m_(x), 12, mix(skin, '#f07a78', .45))
            P(m_(1), 12, mix(skin, '#f07a78', .25))
        else:
            for x in (3, 4, 5): P(m_(x), 7, lash)
            for y in (8, 9): P(m_(3), y, white); P(m_(4), y, shade(iris, (-2, .5)[y - 8])); P(m_(5), y, shade(iris, (-1, 1.5)[y - 8]))
            P(m_(4) if s_ == 0 else m_(5), 8, shade(iris, 4))
            for x in (2, 3, 4, 5): P(m_(x), 5 if (x > 2 or c['brow'] == 'soft') else 4, brow)
    P(7, 11, shade(skin, -1.4)); P(8, 11, shade(skin, -.7))
    lip = '#c85a58' if c['male'] else '#d83a50'
    if fem: P(7, 13, lip); P(8, 13, lip); P(6, 13, shade(skin, -1.2)); P(9, 13, shade(skin, -1.2)); P(7, 14, mix(skin, lip, .35)); P(8, 14, mix(skin, lip, .35))
    else: [P(x, 13, mix(skin, '#7a3a34', .6)) for x in (6, 7, 8, 9)]
    if c.get('freckles'): [P(x, y, mix(skin, '#a85a34', .6)) for x, y in ((3, 11), (5, 12), (4, 13), (10, 12), (12, 11), (11, 13), (6, 11), (9, 12))]
    if fem and not name.startswith(('innkeeper', 'leelee', 'clan')): [P(x, y, c['gem']) for x, y in ((7, 4), (8, 4), (7, 3), (8, 3))]; P(7, 5, '#f0c860'); P(8, 5, '#f0c860')
    # camada externa: franja e volume
    g = k.faces(32, 0, 8, 8, 8)
    for side in ('top', 'back', 'right', 'left'): hairy(k, g[side], c, seed + 9 + len(side), SIDE[side] * .5 + .3)
    for side in ('right', 'left'):
        x0, y0 = g[side][:2]
        for x in range(16):
            near = x if side == 'left' else 15 - x
            for y in range(16):
                if y > (7 if near < 3 else 9 if near < 6 else 16): k.px[x0 + x, y0 + y] = (0, 0, 0, 0)
    bang = BANGS[STYLE.get(name, 'parted' if fem else 'short')]; x0, y0 = g['front'][:2]; r = random.Random(seed)
    for x in range(16):
        n = bang[x]; t = r.choice((-.8, 0, .5))
        for y in range(16):
            if y < n: k.set(x0 + x, y0 + y, shade(mix(c['hair'][0], c['hair'][1], .1 + y * .07), t + (2.2 if y == 2 + (x % 3 == 0) else 0) - (1.2 if y == n - 1 else 0)))
            else: k.px[x0 + x, y0 + y] = (0, 0, 0, 0)

def body(k, c, seed):
    cloth(k, (16, 16, 8, 12, 4), c, 0, .45, seed, 1); cloth(k, (16, 32, 8, 12, 4), c, 0, .45, seed + 1, 1); f = k.faces(16, 32, 8, 12, 4); X, Y = f['front'][:2]
    for layer in (k.faces(16, 16, 8, 12, 4)['front'], f['front']):
        X, Y = layer[:2]
        for y in range(18):  # gola cruzada: forro, debrum e pele
            a, b = 4 + y * .42, 11 - y * .42
            for x in range(16):
                if a + 1 < x < b - 1 and y < 4: k.set(X + x, Y + y, shade(c['skin'], -.6))
                elif a <= x <= b and y < 9: k.set(X + x, Y + y, shade(c['inner'], -.8 if (x + y) % 5 == 0 else 0))
                if abs(x - a + .5) < 1.2 or (abs(x - b - .5) < 1.2 and y < 9): k.set(X + x, Y + y, shade(c['trim'], 1.2 if abs(x - a) < .8 else -.6))
    X, Y = f['back'][:2]; [k.set(X + x, Y + y, shade(c['trim'], -.5 * y)) for x in range(3, 13) for y in range(2)]; k.stamp(f['back'], c['mot'], 5, 6, *c['motc'])

def patch(k, u, v, w, h, fn): [k.set(int(u * Z) + x, int(v * Z) + y, fn(x, y)) for x in range(int(w * Z)) for y in range(int(h * Z))]

def paint(name, c):
    seed = sum(map(ord, name)); k = Skin(seed); fem = not c['male']; r = c['robe']; aw = 3 if fem else 4
    head(k, c, name, seed); body(k, c, seed)
    # braços: manga até o punho, mão no fim
    for v_, s0 in ((16, 0), (32, 1)):
        cloth(k, (40, v_, aw, 12, 4), c, 0, .55, seed + 3 + s0, 1); f = k.faces(40, v_, aw, 12, 4)
        for side in ('front', 'right', 'left', 'back'):
            X, Y, W, H = f[side]
            for x in range(W):
                for y in range(19, 24): k.set(X + x, Y + y, shade(c['skin'], SIDE[side] * .6 - (1 if y == 23 else 0))) if v_ == 16 else k.px.__setitem__((X + x, Y + y), (0, 0, 0, 0))
                for y in (17, 18): k.set(X + x, Y + y, shade(c['trim'], 1 if y == 17 else -.8))
        X, Y, W, H = f['bottom']; [k.set(X + x, Y + y, shade(c['skin'], -.6)) if v_ == 16 else k.px.__setitem__((X + x, Y + y), (0, 0, 0, 0)) for x in range(W) for y in range(H)]
    # pernas: calça e bota
    cloth(k, (0, 16, 4, 12, 4), c, 0, 1, seed + 5, 0, stops=(dark(r[2], .15), dark(r[2], .3))); f = k.faces(0, 16, 4, 12, 4)
    for side in ('front', 'right', 'left', 'back'): X, Y, W, H = f[side]; [k.set(X + x, Y + y, shade('#3a2620' if y < 22 else '#e4d8c4', (1 if y == 14 else SIDE[side]))) for x in range(W) for y in range(14, 24)]
    # saias
    if fem: cloth(k, (64, 0, 9, 4, 5), c, .3, .55, seed + 6, 1); cloth(k, (64, 10, 10, 4, 7), c, .55, .8, seed + 7, 2); cloth(k, (64, 22, 12, 4, 9), c, .8, 1, seed + 8, 2, 3)
    else: cloth(k, (64, 0, 9, 6, 5), c, .45, .75, seed + 6, 1, 0 if not (c.get('legs') or c.get('straw')) else 2); cloth(k, (64, 12, 10, 6, 6), c, .75, 1, seed + 7, 2, 3)
    cloth(k, (64, 36, 5, 5, 7), c, .3, .7, seed + 9, 1, 2)
    X, Y, W, H = k.faces(64, 36, 5, 5, 7)['bottom']; [k.set(X + x, Y + y, shade(c['trim'], 0) if x in (0, W - 1) or y in (0, H - 1) else shade(ramp(r, .75), -.6 if (x + y) % 2 else 0)) for x in range(W) for y in range(H)]
    for box, tips in (((88, 36, 8, 14, 2), 4), ((108, 36, 7, 8, 2), 5), ((64, 50, 2, 9, 2), 4), ((72, 50, 5, 4, 4), 0), ((90, 50, 3, 3, 3), 0)):
        for side, rect in k.faces(*box).items():
            if rect[2] and rect[3]: hairy(k, rect, c, seed + box[0] + len(side), SIDE[side] * .5, True, side != 'bottom', tips if side in ('front', 'back', 'left', 'right') else 0)
    patch(k, 100, 62, 8, 8, lambda x, y: shade(mix(c['hair'][0], c['hair'][1], .25), (1.8 if y == 2 else (x * 7 % 3 - 1) * .8)))
    patch(k, 112, 50, 8, 8, lambda x, y: shade('#e8b840', (2.5, 1.2, 0, -.8, .6, -1.5)[(x + y) % 6])); patch(k, 120, 50, 8, 8, lambda x, y: shade(c['gem'], (3 if (x % 4, y % 4) == (0, 0) else 0 if y % 4 < 2 else -1.5)))
    patch(k, 112, 58, 8, 4, lambda x, y: shade(mix(c['petal'][0], c['petal'][1], (y % 6) / 5), 1 if (x + y) % 4 == 0 else 0)); patch(k, 120, 58, 8, 4, lambda x, y: shade(c['trim'], 1.2 if y % 4 == 0 else -.6 if (x // 2 + y) % 3 == 0 else 0))
    patch(k, 112, 62, 16, 8, lambda x, y: shade(mix(c['petal'][0], c['petal'][1], (y % 10) / 9), 1 if (x + y) % 4 == 0 else 0)); patch(k, 120, 62, 8, 10, lambda x, y: shade(c['trim'], 1.2 if y % 4 == 0 else -.6 if (x // 2 + y) % 3 == 0 else 0))
    patch(k, 0, 64, 14, 18, lambda x, y: shade(mix(c['ribbon'][0], c['ribbon'][1], y / 35), (1 if x % 5 == 0 else -.8 if x % 5 == 3 else 0)))
    patch(k, 0, 50, 14, 6, lambda x, y: shade(c['sash'], 2 if y == 0 else -1.5 if y == 4 else (.8 if (x // 2) % 3 == y % 3 else -.3))); patch(k, 0, 58, 8, 6, lambda x, y: shade(c['skin'], 0 if (x + y) % 5 else -.4)); patch(k, 8, 58, 8, 6, lambda x, y: shade(mix(c['hair'][0], '#201418', .5), 1 if x % 5 == 0 else -.5))
    cloth(k, (0, 84, 10, 18, 1), c, .2, 1, seed + 12, 3, 4)
    h = c['hat']; straw = c.get('straw')
    for box in ((24, 64, 9, 4, 9), (60, 62, 5, 3, 5), (64, 72, 15, 1, 15), (24, 78, 9, 3, 9), (80, 62, 5, 4, 5)):
        for side, rect in k.faces(*box).items():
            X, Y, W, H = rect
            if straw: k.tone(rect, lambda x, y: h[1], lambda x, y: SIDE[side] * .4 + ((-1.5 if (int(math.hypot(x - W / 2, y - H / 2)) % 4 == 0) else 0) if side in ('top', 'bottom') else -1 if y % 3 == 0 else 0) + ((x * 5 + y * 3) % 7 == 0) * .8)
            else: k.tone(rect, lambda x, y: mix(h[1], h[0], y / max(1, H)), lambda x, y: SIDE[side] * .5 + (1.4 if (y + (x // 4 % 2) * 2) % 4 == 0 else -.5 if x % 4 == 0 else 0))
    # tira o que sobrou fora do atlas usado e salva
    k.im.save(f'{OUT}/{name}.png', optimize=True)
    mc = f'{OUT}/{name}.png.mcmeta'
    if os.path.exists(mc): os.remove(mc)

os.makedirs(OUT, exist_ok=True)
from multiprocessing import Pool
if __name__ == '__main__':
    with Pool() as p: p.starmap(paint, CAST.items())
    print(len(CAST), 'texturas de personagens')
