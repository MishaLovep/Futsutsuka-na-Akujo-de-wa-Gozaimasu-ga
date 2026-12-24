"""Gera as texturas 512x512 dos personagens (rosto, cabelo, vestes)."""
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

def img(w, h, stops): return gradient(w * SS, h * SS, stops)

def face(c, mode):
    """mode: 0 normal, 1 piscando, 2 falando"""
    W, H = 256, 96; s = SS
    im = img(W, H, [(0, light(c['skin'], .1)), (.6, c['skin']), (1, dark(c['skin'], .10))])
    # sombra sob a franja e nas laterais
    a = np.asarray(im).astype(float); x = np.abs(np.linspace(-1, 1, W * s))[None, :, None]; y = np.linspace(0, 1, H * s)[:, None, None]
    k = .16 * np.clip((x - .26) / .2, 0, 1) + .10 * np.clip((.5 - y) / .2, 0, 1); a *= 1 - k * np.array([.45, 1, 1.05])
    im = Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGB')
    # rubor
    bl = Image.new('L', im.size, 0); d = ImageDraw.Draw(bl)
    for k in (-1, 1): d.ellipse([(128 + k * 22 - 8) * s, 66 * s, (128 + k * 22 + 8) * s, 76 * s], fill=90 if c['male'] else 150)
    im.paste(Image.new('RGB', im.size, (244, 130, 120)), (0, 0), bl.filter(ImageFilter.GaussianBlur(4 * s)))
    d = ImageDraw.Draw(im); P = lambda *p: [(px * s, py * s) for px, py in p]
    line = dark(c['hair'][0], .3); iris = rgb(c['eye'])
    if c.get('freckles'):
        rnd = random.Random(4)
        for k in (-1, 1):
            for _ in range(8):
                fx, fy = 128 + k * (14 + rnd.random() * 15), 68 + rnd.random() * 7
                d.ellipse([(fx - .8) * s, (fy - .8) * s, (fx + .8) * s, (fy + .8) * s], fill=mix(c['skin'], '#b0603a', .6))
    for k in (-1, 1):
        ex, ey = 128 + k * 15.5, 56
        w, h = (7.6, 6.4) if c['male'] else (8.6, 9.2)
        if c['brow'] == 'sharp': tilt = 2.4
        elif c['brow'] == 'firm': tilt = 1.2
        else: tilt = -.4
        # sobrancelha
        by = ey - h - (5.5 if c['male'] else 6)
        d.line(P((ex - k * 7, by + tilt), (ex, by - .6), (ex + k * 8, by + .6 - tilt * .5)), fill=mix(c['hair'][0], c['skin'], .18), width=int((2.3 if c['male'] else 1.5) * s), joint='curve')
        if mode == 1:
            d.arc([(ex - w) * s, (ey - 5) * s, (ex + w) * s, (ey + 5) * s], 15, 165, fill=line, width=int(2 * s))
            for q in (0, 1): d.line(P((ex + k * (w - 1 - q * 2), ey + 2 + q), (ex + k * (w + 1.5 - q * 2), ey + 5 + q)), fill=line, width=int(1.1 * s))
            continue
        # branco do olho
        d.ellipse([(ex - w) * s, (ey - h) * s, (ex + w) * s, (ey + h * .92) * s], fill=(255, 252, 250))
        d.pieslice([(ex - w) * s, (ey - h) * s, (ex + w) * s, (ey + h * .92) * s], 185, 355, fill=(226, 220, 232))
        # íris em degradê
        iw, ih = w * .74, h * .95; box = [int((ex - iw) * s), int((ey - ih) * s), int((ex + iw) * s), int((ey + ih) * s)]
        g = gradient(box[2] - box[0], box[3] - box[1], [(0, dark(iris, .7)), (.45, iris), (1, light(iris, .55))])
        mk = Image.new('L', g.size, 0); ImageDraw.Draw(mk).ellipse([0, 0, g.width - 1, g.height - 1], fill=255)
        im.paste(g, box[:2], mk); d = ImageDraw.Draw(im)
        d.ellipse(box, outline=dark(iris, .75), width=int(.9 * s))
        d.ellipse([(ex - iw * .42) * s, (ey - ih * .35) * s, (ex + iw * .42) * s, (ey + ih * .5) * s], fill=dark(iris, .85))
        d.ellipse([(ex - iw * .75) * s, (ey - ih * .75) * s, (ex - iw * .02) * s, (ey - ih * .08) * s], fill=(255, 255, 255))
        d.ellipse([(ex + iw * .2) * s, (ey + ih * .35) * s, (ex + iw * .6) * s, (ey + ih * .72) * s], fill=(255, 255, 255))
        # cílios
        lift = 2.2 if c['brow'] == 'sharp' else 1
        d.line(P((ex - k * w * 1.02, ey - h * .25), (ex - k * w * .6, ey - h * .85), (ex, ey - h * 1.06), (ex + k * w * .65, ey - h * .86), (ex + k * (w + 2.2), ey - h * .2 - lift)), fill=line, width=int((2.0 if c['male'] else 2.7) * s), joint='curve')
        if not c['male']:
            d.line(P((ex + k * w * .9, ey - h * .4), (ex + k * (w + 3.2), ey - h * .75)), fill=line, width=int(1.3 * s))
            d.line(P((ex + k * (w - 1), ey - h * .75), (ex + k * (w + 1.6), ey - h * 1.15)), fill=line, width=int(1.1 * s))
            d.arc([(ex - w) * s, (ey - h) * s, (ex + w) * s, (ey + h) * s], 50, 130, fill=mix(c['skin'], '#a0504a', .6), width=s)
    # nariz e boca
    d.line(P((127.2, 69), (128.6, 70.6), (127, 71.2)), fill=mix(c['skin'], '#a0503c', .45), width=int(1.1 * s), joint='curve')
    lip = '#c0605a' if c['male'] else '#d8404f'
    if mode == 2:
        d.ellipse([123 * s, 77 * s, 133 * s, 86 * s], fill=dark(lip, .35)); d.ellipse([124.5 * s, 82 * s, 131.5 * s, 86 * s], fill=rgb('#f0888a'))
    else:
        d.arc([(121) * s, 73 * s, 135 * s, 83 * s], 30, 150, fill=dark(lip, .1), width=int(1.5 * s))
        if not c['male']: d.ellipse([125.4 * s, 80.6 * s, 130.6 * s, 84 * s], fill=rgb(lip))
    if not c['male']:  # huadian, pintura na testa
        motif(d, 'flower', 128 * s, 33 * s, 3.6 * s, rgb(c['gem']), rgb('#f0c050'))
    return im

def strands(w, h, a, b, seed, shine=None):
    """Fios: listras verticais finas, com brilho em faixa."""
    im = img(w, h, [(0, a), (.55, mix(a, b, .45)), (1, b)])
    arr = np.asarray(im).astype(float); r = np.random.default_rng(seed); W = arr.shape[1]
    n = sum(np.interp(np.arange(W), np.linspace(0, W, k), np.append(v := r.normal(0, 1, k - 1), v[0])) * q for k, q in ((w // 6 + 2, .10), (w // 2 + 2, .07)))
    arr *= (1 + n)[None, :, None]
    if shine is not None:
        y = np.linspace(0, 1, arr.shape[0])[:, None]; wob = np.interp(np.arange(W), np.linspace(0, W, 24), r.normal(0, .018, 24))[None, :]
        k = np.exp(-((y - shine - wob) / .045) ** 2)[..., None] * .38
        arr = arr + (np.array(light(b, .55)) - arr) * k
    return Image.fromarray(np.clip(arr, 0, 255).astype('uint8'), 'RGB')

def cloth(w, h, stops, c, nm, r, count, seed, fold=10, band=0, top=.05, bottom=.95):
    if c['mot'] == 'dragon': nm, r = nm // 2, r * 1.5
    im = img(w, h, stops); scatter(im, c['mot'], nm, r * SS, c['motc'][0], c['motc'][1], seed, (0, top, 1, bottom))
    if band:
        d = ImageDraw.Draw(im); W, H = im.size; y = H - band * SS
        im.paste(gradient(W, band * SS, [(0, dark(c['trim'], .25)), (.5, c['trim']), (1, dark(c['trim'], .4))]), (0, y))
        d.line([0, y, W, y], fill=light(c['trim'], .5), width=SS)
        meander(d, 0, y + 3 * SS, W, (band - 6) * SS, light(c['trim'], .45), max(2, SS))
    return folds(im, fold, .17, True, seed)

def paint(name, c):
    seed = sum(map(ord, name)); sheet = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
    def put(im, x, y, alpha=None):
        im = down(im).convert('RGBA')
        if alpha is not None: im.putalpha(down(alpha))
        sheet.paste(im, (x, y))
    r = c['robe']; sl = c['sleeve']
    put(face(c, 0), 0, 0); put(face(c, 1), 0, 416); put(face(c, 2), 256, 416)
    hair = strands(256, 96, c['hair'][0], c['hair'][1], seed, .2); al = Image.new('L', hair.size, 255); d = ImageDraw.Draw(al); s = SS
    d.ellipse([(128 - 33) * s, 17 * s, (128 + 33) * s, 70 * s], fill=0); d.rectangle([(128 - 33) * s, 44 * s, (128 + 33) * s, 96 * s], fill=0)
    put(hair, 256, 0, al)
    # Tronco: gola cruzada sobre forro claro
    im = cloth(256, 96, [(0, light(r[0], .15)), (1, mix(r[0], r[1], .5))], c, 9, 9, 0, seed, 14, top=.3); d = ImageDraw.Draw(im); P = lambda *p: [(a * s, b * s) for a, b in p]
    d.polygon(P((104, 0), (152, 0), (131, 50), (125, 50)), fill=rgb(c['inner'])); d.polygon(P((112, 0), (144, 0), (128, 26)), fill=dark(c['skin'], .06))
    d.line(P((110, 0), (128, 28), (146, 0)), fill=mix(c['trim'], '#ffffff', .4), width=3 * s)
    put(im, 0, 96)
    put(cloth(256, 96, [(0, sl[0]), (.55, mix(sl[0], sl[1], .7)), (1, sl[1])], c, 14, 9, 0, seed + 1, 8), 256, 96)
    put(cloth(384, 160, [(0, r[0]), (.45, r[1]), (1, r[2])], c, 26, 13, 0, seed + 2, 18, band=18, top=.18, bottom=.82), 0, 192)
    put(img(64, 32, [(0, light(c['skin'], .15)), (1, dark(c['skin'], .08))]), 384, 192)
    g = gradient(64 * s, 32 * s, [(0, '#8a5a1a'), (.3, '#f6d878'), (.5, '#fff6cc'), (.7, '#dca63c'), (1, '#8a5a1a')], True); put(g, 448, 192)
    im = img(128, 32, [(0, light(c['sash'], .25)), (.5, c['sash']), (1, dark(c['sash'], .35))]); d = ImageDraw.Draw(im); meander(d, 0, 9 * s, 128 * s, 13 * s, light(c['trim'], .3), s); put(im, 384, 224)
    long = strands(128, 96, mix(c['hair'][0], c['hair'][1], .15), c['hair'][1], seed + 3, .22); put(long, 384, 256)
    put(img(64, 32, [(0, light(c['robe'][2], .1)), (.6, dark(c['robe'][2], .4)), (.8, dark(c['robe'][2], .5)), (1, '#e8dcc8')]), 0, 352)
    im = img(64, 32, [(0, light(c['trim'], .35)), (.5, c['trim']), (1, dark(c['trim'], .3))]); d = ImageDraw.Draw(im); meander(d, 0, 9 * s, 64 * s, 13 * s, light(c['trim'], .6), s); put(im, 0, 384)
    h = c['hat']; im = img(128, 64, [(0, h[1]), (.6, h[0]), (1, dark(h[0], .3))])
    if c.get('straw'):
        d = ImageDraw.Draw(im)
        for i in range(0, 128, 3): d.line(P((i, 0), (i + 6, 64)), fill=mix(h[0], h[1], (i * 7 % 10) / 10), width=2 * s)
        for i in range(6, 64, 9): d.line(P((0, i), (128, i)), fill=dark(h[0], .25), width=s)
    else:
        d = ImageDraw.Draw(im)
        for y in range(0, 72, 9):
            for x in range(-8, 136, 12): d.arc([(x + (y // 9 % 2) * 6) * s, (y - 9) * s, (x + 12 + (y // 9 % 2) * 6) * s, (y + 5) * s], 0, 180, fill=light(h[1], .25), width=s)
    put(im, 64, 352)
    rb = c['ribbon']; im = img(128, 64, [(0, rb[0]), (.5, mix(rb[0], rb[1], .6)), (1, rb[1])]); scatter(im, 'flower', 9, 6 * s, light(rb[0], .5), rb[1], seed + 5); put(folds(im, 5, .1), 192, 352)
    put(strands(64, 64, c['hair'][0], c['hair'][1], seed + 7, .3), 320, 352)
    put(img(64, 64, [(0, light(c['gem'], .7)), (.35, c['gem']), (1, dark(c['gem'], .45))]), 384, 352)
    im = img(64, 64, [(0, light(c['petal'][0], .3)), (.5, c['petal'][0]), (1, c['petal'][1])]); put(im, 448, 352)
    sheet.save(f'{OUT}/{name}.png', optimize=True)
    open(f'{OUT}/{name}.png.mcmeta', 'w').write('{"texture":{"blur":true}}\n')

os.makedirs(OUT, exist_ok=True)
from multiprocessing import Pool
if __name__ == '__main__':
    with Pool() as p: p.starmap(paint, CAST.items())
    print(len(CAST), 'texturas de personagens')
