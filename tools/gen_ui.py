"""Interface temática: moldura, botão, barra e paisagem de cada clã, em pixel art."""
import sys
from pack import *
from gen_characters import shade, BIT
m = Mod('core')
# base (topo, fundo), moldura (escura, média, clara), destaque, miolo do padrão
TH = {
 'kou': (('#4a2f14', '#24150a'), ('#5a3a0e', '#c8902a', '#ffe79a'), '#f0b84a', 'peony'),
 'shu': (('#4a1218', '#1e060c'), ('#3a0a10', '#b8302a', '#ffb060'), '#f0543a', 'flame'),
 'kin': (('#f6ecd0', '#dcc798'), ('#7a5a1e', '#d8a83c', '#fff6c8'), '#c08a2a', 'flower'),
 'ran': (('#1c2c5c', '#0c1434'), ('#2a4a2a', '#5a8a4a', '#c0e088'), '#7aa4f0', 'bamboo'),
 'gen': (('#222a3c', '#0a0e18'), ('#1a2030', '#6a7a98', '#d4e4f8'), '#9ab4dc', 'wave'),
 'court': (('#3a1a30', '#180a18'), ('#4a2440', '#b0609a', '#ffd0ec'), '#e08ac8', 'butterfly')}
def bay(x, y): return ((0, 2), (3, 1))[y % 2][x % 2] / 4 - .4
def stamp(im, kind, x, y, a, b):
    for j, row in enumerate(BIT[kind]):
        for i, ch in enumerate(row):
            if ch != '.' and 0 <= x + i < im.width and 0 <= y + j < im.height: im.putpixel((x + i, y + j), rgb(a if ch == '#' else b) + (255,))
def sprite(k, n, im, border): m.tex(f'gui/sprites/{k}/{n}', im); m.json(f'assets/akujo_core/textures/gui/sprites/{k}/{n}.png.mcmeta', {'gui': {'scaling': {'type': 'nine_slice', 'width': im.width, 'height': im.height, 'border': border}}})
def panel(k):
    (b0, b1), (fd, fm, fl), acc, mt = TH[k]; N = 72; B = 20; im = Image.new('RGBA', (N, N)); P = lambda x, y, c: im.putpixel((x, y), rgb(c) + (255,))
    for y in range(N):
        for x in range(N): P(x, y, shade(mix(b0, b1, .5), bay(x, y) * .7))
    # brocado discreto no miolo, repetível (32x32)
    for ox, oy in ((22, 22), (38, 38)): stamp(im, mt, ox + 3, oy + 3, shade(mix(b0, b1, .5), 1.1 if k != 'kin' else -.6), shade(mix(b0, b1, .5), 1.8 if k != 'kin' else -1))
    def ring(i, c):
        for q in range(i, N - i): P(q, i, c); P(q, N - 1 - i, shade(c, -1)); P(i, q, c); P(N - 1 - i, q, shade(c, -.7))
    ring(0, dark(fd, .4)); ring(1, fm); ring(2, fl); ring(3, fm); ring(4, fd); ring(7, mix(fm, b1, .45))
    # filete próprio de cada clã entre os aros
    for q in range(8, N - 8):
        on = {'kou': q % 6 in (0, 1, 2), 'shu': q % 5 == 0, 'kin': q % 4 == 0, 'ran': q % 8 not in (0,), 'gen': q % 6 in (0, 1), 'court': q % 6 == 0}[k]; c = {'ran': fm if q % 8 != 1 else fl}.get(k, fm)
        if on: [P(*xy, c) for xy in ((q, 5), (q, N - 6), (5, q), (N - 6, q))]
        if k == 'gen' and q % 6 in (2, 3): [P(*xy, c) for xy in ((q, 6), (q, N - 7), (6, q), (N - 7, q))]
        if k == 'kou' and q % 6 == 2: [P(*xy, fl) for xy in ((q, 6), (q, N - 7), (6, q), (N - 7, q))]
    CORNER = {'kou': ('ffffffffff....', 'f........f....', 'f.ffffff.f....', 'f.f....f.f....', 'f.f.ff.f.f....', 'f.f..f.f.f....', 'f.ffff.f......', 'f......f......', 'ffffffff......', '..............'),
              'shu': ('....a.........', '...aa....a....', '..alla..aa....', '.allla.ala....', 'allllaalla....', 'alllllllla....', '.alllalll.....', '..aaa.aa......', '.a............', 'a.............'),
              'kin': ('..aaa..aaa....', '.alllaallla...', 'alllllllllla..', 'allofoollla...', '.alfffflla....', '.aloffolla....', 'allllllllla...', '.alla.alla....', '..aa...aa.....', '..............'),
              'ran': ('.l..........l.', '.ff........ff.', '..fl..ff..lf..', '...flffffflf..', '....ffllff....', '..ffflfflfff..', '.ffllf..fllff.', '..ff......ff..', '.l..........l.', '..............'),
              'gen': ('....llllll....', '..llffffffll..', '.lff.llll.ffl.', '.lf.lffffl.fl.', 'lff.lf..fl.ffl', 'lf..l.ff.l..fl', 'lf.lf.ff.fl.fl', '.f.l......l.f.', '..............', '..............'),
              'court': ('.aa......aa...', 'alla....alla..', 'allla..allla..', 'alollaallola..', '.allllllll....', '..alloolla....', '.allaffalla...', '.alla..alla...', '..aa....aa....', '..............')}[k]
    for j, row in enumerate(CORNER):
        for i, ch in enumerate(row):
            if ch == '.': continue
            c = {'f': fm, 'l': fl, 'a': shade(acc, -2), 'o': '#c83a3a'}[ch]
            for xy in ((2 + i, 3 + j), (N - 3 - i, 3 + j), (2 + i, N - 4 - j), (N - 3 - i, N - 4 - j)): P(*xy, c)
    sprite(k, 'panel', im, B)
def button(k):
    (b0, b1), (fd, fm, fl), acc, mt = TH[k]
    for st in ('button', 'button_hover', 'button_off'):
        W, H = 40, 20; im = Image.new('RGBA', (W, H)); base = {'button': mix(b0, acc, .28), 'button_hover': mix(b0, acc, .72), 'button_off': mix(b1, '#808080', .15)}[st]
        for y in range(H):
            for x in range(W): im.putpixel((x, y), shade(base, 1.6 - 3.4 * y / H + bay(x, y) * .6) + (255,))
        d = ImageDraw.Draw(im); d.rectangle([0, 0, W - 1, H - 1], outline=dark(fd, .4) + (255,)); d.rectangle([1, 1, W - 2, H - 2], outline=rgb(fl if st == 'button_hover' else fm if st == 'button' else mix(fm, '#606060', .6)) + (255,))
        for x, y in ((0, 0), (W - 1, 0), (0, H - 1), (W - 1, H - 1)): im.putpixel((x, y), (0, 0, 0, 0))
        for x, y in ((1, 1), (W - 2, 1), (1, H - 2), (W - 2, H - 2)): im.putpixel((x, y), dark(fd, .4) + (255,))
        for x, y in ((3, 3), (W - 4, 3), (3, H - 4), (W - 4, H - 4)): im.putpixel((x, y), rgb(fl) + (255,))
        sprite(k, st, im, 6)
def small(k):
    (b0, b1), (fd, fm, fl), acc, mt = TH[k]
    im = Image.new('RGBA', (24, 10)); d = ImageDraw.Draw(im); d.rectangle([0, 0, 23, 9], fill=dark(b1, .4) + (255,), outline=dark(fd, .4) + (255,)); d.rectangle([1, 1, 22, 8], outline=rgb(fm) + (255,)); [im.putpixel(q, rgb(fl) + (255,)) for q in ((1, 1), (22, 1), (1, 8), (22, 8), (3, 1), (20, 1))]; sprite(k, 'bar', im, 4)
    im = Image.new('RGBA', (18, 18)); d = ImageDraw.Draw(im); c = dark(b1, .25) if k != 'kin' else rgb('#c8b080'); d.rectangle([0, 0, 17, 17], fill=c + (255,), outline=rgb(fd) + (255,)); d.line([1, 17, 17, 17], fill=rgb(fm) + (255,)); d.line([17, 1, 17, 17], fill=rgb(fm) + (255,)); sprite(k, 'slot', im, 3)
    im = Image.new('RGBA', (40, 16)); d = ImageDraw.Draw(im)  # placa de título
    for y in range(16):
        for x in range(40): im.putpixel((x, y), shade(mix(b0, acc, .4), 1 - 2.4 * y / 16 + bay(x, y) * .5) + (255,))
    d.rectangle([0, 0, 39, 15], outline=dark(fd, .4) + (255,)); d.rectangle([1, 1, 38, 14], outline=rgb(fm) + (255,)); d.line([3, 3, 36, 3], fill=rgb(fl) + (255,)); d.line([3, 12, 36, 12], fill=rgb(fm) + (255,)); [im.putpixel(q, (0, 0, 0, 0)) for q in ((0, 0), (39, 0), (0, 15), (39, 15), (1, 0), (0, 1), (38, 0), (39, 1), (0, 14), (1, 15), (38, 15), (39, 14))]; sprite(k, 'plate', im, 6)
    im = Image.new('RGBA', (40, 40)); d = ImageDraw.Draw(im); d.ellipse([0, 0, 39, 39], fill=dark(fd, .4) + (255,)); d.ellipse([1, 1, 38, 38], fill=rgb(fm) + (255,)); d.ellipse([2, 2, 37, 37], outline=rgb(fl) + (255,)); d.ellipse([4, 4, 35, 35], fill=mix(b0, acc, .55) + (255,), outline=rgb(fd) + (255,))
    big = Image.new('RGBA', (5, 5)); stamp(big, mt, 0, 0, fl, '#fffbe8'); big = big.resize((20, 20), 0); im.alpha_composite(big, (10, 10)); m.tex(f'gui/crest/{k}', im)
# ---- Paisagens 384x216
W, H = 384, 216
def hills(d, r, base, amp, col, seed, f=1.0):
    q = random.Random(seed); ph = [q.random() * 6 for _ in range(4)]; pts = [(x, base + amp * (math.sin(x / 47 * f + ph[0]) * .5 + math.sin(x / 21 * f + ph[1]) * .3 + math.sin(x / 9 * f + ph[2]) * .1)) for x in range(0, W + 2, 2)]
    d.polygon(pts + [(W, H), (0, H)], fill=rgb(col)); return pts
def pagoda(d, x, y, s_, wall, roof, edge, floors=3):
    for i in range(floors):
        w = s_ * (1 - i * .2); yy = y - i * s_ * .62; d.rectangle([x - w * .42, yy - s_ * .36, x + w * .42, yy], fill=rgb(wall)); [d.line([x + q * w * .28, yy - s_ * .36, x + q * w * .28, yy], fill=dark(wall, .4)) for q in (-1, 0, 1)]
        d.polygon([(x - w * .85, yy - s_ * .3), (x - w * .45, yy - s_ * .52), (x - w * .2, yy - s_ * .66), (x + w * .2, yy - s_ * .66), (x + w * .45, yy - s_ * .52), (x + w * .85, yy - s_ * .3), (x + w * .5, yy - s_ * .36), (x - w * .5, yy - s_ * .36)], fill=rgb(roof)); d.line([x - w * .85, yy - s_ * .3, x - w * .5, yy - s_ * .37, x + w * .5, yy - s_ * .37, x + w * .85, yy - s_ * .3], fill=rgb(edge))
    d.line([x, y - floors * s_ * .62 - s_ * .1, x, y - floors * s_ * .62 + s_ * .1], fill=rgb(edge), width=2)
def blob(d, x, y, r_, a, b, q):
    for _ in range(int(r_ * 5)): t = q.random() * 6.28; l = q.random() ** .5 * r_; s_ = 1 + q.random() * 2.4; xx, yy = x + math.cos(t) * l * 1.3, y + math.sin(t) * l * .75; d.ellipse([xx - s_, yy - s_, xx + s_, yy + s_], fill=mix(a, b, min(1, max(0, .5 + (yy - y) / r_ * .6 + q.uniform(-.25, .25)))))
def scene(k):
    q = random.Random(k); SK = {'kou': ('#f8b858', '#fff0b8'), 'shu': ('#5a1024', '#ff8a4a'), 'kin': ('#b8dcf4', '#fff4e4'), 'ran': ('#1a2460', '#8a7ad8'), 'gen': ('#0a1024', '#4a6490'), 'court': ('#4a2a6a', '#ffb8c8')}[k]
    im = gradient(W, H, [(0, SK[0]), (.72, SK[1]), (1, SK[1])]); d = ImageDraw.Draw(im)
    if k in ('ran', 'gen'): [im.putpixel((q.randrange(W), q.randrange(110)), light(SK[1], .7)) for _ in range(120)]
    sun = {'kou': (290, 74, 26, '#fff8d8'), 'shu': (96, 92, 34, '#ffd080'), 'kin': (300, 50, 20, '#fffdf0'), 'ran': (290, 46, 22, '#f4f0ff'), 'gen': (92, 52, 30, '#e8f2ff'), 'court': (192, 70, 38, '#fff0e0')}[k]; x, y, r_, c = sun; [d.ellipse([x - r_ - g, y - r_ - g, x + r_ + g, y + r_ + g], fill=mix(im.getpixel((x, min(H - 1, y + r_ + g + 2))), c, .16 + (12 - g) * .02)) for g in (12, 8, 4)]; d.ellipse([x - r_, y - r_, x + r_, y + r_], fill=rgb(c))
    for _ in range(9):  # nuvens em faixas
        x, y, w = q.randrange(-20, W), q.randrange(16, 100), q.randrange(24, 70); cc = mix(SK[1], '#ffffff', .4 if k not in ('ran', 'gen') else .12); [d.rounded_rectangle([x + i * 7, y + i * 3, x + w - i * 5, y + 2 + i * 3], 1, fill=cc) for i in range(3)]
    M = {'kou': ('#e0a860', '#c08a3c', '#a8782c', '#7a5420'), 'shu': ('#a83a3a', '#7a2030', '#541424', '#2c0814'), 'kin': ('#c0d0dc', '#a8c0a8', '#88a878', '#6a8a58'), 'ran': ('#4a4a9a', '#2e3a78', '#1e2c58', '#101a38'), 'gen': ('#8aa0c0', '#54688c', '#303e5c', '#141c30'), 'court': ('#c87a9a', '#8a4a7a', '#5a2e5a', '#34183a')}[k]
    hills(d, q, 112, 34, M[0], 1, .8)
    if k == 'gen': p = hills(d, q, 118, 44, M[0], 5, .9); [d.line([a[0], a[1], a[0], a[1] + 9 + (i * 7 % 5)], fill=(240, 246, 255), width=2) for i, a in enumerate(p)]
    hills(d, q, 134, 22, M[1], 2)
    if k == 'kou': pagoda(d, 92, 146, 30, '#8a2a1e', '#e0a838', '#fff0a0'); [d.line([x, 150 + (x % 7), x - 2, 142 + (x % 7)], fill=mix('#ffe08a', '#c88a28', q.random())) for x in range(0, W, 2)]
    if k == 'shu': pagoda(d, 280, 150, 34, '#2a0c14', '#c8302a', '#ffc060'); [d.ellipse([x, y, x + 1, y + 1], fill=rgb('#ffd070')) for x, y in ((q.randrange(W), q.randrange(40, 180)) for _ in range(90))]
    if k == 'kin': pagoda(d, 200, 146, 40, '#fff6e0', '#d8b050', '#8a5a1a', 2); pagoda(d, 110, 142, 22, '#fff6e0', '#e8d8b0', '#c08a2a', 2)
    if k == 'ran': pagoda(d, 120, 148, 32, '#2a5a48', '#4a70c8', '#b8d0ff'); [d.rectangle([x, 146, x + 1, 148], fill=rgb('#ffe8a0')) for x in (112, 118, 124)]
    if k == 'gen': pagoda(d, 270, 150, 34, '#3a4258', '#202838', '#c8dcf4'); [d.rectangle([x, 147, x + 2, 150], fill=rgb('#ffd890')) for x in (262, 269, 276)]
    if k == 'court': pagoda(d, 192, 152, 52, '#a02a2a', '#e8b040', '#fff0a8', 3); pagoda(d, 110, 150, 26, '#a02a2a', '#d8a040', '#fff0a8', 2); pagoda(d, 274, 150, 26, '#a02a2a', '#d8a040', '#fff0a8', 2)
    hills(d, q, 158, 9, M[2], 3)
    if k in ('gen', 'kin', 'ran'):  # espelho d'água
        im.paste(gradient(W, 30, [(0, mix(SK[1], M[2], .35)), (1, M[2])]), (0, 166)); d = ImageDraw.Draw(im); [d.line([x, y, x + q.randrange(6, 26), y], fill=mix(SK[1], '#ffffff', .3)) for x, y in ((q.randrange(W), q.randrange(168, 195)) for _ in range(44))]
    hills(d, q, 196, 6, M[3], 4)
    TREE = {'kou': ('#ffe27a', '#c88a20'), 'shu': ('#ff7a3a', '#8a1a1c'), 'kin': ('#fff0f4', '#e898b4'), 'ran': ('#d0b0ff', '#6a48b0'), 'gen': ('#f0f6ff', '#6a80a8'), 'court': ('#ffd0e0', '#d87aa0')}[k]
    for x, y, r_ in ((26, 118, 34), (358, 112, 38), (60, 158, 18), (330, 164, 20)):
        d.line([x, 210, x + 3, y + 6], fill=dark(M[3], .35), width=5 if r_ > 25 else 3); d.line([x + 2, y + 30, x + 18, y + 6], fill=dark(M[3], .35), width=2); blob(d, x, y, r_, *TREE, q)
    if k == 'ran': [d.line([x, 216, x + q.randrange(-6, 7), q.randrange(90, 150)], fill=mix('#2a5a3a', '#6aa85a', q.random()), width=2) for x in range(0, W, 13) if abs(x - 192) > 60]
    m.tex(f'gui/scene/{k}', im.quantize(96, dither=Image.Dither.NONE).convert('RGB'))
    p = Image.new('RGBA', (8, 8)); stamp(p, {'kou': 'flower', 'shu': 'flame', 'kin': 'flower', 'ran': 'flower', 'gen': 'coin', 'court': 'butterfly'}[k], 1, 1, TREE[0], light(TREE[0], .5)); m.tex(f'gui/petal/{k}', p)
if __name__ == '__main__':
    for k in TH: panel(k); button(k); small(k); scene(k)
    S_ = Image.new('RGB', (1160, 900), (60, 60, 64))
    for i, k in enumerate(TH):
        S_.paste(Image.open(m.path(f'assets/akujo_core/textures/gui/scene/{k}.png')), (i % 3 * 386, i // 3 * 218)); a = Image.open(m.path(f'assets/akujo_core/textures/gui/sprites/{k}/panel.png')).resize((216, 216), 0); S_.paste(a, (i * 192, 440), a)
        for j, n in enumerate(('button', 'button_hover', 'plate', 'bar')): a = Image.open(m.path(f'assets/akujo_core/textures/gui/sprites/{k}/{n}.png')); a = a.resize((a.width * 3, a.height * 3), 0); S_.paste(a, (i * 192, 664 + j * 62), a)
        a = Image.open(m.path(f'assets/akujo_core/textures/gui/crest/{k}.png')); S_.paste(a, (i * 192 + 130, 664), a)
    S_.save(sys.argv[1]) if len(sys.argv) > 1 else None
