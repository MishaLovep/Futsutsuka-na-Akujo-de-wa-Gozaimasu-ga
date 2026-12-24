"""Ajudantes para escrever recursos (json, idiomas, ícones) de cada mod."""
import json, os
from PIL import Image, ImageDraw, ImageFilter, ImageChops
from art import *
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'mods')

class Mod:
    def __init__(self, name):
        self.name, self.id = name, 'akujo_' + name
        self.res = os.path.normpath(f'{ROOT}/{name}/src/main/resources'); self.pt, self.en = {}, {}
    def path(self, p):
        p = f'{self.res}/{p}'; os.makedirs(os.path.dirname(p), exist_ok=True); return p
    def json(self, p, o):
        with open(self.path(p), 'w', encoding='utf-8') as f: json.dump(o, f, ensure_ascii=False, indent=1); f.write('\n')
    def data(self, p, o): self.json(f'data/{self.id}/{p}.json', o)
    def asset(self, p, o): self.json(f'assets/{self.id}/{p}.json', o)
    def tex(self, p, im): im.save(self.path(f'assets/{self.id}/textures/{p}.png'), optimize=True)
    def tr(self, k, pt, en): self.pt[k], self.en[k] = pt, en
    def item(self, i, pt, en, im=None, parent='item/generated'):
        if im is not None: self.tex('item/' + i, im)
        self.asset('models/item/' + i, {'parent': 'minecraft:' + parent, 'textures': {'layer0': f'{self.id}:item/{i}'}})
        self.tr(f'item.{self.id}.{i}', pt, en)
    def loot_self(self, b, item=None):
        self.data('loot_table/blocks/' + b, {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': item or f'{self.id}:{b}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    def tag(self, reg, name, vals, ns='minecraft'): self.json(f'data/{ns}/tags/{reg}/{name}.json', {'values': vals})
    def shaped(self, name, pattern, key, out, n=1, cat='misc'):
        self.data('recipe/' + name, {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': pattern, 'key': {k: ing(v) for k, v in key.items()}, 'result': {'id': self.q(out), 'count': n}})
        self.unlock(name, next(iter(key.values())))
    def shapeless(self, name, ings, out, n=1):
        self.data('recipe/' + name, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [ing(i) for i in ings], 'result': {'id': self.q(out), 'count': n}})
        self.unlock(name, ings[0])
    def smelt(self, name, i, out, xp=.35, food=False):
        for t, k, tm in ((('smelting', '', 200), ('smoking', '_smoking', 100), ('campfire_cooking', '_campfire', 600)) if food else (('smelting', '', 200), ('blasting', '_blasting', 100))):
            self.data('recipe/' + name + k, {'type': 'minecraft:' + t, 'category': 'food' if food else 'misc', 'ingredient': ing(i), 'result': {'id': self.q(out)}, 'experience': xp, 'cookingtime': tm})
    def unlock(self, name, i):
        g = ing(i); it = '#' + g['tag'] if 'tag' in g else g['item']; r = f'{self.id}:{name}'
        self.data('advancement/recipes/' + name, {'parent': 'minecraft:recipes/root', 'criteria': {'has': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': it}]}}, 'recipe': {'trigger': 'minecraft:recipe_unlocked', 'conditions': {'recipe': r}}}, 'requirements': [['has', 'recipe']], 'rewards': {'recipes': [r]}})
    def q(self, i): return i if ':' in i else f'{self.id}:{i}'
    def done(self, icon=None):
        self.asset('lang/pt_br', self.pt); self.asset('lang/en_us', self.en)
        if icon is not None:
            bg = badge(*icon); bg.save(self.path(f'assets/{self.id}/icon.png'))
        print(self.id, len(self.pt), 'textos')

def ing(v): return {'tag': v[1:]} if v.startswith('#') else {'item': v if ':' in v else 'minecraft:' + v}

class Icon:
    """Tela 32x32 desenhada em alta resolução, com sombreamento e contorno."""
    def __init__(self, n=32, k=8):
        self.n, self.k = n, k; self.im = Image.new('RGBA', (n * k, n * k), (0, 0, 0, 0))
    def shape(self, fn, stops, horizontal=False):
        """Preenche com degradê a máscara desenhada por fn(draw, p)."""
        m = Image.new('L', self.im.size, 0); fn(ImageDraw.Draw(m), self.p); b = m.getbbox()
        if not b: return self
        g = gradient(b[2] - b[0], b[3] - b[1], stops, horizontal).convert('RGBA'); self.im.paste(g, b[:2], m.crop(b)); return self
    def p(self, *xy): return [v * self.k for v in xy] if not isinstance(xy[0], tuple) else [(a * self.k, b * self.k) for a, b in xy]
    def poly(self, pts, stops, h=False): return self.shape(lambda d, p: d.polygon(p(*pts), fill=255), stops, h)
    def oval(self, a, b, c, e, stops, h=False): return self.shape(lambda d, p: d.ellipse(p(a, b, c, e), fill=255), stops, h)
    def rect(self, a, b, c, e, stops, r=0, h=False): return self.shape(lambda d, p: d.rounded_rectangle(p(a, b, c, e), r * self.k, fill=255), stops, h)
    def line(self, pts, col, w): ImageDraw.Draw(self.im).line(self.p(*pts), fill=rgb(col) + (255,), width=int(w * self.k), joint='curve'); return self
    def motif(self, kind, x, y, r, a, b): motif(ImageDraw.Draw(self.im), kind, x * self.k, y * self.k, r * self.k, rgb(a) + (255,), rgb(b) + (255,)); return self
    def glow(self, col, r=2.5, a=150):
        m = self.im.getchannel('A').filter(ImageFilter.GaussianBlur(r * self.k)).point(lambda v: min(255, int(v * a / 110)))
        g = Image.new('RGBA', self.im.size, rgb(col) + (0,)); g.putalpha(m); g.alpha_composite(self.im); self.im = g; return self
    def out(self, outline='#1e1018', soft=False):
        im = self.im.resize((self.n, self.n), Image.LANCZOS)
        if soft or not outline: return im
        a = im.getchannel('A').point(lambda v: 255 if v > 100 else 0); im.putalpha(a)
        o = Image.new('L', a.size, 0)
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): o = ImageChops.lighter(o, ImageChops.offset(a, dx, dy))
        base = Image.new('RGBA', im.size, rgb(outline) + (0,)); base.putalpha(o); base.paste(im, (0, 0), a); return base

def font(sz):
    from PIL import ImageFont
    for f in ('/usr/share/fonts/opentype/ipafont-gothic/ipag.ttf', '/usr/share/fonts/truetype/fonts-japanese-gothic.ttf', '/usr/share/fonts/opentype/noto/NotoSerifCJK-Regular.ttc', '/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc'):
        if os.path.exists(f): return ImageFont.truetype(f, sz)
    return None

def badge(a, b, kind, c1, c2):
    ic = Icon(128, 4); ic.rect(4, 4, 124, 124, [(0, light(a, .15)), (1, b)], 22); ic.rect(9, 9, 119, 119, [(0, '#f6d878'), (.5, '#a87828'), (1, '#f0cc68')], 18)
    ic.rect(12, 12, 116, 116, [(0, a), (1, b)], 16); ic.motif(kind, 64, 66, 32, c1, c2); return ic.out(None)
