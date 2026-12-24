"""Texturas 16x16 em paleta curta, no padrão do Minecraft."""
import math, random
from PIL import Image
from art import *

def pal(c, n=6, spread=.34): return [dark(c, spread * (1 - i / ((n - 1) / 2))) if i < (n - 1) / 2 else light(c, spread * .8 * (i / ((n - 1) / 2) - 1)) for i in range(n)]
def img(fn, w=16, h=16):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = fn(x, y)
            if c is not None: im.putpixel((x, y), tuple(rgb(c))[:3] + (255,))
    return im
def clampi(v, a=0, b=5): return max(a, min(b, v))
def planks(c, seed, spread=.34):
    r = random.Random(seed); P = pal(c, 6, spread); rows = [[3] * 16 for _ in range(16)]
    for b in range(4):
        tone = r.choice([-1, 0, 0, 1]); cut = [5, 13, 2, 10][b]
        for y in range(b * 4, b * 4 + 4):
            x = 0
            while x < 16:
                n = r.randrange(2, 7); v = 3 + tone + r.choice([-1, 0, 0, 0, 1])
                for q in range(x, min(16, x + n)): rows[y][q] = v
                x += n
        for x in range(16): rows[b * 4 + 3][x] = 1 if x % 5 else 0; rows[b * 4][x] = min(5, rows[b * 4][x] + 1)
        for y in range(b * 4, b * 4 + 3): rows[y][cut] = 1; rows[y][(cut + 1) % 16] = min(5, rows[y][(cut + 1) % 16] + 1)
        rows[b * 4 + 1][(cut + 3) % 16] = 0
    return img(lambda x, y: P[clampi(rows[y][x])])
def roof(c, seed):
    """Capas meia-cana alternadas com canais, emendadas a cada oito pixels."""
    r = random.Random(seed); P = pal(c, 7, .5); tone = {(col, row): r.choice([-1, 0, 0, 0, 1]) for col in range(4) for row in range(2)}
    def f(x, y):
        col, q = x // 4, x % 4; row = ((y + (4 if q == 3 else 0)) // 8) % 2; e = (y + (4 if q == 3 else 0)) % 8; t = tone[(col, row)]
        if q == 3: return P[clampi((0 if e == 0 else 1 if e < 6 else 2) + (t > 0), 0, 6)]
        v = (3, 5, 2)[q] + t
        if e == 7: v = 1
        elif e == 0: v += 1
        return P[clampi(v, 0, 6)]
    return img(f)
def eave(c):
    """Beiral com remates redondos."""
    P = pal(c, 7, .5); cap = ['.oo.', 'ohmo', 'ommd', '.dd.']
    def f(x, y):
        yy = y % 8
        if yy < 4:
            ch = cap[yy][x % 4]; return {'.': P[0], 'o': P[2], 'h': '#ffe9a0', 'm': P[5], 'd': P[1]}[ch]
        return P[1] if yy == 4 else '#d8a848' if yy == 5 else '#6a3420' if yy == 6 else '#4a2418'
    return img(f)
def plaster(c, seed):
    r = random.Random(seed); P = pal(c, 6, .13); g = [[3] * 16 for _ in range(16)]
    for _ in range(26):
        x, y, v = r.randrange(16), r.randrange(16), r.choice([2, 2, 4, 4, 5])
        for q in range(r.randrange(2, 5)): g[y][(x + q) % 16] = v
    for _ in range(2):  # palha e fissuras
        x, y = r.randrange(16), r.randrange(16)
        for q in range(4): g[(y + q) % 16][(x + (q // 2)) % 16] = 1
    for _ in range(5): g[r.randrange(16)][r.randrange(16)] = 0
    return img(lambda x, y: P[g[y][x]])
def pillar(c, seed, gold=True):
    r = random.Random(seed); P = pal(c, 6, .42); row = [0, 1, 2, 3, 4, 5, 5, 4, 4, 3, 3, 3, 2, 2, 1, 0]
    return img(lambda x, y: P[clampi(row[x] + (-1 if (x * 5 + y // 3 * 7) % 17 == 0 else 1 if (x * 7 + y // 4 * 5) % 23 == 0 else 0))])
def pillar_top(c):
    P = pal(c, 6, .4)
    def f(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        return P[0] if d > 8.4 else '#a8781e' if d > 7 else '#f0c860' if d > 6 else P[2 + int(d) % 2] if d > 2.6 else '#f0c860' if d > 1.2 else '#fff0b8'
    return img(f)
def paving(c, seed):
    r = random.Random(seed); P = pal(c, 6, .4); g = [[0] * 16 for _ in range(16)]
    for x, y, w, h in ((0, 0, 9, 5), (10, 0, 6, 5), (0, 6, 5, 4), (6, 6, 10, 4), (0, 11, 8, 5), (9, 11, 7, 5)):
        t = r.choice([-1, 0, 0, 1])
        for j in range(h):
            for i in range(w): g[y + j][x + i] = clampi(3 + t + r.choice([-1, 0, 0, 0, 0, 1]) + (1 if j == 0 or i == 0 else -1 if j == h - 1 or i == w - 1 else 0), 1, 5)
    return img(lambda x, y: P[g[y][x]])
def leaves(a, b, seed, flecks=None, holes=.8, cluster=((0, 0), (1, 0), (1, 1))):
    r = random.Random(seed); P = [mix(b, a, i / 5) for i in range(6)]; g = [[1 if r.random() < holes else None for _ in range(16)] for _ in range(16)]
    for _ in range(48):
        x, y, v = r.randrange(16), r.randrange(16), r.randrange(2, 6)
        for i, (dx, dy) in enumerate(cluster): g[(y + dy) % 16][(x + dx) % 16] = max(1, v - i)
    F = {}
    for _ in range(9 if flecks else 0):
        x, y = r.randrange(16), r.randrange(16); F[(x, y)] = flecks[1]; [F.__setitem__(((x + dx) % 16, (y + dy) % 16), flecks[0]) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]
    return img(lambda x, y: F.get((x, y), None if g[y][x] is None else P[g[y][x]]))
