"""Madeiras do Reino: texturas 16x16 em pixel art, modelos, receitas e árvores."""
import copy, math, random, sys
from pack import *
m = Mod('woods'); I = 'akujo_woods:'
# tábua, casca (claro, escuro), miolo, folha (claro, escuro)
W = {
 'ginkgo': ('#e2c06a', ('#a89a78', '#6a5c44'), '#ecd08a', None, 'Ginkgo', 'Ginkgo'), 'sugi': ('#b8683c', ('#8a4a30', '#4a2418'), '#d08a58', ('#5a8a4a', '#274a30'), 'Sugi', 'Sugi Cedar'),
 'maple': ('#a84a32', ('#6e4a40', '#38221e'), '#c8704e', None, 'Bordo', 'Maple'), 'ember': ('#4e2c30', ('#3a2a2e', '#181014'), '#7a3a34', ('#e0602a', '#5a1a1c'), 'Brasa', 'Emberwood'),
 'plum': ('#dc9c94', ('#7a5a5c', '#402c34'), '#ecbcb0', None, 'Ameixeira', 'Plum'), 'hinoki': ('#ecd8a0', ('#a87850', '#6a4228'), '#f6e8bc', ('#a8b05a', '#5a6a2c'), 'Hinoki', 'Hinoki Cypress'),
 'wisteria': ('#8e78b0', ('#746a80', '#3c3450'), '#b09cd0', None, 'Glicínia', 'Wisteria'), 'camphor': ('#6a8460', ('#6a6a50', '#34382a'), '#8aa47c', ('#4a9a6a', '#1c4c3c'), 'Cânfora', 'Camphor'),
 'frost_pine': ('#a4c0d4', ('#8a9cb0', '#4c5a70'), '#c4dcea', ('#cfe6f4', '#5a88a4'), 'Pinho-de-Gelo', 'Frost Pine'), 'black_pine': ('#46424e', ('#4a4448', '#1c1a22'), '#625c6c', ('#3a6a50', '#14302c'), 'Pinho Negro', 'Black Pine')}
def pal(c, n=6, spread=.34): return [dark(c, spread * (1 - i / ((n - 1) / 2))) if i < (n - 1) / 2 else light(c, spread * .8 * (i / ((n - 1) / 2) - 1)) for i in range(n)]
def img(fn, w=16, h=16):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = fn(x, y)
            if c is not None: im.putpixel((x, y), tuple(c[:3]) + (255,))
    return im
def planks(c, seed):
    r = random.Random(seed); P = pal(c); rows = [[r.choice([2, 3, 3, 4]) for _ in range(16)] for _ in range(16)]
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
    return img(lambda x, y: P[max(0, min(5, rows[y][x]))])
def slats(c, seed):
    P = pal(c); r = random.Random(seed); n = [[r.random() for _ in range(16)] for _ in range(16)]
    return img(lambda x, y: dark(c, .62) if x % 4 == 3 else P[max(0, min(5, [4, 3, 2][x % 4] + (1 if n[(y // 3 * 5) % 16][x] > .72 else -1 if n[(y // 4 * 7) % 16][x] < .2 else 0)))])
def bark(a, b, seed, k):
    r = random.Random(seed); P = [mix(b, a, i / 5) for i in range(6)]; col = [r.randrange(1, 5) for _ in range(16)]; g = [[0] * 16 for _ in range(16)]
    for x in range(16):
        v = col[x]
        for y in range(16):
            if r.random() < (.22 if k != 'plum' else .4): v = max(0, min(5, col[x] + r.choice([-2, -1, 0, 1, 2])))
            g[y][x] = v
    if k in ('plum', 'ginkgo', 'frost_pine'):  # lenticelas horizontais
        for _ in range(9 if k == 'plum' else 5): y, x = r.randrange(16), r.randrange(13); [g[y].__setitem__(x + q, 5) for q in range(3)]; [g[(y + 1) % 16].__setitem__(x + q, 0) for q in range(3)]
    if k in ('black_pine', 'camphor', 'maple'):  # placas
        for _ in range(7): x, y = r.randrange(15), r.randrange(13); [(g[y + q].__setitem__(x, 0), g[y + q].__setitem__(x + 1, 5)) for q in range(3)]
    im = img(lambda x, y: P[g[y][x]])
    if k == 'ember':  # veios incandescentes
        for s0 in (2, 7, 12):
            x = s0
            for y in range(16):
                if r.random() < .5: x = max(0, min(15, x + r.choice([-1, 1])))
                if y % 7 != 3: im.putpixel((x, y), rgb(['#ff8a2a', '#ffc050', '#e04a1a'][r.randrange(3)]) + (255,))
    if k == 'frost_pine': [im.putpixel((r.randrange(16), r.randrange(16)), (236, 246, 255, 255)) for _ in range(14)]
    return im
def stripped(c, seed): r = random.Random(seed); P = pal(c, 6, .24); col = [r.randrange(1, 5) for _ in range(16)]; return img(lambda x, y: P[max(0, min(5, col[x] + (1 if (x * 7 + y // 5 * 3) % 11 == 0 else -1 if (x * 5 + y // 4 * 7) % 13 == 0 else 0)))])
def top(c, a, b, strip):
    P = pal(c, 6, .26)
    def f(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5)) + .25 * min(abs(x - 7.5), abs(y - 7.5))
        if not strip and (x in (0, 15) or y in (0, 15)): return mix(a, b, .35 + .3 * ((x + y) % 2))
        return P[[4, 2, 4, 3, 1, 4, 3, 2, 4][int(d) % 9]]
    return img(f)
def leaves(a, b, seed, k):
    r = random.Random(seed); P = [mix(b, a, i / 5) for i in range(6)]; g = [[1 if r.random() < .8 else None for _ in range(16)] for _ in range(16)]
    for _ in range(46):
        x, y, v = r.randrange(16), r.randrange(16), r.randrange(2, 6)
        cl = ((0, 0), (1, 0), (0, 1), (1, 1)) if k in ('camphor',) else ((0, 0), (0, 1), (1, 1), (0, 2)) if k in ('sugi', 'hinoki') else ((0, 0), (1, 0), (2, 0), (1, 1)) if k == 'black_pine' else ((0, 0), (1, 0), (1, 1))
        for i, (dx, dy) in enumerate(cl): g[(y + dy) % 16][(x + dx) % 16] = max(1, v - i)
    if k == 'frost_pine':
        for _ in range(16): x, y = r.randrange(16), r.randrange(16); g[y][x] = 9
    if k == 'ember':
        for _ in range(14): x, y = r.randrange(16), r.randrange(16); g[y][x] = 8
    return img(lambda x, y: None if g[y][x] is None else rgb('#f8fdff') if g[y][x] == 9 else rgb('#ffd060') if g[y][x] == 8 else P[g[y][x]])
def door(c, seed, half):
    P = pal(c); base = planks(c, seed)
    def f(x, y):
        if x in (0, 15) or half == 'top' and y == 0 or half == 'bottom' and y == 15: return P[0]
        if x in (1, 14) or half == 'top' and y == 1 or half == 'bottom' and y in (0, 8, 14): return P[4]
        if x in (2, 13): return P[2]
        if half == 'top' or y < 8:  # painel de papel com treliça
            if x in (5, 10) or y % 5 == 2: return P[1]
            return shade_paper(x, y)
        return base.getpixel((x, y))[:3]
    im = img(f)
    if half == 'bottom': [im.putpixel((12, y), rgb('#f0c050') + (255,)) for y in (2, 3, 4)]
    return im
def shade_paper(x, y): return (246, 236, 208) if (x * 3 + y * 5) % 7 else (232, 218, 184)
def trap(c, seed): P = pal(c); return img(lambda x, y: P[0] if x in (0, 15) or y in (0, 15) else P[4] if x in (1, 14) or y in (1, 14) else (P[3] if x % 4 == 0 or y % 4 == 0 else P[2] if (x + y) % 8 == 0 else None) if 2 < x < 13 and 2 < y < 13 else P[2])
def sapling(k, c, lf, seed):
    r = random.Random(seed); im = Image.new('RGBA', (16, 16)); st = pal(W[k][1][0]); L = [mix(lf[1], lf[0], i / 4) for i in range(5)]
    for y in range(8, 16): im.putpixel((7 + (y % 5 == 0), y), st[2] + (255,)); im.putpixel((8, y), st[1] + (255,))
    for y, w in ((((1, 1), (3, 2), (5, 3), (7, 4), (9, 5)) if k in ('sugi', 'hinoki', 'frost_pine') else ((6, 3), (4, 5), (2, 4), (8, 4)))):
        for dy in (0, 1):
            for x in range(8 - w, 8 + w):
                if r.random() < .86: im.putpixel((x, y + dy), L[max(0, min(4, 3 - dy + r.choice([-1, 0, 1])))] + (255,))
    return im
def V(n): return n if ':' in n else I + 'block/' + n
def model(n, parent, tex, **k): m.asset('models/block/' + n, {'parent': 'minecraft:block/' + parent, 'textures': {a: V(b) for a, b in tex.items()}, **k})
def state(n, o): m.asset('blockstates/' + n, o)
def item(n, md=None): m.asset('models/item/' + n, {'parent': I + 'block/' + (md or n)})
def flat(n, t): m.asset('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': I + t}})
def name(n, pt, en): m.tr('block.akujo_woods.' + n, pt, en)
def column(n, side, end, pt, en):
    model(n, 'cube_column', {'side': side, 'end': end}); model(n + '_horizontal', 'cube_column_horizontal', {'side': side, 'end': end})
    state(n, {'variants': {'axis=y': {'model': V(n)}, 'axis=z': {'model': V(n + '_horizontal'), 'x': 90}, 'axis=x': {'model': V(n + '_horizontal'), 'x': 90, 'y': 90}}}); item(n); m.loot_self(n); name(n, pt, en)
TG = {}
def tag(t, *n): TG.setdefault(t, []).extend(I + x for x in n)
OLD = dict(ginkgo=('#ffe06a', '#b8781c'), maple=('#f0602a', '#7a1a18'), plum=('#ffd8e4', '#d8708c'), wisteria=('#c8a8f0', '#5a3c98'))
for i, (k, (c, (b0, b1), core, lf, pt, en)) in enumerate(W.items()):
    n = k + '_'; de = 'de ' + pt; sd = 17 + i * 11
    m.tex(f'block/{n}planks', planks(c, sd)); m.tex(f'block/{n}slats', slats(c, sd)); m.tex(f'block/{n}log', bark(b0, b1, sd, k)); m.tex(f'block/{n}log_top', top(core, b0, b1, False)); m.tex(f'block/stripped_{n}log', stripped(core, sd)); m.tex(f'block/stripped_{n}log_top', top(core, b0, b1, True))
    column(n + 'log', n + 'log', n + 'log_top', 'Tronco ' + de, en + ' Log'); column(n + 'wood', n + 'log', n + 'log', 'Madeira ' + de, en + ' Wood'); column(f'stripped_{n}log', f'stripped_{n}log', f'stripped_{n}log_top', f'Tronco {de} Descascado', f'Stripped {en} Log'); column(f'stripped_{n}wood', f'stripped_{n}log', f'stripped_{n}log', f'Madeira {de} Descascada', f'Stripped {en} Wood'); column(n + 'slats', n + 'slats', n + 'planks', 'Ripado ' + de, en + ' Slats')
    model(n + 'planks', 'cube_all', {'all': n + 'planks'}); state(n + 'planks', {'variants': {'': {'model': V(n + 'planks')}}}); item(n + 'planks'); m.loot_self(n + 'planks'); name(n + 'planks', 'Tábuas ' + de, en + ' Planks')
    tx = {'bottom': n + 'planks', 'top': n + 'planks', 'side': n + 'planks'}
    for suf, par in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')): model(f'{n}stairs{suf}', par, tx)
    out = {}
    for f, y0 in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for half in ('bottom', 'top'):
            for sh in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                y = y0 - (90 if half == 'bottom' and sh.endswith('left') else 0) + (90 if half == 'top' and sh.endswith('right') else 0); e = {'y': y % 360, 'uvlock': True, **({'x': 180} if half == 'top' else {})}
                out[f'facing={f},half={half},shape={sh}'] = {'model': V(n + 'stairs' + ('' if sh == 'straight' else '_' + sh.split('_')[0])), **{a: b for a, b in e.items() if b}}
    state(n + 'stairs', {'variants': out}); item(n + 'stairs'); m.loot_self(n + 'stairs'); name(n + 'stairs', 'Escadas ' + de, en + ' Stairs')
    model(n + 'slab', 'slab', tx); model(n + 'slab_top', 'slab_top', tx); state(n + 'slab', {'variants': {'type=bottom': {'model': V(n + 'slab')}, 'type=top': {'model': V(n + 'slab_top')}, 'type=double': {'model': V(n + 'planks')}}}); item(n + 'slab'); name(n + 'slab', 'Laje ' + de, en + ' Slab')
    m.data(f'loot_table/blocks/{n}slab', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I + n + 'slab', 'functions': [{'function': 'minecraft:set_count', 'count': 2, 'add': False, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': I + n + 'slab', 'properties': {'type': 'double'}}]}, {'function': 'minecraft:explosion_decay'}]}]}]})
    f = n + 'fence'; [model(f'{f}_{p}', q, {'texture': n + 'planks'}) for p, q in (('post', 'fence_post'), ('side', 'fence_side'), ('inventory', 'fence_inventory'))]
    state(f, {'multipart': [{'apply': {'model': V(f + '_post')}}] + [{'when': {d: 'true'}, 'apply': {'model': V(f + '_side'), 'uvlock': True, **({'y': y} if y else {})}} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))]}); item(f, f + '_inventory'); m.loot_self(f); name(f, 'Cerca ' + de, en + ' Fence')
    g = f + '_gate'; [model(g + s_, 'template_fence_gate' + s_, {'texture': n + 'planks'}) for s_ in ('', '_open', '_wall', '_wall_open')]
    state(g, {'variants': {f'facing={d},in_wall={w},open={o}': {'model': V(g + ('_wall' if w == 'true' else '') + ('_open' if o == 'true' else '')), 'uvlock': True, **({'y': y} if y else {})} for d, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270)) for w in ('true', 'false') for o in ('true', 'false')}}); item(g); m.loot_self(g); name(g, 'Portão ' + de, en + ' Fence Gate')
    d_ = n + 'door'; m.tex(f'block/{d_}_top', door(c, sd, 'top')); m.tex(f'block/{d_}_bottom', door(c, sd, 'bottom')); ic = Image.new('RGBA', (16, 16)); full = Image.new('RGBA', (16, 32)); full.paste(door(c, sd, 'top'), (0, 0)); full.paste(door(c, sd, 'bottom'), (0, 16)); ic.paste(full.resize((8, 16), 0), (4, 0)); m.tex('item/' + d_, ic); flat(d_, 'item/' + d_)
    for h in ('bottom', 'top'):
        for s_ in ('left', 'left_open', 'right', 'right_open'): model(f'{d_}_{h}_{s_}', f'door_{h}_{s_}', {'top': d_ + '_top', 'bottom': d_ + '_bottom'})
    st = {}
    for fc, y0 in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for h, hh in (('lower', 'bottom'), ('upper', 'top')):
            for hg in ('left', 'right'):
                for o in (False, True): y = (y0 + ((90 if hg == 'left' else 270) if o else 0)) % 360; st[f'facing={fc},half={h},hinge={hg},open={str(o).lower()}'] = {'model': V(f'{d_}_{hh}_{hg}' + ('_open' if o else '')), **({'y': y} if y else {})}
    state(d_, {'variants': st}); name(d_, 'Porta ' + de, en + ' Door')
    m.data(f'loot_table/blocks/{d_}', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I + d_, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': I + d_, 'properties': {'half': 'lower'}}]}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    t = n + 'trapdoor'; m.tex('block/' + t, trap(c, sd)); [model(t + s_, 'template_orientable_trapdoor' + s_, {'texture': t}) for s_ in ('_bottom', '_top', '_open')]; st = {}
    for fc, y0 in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for h in ('bottom', 'top'):
            for o in (False, True): e = {'y': (y0 + (180 if o and h == 'top' else 0)) % 360, 'x': 180 if o and h == 'top' else 0}; st[f'facing={fc},half={h},open={str(o).lower()}'] = {'model': V(t + ('_open' if o else '_' + h)), **{a: b for a, b in e.items() if b}}
    state(t, {'variants': st}); item(t, t + '_bottom'); m.loot_self(t); name(t, 'Alçapão ' + de, en + ' Trapdoor')
    leaf_id = f'akujo_decor:{k}_leaves' if lf is None else I + n + 'leaves'
    if lf:
        L = n + 'leaves'; m.tex('block/' + L, leaves(*lf, sd, k)); model(L, 'leaves', {'all': L}); state(L, {'variants': {'': {'model': V(L)}}}); item(L); name(L, 'Folhas ' + de, en + ' Leaves'); tag('block/leaves', L); tag('item/leaves', L); tag('block/mineable/hoe', L)
        silk = {'condition': 'minecraft:any_of', 'terms': [{'condition': 'minecraft:match_tool', 'predicate': {'items': 'minecraft:shears'}}, {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}
        m.data('loot_table/blocks/' + L, {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': I + L, 'conditions': [silk]}, {'type': 'minecraft:item', 'name': I + n + 'sapling', 'conditions': [{'condition': 'minecraft:survives_explosion'}, {'condition': 'minecraft:random_chance', 'chance': .06}]}, {'type': 'minecraft:item', 'name': 'minecraft:stick', 'conditions': [{'condition': 'minecraft:random_chance', 'chance': .04}]}]}]}]})
    sp = n + 'sapling'; m.tex('block/' + sp, sapling(k, c, lf or OLD[k], sd)); m.asset('models/block/' + sp, {'parent': 'minecraft:block/cross', 'textures': {'cross': V(sp)}}); state(sp, {'variants': {'': {'model': V(sp)}}}); flat(sp, 'block/' + sp); m.loot_self(sp); name(sp, 'Muda ' + de, en + ' Sapling')
    # receitas
    P = I + n + 'planks'; m.json(f'data/akujo_woods/tags/item/{n}logs.json', {'values': [I + x for x in (n + 'log', n + 'wood', f'stripped_{n}log', f'stripped_{n}wood')]})
    m.data('recipe/' + n + 'planks', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'group': 'planks', 'ingredients': [{'tag': f'akujo_woods:{n}logs'}], 'result': {'id': P, 'count': 4}}); m.unlock(n + 'planks', f'#akujo_woods:{n}logs')
    for r_, pt_, key, cnt in ((n + 'wood', ['LL', 'LL'], {'L': I + n + 'log'}, 3), (n + 'stairs', ['T  ', 'TT ', 'TTT'], {'T': P}, 4), (n + 'slab', ['TTT'], {'T': P}, 6), (f, ['TST', 'TST'], {'T': P, 'S': 'stick'}, 3), (g, ['STS', 'STS'], {'T': P, 'S': 'stick'}, 1), (d_, ['TT', 'TT', 'TT'], {'T': P}, 3), (t, ['TTT', 'TTT'], {'T': P}, 2), (n + 'slats', ['TST', 'TST', 'TST'], {'T': P, 'S': 'stick'}, 6)): m.shaped(r_, pt_, key, r_, cnt, 'building')
    if not lf: m.shapeless(sp, [leaf_id, leaf_id, 'stick', 'bone_meal'], sp)
    logs = (n + 'log', n + 'wood', f'stripped_{n}log', f'stripped_{n}wood'); [tag(q + ('logs' if k == 'ember' else 'logs_that_burn'), *logs) for q in ('block/', 'item/')]
    for q in ('block/', 'item/'): tag(q + 'planks', n + 'planks'); tag(q + 'wooden_stairs', n + 'stairs'); tag(q + 'wooden_slabs', n + 'slab'); tag(q + 'wooden_fences', f); tag(q + 'wooden_doors', d_); tag(q + 'wooden_trapdoors', t); tag(q + 'saplings', sp); tag(q + 'fence_gates', g)
    tag('block/mineable/axe', n + 'slats'); tag('block/overworld_natural_logs', n + 'log')
for t, v in TG.items(): reg, nm = t.split('/', 1); m.tag(reg, nm, v)
# ---------- Árvores
simple = lambda n, **p: {'type': 'minecraft:simple_state_provider', 'state': {'Name': n, **({'Properties': p} if p else {})}}
two = lambda a=1, b=0, c=1: {'type': 'minecraft:two_layers_feature_size', 'limit': a, 'lower_size': b, 'upper_size': c}
U = lambda a, b: {'type': 'minecraft:uniform', 'min_inclusive': a, 'max_inclusive': b}
def tree(id, k, trunk, fol, size=None, deco=()):
    lf = f'akujo_decor:{k}_leaves' if W[k][3] is None else f'{I}{k}_leaves'
    m.data('worldgen/configured_feature/' + id, {'type': 'minecraft:tree', 'config': {'decorators': list(deco), 'dirt_provider': simple('minecraft:dirt'), 'foliage_placer': fol, 'foliage_provider': simple(lf, distance='7', persistent='false', waterlogged='false'), 'force_dirt': False, 'ignore_vines': True, 'minimum_size': size or two(), 'trunk_placer': trunk, 'trunk_provider': simple(f'{I}{k}_log', axis='y')}})
S_ = lambda h, a=2, b=0: {'type': 'minecraft:straight_trunk_placer', 'base_height': h, 'height_rand_a': a, 'height_rand_b': b}; T_ = lambda t, h, a=2, b=2: {'type': f'minecraft:{t}_trunk_placer', 'base_height': h, 'height_rand_a': a, 'height_rand_b': b}
F = lambda t, r, o, **k: {'type': f'minecraft:{t}_foliage_placer', 'radius': r, 'offset': o, **k}
V_ = os.environ.get('VANILLA') or (sys.argv[1] if len(sys.argv) > 1 else ''); ch = json.load(open(V_ + '/data/minecraft/worldgen/configured_feature/cherry.json'))['config']
def cherry(id, k, h=7, hang=.25): t = copy.deepcopy(ch['trunk_placer']); t['base_height'] = h; f_ = copy.deepcopy(ch['foliage_placer']); f_['hanging_leaves_chance'] = hang; f_['hanging_leaves_extension_chance'] = min(1, hang * 1.6); tree(id, k, t, f_, two(1, 0, 2))
tree('ginkgo', 'ginkgo', S_(6, 2, 1), F('blob', 2, 0, height=4)); tree('ginkgo_wide', 'ginkgo', T_('fancy', 8, 6, 0), F('fancy', 2, 4, height=4), {'type': 'minecraft:two_layers_feature_size', 'limit': 0, 'lower_size': 0, 'upper_size': 0, 'min_clipped_height': 4}); tree('ginkgo_grand', 'ginkgo', T_('dark_oak', 9, 3, 2), F('dark_oak', 0, 0), two(1, 0, 2))
tree('sugi', 'sugi', S_(9, 3, 2), F('spruce', U(2, 3), U(0, 2), trunk_height=U(2, 3)), two(2, 0, 2)); tree('sugi_grand', 'sugi', T_('giant', 17, 4, 8), F('mega_pine', 0, 0, crown_height=U(13, 17)), two(1, 1, 2))
tree('maple', 'maple', S_(5, 2, 1), F('blob', 2, 0, height=3)); cherry('maple_wide', 'maple', 6); tree('maple_lean', 'maple', T_('forking', 5, 2, 2), F('acacia', 2, 0), two(1, 0, 2))
tree('ember', 'ember', T_('forking', 5, 2, 2), F('acacia', 2, 0), two(1, 0, 2)); tree('ember_dead', 'ember', T_('fancy', 6, 5, 0), F('fancy', 1, 2, height=2), {'type': 'minecraft:two_layers_feature_size', 'limit': 0, 'lower_size': 0, 'upper_size': 0, 'min_clipped_height': 4})
tree('plum', 'plum', S_(4, 2, 0), F('blob', 2, 0, height=3)); cherry('plum_wide', 'plum', 6)
tree('hinoki', 'hinoki', S_(7, 3, 1), F('pine', 1, 1, height=U(3, 5)), two(2, 0, 2)); tree('hinoki_wide', 'hinoki', S_(8, 3, 2), F('spruce', U(2, 3), U(0, 1), trunk_height=U(1, 2)), two(2, 0, 2))
tree('wisteria', 'wisteria', S_(6, 2, 1), F('random_spread', 3, 0, foliage_height=3, leaf_placement_attempts=90)); cherry('wisteria_wide', 'wisteria', 8, .7)
tree('camphor', 'camphor', T_('fancy', 7, 6, 0), F('fancy', 2, 4, height=4), {'type': 'minecraft:two_layers_feature_size', 'limit': 0, 'lower_size': 0, 'upper_size': 0, 'min_clipped_height': 4}, [{'type': 'minecraft:trunk_vine'}]); tree('camphor_grand', 'camphor', T_('mega_jungle', 13, 4, 6), F('jungle', 2, 0, height=2), two(1, 1, 2), [{'type': 'minecraft:trunk_vine'}, {'type': 'minecraft:leave_vine', 'probability': .15}])
tree('frost_pine', 'frost_pine', S_(7, 3, 1), F('spruce', U(2, 3), U(0, 2), trunk_height=U(1, 2)), two(2, 0, 2)); tree('frost_pine_grand', 'frost_pine', T_('giant', 14, 4, 6), F('mega_pine', 0, 0, crown_height=U(10, 14)), two(1, 1, 2))
tree('black_pine', 'black_pine', T_('forking', 6, 2, 3), F('acacia', 2, 0), two(1, 0, 2)); tree('black_pine_wide', 'black_pine', T_('fancy', 7, 5, 0), F('fancy', 2, 2, height=2), {'type': 'minecraft:two_layers_feature_size', 'limit': 0, 'lower_size': 0, 'upper_size': 0, 'min_clipped_height': 4})
m.tr('itemGroup.akujo_woods', 'Akujo: Madeiras', 'Akujo: Woods')
m.done(('#7a9a4a', '#2a4a2a', 'bamboo', '#f0e0a0', '#f0c050'))
if '-v' in sys.argv:
    ks = list(W); S1 = Image.new('RGBA', (len(ks) * 100, 9 * 100), (90, 120, 90, 255))
    for i, k in enumerate(ks):
        for j, t in enumerate((k + '_planks', k + '_slats', k + '_log', k + '_log_top', f'stripped_{k}_log', k + '_door_top', k + '_door_bottom', k + '_trapdoor', k + '_sapling' if W[k][3] is None else k + '_leaves')): S1.alpha_composite(Image.open(m.path(f'assets/akujo_woods/textures/block/{t}.png')).convert('RGBA').resize((96, 96), 0), (i * 100 + 2, j * 100 + 2))
    S1.save(sys.argv[-1])
