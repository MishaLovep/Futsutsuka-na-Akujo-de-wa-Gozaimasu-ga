"""Plantas por dias e estações: sprites, itens, receitas e textos. Chamado por gen_rpg_jobs_harvest.py."""
import math, random
from pack import *
import pixel as px
A = 'akujo_harvest:'
# forma, cor clara, cor escura, folha, pt, en
C = {
 'strawberry': ('berry', '#ff5a5a', '#b01830', '#4aa83a', 'Morango', 'Strawberry'), 'corn': ('corn', '#ffe05a', '#d89a1a', '#5aa83a', 'Milho', 'Corn'), 'eggplant': ('eggplant', '#9a5ac8', '#3a1a5a', '#4a8a3a', 'Berinjela', 'Eggplant'), 'leek': ('leek', '#e8f4d0', '#3a8a4a', '#4aa04a', 'Alho-poró', 'Leek'),
 'daikon': ('root', '#ffffff', '#c8d4c0', '#5ab84a', 'Nabo Daikon', 'Daikon'), 'millet': ('grain', '#ffe08a', '#c8882a', '#a8a83a', 'Painço Dourado', 'Golden Millet'), 'taro': ('root', '#c89a70', '#6a4028', '#3a8a4a', 'Inhame de Kou', 'Kou Taro'), 'kabocha': ('squash', '#4a7a4a', '#1a3a24', '#4a8a3a', 'Abóbora Kabocha', 'Kabocha Squash'),
 'blood_tomato': ('berry', '#f0402a', '#8a1018', '#3a7a34', 'Tomate Rubro', 'Blood Tomato'), 'fire_pepper': ('pepper', '#ff7a2a', '#c01a14', '#3a7a34', 'Pimenta-de-Fogo', 'Fire Pepper'), 'ember_lily': ('flower', '#ffb04a', '#d83a1a', '#6a5a2a', 'Lírio de Brasa', 'Ember Lily'), 'ash_root': ('root', '#8a7a80', '#3a2a34', '#8a4a2a', 'Raiz de Cinza', 'Ash Root'),
 'pearl_rice': ('grain', '#ffffff', '#d8d0e0', '#8ab84a', 'Arroz Pérola', 'Pearl Rice'), 'saffron': ('flower', '#c88af0', '#6a3aa8', '#5a9a4a', 'Açafrão', 'Saffron'), 'jade_melon': ('squash', '#8ae0a8', '#2a8a5a', '#4a9a4a', 'Melão de Jade', 'Jade Melon'), 'amber_grape': ('grape', '#ffd06a', '#c87a1a', '#7a9a3a', 'Uva Âmbar', 'Amber Grape'),
 'moon_bean': ('bean', '#e8f0ff', '#8a9ad0', '#4a9a6a', 'Feijão-da-Lua', 'Moon Bean'), 'indigo_berry': ('berry', '#6a7af0', '#2a2a8a', '#3a8a5a', 'Mirtilo Índigo', 'Indigo Berry'), 'lotus_root': ('lotus', '#ffd8e0', '#c88a9a', '#3a9a7a', 'Raiz de Lótus', 'Lotus Root'), 'lantern_mushroom': ('mushroom', '#ffe08a', '#d86a2a', '#8a7ab0', 'Cogumelo-Lanterna', 'Lantern Mushroom'),
 'cold_barley': ('grain', '#d8ecf8', '#7aa0c0', '#8ab0b0', 'Cevada Fria', 'Cold Barley'), 'blue_ginseng': ('root', '#7ac0f0', '#2a5a9a', '#4a9aa0', 'Ginseng Azul', 'Blue Ginseng'), 'snow_cabbage': ('cabbage', '#f0fff8', '#8ac8c0', '#8ad0b8', 'Repolho-das-Neves', 'Snow Cabbage'), 'frost_berry': ('berry', '#c8f4ff', '#4aa0d8', '#7ab8c0', 'Fruta-de-Gelo', 'Frost Berry')}
def sprite(k, st):
    f, a, b, g, *_ = C[k]; r = random.Random(k); im = Image.new('RGBA', (16, 16)); G = px.pal(g, 5, .4); F = [mix(b, a, i / 3) for i in range(4)]
    def P(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: im.putpixel((int(x), int(y)), tuple(rgb(c))[:3] + (255,))
    if st == 0: [(P(x, 15, G[2]), P(x, 14, G[3]), P(x + d, 13, G[4])) for x, d in ((3, 1), (8, -1), (12, 1))]; return im
    h = (0, 5, 8, 11, 13)[st]; ripe = st == 4
    def blob(cx, cy, w, hh, pal_):
        for y in range(-hh, hh + 1):
            for x in range(-w, w + 1):
                if (x / (w + .4)) ** 2 + (y / (hh + .4)) ** 2 <= 1: P(cx + x, cy + y, pal_[max(0, min(len(pal_) - 1, int(len(pal_) * (.62 - (x + y * 1.4) / (w + hh + 2) * .55))))])
    if f in ('grain', 'corn', 'leek'):
        for i, x in enumerate((2, 5, 8, 11, 14) if f != 'corn' else (4, 11)):
            hh = h - (i * 7 % 3); [P(x + (1 if q > hh * .6 and i % 2 else 0), 15 - q, G[1 + q * 3 // (hh + 1)]) for q in range(hh)]
            if f == 'leek': [P(x + s_ * (1 + q // 3), 15 - hh + q, G[3 + (q % 2)]) for s_ in (-1, 1) for q in range(0, hh - 2)]; [P(x, 15 - q, F[3]) for q in range(3)] if ripe else None
            elif f == 'corn':
                [P(x + s_ * q, 15 - hh // 2 - q + (q * q) // 4 + d, G[2 + (q % 2)]) for s_ in (-1, 1) for q in range(1, 4) for d in (0, 4)]
                if ripe: blob(x + 1, 6, 1, 3, F); P(x + 1, 2, G[4])
            else:
                if st > 1: P(x - 1, 15 - hh // 2, G[3]); P(x + 1, 14 - hh // 2, G[4])
                if st >= 3: [P(x + ((q + i) % 2), 15 - hh + q, F[(3 - q % 3) if ripe else 1]) for q in range(5 if ripe else 3)]; [P(x - 1, 16 - hh + q, F[2]) for q in range(0, 4, 2)] if ripe else None
        return im
    if f in ('root', 'cabbage', 'squash', 'lotus'):
        if f == 'cabbage':
            blob(8, 15 - h // 2 + 1, min(6, 2 + st), max(2, h // 2 - 1), G if st < 3 else [G[1], G[2]] + F)
            if ripe: [P(8 + int(math.cos(t) * 4), 10 + int(math.sin(t) * 3), F[3]) for t in (3.4, 4, 4.7, 5.4)]; blob(8, 10, 2, 2, F)
            return im
        for i, (dx, hh) in enumerate(((-5, h - 3), (-2, h), (2, h - 1), (5, h - 4))):
            for q in range(max(1, hh)): P(8 + dx * q / max(1, hh), 15 - q, G[1 + (q * 3) // (hh + 1)])
            blob(8 + dx, 15 - hh, 1 if st < 3 else 2, 1, G) if f != 'root' or st > 1 else None
        if f == 'lotus' and ripe: blob(8, 4, 2, 2, F); P(8, 4, '#ffe070'); P(5, 4, F[2]); P(11, 4, F[2])
        if ripe and f == 'root': [(P(x, 15, F[2]), P(x, 14, F[3]), P(x + 1, 15, F[1]), P(x + 1, 14, F[2])) for x in (3, 7, 11)]
        if ripe and f == 'squash': blob(8, 11, 5, 4, F); [P(x, y, F[0]) for x in (5, 8, 11) for y in range(9, 14)]; P(8, 6, G[1])
        return im
    if f == 'mushroom':
        for x, hh, w in ((4, h - 4, 2), (10, h - 1, 3), (13, h - 7, 1)):
            if hh < 2: continue
            [P(x + d, 15 - q, '#f4e8d0' if d == 0 else '#d0bca0') for q in range(hh) for d in (0, 1)]; [P(x + d, 15 - hh + j, F[3 - j if ripe else 1 - (j > 0)]) for j in range(3) for d in range(-w + (2 - j if j < 2 else 0), w + 2 - (2 - j if j < 2 else 0))]
        return im
    # arbustos, flores e trepadeiras
    for x, hh in ((4, h - 2), (8, h), (12, h - 3)): [P(x, 15 - q, G[1]) for q in range(max(1, hh))]
    for _ in range(st * 9):
        x, y = r.randrange(2, 14), 15 - r.randrange(1, h + 1); v = r.randrange(1, 5); P(x, y, G[v]); P(x + 1, y, G[max(0, v - 1)]); P(x, y + 1, G[max(0, v - 2)])
    if f == 'flower':
        if st >= 3:
            for x, y in ((4, 15 - h + 2), (8, 15 - h), (12, 15 - h + 3)): blob(x, y, 2 if ripe else 1, 2 if ripe else 1, F if ripe else G[2:]); P(x, y, '#fff0a0' if ripe else F[2]); [P(x + d, y - 2, F[3]) for d in (-1, 1)] if ripe else None
    elif st == 3: [P(x, y, '#fff4e0') for x, y in ((4, 8), (9, 6), (12, 10), (6, 11))]
    elif ripe:
        for x, y in ((3, 8), (8, 5), (12, 8), (6, 11), (11, 12)):
            if f == 'berry': blob(x, y, 1, 1, F); P(x - 1, y - 1, F[3]); P(x, y - 2, G[4])
            elif f == 'pepper': [P(x + (q == 3), y - 1 + q, F[3 - q % 3]) for q in range(4)]; P(x, y - 2, G[4])
            elif f == 'eggplant': [P(x + d, y - 1 + q, F[2 - d + (q == 0)]) for q in range(4) for d in (0, 1)]; P(x, y - 2, G[4]); P(x + 1, y - 2, G[4])
            elif f == 'grape': [P(x + d - 1, y + q, F[(d + q) % 3 + 1]) for q in range(3) for d in range(3 - q)]
            elif f == 'bean': [P(x + q // 2, y - 1 + q, F[1 + q % 3]) for q in range(4)]
    return im
def icon(k):
    f, a, b, g, *_ = C[k]; i = Icon(); S_ = [(0, light(a, .35)), (.5, a), (1, b)]; GR = [(0, light(g, .3)), (1, dark(g, .3))]
    def leaf(x, y, d=1): i.poly([(x, y), (x + 6 * d, y - 4), (x + 9 * d, y + 1), (x + 4 * d, y + 3)], GR)
    if f == 'berry': i.poly([(7, 11), (25, 11), (23, 21), (16, 30), (9, 21)], S_) if k == 'strawberry' else i.oval(5, 8, 27, 29, S_); i.poly([(16, 11), (8, 8), (13, 6), (16, 3), (19, 6), (24, 8)], GR); [i.line([(x, y), (x + .1, y + 1.4)], '#ffe8a0' if k == 'strawberry' else light(a, .7), 1) for x, y in ((12, 15), (18, 14), (15, 19), (20, 19), (13, 23))]
    elif f == 'corn': i.oval(10, 3, 22, 28, S_); [i.line([(x, 6), (x, 25)], b, .7) for x in (13, 16, 19)]; [i.line([(11, y), (21, y)], b, .6) for y in range(7, 25, 3)]; i.poly([(8, 30), (6, 15), (13, 23), (16, 31)], GR); i.poly([(24, 30), (26, 15), (19, 23), (16, 31)], GR)
    elif f == 'eggplant': i.poly([(20, 7), (25, 12), (20, 27), (10, 30), (5, 24), (9, 15)], S_); i.poly([(18, 4), (28, 9), (24, 14), (17, 9)], GR); i.line([(24, 7), (28, 2)], g, 2); i.line([(11, 18), (9, 23)], light(a, .6), 1.6)
    elif f == 'leek': i.poly([(5, 29), (9, 31), (20, 16), (16, 13)], [(0, '#c8e8a0'), (1, '#ffffff')]); [i.line([(18, 15), (x, y)], c, 3) for x, y, c in ((18, 2, g), (25, 3, light(g, .2)), (30, 10, dark(g, .15)))]; [i.line([(6, 30), (x, 31.6)], '#c8b090', .8) for x in (2, 4, 7)]
    elif f == 'root': i.poly([(8, 10), (24, 10), (25, 16), (19, 25), (16, 31), (13, 25), (7, 16)], S_); [i.line([(16, 11), (x, y)], g if q % 2 else light(g, .25), 2.8) for q, (x, y) in enumerate(((9, 3), (16, 1), (23, 3)))]; [i.line([(x, y), (x + 5, y)], b, .8) for x, y in ((9, 15), (15, 19), (12, 23))]
    elif f == 'grain': i.line([(8, 31), (17, 14), (22, 4)], g, 1.6); i.line([(12, 31), (17, 18), (12, 6)], g, 1.4); [i.oval(x - 2, y - 2.4, x + 2, y + 2.4, S_) for x, y in ((22, 4), (19, 7), (24, 8), (18, 11), (22, 12), (17, 15), (12, 6), (9, 9), (14, 10), (10, 13), (14, 14))]
    elif f == 'squash': i.oval(3, 9, 29, 29, S_); [i.shape(lambda d, p, x=x: d.arc(p(x, 9, 32 - x, 29), 0, 360, fill=255, width=6), [(0, b), (1, b)]) for x in (7.5, 12)]; i.line([(16, 10), (15, 4), (19, 2)], '#6a5a30', 2.6)
    elif f == 'pepper': i.poly([(11, 9), (20, 8), (22, 16), (17, 25), (8, 30), (13, 22), (11, 15)], S_); i.poly([(10, 9), (15, 5), (21, 8), (16, 11)], GR); i.line([(15, 6), (18, 1)], g, 2); i.line([(14, 12), (14, 18)], light(a, .6), 1.3)
    elif f == 'flower': i.line([(16, 18), (15, 31)], g, 2); i.poly([(15, 28), (23, 22), (24, 26)], GR); [i.poly([(16, 15), (16 + math.cos(t - .32) * 11, 14 + math.sin(t - .32) * 11), (16 + math.cos(t) * 14, 14 + math.sin(t) * 13), (16 + math.cos(t + .32) * 11, 14 + math.sin(t + .32) * 11)], S_) for t in [q * math.pi / 3 + .3 for q in range(6)]]; i.oval(13.5, 11.5, 18.5, 16.5, [(0, '#fff4a8'), (1, '#e8902a')])
    elif f == 'grape': [i.oval(x - 3.4, y - 3.4, x + 3.4, y + 3.4, S_) for x, y in ((9, 11), (16, 11), (23, 11), (12, 17), (20, 17), (16, 23), (12.5, 23), (16, 28))]; i.line([(16, 9), (17, 2)], '#7a5a30', 2); leaf(17, 6)
    elif f == 'bean': [i.line([(x, y), (x + 9, y + 8), (x + 12, y + 17)], b, 6.4) or i.line([(x, y), (x + 9, y + 8), (x + 12, y + 17)], a, 4.4) for x, y in ((4, 8), (12, 4))]; [i.oval(x - 1.6, y - 1.6, x + 1.6, y + 1.6, [(0, '#ffffff'), (1, b)]) for x, y in ((8, 11), (13, 17), (16, 7), (21, 13))]
    elif f == 'lotus': i.oval(3, 8, 21, 26, S_); i.oval(15, 13, 29, 27, S_); [i.oval(12 + math.cos(t) * 5 - 1.4, 17 + math.sin(t) * 5 - 1.4, 12 + math.cos(t) * 5 + 1.4, 17 + math.sin(t) * 5 + 1.4, [(0, dark(b, .4)), (1, dark(b, .4))]) for t in [q * 1.05 for q in range(6)]]
    elif f == 'mushroom': i.poly([(12, 16), (20, 16), (21, 30), (11, 30)], [(0, '#fff4e0'), (1, '#c8b090')]); i.poly([(3, 18), (6, 9), (16, 3), (26, 9), (29, 18)], S_); [i.oval(x, y, x + 3.4, y + 3, [(0, '#fffbe8'), (1, '#ffe8a0')]) for x, y in ((9, 10), (16, 6), (20, 12), (13, 13))]
    elif f == 'cabbage': i.oval(3, 6, 29, 29, [(0, light(g, .2)), (1, dark(g, .2))]); i.oval(7, 8, 25, 26, S_); [i.line([(16, 26), (x, y)], light(a, .5), 1.1) for x, y in ((9, 13), (13, 10), (16, 8), (19, 10), (23, 13))]
    return i.out(dark(b, .55))
SE = 'spring summer autumn winter'.split()
def beds(h):
    # O topo da terra arada fica um pixel abaixo do bloco da planta.
    # A lâmina de água fica um pouco acima do solo para não piscar.
    for wet in (False, True):
        n = 'watered' if wet else 'mulch'
        soil = Image.new('RGBA', (16,16))
        d = ImageDraw.Draw(soil)
        r = random.Random(17)
        for x in range(16):
            for y in range(16):
                ridge = x % 5
                if ridge < 2 and 0 < y < 15:
                    d.point((x,y),r.choice(('#443033','#513531','#3e2724') if wet else ('#795034','#9a6a3f','#71432a')))
                if r.random() < .09:
                    d.point((x,y),'#583624' if wet else '#d59c58')
        if wet:
            for x,y in ((0,4),(5,11),(10,2),(10,9)):
                d.line((x,y,x,y+2),'#557f8e')
                d.point((x+1,y+1),'#9acece')
        h.tex('block/'+n,soil)
        h.asset('models/block/'+n, {'textures':{'soil':A+'block/'+n},
            'elements':[{'from':[0,-.94,0],'to':[16,-.94,16],
                         'faces':{'up':{'texture':'#soil','uv':[0,0,16,16]}}}]})
    # Duas fileiras de grãos, touceiras para bagas e folhagem aberta nas raízes.
    for name, layers in {'rows':[(4,16,16,0),(12,16,16,0),(8,14,15,90)],
                         'bush':[(8,16,16,-45),(8,16,16,45),(5,11,12,0)],
                         'leaf':[(8,16,16,-45),(8,16,16,45),(8,13,13,0)]}.items():
        parts = []
        for z,w,height,angle in layers:
            vertical = angle==90
            part = {'from':[8,-1,8-w/2] if vertical else [8-w/2,-1,z],
                    'to':[8,height-1,8+w/2] if vertical else [8+w/2,height-1,z],
                    'shade':False, 'faces':{side:{'texture':'#cross','uv':[0,0,16,16]}
                                          for side in (('east','west') if vertical else ('north','south'))}}
            if not vertical and angle:
                part['rotation']={'axis':'y','angle':angle,'origin':[8,0,8]}
            parts.append(part)
        h.asset('models/block/garden_'+name,{'ambientocclusion':False,'textures':{'particle':'#cross'},'elements':parts})


def build(h):
    beds(h)
    for k, (f, a, b, g, pt, en) in C.items():
        family = 'rows' if f in ('grain','leek','corn') else 'leaf' if f in ('root','squash','lotus','cabbage') else 'bush'
        parts = []
        for st in range(5):
            path = f'block/farm_{k}_{st}'
            h.tex(path, sprite(k,st))
            h.asset('models/'+path, {'parent':A+'block/garden_'+family,'textures':{'cross':A+path}})
            parts.append({'when':{'stage':str(st)}, 'apply':{'model':A+path}})
        for watered, soil in [('true','watered'),('false','mulch')]:
            parts.append({'when':{'watered':watered},'apply':{'model':A+'block/'+soil}})
        h.asset('blockstates/farm_'+k,{'multipart':parts})
        h.tr('block.akujo_harvest.farm_'+k,pt,en)
        h.item(k, pt, en, icon(k)); i = Icon(); i.poly([(6, 8), (26, 8), (28, 29), (4, 29)], [(0, '#f0dcb0'), (1, '#b89058')]); i.poly([(7, 8), (10, 3), (22, 3), (25, 8)], [(0, '#e0c890'), (1, '#c8a468')]); i.line([(6, 8.5), (26, 8.5)], '#a83a2a', 1.6); i.oval(10, 13, 22, 25, [(0, light(a, .2)), (1, b)]); i.line([(16, 14), (19, 11)], g, 2); i.line([(8,11),(6,27),(26,27),(24,11)],'#fff1c6',1)
        i.line([(15,14),(17,12),(20,12)],'#fff5a8',1)
        i.poly([(15,14),(10,10),(14,10),(17,12)],[(0,light(g,.5)),(1,g)])
        i.line([(8,6),(24,6)],'#875331',1)
        h.item(k + '_seeds', 'Sementes de ' + pt, en + ' Seeds', i.out('#4a2e14'))
    r = random.Random(2); im = Image.new('RGBA', (16, 16)); [im.putpixel((x + (q // 4) * d, 15 - q), rgb(['#6a5436', '#8a7048', '#4a3a26'][(q + x) % 3]) + (255,)) for x, d in ((5, -1), (8, 0), (11, 1)) for q in range(9)]; h.tex('block/withered_crop', im); h.asset('models/block/withered_crop', {'parent': 'minecraft:block/cross', 'textures': {'cross': A + 'block/withered_crop'}}); h.asset('blockstates/withered_crop', {'variants': {'': {'model': A + 'block/withered_crop'}}}); h.tr('block.akujo_harvest.withered_crop', 'Planta Murcha', 'Withered Crop')
    for n, pt, en, c1, c2 in (('watering_can', 'Regador', 'Watering Can', '#c8d0d8', '#5a6a7a'), ('jade_watering_can', 'Regador de Jade', 'Jade Watering Can', '#a8f0c8', '#2a7a5a')):
        i = Icon(); i.poly([(12, 13), (27, 13), (28, 28), (11, 28)], [(0, c1), (1, c2)]); i.line([(12, 22), (5, 14), (3, 10)], c2, 3.4); i.line([(12, 21), (5, 13)], c1, 1.4); i.poly([(0, 9), (6, 6), (7, 9), (2, 12)], [(0, c1), (1, c2)]); i.shape(lambda d, p: d.arc(p(14, 4, 26, 22), 180, 360, fill=255, width=20), [(0, c1), (1, c2)]); i.line([(12,14),(27,14)],'#ffe6a4',1.4); i.line([(12,26),(27,26)],'#d59b4c',1.6); i.motif('peony' if n.startswith('jade') else 'wave',19.5,21,5,'#fff4cf','#e39844'); h.item(n, pt, en, i.out('#1a2430'))
    for n, pt, en, c in (('compost', 'Adubo', 'Compost', '#8a6a40'), ('spirit_compost', 'Adubo Espiritual', 'Spirit Compost', '#6a7ab0')):
        i = Icon(); i.poly([(3, 27), (8, 17), (16, 12), (24, 17), (29, 27)], [(0, light(c, .3)), (1, dark(c, .35))]); [i.oval(x, y, x + 3, y + 2.4, [(0, light(c, .5)), (1, dark(c, .2))]) for x, y in ((9, 20), (15, 16), (20, 21), (13, 24))]; i.line([(16, 13), (16, 6)], '#5aa03a', 1.8); i.poly([(16, 8), (22, 4), (21, 9)], [(0, '#9ae05a'), (1, '#3a8a2a')]); i.poly([(16, 10), (10, 6), (11, 11)], [(0, '#9ae05a'), (1, '#3a8a2a')]); h.item(n, pt, en, i.out(dark(c, .6)))
    i = Icon(); i.poly([(6, 4), (26, 3), (28, 28), (7, 30)], [(0, '#4a8a4a'), (1, '#1e4a2e')]); i.poly([(24, 5), (28, 6), (29, 28), (27, 28)], [(0, '#fff4d8'), (1, '#c8b080')]); i.rect(10, 8, 22, 20, [(0, '#fff4d8'), (1, '#e0cc98')]); i.motif('flower', 16, 14, 4, '#e8a83a', '#fff0a0'); h.item('almanac', 'Almanaque das Estações', 'Seasons Almanac', i.out('#0e2a1a'))
    # espantalho e caixa
    el = lambda a, b, t: {'from': a, 'to': b, 'faces': {f_: {'texture': '#' + t, 'uv': [0, 0, min(16, max(1, abs(b[0] - a[0]) if f_ not in ('east', 'west') else abs(b[2] - a[2]))), min(16, max(1, abs(b[1] - a[1]) if f_ not in ('up', 'down') else abs(b[2] - a[2])))]} for f_ in ('north', 'south', 'east', 'west', 'up', 'down')}}
    face = px.img(lambda x, y: '#3a2a1a' if (x, y) in ((4, 5), (5, 5), (10, 5), (11, 5), (4, 6), (11, 6), (6, 10), (7, 11), (8, 11), (9, 10)) else '#e87a6a' if (x, y) in ((3, 8), (12, 8)) else px.pal('#e8d8b0', 5, .2)[(x * 7 + y * 5) % 4 + 1]); h.tex('block/scarecrow_face', face)
    h.asset('models/block/scarecrow', {'parent': 'minecraft:block/block', 'textures': {'particle': 'minecraft:block/hay_block_side', 's': 'minecraft:block/hay_block_side', 'w': 'akujo_woods:block/sugi_planks', 'c': 'minecraft:block/blue_wool', 'f': A + 'block/scarecrow_face', 't': 'akujo_decor:block/tatami'}, 'elements': [el([7, 0, 7], [9, 14, 9], 'w'), el([-4, 15, 7], [20, 17, 9], 'w'), el([4, 8, 5.5], [12, 18, 10.5], 'c'), el([-2, 13, 6], [4, 18, 10], 'c'), el([12, 13, 6], [18, 18, 10], 'c'), {'from': [4.5, 18, 4.5], 'to': [11.5, 25, 11.5], 'faces': {f_: {'texture': '#f', 'uv': [0, 0, 16, 16]} for f_ in ('north', 'south', 'east', 'west', 'up', 'down')}}, el([1, 25, 1], [15, 26, 15], 't'), el([4, 26, 4], [12, 28, 12], 't'), el([6, 28, 6], [10, 30, 10], 't')], 'display': {'gui': {'rotation': [20, 200, 0], 'translation': [0, -3, 0], 'scale': [.5, .5, .5]}}})
    h.asset('blockstates/scarecrow', {'variants': {f'facing={d}': {'model': A + 'block/scarecrow', **({'y': y} if y else {})} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}); h.asset('models/item/scarecrow', {'parent': A + 'block/scarecrow'}); h.tr('block.akujo_harvest.scarecrow', 'Espantalho Kakashi', 'Kakashi Scarecrow'); h.loot_self('scarecrow')
    pl = px.planks('#c89a58', 4); side = pl.copy(); [side.putpixel((x, y), rgb('#8a3a24') + (255,)) for x in range(16) for y in (0, 1, 14, 15)]; [side.putpixel((x, y), rgb('#8a3a24') + (255,)) for y in range(16) for x in (0, 15)]; [side.putpixel((x, y), rgb('#f0c050') + (255,)) for x, y in ((7, 5), (8, 5), (6, 6), (9, 6), (6, 7), (9, 7), (7, 8), (8, 8), (7, 6), (8, 7))]; h.tex('block/shipping_box_side', side)
    tp = pl.copy(); [tp.putpixel((x, y), rgb('#5a2a18') + (255,)) for x in range(3, 13) for y in (6, 7, 8, 9)]; [tp.putpixel((x, y), rgb('#8a3a24') + (255,)) for x in range(16) for y in (0, 15)]; [tp.putpixel((x, y), rgb('#8a3a24') + (255,)) for y in range(16) for x in (0, 15)]; h.tex('block/shipping_box_top', tp)
    h.asset('models/block/shipping_box', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': A + 'block/shipping_box_top', 'bottom': A + 'block/shipping_box_side', 'side': A + 'block/shipping_box_side'}}); h.asset('blockstates/shipping_box', {'variants': {'': {'model': A + 'block/shipping_box'}}}); h.asset('models/item/shipping_box', {'parent': A + 'block/shipping_box'}); h.tr('block.akujo_harvest.shipping_box', 'Caixa de Remessa', 'Shipping Box'); h.loot_self('shipping_box'); h.tag('block', 'mineable/axe', [A + 'shipping_box', A + 'scarecrow'])
    def bowl(n, pt, en, liq, tops, rim):
        i = Icon(); i.oval(4, 8, 28, 20, [(0, light(liq, .3)), (1, liq)]); [i.oval(x - 3, y - 2, x + 3, y + 2, [(0, light(c, .3)), (1, dark(c, .15))]) for x, y, c in tops]; i.poly([(3, 14), (29, 14), (23, 28), (9, 28)], [(0, rim), (1, dark(rim, .5))]); i.motif('cloud', 16, 21, 3, '#f0c860', '#f0c860'); h.item(n, pt, en, i.out(dark(rim, .7)))
    bowl('kabocha_stew', 'Ensopado de Kabocha', 'Kabocha Stew', '#f0a03a', ((11, 11, '#4a8a4a'), (19, 12, '#ffd070')), '#b0762a'); bowl('fire_ramen', 'Lámen de Fogo', 'Fire Ramen', '#d8401a', ((10, 11, '#fff0c0'), (17, 10, '#ff8a3a'), (22, 12, '#5ab04a')), '#8a1a1a'); bowl('saffron_rice', 'Arroz de Açafrão', 'Saffron Rice', '#ffd84a', ((13, 11, '#ffe890'), (20, 11, '#c86af0')), '#e8dcc0'); bowl('snow_hotpot', 'Nabe das Neves', 'Snow Hotpot', '#d8f0f0', ((10, 12, '#a8e0c8'), (17, 10, '#ffffff'), (22, 12, '#8ac8f0')), '#3a4a6a')
    i = Icon(); [i.oval(x, y, x + 13, y + 11, [(0, '#c8c0ff'), (.6, '#8a80e0'), (1, '#4a3a9a')]) for x, y in ((3, 16), (16, 16), (9.5, 7))]; h.item('indigo_mochi', 'Mochi Índigo', 'Indigo Mochi', i.out('#1e144a'))
    h.shapeless('kabocha_stew', ['bowl', A + 'kabocha', A + 'daikon', A + 'taro'], 'kabocha_stew'); h.shapeless('fire_ramen', ['bowl', A + 'fire_pepper', A + 'blood_tomato', 'wheat', 'egg'], 'fire_ramen'); h.shapeless('saffron_rice', ['bowl', A + 'saffron', A + 'pearl_rice', A + 'pearl_rice'], 'saffron_rice'); h.shapeless('indigo_mochi', [A + 'indigo_berry', A + 'rice', 'sugar'], 'indigo_mochi', 2); h.shapeless('snow_hotpot', ['bowl', A + 'snow_cabbage', A + 'leek', A + 'blue_ginseng', 'cooked_salmon'], 'snow_hotpot')
    h.shaped('watering_can', ['I  ', 'IWI', ' I '], {'I': 'copper_ingot', 'W': 'water_bucket'}, 'watering_can'); h.shaped('jade_watering_can', ['EQE', 'QWQ', 'EQE'], {'W': A + 'watering_can', 'Q': 'akujo_core:qi_crystal', 'E': 'emerald'}, 'jade_watering_can'); h.shapeless('compost', ['bone_meal', 'dirt', 'rotten_flesh'], 'compost', 3); h.shapeless('compost_leaves', ['bone_meal', 'dirt', '#minecraft:leaves', '#minecraft:leaves'], 'compost', 3); h.shapeless('spirit_compost', [A + 'compost', A + 'compost', A + 'compost', 'akujo_core:qi_crystal'], 'spirit_compost', 3)
    h.shapeless('almanac', ['book', '#minecraft:flowers'], 'almanac'); h.shaped('scarecrow', [' T ', 'SWS', ' S '], {'T': 'hay_block', 'W': '#minecraft:wool', 'S': 'stick'}, 'scarecrow'); h.shaped('shipping_box', ['PCP', 'P P', 'PPP'], {'P': '#minecraft:planks', 'C': 'akujo_core:imperial_coin'}, 'shipping_box')
    for k in C: h.shapeless(f'{k}_seeds_back', [A + k], k + '_seeds')
    for l in '''quality.akujo.1|★ Qualidade Prata|★ Silver Quality
quality.akujo.2|★ Qualidade Ouro|★ Gold Quality
quality.akujo.3|★ Qualidade Imperial|★ Imperial Quality
tooltip.akujo.price|Vale %s moeda(s) na caixa de remessa|Worth %s coin(s) in the shipping box
tooltip.akujo.anywhere|Cresce em qualquer região|Grows in any region
tooltip.akujo.only|Só cresce nas terras do %s|Only grows in the lands of the %s
tooltip.akujo.days|Pronta em %s dias|Ready in %s days
tooltip.akujo.days_regrow|Pronta em %s dias, e de novo a cada %s|Ready in %s days, then every %s
tooltip.akujo.compost_1|Melhora a qualidade da colheita|Improves harvest quality
tooltip.akujo.compost_2|Melhora muito a qualidade e apressa a planta|Greatly improves quality and hastens growth
msg.akujo.wrong_region|Esta semente só vinga nas terras do %s|This seed only takes in the lands of the %s
msg.akujo.wrong_season|Fora de época. Plante em: %s. Sob um teto de vidro vale o ano todo.|Out of season. Plant in: %s. Under a glass roof it works all year.
msg.akujo.empty_can|O regador está vazio. Use-o na água.|The watering can is empty. Use it on water.
msg.akujo.sold|A caixa de remessa vendeu %s itens por %s moedas. Elas estão dentro dela.|The shipping box sold %s items for %s coins. They are inside it.
screen.akujo.almanac|Almanaque das Estações|Seasons Almanac
screen.akujo.almanac_all|Todas|All
screen.akujo.almanac_any|Qualquer região|Any region
screen.akujo.almanac_help|As plantas pedem água todo dia: regador, chuva ou canal ao lado. Um espantalho afasta os corvos.|Crops need water daily: watering can, rain or a nearby canal. A scarecrow keeps crows away.
key.akujo.almanac|Almanaque das Estações|Seasons Almanac'''.splitlines(): h.tr(*l.split('|'))
