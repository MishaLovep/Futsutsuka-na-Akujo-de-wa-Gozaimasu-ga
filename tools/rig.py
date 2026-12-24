"""Criaturas em blocos: ossos e cubos descritos aqui viram um modelo JSON e uma textura em pixel art."""
import json, math, os, random
from PIL import Image
from art import *

def h2(*a):
    v = 2166136261
    for x in a: v = ((v ^ (int(x) & 0xffffffff)) * 16777619) & 0xffffffff
    v ^= v >> 13; v = (v * 0x5bd1e995) & 0xffffffff
    return ((v ^ (v >> 15)) & 0xffff) / 65536
SIDE = dict(front=.35, right=-.35, left=-.35, back=-.6, top=.9, bottom=-1.1)
def tone(c, k):
    """k em passos de luz: positivo clareia para o quente, negativo escurece para o frio."""
    return light(c, min(.8, k * .14)) if k > 0 else dark(c, min(.85, -k * .15))
def q5(k): return round(k * 2) / 2

# ---------- Materiais: recebem lado, x, y, largura, altura e a semente do cubo
def fur(a, b=None, belly=None, tip=None, rough=1.0):
    b = b or dark(a, .3)
    def f(s, x, y, W, H, z):
        t = y / max(1, H - 1) if s not in ('top', 'bottom') else (0 if s == 'top' else 1)
        c = mix(a, b, max(0, min(1, t * .8 + (h2(x, y // 2, z) - .5) * .35)))
        if belly and (s == 'bottom' or t > .72 and s != 'back' and h2(x, y, z + 3) < (t - .6) * 3): c = rgb(belly)
        if tip and s not in ('top', 'bottom') and y >= H - 2 - int(h2(x, 1, z) * 2): c = rgb(tip)
        return tone(c, q5(SIDE[s] + (h2(x, y // 3, z + 9) - .5) * 2.2 * rough + (-.7 if (x + (y // 3) * 2) % 5 == 0 else 0)))
    return f
def scales(a, b, belly=None, edge=None):
    def f(s, x, y, W, H, z):
        if belly and s == 'bottom': return tone(belly, q5(-.4 + (1 if y % 4 == 0 else -.6 if y % 4 == 3 else 0)))
        q = (x + (2 if (y // 3) % 2 else 0)) % 4; r = y % 3
        c = mix(a, b, h2((x + (2 if (y // 3) % 2 else 0)) // 4, y // 3, z) * .6 + (.4 * y / max(1, H) if s != 'top' else 0))
        k = 1.4 if r == 0 and q in (1, 2) else -1.6 if q == 0 or r == 2 and q in (1, 3) else .2
        if edge and r == 2 and q == 2: return tone(edge, SIDE[s])
        return tone(c, q5(SIDE[s] + k * .8))
    return f
def cloth(a, b, trim=None, motif=None, mc='#ffffff', rows=2, base=0, span=None):
    G = {'flake': ['.#.', '###', '.#.'], 'flame': ['.#.', '##.', '###'], 'feather': ['..#', '.##', '#..'], 'web': ['#.#', '.#.', '#.#'], 'flower': ['.#.', '#.#', '.#.']}.get(motif)
    def f(s, x, y, W, H, z):
        t = base + (y / max(1, H - 1)) * ((span or 1) if s not in ('top', 'bottom') else 0) + (1 if s == 'bottom' else 0)
        c = mix(a, b, min(1, t))
        if trim and s not in ('top', 'bottom') and y >= H - rows: return tone(trim, SIDE[s] + (.8 if y == H - rows else -.4))
        if G and s not in ('top', 'bottom') and H > 5:
            gx, gy = x // 6, y // 6
            if h2(gx, gy, z + len(s)) < .5:
                i, j = x % 6 - 1, y % 6 - 1
                if 0 <= i < 3 and 0 <= j < 3 and G[j][i] == '#': return tone(mc, SIDE[s] * .5)
        fold = [0, .5, 1, .3, -.6, -1.1][(x + int(h2(z) * 6)) % 6] * min(1, .3 + t)
        return tone(c, q5(SIDE[s] + fold + (h2(x, y, z) - .5) * .5))
    return f
def skin(a, muscle=0):
    def f(s, x, y, W, H, z):
        m = 0
        if muscle and s in ('front', 'back'): m = (-1.1 if abs(x - (W - 1) / 2) < .6 else 0) * muscle + (-.8 if y % 4 == 3 else .5 if y % 4 == 0 else 0) * muscle
        return tone(a, q5(SIDE[s] + m + (h2(x, y, z) - .5) * .7 - (.5 if s not in ('top', 'bottom') and y == H - 1 else 0)))
    return f
def hair(a, b, fray=0):
    def f(s, x, y, W, H, z):
        if fray and s not in ('top', 'bottom') and y >= H - 1 - int(h2(x, z, len(s)) * fray): return None
        if fray and s == 'bottom': return None
        t = y / max(1, H - 1) if s not in ('top', 'bottom') else 0
        return tone(mix(a, b, t), q5(SIDE[s] * .7 + (h2(x, 0, z) - .5) * 2.6 + (1.2 if y == 2 and s != 'bottom' else 0)))
    return f
def solid(a, rough=.8, shine=False): return lambda s, x, y, W, H, z: tone(a, q5(SIDE[s] + (h2(x, y, z) - .5) * 2 * rough + (1.6 if shine and (x + y) % 7 == 1 else 0)))
def metal(a): return lambda s, x, y, W, H, z: tone(a, [1.8, .8, 0, -.8, .6, -1.4][(x + y) % 6] * .8 + SIDE[s] * .5)
def horn(a, b): return lambda s, x, y, W, H, z: tone(mix(b, a, y / max(1, H - 1)), SIDE[s] + (-1 if y % 3 == 2 else .3))
def ice(a, b): return lambda s, x, y, W, H, z: tone(mix(a, b, h2(x // 2, (x + y) // 3, z)), SIDE[s] * .6 + (2.2 if (x + y) % 5 == 0 else 0))
def flame(a, b, c): return lambda s, x, y, W, H, z: tone([a, b, c][min(2, int((y / max(1, H)) * 3 + h2(x, y, z) * .9))], .6)
def wood(a): return lambda s, x, y, W, H, z: tone(a, SIDE[s] + (h2(x, y // 4, z) - .5) * 2.6)
def feather(a, b, tip=None):
    def f(s, x, y, W, H, z):
        if tip and s not in ('top',) and y >= H - 2: return tone(tip, SIDE[s]) if h2(x, 7, z) < .8 else None
        return tone(mix(a, b, y / max(1, H)), SIDE[s] + (-1.3 if x % 3 == 0 else .5 if x % 3 == 1 else 0) + (-.6 if y % 4 == 3 else 0))
    return f
def clear(): return lambda *a: None

class Rig:
    def __init__(self, name, size=128, density=1): self.name, self.size, self.z, self.bones, self.cubes, self.decals = name, size, density, [], [], []
    def bone(self, n, parent=None, at=(0, 0, 0), rot=(0, 0, 0)): self.bones.append(dict(n=n, p=parent, at=at, rot=rot)); return n
    def cube(self, b, at, size, mat, grow=0, seed=None, **decal):
        """at é o canto menor em coordenadas do modelo; decal: lado=(x, y, linhas, paleta)."""
        assert all(int(v) == v and v > 0 for v in size), (self.name, b, size)
        self.cubes.append(dict(b=b, at=at, s=tuple(map(int, size)), m=mat, g=grow, seed=seed if seed is not None else len(self.cubes) * 7 + 1, d=decal)); return self
    def pair(self, b, at, size, mat, grow=0, **k):
        """Um cubo e o espelhado; {} no nome do osso vira L ou R."""
        x, y, z = at; self.cube(b.format('L'), at, size, mat, grow, **k); self.cube(b.format('R'), (-x - size[0], y, z), size, mat, grow, **k); return self
    def bones2(self, n, parent, at, rot=(0, 0, 0)):
        for s, q in (('L', 1), ('R', -1)): self.bone(n.format(s), parent.format(s) if parent else None, (at[0] * q, at[1], at[2]), (rot[0], rot[1] * q, rot[2] * q))
    def pack(self):
        order = sorted(range(len(self.cubes)), key=lambda i: -(self.cubes[i]['s'][1] + self.cubes[i]['s'][2])); x = y = row = 0; seen = {}
        for i in order:
            c = self.cubes[i]; w, h, d = c['s']; W, H = 2 * (w + d), h + d
            if x + W > self.size: x, y, row = 0, y + row, 0
            c['uv'] = (x, y); x += W; row = max(row, H)
        assert y + row <= self.size, (self.name, 'atlas cheio', y + row, self.size)
    def paint(self):
        Z = self.z; im = Image.new('RGBA', (self.size * Z, self.size * Z), (0, 0, 0, 0)); px = im.load()
        for c in self.cubes:
            w, h, d = c['s']; u, v = c['uv']
            F = dict(top=(u + d, v, w, d), bottom=(u + d + w, v, w, d), right=(u, v + d, d, h), front=(u + d, v + d, w, h), left=(u + d + w, v + d, d, h), back=(u + 2 * d + w, v + d, w, h))
            for s, (X, Y, W, H) in F.items():
                W, H = W * Z, H * Z; dc = c['d'].get(s)
                for j in range(H):
                    for i in range(W):
                        q = c['m'](s, i, j, W, H, c['seed'])
                        if dc:
                            dx, dy, g, P = dc
                            if 0 <= j - dy < len(g) and 0 <= i - dx < len(g[j - dy]) and g[j - dy][i - dx] in P: q = P[g[j - dy][i - dx]]
                        if q is not None: px[X * Z + i, Y * Z + j] = tuple(rgb(q))[:3] + (255,)
        return im
    def export(self, m, folder='entity'):
        self.pack(); m.tex(f'{folder}/{self.name}', self.paint()); at = {b['n']: b['at'] for b in self.bones}
        def rel(b): p = at[b['p']] if b['p'] else (0, 0, 0); return [round(a - q, 3) for a, q in zip(b['at'], p)]
        m.json(f'assets/{m.id}/rigs/{self.name}.json', dict(size=self.size, bones=[dict(name=b['n'], **({'parent': b['p']} if b['p'] else {}), at=rel(b), **({'rot': list(b['rot'])} if any(b['rot']) else {}), cubes=[[*(round(a - q, 3) for a, q in zip(c['at'], at[b['n']])), *c['s'], *c['uv'], c['g']] for c in self.cubes if c['b'] == b['n']]) for b in self.bones]))

def preview(rigs, out, m, scale=7, yaw=32, pitch=14, cols=4, folder='entity', cell=420):
    """Desenho simples por projeção ortográfica, para conferir o modelo sem abrir o jogo."""
    import numpy as np
    sheet = Image.new('RGB', (cols * cell, -(-len(rigs) // cols) * cell), (96, 112, 104)); ry, rx = math.radians(yaw), math.radians(pitch)
    def R(ax, a): c, s = math.cos(a), math.sin(a); return np.array({'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[ax])
    V = R('x', rx) @ R('y', ry)
    for n, r in enumerate(rigs):
        tex = np.asarray(Image.open(m.path(f'assets/{m.id}/textures/{folder}/{r.name}.png')).convert('RGBA')); Z = r.z; T = {}
        for b in r.bones:
            P = T[b['p']] if b['p'] else (np.eye(3), np.zeros(3)); pa = next(q['at'] for q in r.bones if q['n'] == b['p']) if b['p'] else (0, 0, 0); a = [math.radians(v) for v in b['rot']]
            T[b['n']] = (P[0] @ R('z', a[2]) @ R('y', a[1]) @ R('x', a[0]), P[1] + P[0] @ (np.array(b['at'], float) - np.array(pa, float)))
        pts = []
        for c in r.cubes:
            M, t = T[c['b']]; o = np.array(c['at'], float) - np.array(next(q['at'] for q in r.bones if q['n'] == c['b']), float); w, h, d = c['s']; g = c['g']; u, v = c['uv']
            sx, sy, sz = (w + 2 * g) / w, (h + 2 * g) / h, (d + 2 * g) / d; o = o - g
            for s, (X, Y, W, H), fn in (('top', (u + d, v, w, d), lambda i, j: (i * sx, h * sy, j * sz)), ('bottom', (u + d + w, v, w, d), lambda i, j: (i * sx, 0, (d - j) * sz)), ('right', (u, v + d, d, h), lambda i, j: (0, (h - j) * sy, i * sz)), ('front', (u + d, v + d, w, h), lambda i, j: (i * sx, (h - j) * sy, d * sz)), ('left', (u + d + w, v + d, d, h), lambda i, j: (w * sx, (h - j) * sy, (d - i) * sz)), ('back', (u + 2 * d + w, v + d, w, h), lambda i, j: ((w - i) * sx, (h - j) * sy, 0))):
                K = 3 if max(w, h, d) < 40 else 2
                ii, jj = np.meshgrid(np.arange(W * Z * K) / (Z * K) + .5 / (Z * K), np.arange(H * Z * K) / (Z * K) + .5 / (Z * K))
                p = np.stack([np.broadcast_to(np.asarray(q, float), ii.shape) for q in fn(ii, jj)], -1) + o; p = p @ M.T + t; q = p @ V.T
                col = tex[(Y * Z + (jj * Z).astype(int)).clip(0, tex.shape[0] - 1), (X * Z + (ii * Z).astype(int)).clip(0, tex.shape[1] - 1)]
                pts.append((q.reshape(-1, 3), col.reshape(-1, 4)))
        P = np.concatenate([a for a, _ in pts]); C = np.concatenate([b for _, b in pts]); k = C[:, 3] > 0; P, C = P[k], C[k]
        lo, hi = P.min(0), P.max(0); sc = min(scale, (cell - 20) / max(hi[0] - lo[0], hi[1] - lo[1])); X = ((P[:, 0] - (lo[0] + hi[0]) / 2) * sc + cell / 2).astype(int); Y = (cell / 2 - (P[:, 1] - (lo[1] + hi[1]) / 2) * sc).astype(int)
        buf = np.full((cell, cell), -1e9); im = np.zeros((cell, cell, 3), 'uint8') + np.array([96, 112, 104], 'uint8'); o = np.argsort(P[:, 2]); dot = max(1, int(sc / 3) + 1)
        for dx in range(dot):
            for dy in range(dot):
                xx, yy = (X[o] + dx).clip(0, cell - 1), (Y[o] + dy).clip(0, cell - 1); zz = P[o, 2]; keep = zz >= buf[yy, xx] - .01; im[yy[keep], xx[keep]] = C[o][keep][:, :3]; buf[yy[keep], xx[keep]] = np.maximum(buf[yy[keep], xx[keep]], zz[keep])
        sheet.paste(Image.fromarray(im), (n % cols * cell, n // cols * cell))
    sheet.save(out)
