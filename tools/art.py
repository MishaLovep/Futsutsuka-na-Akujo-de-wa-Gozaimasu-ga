"""Utilidades de pintura: degradês, dobras de tecido, motivos bordados. Tudo é desenhado em 4x e reduzido."""
import math, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

SS = 4

def rgb(h):
    if isinstance(h, tuple): return h
    h = h.lstrip('#'); return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))

def mix(a, b, t):
    a, b = rgb(a), rgb(b); return tuple(int(round(x + (y - x) * t)) for x, y in zip(a, b))

def light(c, t): return mix(c, (255, 250, 238), t)
def dark(c, t): return mix(c, (28, 14, 30), t)

def gradient(w, h, stops, horizontal=False):
    """stops: [(pos, cor)...]"""
    n = w if horizontal else h
    t = np.linspace(0, 1, n)
    pos = [s[0] for s in stops]
    ch = [np.interp(t, pos, [rgb(s[1])[k] for s in stops]) for k in range(3)]
    line = np.stack(ch, -1)
    arr = np.repeat(line[None, :, :], h, 0) if horizontal else np.repeat(line[:, None, :], w, 1)
    return Image.fromarray(arr.astype('uint8'), 'RGB')

def folds(img, count, strength=.16, grow=True, seed=1):
    """Dobras verticais, mais marcadas perto da barra."""
    a = np.asarray(img).astype(float); h, w, _ = a.shape
    x = np.linspace(0, 1, w, endpoint=False)[None, :]; y = np.linspace(0, 1, h)[:, None]
    rnd = random.Random(seed); p1, p2 = rnd.random() * 6, rnd.random() * 6
    s = np.sin(2 * np.pi * count * x + p1 + np.sin(y * 2) * .4) * .7 + np.sin(2 * np.pi * (count // 2 + 1) * x + p2) * .3
    s = np.sign(s) * np.abs(s) ** 1.4
    k = 1 + s * strength * ((.3 + .9 * y) if grow else 1)
    a = np.clip(a * k[..., None] + np.maximum(s, 0)[..., None] * 6, 0, 255)
    return Image.fromarray(a.astype('uint8'), 'RGB')

def noise(img, amt=5, seed=0):
    a = np.asarray(img).astype(float); r = np.random.default_rng(seed)
    n = r.normal(0, amt, a.shape[:2])[..., None]
    a[..., :3] = np.clip(a[..., :3] + n, 0, 255)
    return Image.fromarray(a.astype('uint8'), img.mode)

def motif(d, kind, x, y, r, col, col2):
    if kind == 'flower':
        for i in range(5):
            a = i * 2 * math.pi / 5 - math.pi / 2
            cx, cy = x + math.cos(a) * r * .55, y + math.sin(a) * r * .55
            d.ellipse([cx - r * .45, cy - r * .45, cx + r * .45, cy + r * .45], fill=col)
        d.ellipse([x - r * .25, y - r * .25, x + r * .25, y + r * .25], fill=col2)
    elif kind == 'peony':
        for ring, n, c in ((1, 9, col), (.65, 7, mix(col, col2, .4)), (.32, 5, col2)):
            for i in range(n):
                a = i * 2 * math.pi / n + ring * 2
                cx, cy = x + math.cos(a) * r * ring * .6, y + math.sin(a) * r * ring * .6
                q = r * .42 * (ring * .5 + .5)
                d.ellipse([cx - q, cy - q, cx + q, cy + q], fill=c)
    elif kind == 'cloud':
        w = max(2, int(r * .16))
        for dx, rr in ((-.75, .42), (0, .62), (.75, .42)):
            cx = x + dx * r
            d.arc([cx - rr * r, y - rr * r, cx + rr * r, y + rr * r], 170, 30, fill=col, width=w)
            d.arc([cx - rr * r * .5, y - rr * r * .4, cx + rr * r * .5, y + rr * r * .6], 0, 290, fill=col, width=w)
        d.line([x - r * 1.3, y + r * .4, x + r * 1.3, y + r * .4], fill=col2, width=w)
    elif kind == 'flame':
        pts = [(0, -1.2), (.25, -.55), (.6, -.75), (.55, .1), (.8, .05), (.4, .85), (0, 1), (-.4, .85), (-.8, .05), (-.5, .1), (-.55, -.5), (-.2, -.3)]
        d.polygon([(x + a * r, y + b * r) for a, b in pts], fill=col)
        d.polygon([(x + a * r * .5, y + r * .3 + b * r * .5) for a, b in pts], fill=col2)
    elif kind == 'wave':
        w = max(2, int(r * .13))
        for k in (1, .7, .4): d.arc([x - r * k, y - r * k, x + r * k, y + r * k], 180, 360, fill=col if k != .7 else col2, width=w)
    elif kind == 'coin':
        w = max(2, int(r * .18))
        d.ellipse([x - r, y - r, x + r, y + r], outline=col, width=w)
        d.rectangle([x - r * .3, y - r * .3, x + r * .3, y + r * .3], outline=col2, width=w)
    elif kind == 'butterfly':
        for s in (-1, 1):
            d.ellipse([x + s * r * .55 - r * .5, y - r * .8, x + s * r * .55 + r * .5, y + r * .1], fill=col)
            d.ellipse([x + s * r * .4 - r * .32, y, x + s * r * .4 + r * .32, y + r * .75], fill=col2)
        d.ellipse([x - r * .1, y - r * .6, x + r * .1, y + r * .6], fill=dark(col, .6))
    elif kind == 'bamboo':
        for a in (-.9, -.3, .3, .9):
            ex, ey = x + math.sin(a) * r * 1.1, y - math.cos(a) * r
            nx, ny = math.cos(a) * r * .16, math.sin(a) * r * .16
            d.polygon([(x, y + r * .5), ((x + ex) / 2 + nx, (y + ey) / 2 + ny), (ex, ey), ((x + ex) / 2 - nx, (y + ey) / 2 - ny)], fill=col if a < 0 else col2)
    elif kind == 'dragon':
        w = max(3, int(r * .2)); pts = []
        for i in range(40):
            t = i / 39; pts.append((x + (t * 2 - 1) * r * 1.3, y + math.sin(t * 9) * r * .55))
        d.line(pts, fill=col, width=w, joint='curve')
        d.ellipse([pts[-1][0] - r * .3, pts[-1][1] - r * .28, pts[-1][0] + r * .3, pts[-1][1] + r * .28], fill=col)
        for i in range(4, 38, 4): d.line([pts[i], (pts[i][0], pts[i][1] - r * .3)], fill=col2, width=max(2, w // 3))

def scatter(img, kind, n, r, col, col2, seed=0, area=(0, 0, 1, 1)):
    """Espalha motivos sem sobreposição, com leve transparência de bordado."""
    w, h = img.size; lay = Image.new('RGBA', img.size, rgb(col) + (0,)); d = ImageDraw.Draw(lay)
    rnd = random.Random(seed); pts = []
    for _ in range(n * 40):
        if len(pts) >= n: break
        x = w * (area[0] + (area[2] - area[0]) * rnd.random()); y = h * (area[1] + (area[3] - area[1]) * rnd.random())
        if any(math.hypot(x - a, y - b) < r * 2.7 for a, b in pts): continue
        pts.append((x, y))
        rr = r * (.75 + .4 * rnd.random())
        for ox in (-w, 0, w):  # continua na emenda
            if -2 * r < x + ox < w + 2 * r: motif(d, kind, x + ox, y, rr, rgb(col), rgb(col2))
    lay.putalpha(lay.getchannel('A').point(lambda v: int(v * .86)))
    img.paste(lay, (0, 0), lay)

def meander(d, x0, y0, x1, h, col, width):
    """Faixa de grega."""
    u = h / 4; x = x0
    while x < x1:
        d.line([(x, y0 + h), (x, y0), (x + 3 * u, y0), (x + 3 * u, y0 + 2.6 * u), (x + 1.5 * u, y0 + 2.6 * u), (x + 1.5 * u, y0 + 1.4 * u)], fill=col, width=width)
        d.line([(x, y0 + h), (x + 4.4 * u, y0 + h)], fill=col, width=width); x += 4.4 * u

def down(img): return img.resize((img.width // SS, img.height // SS), Image.LANCZOS)
