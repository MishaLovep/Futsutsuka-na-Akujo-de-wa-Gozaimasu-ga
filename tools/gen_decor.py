from pack import *
m = Mod('decor'); I = 'akujo_decor:'; N = 32; s = SS
def T(name, im): m.tex('block/' + name, im)
def G(*st, w=N, h=N, hz=False): return gradient(w * s, h * s, list(st), hz)
def fin(im, seed=0, n=3): return noise(down(im).convert('RGBA'), n, seed)
def V(n): return n if ':' in n else f'{I}block/{n}'
def model(n, parent, tex, **k): m.asset('models/block/' + n, {'parent': 'minecraft:block/' + parent, 'textures': {a: V(b) for a, b in tex.items()}, **k})
def state(n, o): m.asset('blockstates/' + n, o)
def im_item(n, md=None): m.asset('models/item/' + n, {'parent': I + 'block/' + (md or n)})
def name(n, pt, en): m.tr('block.akujo_decor.' + n, pt, en)
AXE, PICK, HOE = [], [], []
def variants(ms, **k): return [{'model': I + 'block/' + x, **k} for x in ms]
def stairs(n, texs, pt, en, side=None, top=None, full=None):
    for i, t in enumerate(texs):
        tx = {'bottom': side or t, 'top': top[i] if top else t, 'side': side or t}
        for suf, par in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')): model(f'{n}_stairs{suf}_{i}', par, tx)
        model(f'{n}_slab_{i}', 'slab', tx); model(f'{n}_slab_top_{i}', 'slab_top', tx)
    R = range(len(texs)); out = {}
    for f, y0 in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                y, suf = y0, '' if shape == 'straight' else '_' + shape.split('_')[0]
                if half == 'bottom' and shape.endswith('left'): y -= 90
                if half == 'top' and shape.endswith('right'): y += 90
                e = {'y': y % 360, 'uvlock': True, **({'x': 180} if half == 'top' else {})}
                out[f'facing={f},half={half},shape={shape}'] = variants([f'{n}_stairs{suf}_{i}' for i in R], **{k: v for k, v in e.items() if v})
    state(n + '_stairs', {'variants': out}); im_item(n + '_stairs', n + '_stairs_0'); m.loot_self(n + '_stairs')
    full = full or ([f'{n}_{i}' if len(texs) > 1 else n for i in R] if n.startswith('roof') else [n + '_planks'])
    state(n + '_slab', {'variants': {'type=bottom': variants([f'{n}_slab_{i}' for i in R]), 'type=top': variants([f'{n}_slab_top_{i}' for i in R]), 'type=double': variants(full)}}); im_item(n + '_slab', n + '_slab_0')
    m.data(f'loot_table/blocks/{n}_slab', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I + n + '_slab', 'functions': [{'function': 'minecraft:set_count', 'count': 2, 'add': False, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': I + n + '_slab', 'properties': {'type': 'double'}}]}, {'function': 'minecraft:explosion_decay'}]}]}]})
    name(n + '_stairs', 'Escadas de ' + pt, en + ' Stairs'); name(n + '_slab', 'Laje de ' + pt, en + ' Slab')

# ---- Telhas: três variações de tom por cor, com canaletas verticais arredondadas
def tile(c, seed):
    """Telha de palácio: capas meia-cana sobre canais côncavos, com emendas desencontradas."""
    r = random.Random(seed); t = r.uniform(-.07, .07); base = light(c, t) if t > 0 else dark(c, -t); im = G((0, base), (1, dark(base, .1))); d = ImageDraw.Draw(im)
    for col in range(4):
        x = col * 8 * s
        for row in range(4):
            y = row * 8 * s; q = r.uniform(-.09, .1); k = light(base, q) if q > 0 else dark(base, -q)
            im.paste(gradient(5 * s, 8 * s, [(0, dark(k, .42)), (.25, k), (.45, light(k, .42)), (.7, k), (1, dark(k, .5))], True), (x, y))
            d.line([x + s // 2, y + 7 * s + s // 2, x + 4 * s + s // 2, y + 7 * s + s // 2], fill=dark(k, .5), width=s); d.line([x + s, y + s // 2, x + 4 * s, y + s // 2], fill=light(k, .5), width=s // 2)
            y2 = y + 4 * s; k2 = dark(base, .2 + r.uniform(0, .12)); im.paste(gradient(3 * s, 8 * s, [(0, dark(k2, .4)), (.5, light(k2, .06)), (1, dark(k2, .3))], True), (x + 5 * s, y2 - 8 * s if y2 >= 32 * s else y2)); d.line([x + 5 * s, y2, x + 8 * s, y2], fill=dark(k2, .55), width=s)
    return fin(im, seed, 2)
def tile_side(c):
    """Borda do beiral, com os remates redondos das capas."""
    im = G((0, dark(c, .1)), (1, dark(c, .35))); d = ImageDraw.Draw(im)
    for y0 in (0, 16):
        d.rectangle([0, (y0 + 12) * s, N * s, (y0 + 16) * s], fill=rgb('#5a2a1c')); d.line([0, (y0 + 12) * s, N * s, (y0 + 12) * s], fill=rgb('#d8a848'), width=s)
        for x in (0, 8, 16, 24):
            d.pieslice([(x + 4) * s, (y0 + 2) * s, (x + 12) * s, (y0 + 12) * s], 0, 180, fill=dark(c, .45)); d.ellipse([(x - .5) * s, (y0 + 2) * s, (x + 7.5) * s, (y0 + 10) * s], fill=dark(c, .3)); d.ellipse([x * s, (y0 + 2) * s, (x + 7) * s, (y0 + 9) * s], fill=light(c, .12), outline=light(c, .5), width=s // 2); motif(d, 'flower', (x + 3.5) * s, (y0 + 5.5) * s, 2.2 * s, light(c, .55), rgb('#ffe9a0'))
    return fin(im, 3, 2)
RF = dict(yellow=('#e0a230', 'Telha Amarela', 'Yellow Roof Tile', 'yellow'), red=('#b0322a', 'Telha Vermelha', 'Red Roof Tile', 'red'), ivory=('#dcceA4', 'Telha Marfim', 'Ivory Roof Tile', 'white'), blue=('#3560a0', 'Telha Azul', 'Blue Roof Tile', 'blue'), black=('#383c4a', 'Telha Negra', 'Black Roof Tile', 'black'), jade=('#2f8a72', 'Telha de Jade', 'Jade Roof Tile', 'green'), violet=('#6e4a96', 'Telha Violeta', 'Violet Roof Tile', 'purple'))
for k, (c, pt, en, dye) in RF.items():
    n = 'roof_' + k; tx = []
    for i in range(3): T(f'{n}_{i}', tile(c, hash_ := sum(map(ord, k)) * 7 + i)); model(f'{n}_{i}', 'cube_bottom_top', {'top':f'{n}_{i}', 'side':n+'_side', 'bottom':'lacquer_brown_planks'}); tx.append(f'{n}_{i}')
    state(n, {'variants': {'': variants(tx)}}); im_item(n, n + '_0'); m.loot_self(n); name(n, pt, en); T(n + '_side', tile_side(c)); stairs(n, tx, pt, en, side=n + '_side', top=tx); PICK += [n, n + '_stairs', n + '_slab']
    m.shaped(n, ['BBB', 'BDB', 'BBB'], {'D': dye + '_dye', 'B': 'bricks'}, n, 8); m.shaped(n + '_stairs', ['T  ', 'TT ', 'TTT'], {'T': I + n}, n + '_stairs', 4); m.shaped(n + '_slab', ['TTT'], {'T': I + n}, n + '_slab', 6)

# ---- Reboco com manchas suaves
def plaster(c, seed):
    r = np.random.default_rng(seed); a = np.asarray(G((0, light(c, .06)), (1, dark(c, .05)))).astype(float)
    n = np.asarray(Image.fromarray((r.random((9, 9)) * 255).astype('uint8')).resize((N * s, N * s), Image.BICUBIC)).astype(float) / 255 - .5
    im = Image.fromarray(np.clip(a + n[..., None] * 20, 0, 255).astype('uint8')); d = ImageDraw.Draw(im); q = random.Random(seed)
    for _ in range(3): x, y = q.randrange(N * s), q.randrange(N * s); d.line([x, y, x + q.randrange(-14, 14), y + q.randrange(6, 18)], fill=dark(c, .13), width=2)
    return fin(im, seed, 2)
for k, c, pt, en, dye in (('white', '#ece6da', 'Reboco Branco', 'White Plaster', 'white'), ('cream', '#e8d4a8', 'Reboco Creme', 'Cream Plaster', 'yellow'), ('rose', '#d8a898', 'Reboco Rosado', 'Rose Plaster', 'pink'), ('slate', '#8f9aae', 'Reboco Ardósia', 'Slate Plaster', 'light_blue')):
    n = 'plaster_' + k
    for i in range(3): T(f'{n}_{i}', plaster(c, 40 + i + len(k) * 9)); model(f'{n}_{i}', 'cube_all', {'all': f'{n}_{i}'})
    state(n, {'variants': {'': variants([f'{n}_{i}' for i in range(3)]) + variants([f'{n}_{i}' for i in range(3)], y=180)}}); im_item(n, n + '_0'); m.loot_self(n); name(n, pt, en); PICK.append(n); m.shaped(n, ['CSC', 'SDS', 'CSC'], {'D': dye + '_dye', 'C': 'clay_ball', 'S': 'sand'}, n, 8)

# ---- Laca
def planks(c, seed):
    im = G((0, c), (1, c)); d = ImageDraw.Draw(im); r = random.Random(seed)
    for i in range(4):
        q = light(c, .06 + r.random() * .08) if i % 2 else dark(c, r.random() * .1); y = i * 8 * s; im.paste(gradient(N * s, 8 * s, [(0, light(q, .22)), (.18, q), (.85, dark(q, .1)), (1, dark(q, .5))]), (0, y)); x = r.randrange(6, 26) * s
        d.line([x, y, x, y + 8 * s], fill=dark(q, .5), width=s // 2)
        for _ in range(3): x = r.randrange(N) * s; d.line([x, y + r.randrange(2, 6) * s, x + r.randrange(4, 12) * s, y + r.randrange(2, 6) * s], fill=dark(q, .15), width=2)
    return fin(im, seed, 2)
def pillar(c, seed, band='#e0b04a'):
    im = gradient(N * s, N * s, [(0, dark(c, .45)), (.25, c), (.42, light(c, .32)), (.6, c), (1, dark(c, .5))], True)
    d = ImageDraw.Draw(im)
    for y in (0,29):
        im.paste(G((0, '#fbe1a0'),(.4,band),(1,'#865023'),h=3,hz=True),(0,y*s))
    for x in (0,8,16,24,32):
        d.polygon([(x*s,7*s),((x-3)*s,3*s),((x+3)*s,3*s)],fill=rgb('#a1642f'))
        d.line([(x*s,6*s),((x-2)*s,3*s),((x+2)*s,3*s),(x*s,6*s)],fill=rgb('#f8d981'),width=s//2)
        d.ellipse([(x-1)*s,26*s,(x+1)*s,28*s],fill=rgb('#f7cd77'))
    return fin(im,seed,2)
def pillar_top(c):
    im = G((0, dark(c, .3)), (1, dark(c, .4))); d = ImageDraw.Draw(im); d.ellipse([2 * s, 2 * s, 30 * s, 30 * s], fill=rgb(c), outline=rgb('#e0b04a'), width=2 * s); motif(d, 'peony', 16 * s, 16 * s, 8 * s, rgb('#e8be5a'), rgb('#fff0b8')); return fin(im, 1, 2)
def pillarblock(n, side, end, pt, en):
    model(n, 'cube_column', {'side': side, 'end': end}); model(n + '_horizontal', 'cube_column_horizontal', {'side': side, 'end': end})
    state(n, {'variants': {'axis=y': {'model': I + 'block/' + n}, 'axis=z': {'model': I + 'block/' + n + '_horizontal', 'x': 90}, 'axis=x': {'model': I + 'block/' + n + '_horizontal', 'x': 90, 'y': 90}}}); im_item(n); m.loot_self(n); name(n, pt, en); AXE.append(n)
for k, c, pt, en, dye in (('red', '#a8241e', 'Laca Vermelha', 'Red Lacquer', 'red'), ('black', '#2a2430', 'Laca Negra', 'Black Lacquer', 'black'), ('brown', '#6e3a20', 'Laca Castanha', 'Brown Lacquer', 'brown'), ('green', '#2a6a50', 'Laca Verde', 'Green Lacquer', 'green')):
    n = 'lacquer_' + k; T(n + '_planks', planks(c, len(k))); T(n + '_pillar', pillar(c, len(k))); T(n + '_pillar_top', pillar_top(c)); model(n + '_planks', 'cube_all', {'all': n + '_planks'})
    state(n + '_planks', {'variants': {'': {'model': I + 'block/' + n + '_planks'}}}); im_item(n + '_planks'); m.loot_self(n + '_planks'); name(n + '_planks', 'Tábuas de ' + pt, en + ' Planks'); stairs(n, [n + '_planks'], pt, en); pillarblock(n + '_pillar', n + '_pillar', n + '_pillar_top', 'Pilar de ' + pt, en + ' Pillar')
    f = n + '_fence'; [model(f'{f}_{p}', q, {'texture': n + '_planks'}) for p, q in (('post', 'fence_post'), ('side', 'fence_side'), ('inventory', 'fence_inventory'))]
    state(f, {'multipart': [{'apply': {'model': f'{I}block/{f}_post'}}] + [{'when': {d: 'true'}, 'apply': {'model': f'{I}block/{f}_side', 'uvlock': True, **({'y': y} if y else {})}} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))]}); im_item(f, f + '_inventory'); m.loot_self(f); name(f, 'Cerca de ' + pt, en + ' Fence')
    AXE += [n + x for x in ('_planks', '_stairs', '_slab', '_fence')]
    m.shaped(n + '_planks', ['PPP', 'PDP', 'PPP'], {'D': dye + '_dye', 'P': '#minecraft:planks'}, n + '_planks', 8); m.shaped(n + '_pillar', ['P', 'P'], {'P': I + n + '_planks'}, n + '_pillar', 2); m.shaped(n + '_stairs', ['T  ', 'TT ', 'TTT'], {'T': I + n + '_planks'}, n + '_stairs', 4); m.shaped(n + '_slab', ['TTT'], {'T': I + n + '_planks'}, n + '_slab', 6); m.shaped(n + '_fence', ['TST', 'TST'], {'T': I + n + '_planks', 'S': 'stick'}, n + '_fence', 3)
def beam(a, b, c, k, seed):
    im = G((0, light(a, .15)), (.5, a), (1, dark(a, .3))); d = ImageDraw.Draw(im); im.paste(G((0, '#fff0a0'), (.5, '#d8a038'), (1, '#8a5a18'), h=4), (0, 0)); im.paste(G((0, '#fff0a0'), (.5, '#d8a038'), (1, '#8a5a18'), h=4), (0, 28 * s))
    d.polygon([(0, 16 * s), (8 * s, 5 * s), (24 * s, 5 * s), (N * s, 16 * s), (24 * s, 27 * s), (8 * s, 27 * s)], fill=rgb(b), outline=rgb('#f0d070')); motif(d, k, 16 * s, 16 * s, 7 * s, rgb(c), rgb('#fff0b0')); return fin(im, seed, 1.5)
for n, args, pt, en, c in (('painted_beam_blue', ('#2a6a9a', '#1f4a80', '#7ae0c0', 'cloud'), 'Viga Pintada Azul', 'Blue Painted Beam', '#2a6a9a'), ('painted_beam_red', ('#a83028', '#7a1a20', '#ffc060', 'peony'), 'Viga Pintada Vermelha', 'Red Painted Beam', '#a83028'), ('golden_beam', ('#d8a038', '#b87a20', '#fff0a8', 'dragon'), 'Viga Dourada', 'Golden Beam', '#d8a038')):
    T(n, beam(*args, 5)); T(n + '_top', pillar_top(c)); pillarblock(n, n, n + '_top', pt, en)
m.shaped('painted_beam_blue', ['PLP', 'PGP', 'PLP'], {'G': 'gold_nugget', 'P': '#minecraft:planks', 'L': 'blue_dye'}, 'painted_beam_blue', 6); m.shaped('painted_beam_red', ['PLP', 'PGP', 'PLP'], {'G': 'gold_nugget', 'P': '#minecraft:planks', 'L': 'red_dye'}, 'painted_beam_red', 6); m.shaped('golden_beam', ['PGP', 'PGP', 'PGP'], {'G': 'gold_nugget', 'P': '#minecraft:planks'}, 'golden_beam', 6)

# ---- Pedra
def paving(c, seed, carve=None):
    r = random.Random(seed); im = G((0, dark(c, .45)), (1, dark(c, .5))); d = ImageDraw.Draw(im)
    if carve:
        im.paste(gradient(30 * s, 30 * s, [(0, light(c, .18)), (1, dark(c, .12))]), (s, s)); d.rectangle([3 * s, 3 * s, 29 * s, 29 * s], outline=dark(c, .28), width=s); motif(d, carve, 16 * s, 16 * s, 9 * s, dark(c, .34), dark(c, .24)); motif(d, carve, 15.4 * s, 15.3 * s, 9 * s, light(c, .3), light(c, .12))
    else:
        for x, y, w, h in ((0, 0, 20, 12), (21, 0, 11, 12), (0, 13, 11, 10), (12, 13, 20, 10), (0, 24, 17, 8), (18, 24, 14, 8)): q = r.uniform(-.08, .16); k = light(c, q) if q > 0 else dark(c, -q); im.paste(gradient(w * s, h * s, [(0, light(k, .14)), (1, dark(k, .1))]), (x * s, y * s))
    return fin(im, seed, 5)
for n, c, cv, pt, en, base in (('paving_stone', '#b4aea2', None, 'Pavimento Claro', 'Light Paving', 'stone'), ('dark_paving', '#5e6270', None, 'Pavimento Escuro', 'Dark Paving', 'cobbled_deepslate'), ('carved_cloud_stone', '#c8c2b4', 'cloud', 'Pedra Entalhada de Nuvens', 'Cloud Carved Stone', 'smooth_stone'), ('jade_tile', '#5aa88c', 'peony', 'Ladrilho de Jade', 'Jade Tile', 'prismarine')):
    k = 1 if cv else 3
    for i in range(k): T(f'{n}_{i}', paving(c, len(n) + i * 5, cv)); model(f'{n}_{i}', 'cube_all', {'all': f'{n}_{i}'})
    state(n, {'variants': {'': variants([f'{n}_{i}' for i in range(k)]) + ([] if cv else variants([f'{n}_{i}' for i in range(k)], y=90))}}); im_item(n, n + '_0'); m.loot_self(n); name(n, pt, en); PICK.append(n); m.shaped(n, ['SS', 'SS'] if not cv else [' S ', 'SSS', ' S '], {'S': base}, n, 4 if not cv else 5)
im = G((0, '#c8bc72'), (1, '#b4a860')); d = ImageDraw.Draw(im); r = random.Random(3)
for y in range(0, N * s, s): d.line([0, y, N * s, y], fill=mix('#d8cc84', '#9a9450', r.random()), width=max(1, s // 2))
for x in (0, 29): im.paste(G((0, '#2e5a44'), (1, '#1e4232'), w=3), (x * s, 0))
for y in range(2, 32, 8): motif(d, 'flower', 1.5 * s, y * s, s * 1.2, rgb('#d8b050'), rgb('#fff0b0')); motif(d, 'flower', 30.5 * s, y * s, s * 1.2, rgb('#d8b050'), rgb('#fff0b0'))
T('tatami', fin(im, 3, 3)); T('tatami_side', fin(G((0, '#c0b46a'), (.2, '#a89c56'), (1, '#7a7040')), 4, 5)); model('tatami', 'cube_bottom_top', {'top': 'tatami', 'bottom': 'tatami_side', 'side': 'tatami_side'})
state('tatami', {'variants': {'axis=y': {'model': I + 'block/tatami'}, 'axis=z': {'model': I + 'block/tatami'}, 'axis=x': {'model': I + 'block/tatami', 'y': 90}}}); im_item('tatami'); m.loot_self('tatami'); name('tatami', 'Tatame', 'Tatami'); HOE.append('tatami'); m.shaped('tatami', ['WGW', 'WWW'], {'W': 'wheat', 'G': 'green_dye'}, 'tatami', 4)
im = down(G((0, '#5a2a18'), (1, '#3a1a10'))).convert('RGBA'); d = ImageDraw.Draw(im); r = random.Random(8)
for y in (1, 11, 21):
    d.rectangle([1, y, 30, y + 9], fill=(30, 14, 12, 255))
    for row in range(2):
        for x in range(2, 29, 4): c = rgb(r.choice(['#e8d8a8', '#d8c088', '#f0e4c0', '#c83a30', '#3a6a9a', '#4a8a5a'])); d.ellipse([x, y + 1 + row * 4, x + 3, y + 4 + row * 4], fill=c + (255,), outline=dark(c, .5) + (255,)); d.point([(x + 1, y + 2 + row * 4)], fill=dark(c, .7) + (255,))
T('scroll_shelf', im); model('scroll_shelf', 'cube_column', {'side': 'scroll_shelf', 'end': 'lacquer_brown_planks'}); state('scroll_shelf', {'variants': {'': {'model': I + 'block/scroll_shelf'}}}); im_item('scroll_shelf'); m.loot_self('scroll_shelf'); name('scroll_shelf', 'Estante de Pergaminhos', 'Scroll Shelf'); AXE.append('scroll_shelf'); m.shaped('scroll_shelf', ['PPP', 'SSS', 'PPP'], {'S': 'paper', 'P': I + 'lacquer_brown_planks'}, 'scroll_shelf')

# ---- Painéis e portas
def lattice(frame, paper, kind):
    im = Image.new('RGBA', (N, N), rgb(paper) + (255,) if paper else (0, 0, 0, 0)); d = ImageDraw.Draw(im); f, l, k = rgb(frame) + (255,), light(frame, .25) + (255,), dark(frame, .35) + (255,)
    if paper: im = noise(down(G((0, light(paper, .3)), (1, dark(paper, .06)))).convert('RGBA'), 2, 3); d = ImageDraw.Draw(im)
    if kind == 'grid':
        for x in (10, 21): d.line([x, 0, x, 31], fill=f)
        for y in (7, 15, 23): d.line([0, y, 31, y], fill=f)
    elif kind == 'diamond':
        for q in range(-32, 64, 8): d.line([q, 0, q + 32, 32], fill=f, width=2); d.line([q, 32, q + 32, 0], fill=l, width=2)
    else:
        for r in (14, 9, 4): d.rectangle([16 - r, 16 - r, 15 + r, 15 + r], outline=f, width=2)
        for a in ((0, 0, 6, 6), (31, 0, 25, 6), (0, 31, 6, 25), (31, 31, 25, 25), (16, 0, 16, 31), (0, 16, 31, 16)): d.line(a, fill=l, width=2)
    d.rectangle([0, 0, 31, 31], outline=f, width=2); d.line([0, 0, 31, 0], fill=l); d.line([0, 31, 31, 31], fill=k); return im
for n, a, pt, en, dye in (('shoji_panel', ('#5a3420', '#f8f0dc', 'grid'), 'Painel Shoji', 'Shoji Panel', 'paper'), ('lattice_red', ('#a8241e', '#f0e0c0', 'diamond'), 'Treliça Vermelha', 'Red Lattice', 'red_dye'), ('lattice_gold', ('#c8922e', None, 'fret'), 'Treliça Dourada', 'Golden Lattice', 'gold_nugget'), ('lattice_black', ('#2a2430', '#dce4ec', 'fret'), 'Treliça Negra', 'Black Lattice', 'black_dye')):
    T(n, lattice(*a)); T(n + '_edge', fin(G((0, light(a[0], .1)), (1, dark(a[0], .2))), 1)); parts = ('post', 'side', 'side_alt', 'noside', 'noside_alt')
    for p in parts: model(f'{n}_{p}', 'template_glass_pane_' + p, {'pane': n, **({'edge': n + '_edge'} if 'noside' not in p else {})})
    A = lambda p, **k: {'model': f'{I}block/{n}_{p}', **k}
    state(n, {'multipart': [{'apply': A('post')}, {'when': {'north': 'true'}, 'apply': A('side')}, {'when': {'east': 'true'}, 'apply': A('side', y=90)}, {'when': {'south': 'true'}, 'apply': A('side_alt')}, {'when': {'west': 'true'}, 'apply': A('side_alt', y=90)}, {'when': {'north': 'false'}, 'apply': A('noside')}, {'when': {'east': 'false'}, 'apply': A('noside_alt')}, {'when': {'south': 'false'}, 'apply': A('noside_alt', y=90)}, {'when': {'west': 'false'}, 'apply': A('noside', y=270)}]})
    m.asset('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': V(n)}}); m.loot_self(n); name(n, pt, en); AXE.append(n); m.shaped(n, ['SPS', 'SDS', 'SPS'], {'D': dye, 'S': 'stick', 'P': 'paper'}, n, 8)
def door(n, top, bot, icon, pt, en):
    T(n + '_top', top); T(n + '_bottom', bot); m.tex('item/' + n, icon); m.asset('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{I}item/{n}'}})
    for h in ('bottom', 'top'):
        for q in ('left', 'left_open', 'right', 'right_open'): model(f'{n}_{h}_{q}', f'door_{h}_{q}', {'top': n + '_top', 'bottom': n + '_bottom'})
    o = {}
    for f, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for h, hn in (('lower', 'bottom'), ('upper', 'top')):
            for hg in ('left', 'right'):
                for op in (False, True): yy = (y + (0 if not op else 90 if hg == 'left' else 270)) % 360; o[f'facing={f},half={h},hinge={hg},open={str(op).lower()}'] = {'model': f'{I}block/{n}_{hn}_{hg}' + ('_open' if op else ''), **({'y': yy} if yy else {})}
    state(n, {'variants': o}); name(n, pt, en); AXE.append(n)
    m.data('loot_table/blocks/' + n, {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I + n, 'conditions': [{'condition': 'minecraft:block_state_property', 'block': I + n, 'properties': {'half': 'lower'}}]}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
sh = lattice('#5a3420', '#f8f0dc', 'grid'); sb = sh.copy(); d = ImageDraw.Draw(sb); d.rectangle([2, 18, 29, 29], fill=rgb('#8a5a38') + (255,), outline=rgb('#5a3420') + (255,)); d.ellipse([24, 6, 27, 11], fill=rgb('#c89a4a') + (255,))
lt = fin(G((0, '#b83028'), (1, '#8a1c1a')), 2); d = ImageDraw.Draw(lt); d.rectangle([3, 3, 28, 28], outline=rgb('#e0b04a') + (255,)); d.bitmap((0, 0), Image.new('1', (1, 1))); lat = lattice('#d8a840', '#f4e4c0', 'diamond').crop((0, 0, 24, 24)); lt.paste(lat, (4, 4))
lb = fin(G((0, '#8a1c1a'), (1, '#6a1216')), 2); d = ImageDraw.Draw(lb); d.rectangle([3, 3, 28, 28], outline=rgb('#e0b04a') + (255,)); [d.ellipse([x, y, x + 3, y + 3], fill=rgb('#f0c860') + (255,), outline=rgb('#8a5a18') + (255,)) for x in (6, 14, 22) for y in (7, 15, 22)]
def dicon(t, b): i = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); i.paste(t.resize((16, 15), Image.LANCZOS), (8, 1)); i.paste(b.resize((16, 15), Image.LANCZOS), (8, 16)); return i
door('shoji_door', sh, sb, dicon(sh, sb), 'Porta Shoji', 'Shoji Door'); door('lacquer_door', lt, lb, dicon(lt, lb), 'Porta de Laca', 'Lacquer Door')
m.shaped('shoji_door', ['SP', 'SP', 'SP'], {'P': 'paper', 'S': 'stick'}, 'shoji_door', 3); m.shaped('lacquer_door', ['PP', 'PG', 'PP'], {'P': I + 'lacquer_red_planks', 'G': 'gold_nugget'}, 'lacquer_door', 3)

# ---- Modelos com elementos
def el(a, b, t, **uv):
    fs = {}
    x0, y0, z0 = a; x1, y1, z1 = b
    for f, u in dict(north=(16 - x1, 16 - y1, 16 - x0, 16 - y0), south=(x0, 16 - y1, x1, 16 - y0), west=(z0, 16 - y1, z1, 16 - y0), east=(16 - z1, 16 - y1, 16 - z0, 16 - y0), up=(x0, z0, x1, z1), down=(x0, 16 - z1, x1, 16 - z0)).items(): fs[f] = {'texture': '#' + (uv.get(f, t)), 'uv': [max(0, min(16, round(q, 3))) for q in u]}
    return {'from': a, 'to': b, 'faces': fs}
def rot(e, axis, ang, o): e['rotation'] = {'axis': axis, 'angle': ang, 'origin': o}; return e
def furn(n, tex, els, pt, en, rec, cnt=1, tool=AXE, disp=None):
    first = next(iter(tex.values())); model(n, 'block', {**tex, 'particle': first}, elements=els); state(n, {'variants': {f'facing={f}': {'model': I + 'block/' + n, **({'y': y} if y else {})} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}); im_item(n); m.loot_self(n); name(n, pt, en); tool.append(n); m.shaped(n, rec[0], rec[1], n, cnt)
def F(n, *st, seed=1, nz=2, hz=False): T(n, fin(gradient(N * s, N * s, list(st), hz), seed, nz))
F('gold', (0, '#fff2a8'), (.4, '#e8b848'), (.75, '#b8802a'), (1, '#f0cc68')); F('porcelain', (0, '#ffffff'), (1, '#cfdcec')); F('bronze', (0, '#a88a58'), (.5, '#6e5636'), (1, '#46361f')); F('stone', (0, '#b8b6ae'), (1, '#807e7a'), nz=8); F('glowpaper', (0, '#fff8d8'), (.5, '#ffe49a'), (1, '#ffc860')); F('foliage', (0, '#7ab04a'), (1, '#2e5a2a'), nz=14); F('bark', (0, '#6a4a34'), (1, '#4a3222'), nz=8); F('tea', (0, '#c8d87a'), (1, '#8aa040'))
LC = dict(red=('#ff6a4a', '#c01c20', 'Vermelha', 'Red'), white=('#fffbea', '#e8d8b0', 'Branca', 'White'), gold=('#ffe07a', '#e09a24', 'Dourada', 'Golden'), blue=('#8ac8ff', '#2a5ac0', 'Azul', 'Blue'), violet=('#d8a8ff', '#7a3ac0', 'Violeta', 'Violet'))
for k, (a, b, pt, en) in LC.items():
    n = 'lantern_' + k; body = lambda o: [el([4, 3 + o, 4], [12, 11 + o, 12], 'l'), el([3, 4.5 + o, 3], [13, 9.5 + o, 13], 'l'), el([5, 11 + o, 5], [11, 12.2 + o, 11], 'g'), el([5, 1.8 + o, 5], [11, 3 + o, 11], 'g')]
    model(n, 'block', {'l': n, 'g': 'gold', 'particle': n}, elements=body(-1.8) + [el([7, 10.4, 7], [9, 12, 9], 'g')])
    # Travessas, aros de latão e borla com pingente.
    hanging = body(1)
    for height in (5.4,10.45):
        hanging.append(el([2.9,height,2.9],[13.1,height+.27,13.1],'g'))
    for x in (3,12.55):
        for z in (3,12.55):
            hanging.append(el([x,5.4,z],[x+.45,10.7,z+.45],'g'))
    hanging.extend([el([7.5,13,7.5],[8.5,16,8.5],'g'),el([7.5,1.9,7.5],[8.5,3,8.5],'g'),
                    el([7,1.5,7],[9,2.1,9],'g'),el([7.2,0,7.2],[8.8,1.5,8.8],'l')])
    model(n+'_hanging','block',{'l':n,'g':'gold','particle':n},elements=hanging)
    # A chama respira, sem alterar a luz do bloco nem pedir atualizações do mundo.
    frames=Image.new('RGBA',(N,N*5))
    for j,intensity in enumerate((0,.14,.06,.19,.08)):
        lamp=G((0,b),(.25,light(a,intensity)),(.5,light(a,.28+intensity)),(.75,light(a,intensity)),(1,b))
        brush=ImageDraw.Draw(lamp)
        for y in range(2,32,4):
            brush.line([0,y*s,N*s,y*s],fill=dark(b,.18),width=s//2)
        for x in (8,24):
            motif(brush,'peony',x*s,16*s,6*s,rgb('#ffd067' if k!='gold' else '#bd3034'),rgb('#fff5cc'))
        frames.paste(fin(lamp,1,1),(0,j*N))
    T(n,frames)
    m.json('assets/akujo_decor/textures/block/'+n+'.png.mcmeta',
           {'animation':{'frametime':9,'interpolate':True}})
    state(n, {'variants': {'hanging=false': {'model': I + 'block/' + n}, 'hanging=true': {'model': f'{I}block/{n}_hanging'}}}); im_item(n, n + '_hanging'); m.loot_self(n); name(n, f'Lanterna de Papel {pt}', f'{en} Paper Lantern'); AXE.append(n); m.shaped(n, ['PGP', 'PTP', 'PDP'], {'D': {'red': 'red', 'white': 'white', 'gold': 'yellow', 'blue': 'blue', 'violet': 'purple'}[k] + '_dye', 'P': 'paper', 'G': 'gold_nugget', 'T': 'torch'}, n, 4)
CD = dict(kou=('#f0c04a', '#a8641a', 'peony', 'Kou', '#fff4c8', '#c84a2a'), shu=('#d83a30', '#6e0f1c', 'flame', 'Shu', '#ffc060', '#fff0b0'), kin=('#fbf4de', '#cfa84e', 'peony', 'Kin', '#d8a03a', '#fffdf0'), ran=('#6a94e0', '#26407e', 'bamboo', 'Ran', '#d8ecff', '#a8d8a0'), gen=('#4c556c', '#181b26', 'wave', 'Gen', '#c8dcf0', '#8ab0d0'))
WD = dict(kou='yellow_wool', shu='red_wool', kin='white_wool', ran='blue_wool', gen='black_wool')
for k, (a, b, mt, cn, c1, c2) in CD.items():
    # Biombo: pintura contínua em quatro folhas
    im = G((0, light(a, .35)), (.6, a), (1, b)); d = ImageDraw.Draw(im); d.polygon([(0, 24 * s), (7 * s, 15 * s), (13 * s, 21 * s), (21 * s, 12 * s), (32 * s, 23 * s), (32 * s, 32 * s), (0, 32 * s)], fill=mix(a, b, .7)); d.ellipse([20 * s, 3 * s, 28 * s, 11 * s], fill=rgb(c1)); motif(d, mt, 9 * s, 12 * s, 5 * s, rgb(c1), rgb(c2)); motif(d, 'cloud', 23 * s, 25 * s, 4 * s, rgb(c1), rgb(c1)); motif(d, mt, 17 * s, 25 * s, 3.4 * s, rgb(c2), rgb(c1)); T('screen_' + k, fin(im, 2, 1.5))
    E = []
    for i, z in enumerate((6.5, 8, 6.5, 8)): x = i * 4; E += [el([x + .4, 1, z], [x + 3.6, 15, z + .8], 'p'), el([x, 0, z - .2], [x + .4, 16, z + 1], 'w'), el([x + 3.6, 0, z - .2], [x + 4, 16, z + 1], 'w'), el([x, 15, z - .2], [x + 4, 16, z + 1], 'g'), el([x, 0, z - .2], [x + 4, 1, z + 1], 'w')]
    furn('screen_' + k, {'p': 'screen_' + k, 'w': 'lacquer_black_planks', 'g': 'gold'}, E, 'Biombo do Clã ' + cn, cn + ' Folding Screen', (['SPS', 'SWS', 'SPS'], {'W': WD[k], 'S': 'stick', 'P': 'paper'}))
    im = G((0, light(a, .15)), (1, b)); d = ImageDraw.Draw(im); d.rectangle([2 * s, 2 * s, 30 * s, 30 * s], outline=rgb(c1), width=s); motif(d, mt, 16 * s, 16 * s, 8 * s, rgb(c1), rgb(c2)); T('cushion_' + k, fin(im, 3, 2))
    furn('cushion_' + k, {'c': 'cushion_' + k, 'g': 'gold'}, [el([2, .5, 2], [14, 3.4, 14], 'c'), el([3, 0, 3], [13, 4, 13], 'c')] + [el([x, .8, z], [x + 1.4, 2.6, z + 1.4], 'g') for x in (1.2, 13.4) for z in (1.2, 13.4)], 'Almofada do Clã ' + cn, cn + ' Cushion', (['WW', 'FF'], {'W': WD[k], 'F': 'feather'}), 2, HOE)
    im = G((0, light(a, .1)), (.7, mix(a, b, .5)), (1, b)); d = ImageDraw.Draw(im); d.rectangle([5 * s, 2 * s, 27 * s, 29 * s], outline=rgb('#e8be5a'), width=s); motif(d, mt, 16 * s, 11 * s, 7 * s, rgb(c1), rgb(c2)); motif(d, 'cloud', 16 * s, 23 * s, 4.5 * s, rgb('#e8be5a'), rgb('#e8be5a')); T('banner_' + k, fin(im, 3, 2))
    furn('banner_' + k, {'c': 'banner_' + k, 'g': 'gold'}, [el([2.5, 1.5, 15], [13.5, 15, 15.6], 'c'), el([2, 14.6, 14.6], [14, 15.6, 16], 'g'), el([2.5, .8, 14.8], [13.5, 1.8, 15.8], 'g')] + [el([x, 0, 15], [x + .8, 1, 15.6], 'g') for x in (4, 7.6, 11.2)], 'Estandarte do Clã ' + cn, cn + ' Banner', (['SSS', 'WGW', 'WWW'], {'W': WD[k], 'S': 'stick', 'G': 'gold_nugget'}), 2, HOE)
furn('tea_table', {'w': 'lacquer_brown_planks', 'g': 'gold', 'p': 'porcelain', 't': 'tea'}, [el([0, 5.4, 0], [16, 7, 16], 'w'), el([.4, 4.8, .4], [15.6, 5.4, 15.6], 'g')] + [el([x, 0, z], [x + 2, 5, z + 2], 'w') for x in (1, 13) for z in (1, 13)] + [el([6, 7, 6], [10, 9.6, 10], 'p'), el([6.8, 9.6, 6.8], [9.2, 10.2, 9.2], 'g'), el([10, 8, 7.6], [11.4, 9, 8.4], 'p')] + sum([[el([x, 7, z], [x + 2, 8.3, z + 2], 'p', up='t')] for x, z in ((2, 3), (12, 2.6), (3, 11.4), (11.6, 11.6))], []), 'Mesa de Chá', 'Tea Table', (['PPP', 'S S'], {'P': I + 'lacquer_brown_planks', 'S': 'stick'}))
im = G((0, '#fffaf0'), (1, '#f0e2c4')); d = ImageDraw.Draw(im); [d.line([x * s, y * s, (x + 2) * s, (y + 2.4) * s], fill=(30, 20, 30), width=s) for x in (6, 12, 18, 24) for y in range(3, 28, 5)]; [d.line([(x + 2) * s, y * s, x * s, (y + 3) * s], fill=(30, 20, 30), width=s // 2) for x in (6, 18) for y in range(3, 28, 5)]; T('calligraphy', fin(im, 2, 1))
furn('writing_desk', {'w': 'lacquer_black_planks', 'g': 'gold', 'p': 'calligraphy', 'b': 'bronze', 'k': 'lacquer_red_planks'}, [el([0, 7, 2], [16, 8.4, 14], 'w'), el([.6, 6.4, 2.6], [15.4, 7, 13.4], 'g'), el([1, 0, 3], [2.6, 7, 13], 'w'), el([13.4, 0, 3], [15, 7, 13], 'w'), el([3, 8.4, 3.4], [10, 8.7, 12.6], 'p'), el([11.4, 8.4, 4], [14.4, 9.4, 7], 'b'), rot(el([12.6, 8.4, 8], [13.2, 9, 13], 'k'), 'y', 22.5, [13, 8, 10])], 'Mesa de Caligrafia', 'Calligraphy Desk', (['IPF', 'WWW', 'S S'], {'W': I + 'lacquer_black_planks', 'I': 'ink_sac', 'P': 'paper', 'F': 'feather', 'S': 'stick'}))
im = G((0, '#ffffff'), (1, '#d8e4f4')); d = ImageDraw.Draw(im); [motif(d, 'peony', x * s, y * s, 5 * s, rgb('#2a58b8'), rgb('#8ab4f0')) for x, y in ((8, 9), (24, 9), (16, 20), (0, 20), (32, 20))]; [d.line([0, y * s, N * s, y * s], fill=rgb('#2a58b8'), width=s) for y in (2, 27, 30)]; T('blue_china', fin(im, 2, 1))
furn('porcelain_vase', {'p': 'blue_china', 'f': 'plum_leaves', 'b': 'bark'}, [el([5.5, 0, 5.5], [10.5, 1, 10.5], 'p'), el([4.6, 1, 4.6], [11.4, 7, 11.4], 'p'), el([4, 2.4, 4], [12, 6, 12], 'p'), el([6, 7, 6], [10, 9, 10], 'p'), el([5.4, 9, 5.4], [10.6, 10, 10.6], 'p'), rot(el([7.6, 9, 7.6], [8.4, 15.4, 8.4], 'b'), 'z', 22.5, [8, 9, 8]), rot(el([7.6, 9, 7.6], [8.4, 15, 8.4], 'b'), 'x', -22.5, [8, 9, 8]), el([3.6, 12.6, 6.4], [6.8, 15.6, 9.6], 'f'), el([6.8, 12.8, 3.6], [9.8, 15.8, 6.6], 'f')], 'Vaso de Porcelana', 'Porcelain Vase', (['C C', 'CDC', ' C '], {'D': 'blue_dye', 'C': 'clay_ball'}), 1, PICK)
furn('bonsai', {'l': 'foliage', 'b': 'bark', 'p': 'cushion_ran', 'd': 'stone'}, [el([2, 0, 4], [14, 3, 12], 'p'), el([2.6, 2.6, 4.6], [13.4, 3.3, 11.4], 'l'), el([7, 3, 7], [9, 6, 9], 'b'), rot(el([6.4, 5, 7.2], [8, 10, 8.8], 'b'), 'z', 22.5, [7, 5, 8]), rot(el([8, 5.4, 7.4], [9.2, 9, 8.6], 'b'), 'z', -45, [8.6, 5.6, 8]), el([2, 8.6, 5], [8.6, 10.8, 11.4], 'l'), el([3.4, 10.8, 6.2], [7.4, 12.4, 10.2], 'l'), el([9.4, 7, 5.4], [14, 8.8, 10.4], 'l'), el([11, 3, 9], [12.6, 4.4, 10.4], 'd')], 'Bonsai', 'Bonsai', ([' L ', 'BSB'], {'S': '#minecraft:saplings', 'L': '#minecraft:leaves', 'B': 'brick'}), 1, HOE)
furn('incense_burner', {'b': 'bronze', 'g': 'gold', 'k': 'glowpaper'}, [el([x, 0, z], [x + 2, 4, z + 2], 'g') for x in (4, 10) for z in (4, 10)] + [el([3.4, 3.6, 3.4], [12.6, 8.6, 12.6], 'b'), el([3, 8, 3], [13, 9.2, 13], 'g'), el([4, 9.2, 4], [12, 11.4, 12], 'b'), el([5, 11.4, 5], [11, 12, 11], 'k'), el([5.6, 12, 5.6], [10.4, 13, 10.4], 'b'), el([7.2, 13, 7.2], [8.8, 14.4, 8.8], 'g'), el([1.8, 7, 7], [3.4, 11, 9], 'g'), el([12.6, 7, 7], [14.2, 11, 9], 'g')], 'Queimador de Incenso', 'Incense Burner', (['I I', 'ICI', 'I I'], {'C': 'charcoal', 'I': 'copper_ingot'}), 1, PICK)
furn('stone_lantern', {'s': 'stone', 'l': 'glowpaper'}, [el([3, 0, 3], [13, 2, 13], 's'), el([6, 2, 6], [10, 7, 10], 's'), el([4, 7, 4], [12, 8.2, 12], 's'), el([5.6, 8.2, 5.6], [10.4, 11.6, 10.4], 'l')] + [el([x, 8.2, z], [x + 1.2, 11.6, z + 1.2], 's') for x in (4.6, 10.2) for z in (4.6, 10.2)] + [el([2, 11.6, 2], [14, 13, 14], 's'), el([4, 13, 4], [12, 14.4, 12], 's'), el([6.8, 14.4, 6.8], [9.2, 16, 9.2], 's')], 'Lanterna de Pedra', 'Stone Lantern', (['SSS', ' T ', 'SSS'], {'S': 'stone', 'T': 'torch'}), 2, PICK)
furn('floor_lamp', {'w': 'lacquer_black_planks', 'l': 'glowpaper', 'g': 'gold'}, [el([4.6, 1.6, 4.6], [11.4, 14.4, 11.4], 'l')] + [el([x, 0, z], [x + 1.2, 15.4, z + 1.2], 'w') for x in (4, 10.8) for z in (4, 10.8)] + [el([4, y, 4], [12, y + .9, 12], 'w') for y in (.8, 14.2)] + [el([4.4, 7.6, 4.4], [11.6, 8.2, 11.6], 'w'), el([7, 15, 7], [9, 16, 9], 'g')], 'Luminária Andon', 'Andon Lamp', (['SPS', 'PTP', 'SPS'], {'P': 'paper', 'S': 'stick', 'T': 'torch'}), 2)
im = G((0, '#ffe48a'), (.5, '#d89a30'), (1, '#9a6018')); d = ImageDraw.Draw(im); [d.ellipse([(16 - r) * s, (16 - r) * s, (16 + r) * s, (16 + r) * s], outline=mix('#fff0a8', '#8a5010', q), width=s) for r, q in ((14, 1), (12, 0), (8, .8), (4, .2))]; motif(d, 'dragon', 16 * s, 16 * s, 5 * s, rgb('#8a5010'), rgb('#fff0b0')); T('gong', fin(im, 2, 2))
furn('gong', {'d': 'gong', 'w': 'lacquer_red_planks', 'g': 'gold'}, [el([0, 0, 6], [1.6, 15, 10], 'w'), el([14.4, 0, 6], [16, 15, 10], 'w'), el([0, 14, 6.6], [16, 16, 9.4], 'w'), el([3, 3, 7.4], [13, 12, 8.6], 'd'), el([4.2, 2, 7.4], [11.8, 13, 8.6], 'd'), el([5, 13, 7.8], [5.4, 14, 8.2], 'g'), el([10.6, 13, 7.8], [11, 14, 8.2], 'g')], 'Gongo', 'Gong', (['PPP', 'PGP', 'P P'], {'G': 'gold_ingot', 'P': I + 'lacquer_red_planks'}))
im = G((0, '#fbf6e6'), (1, '#e8dcc0')); d = ImageDraw.Draw(im); d.polygon([(7 * s, 26 * s), (13 * s, 9 * s), (17 * s, 18 * s), (21 * s, 12 * s), (26 * s, 26 * s)], fill=(120, 130, 146)); d.ellipse([18 * s, 4 * s, 23 * s, 9 * s], fill=rgb('#d8483a')); motif(d, 'cloud', 14 * s, 21 * s, 3.4 * s, (240, 240, 240), (240, 240, 240)); motif(d, 'bamboo', 9 * s, 13 * s, 5 * s, (50, 80, 60), (80, 110, 80)); T('wall_scroll', fin(im, 2, 1))
furn('wall_scroll', {'c': 'wall_scroll', 'w': 'lacquer_brown_planks'}, [el([3, 1, 15.2], [13, 15, 15.7], 'c'), el([2.4, 14.6, 14.8], [13.6, 15.8, 16], 'w'), el([2.4, .2, 14.8], [13.6, 1.4, 16], 'w')], 'Pintura em Rolo', 'Hanging Scroll', (['SSS', 'PIP', 'SSS'], {'I': 'ink_sac', 'P': 'paper', 'S': 'stick'}), 2, HOE)
furn('ridge_dragon', {'g': 'gold', 'r': 'lacquer_red_planks'}, [el([5, 0, 1], [11, 3, 15], 'g'), el([6, 3, 6], [10, 8, 14], 'g'), rot(el([6, 6, 3], [10, 11, 9], 'g'), 'x', 22.5, [8, 8, 6]), el([6.4, 7, 0], [9.6, 9.4, 4], 'g'), rot(el([5.8, 10, 7], [6.8, 14.6, 8.2], 'g'), 'x', -22.5, [6, 10, 8]), rot(el([9.2, 10, 7], [10.2, 14.6, 8.2], 'g'), 'x', -22.5, [9, 10, 8]), rot(el([6.6, 5, 13], [9.4, 14, 15], 'g'), 'x', 22.5, [8, 6, 14]), el([5.6, 9, 3.6], [6.2, 10, 4.8], 'r'), el([9.8, 9, 3.6], [10.4, 10, 4.8], 'r')], 'Dragão de Cumeeira', 'Ridge Dragon', ([' G ', 'GGG'], {'G': 'gold_ingot'}), 2, PICK)
# ---- Folhagens
def leaves(a, b, c, seed, petals):
    r = random.Random(seed); im = Image.new('RGBA', (N * s, N * s), dark(b, .25) + (0,)); d = ImageDraw.Draw(im)
    for _ in range(230): x, y, q = r.random() * N * s, r.random() * N * s, r.random(); rr = (1.2 + r.random() * 1.6) * s; col = mix(b, a, q) if q < .8 else light(c, .1); [d.ellipse([x - rr + ox, y - rr + oy, x + rr + ox, y + rr * .8 + oy], fill=col + (255,)) for ox in (-N * s, 0, N * s) for oy in (-N * s, 0, N * s)]
    if petals: [motif(d, 'flower', r.random() * N * s, r.random() * N * s, 2.4 * s, rgb(c) + (255,), rgb('#f0c050') + (255,)) for _ in range(12)]
    im = down(im); im.putalpha(im.getchannel('A').point(lambda v: 255 if v > 150 else 0)); return im
LF = dict(ginkgo=('#ffd84a', '#d8982a', '#fff09a', 'Ginkgo', 'Ginkgo', 0), maple=('#e8482a', '#a01c1c', '#ff9a4a', 'Bordo', 'Maple', 0), plum=('#ffd8e4', '#e890b0', '#ffffff', 'Ameixeira', 'Plum', 1), wisteria=('#c8a0f0', '#7a50b8', '#ecd8ff', 'Glicínia', 'Wisteria', 1))
for k, (a, b, c, pt, en, p) in LF.items():
    n = k + '_leaves'; T(n, leaves(a, b, c, len(k), p)); model(n, 'cube_all', {'all': n}); state(n, {'variants': {'': {'model': I + 'block/' + n}}}); im_item(n); m.loot_self(n); name(n, 'Folhas de ' + pt, en + ' Leaves'); HOE.append(n); m.shaped(n, ['LLL', 'LDL', 'LLL'], {'D': dict(ginkgo='yellow', maple='red', plum='pink', wisteria='purple')[k] + '_dye', 'L': '#minecraft:leaves'}, n, 8)
# ---- Peças de época
CLOTH = dict(kou=('#d8982a', '#7a4210'), shu=('#b8242a', '#560c18'), kin=('#f2e6c4', '#c09a4a'), ran=('#2f56a8', '#16264e'), gen=('#343c52', '#10131c'))
for k, (a, b) in CLOTH.items():
    mt, cn, c1, c2 = CD[k][2], CD[k][3], CD[k][4], CD[k][5]; im = folds(G((0, light(a, .08)), (1, b)), 6, .1, True, 4); d = ImageDraw.Draw(im); d.ellipse([8 * s, 6 * s, 24 * s, 22 * s], outline=rgb(c1), width=int(1.5 * s)); motif(d, mt, 16 * s, 14 * s, 5.4 * s, rgb(c1), rgb(c2)); im = down(im).convert('RGBA'); e = ImageDraw.Draw(im); e.rectangle([15, 10, 16, 31], fill=(0, 0, 0, 0)); [e.rectangle([x, 27, x + 1, 31], fill=(0, 0, 0, 0)) for x in (7, 24)]; T('noren_' + k, im)
    furn('noren_' + k, {'c': 'noren_' + k, 'w': 'lacquer_brown_planks'}, [el([0, 4, 7.7], [16, 15, 8.3], 'c'), el([0, 14.6, 7.2], [16, 15.8, 8.8], 'w')], 'Noren do Clã ' + cn, cn + ' Noren', (['SSS', 'WGW', 'W W'], {'W': WD[k], 'S': 'stick', 'G': 'gold_nugget'}), 2, HOE)
for k, c, a in (('red', 'lacquer_red_planks', '#a8241e'), ('green', 'lacquer_green_planks', '#2a6a50')):
    furn('dougong_' + k, {'a': c, 'g': 'gold', 'b': 'painted_beam_blue'}, [el([6, 0, 12], [10, 4, 16], 'a'), el([4, 4, 9], [12, 7, 16], 'a'), el([5, 7, 6], [11, 8, 16], 'g'), el([2, 8, 8], [14, 11, 12], 'a'), el([6, 8, 4], [10, 11, 16], 'a'), el([2, 11, 7.6], [5, 13, 12.4], 'g'), el([11, 11, 7.6], [14, 13, 12.4], 'g'), el([6, 11, 3.6], [10, 13, 8], 'g'), el([0, 13, 3], [16, 16, 16], 'b')], 'Mísula Dougong ' + ('Vermelha' if k == 'red' else 'Verde'), ('Red' if k == 'red' else 'Green') + ' Dougong Bracket', (['PPP', ' G ', ' P '], {'P': f'{I}lacquer_{k}_planks', 'G': 'gold_nugget'}), 4)
im = G((0, '#d8c078'), (1, '#a88c4c')); d = ImageDraw.Draw(im)
for y in range(0, 32, 2): d.line([0, y * s, N * s, y * s], fill=dark('#c8b068', .32), width=s // 2)
for x in (5, 16, 26): d.line([x * s, 0, x * s, N * s], fill=rgb('#7a3a2a'), width=s)
T('sudare', fin(im, 3, 3)); furn('sudare', {'c': 'sudare', 'w': 'lacquer_brown_planks'}, [el([0, 1, 15], [16, 15, 15.5], 'c'), el([0, 14.6, 14.4], [16, 16, 16], 'w'), el([0, .4, 14.8], [16, 1.4, 15.8], 'w'), rot(el([7.6, 6, 14.4], [8.4, 14, 15], 'w'), 'z', 0, [8, 8, 8])], 'Cortina de Bambu Sudare', 'Sudare Bamboo Blind', (['BBB', 'SSS', 'BBB'], {'B': 'bamboo', 'S': 'string'}), 3, HOE)
F('clay', (0, '#c8a888'), (1, '#8a6448'), nz=7); F('soot', (0, '#4a3a38'), (1, '#1e1818'), nz=6); F('ember', (0, '#ffd070'), (.5, '#f07028'), (1, '#8a2010'), nz=14); F('ash', (0, '#b8b0a8'), (1, '#8a827a'), nz=9); F('iron', (0, '#5a5a64'), (1, '#26262e')); F('sack', (0, '#e0cc9a'), (1, '#b09860'), nz=9); F('rice', (0, '#fffbe8'), (1, '#e8dcb8'), nz=12)
furn('kamado', {'c': 'clay', 's': 'soot', 'e': 'ember', 'i': 'iron', 'w': 'lacquer_brown_planks'}, [el([0, 0, 1], [16, 10, 16], 'c'), el([1, 10, 2], [15, 11, 15], 'c'), el([4, 1, .4], [12, 7, 1.2], 's', north='e'), el([3, 11, 4], [13, 12, 14], 'i'), el([4, 10.5, 5], [12, 13, 13], 'i'), el([4.4, 13, 5.4], [11.6, 14, 12.6], 'w'), el([7, 14, 8], [9, 15, 10], 'w')], 'Fogão Kamado', 'Kamado Stove', (['CIC', 'CFC', 'CCC'], {'C': 'clay_ball', 'I': 'iron_ingot', 'F': 'furnace'}), 1, PICK)
furn('irori', {'w': 'lacquer_brown_planks', 'a': 'ash', 'e': 'ember', 'i': 'iron', 'l': 'bark'}, [el([0, 0, 0], [16, 1, 16], 'w'), el([0, 1, 0], [16, 4, 2], 'w'), el([0, 1, 14], [16, 4, 16], 'w'), el([0, 1, 2], [2, 4, 14], 'w'), el([14, 1, 2], [16, 4, 14], 'w'), el([2, 1, 2], [14, 2.4, 14], 'a'), el([5, 2.4, 5], [11, 3, 11], 'e'), rot(el([3, 2.6, 7.2], [13, 4, 8.8], 'l'), 'y', 22.5, [8, 3, 8]), rot(el([7.2, 2.6, 3], [8.8, 4, 13], 'l'), 'y', 22.5, [8, 3, 8]), el([6.4, 4, 6.4], [9.6, 6, 9.6], 'i')], 'Lareira Irori', 'Irori Hearth', (['PPP', 'PCP', 'PPP'], {'P': I + 'lacquer_brown_planks', 'C': 'campfire'}))
im = down(planks('#6a2e1c', 5)) if False else planks('#6a2e1c', 5); d = ImageDraw.Draw(im)
for x0, y0, x1, y1 in ((1, 1, 30, 10), (1, 12, 15, 21), (17, 12, 30, 21), (1, 23, 30, 30)): d.rectangle([x0, y0, x1, y1], outline=rgb('#2a1210') + (255,)); d.rectangle([(x0 + x1) // 2 - 2, (y0 + y1) // 2, (x0 + x1) // 2 + 2, (y0 + y1) // 2 + 1], fill=rgb('#e0b050') + (255,)); [d.rectangle([x, y, x + 2, y + 2], fill=rgb('#c89638') + (255,)) for x in (x0, x1 - 2) for y in (y0, y1 - 2)]
T('tansu', im); furn('tansu', {'f': 'tansu', 'w': 'lacquer_brown_planks', 'g': 'gold'}, [el([0, 1, 3], [16, 15, 16], 'w', north='f'), el([0, 15, 2.4], [16, 16, 16], 'w'), el([0, 0, 3.6], [16, 1, 16], 'w'), el([0, 14.6, 2.7], [16, 15, 3], 'g')], 'Cômoda Tansu', 'Tansu Chest', (['PPP', 'GBG', 'PPP'], {'P': I + 'lacquer_brown_planks', 'G': 'gold_nugget', 'B': 'barrel'}))
furn('dragon_throne', {'g': 'gold', 'r': 'cushion_shu', 'l': 'lacquer_red_planks', 'b': 'golden_beam'}, [el([0, 0, 2], [16, 2, 16], 'l'), el([1, 2, 3], [15, 6, 15], 'b'), el([2, 6, 3], [14, 7.4, 14], 'r'), el([0, 6, 3], [2, 10, 14], 'g'), el([14, 6, 3], [16, 10, 14], 'g'), el([0, 10, 1.6], [2.4, 12, 6], 'g'), el([13.6, 10, 1.6], [16, 12, 6], 'g'), el([1, 6, 14], [15, 15, 16], 'l'), el([3, 8, 13.4], [13, 14, 14], 'b'), el([5, 15, 14], [11, 16, 16], 'g'), el([0, 13, 14], [2, 16, 16], 'g'), el([14, 13, 14], [16, 16, 16], 'g')], 'Trono do Dragão', 'Dragon Throne', (['GRG', 'GWG', 'LLL'], {'G': 'gold_ingot', 'R': 'red_wool', 'W': 'yellow_wool', 'L': I + 'lacquer_red_planks'}))
furn('bronze_ding', {'b': 'bronze', 'g': 'gold', 'a': 'ash'}, [el([x, 0, z], [x + 2, 5, z + 2], 'b') for x in (3, 11) for z in (4, 10)] + [el([2, 5, 3.4], [14, 11, 12.6], 'b'), el([1.4, 10, 3], [14.6, 11.4, 13], 'g'), el([3, 11.2, 4.4], [13, 11.6, 11.6], 'a'), el([1, 11.4, 6], [2.4, 14.6, 7], 'b'), el([1, 11.4, 9], [2.4, 14.6, 10], 'b'), el([1, 13.6, 6], [2.4, 15, 10], 'b'), el([13.6, 11.4, 6], [15, 14.6, 7], 'b'), el([13.6, 11.4, 9], [15, 14.6, 10], 'b'), el([13.6, 13.6, 6], [15, 15, 10], 'b'), el([1.8, 7, 7], [14.2, 8.4, 9], 'g')], 'Caldeirão Ding de Bronze', 'Bronze Ding', (['C C', 'CCC', 'C C'], {'C': 'copper_ingot'}), 1, PICK)
furn('bronze_crane', {'b': 'bronze', 'g': 'gold', 'e': 'glowpaper'}, [el([4, 0, 4], [12, 2, 12], 'b'), el([6.4, 2, 7.6], [7.2, 6, 8.4], 'g'), el([8.8, 2, 7.6], [9.6, 6, 8.4], 'g'), el([5.4, 6, 5], [10.6, 9.6, 12], 'b'), el([6.4, 7, 12], [9.6, 9, 14], 'b'), el([7.2, 9, 4.4], [8.8, 14, 6], 'b'), el([6.8, 13, 3], [9.2, 15, 6], 'b'), el([7.4, 13.4, .6], [8.6, 14.2, 3], 'g'), el([7.4, 15, 3.6], [8.6, 15.6, 5], 'e'), el([7, 9.6, 7], [9, 10.4, 10], 'e')], 'Garça de Bronze', 'Bronze Crane', ([' CG', 'CC ', 'C C'], {'C': 'copper_ingot', 'G': 'glowstone_dust'}), 1, PICK)
furn('weapon_rack', {'w': 'lacquer_black_planks', 'i': 'iron', 'g': 'gold', 'r': 'lacquer_red_planks', 'b': 'bark'}, [el([0, 0, 12], [1.6, 15, 14], 'w'), el([14.4, 0, 12], [16, 15, 14], 'w'), el([0, 4, 12.4], [16, 5.4, 13.6], 'w'), el([0, 11, 12.4], [16, 12.4, 13.6], 'w'), el([0, 0, 10], [16, 1, 16], 'w')] + [x for q, c in ((3, 'r'), (7.4, 'b'), (11.8, 'r')) for x in (el([q, 1, 11.2], [q + 1, 12, 12.2], c), el([q - .3, 12, 11.1], [q + 1.3, 13, 12.3], 'g'), el([q + .1, 13, 11.4], [q + .9, 16, 12], 'i'))], 'Suporte de Armas', 'Weapon Rack', (['III', 'SSS', 'P P'], {'I': 'iron_ingot', 'S': 'stick', 'P': I + 'lacquer_black_planks'}))
furn('ikebana', {'p': 'bronze', 'f': 'plum_leaves', 'b': 'bark', 'l': 'foliage', 'm': 'maple_leaves'}, [el([3, 0, 4], [13, 3, 12], 'p'), el([3.6, 3, 4.6], [12.4, 3.4, 11.4], 'l'), rot(el([7.4, 3, 7.4], [8.2, 14, 8.2], 'b'), 'z', 22.5, [8, 3, 8]), rot(el([8, 3, 7.6], [8.6, 10, 8.4], 'b'), 'z', -45, [8, 3, 8]), el([2.6, 11.4, 6.4], [5.4, 14.2, 9.2], 'f'), el([4.6, 9, 5.4], [6.6, 11, 7.4], 'f'), el([11, 7, 6.6], [13, 9, 8.8], 'm'), el([6.6, 3.4, 9], [8.6, 6, 11], 'm')], 'Arranjo Ikebana', 'Ikebana', (['FLF', ' B '], {'F': '#minecraft:flowers', 'L': '#minecraft:leaves', 'B': 'bowl'}), 1, HOE)
furn('rice_sack', {'s': 'sack', 'r': 'rice', 'b': 'bark'}, [el([2.6, 0, 2.6], [13.4, 7.4, 13.4], 's'), el([2, 1, 2], [14, 6, 14], 's'), el([3.4, 7.4, 3.4], [12.6, 8.6, 12.6], 's'), el([4.4, 8, 4.4], [11.6, 9.4, 11.6], 'r'), el([5.6, 9.4, 5.6], [10.4, 10.4, 10.4], 'r'), el([1.8, 5, 1.8], [14.2, 5.8, 14.2], 'b')], 'Saca de Arroz', 'Rice Sack', (['S S', 'SWS', 'SSS'], {'S': 'string', 'W': 'wheat'}), 2, HOE)
im = G((0, '#e84a3a'), (1, '#a01c20')); d = ImageDraw.Draw(im); [d.line([16 * s, 16 * s, (16 + 30 * math.cos(q * .3927)) * s, (16 + 30 * math.sin(q * .3927)) * s], fill=rgb('#6a1016'), width=s // 2) for q in range(16)]; [d.ellipse([(16 - r) * s, (16 - r) * s, (16 + r) * s, (16 + r) * s], outline=rgb(c), width=w * s) for r, c, w in ((13, '#fff0d8', 2), (4, '#f0c050', 1))]; T('umbrella', fin(im, 2, 1)); F('bamboo_wood', (0, '#d8c070'), (1, '#8a7a34'), nz=5)
furn('paper_umbrella', {'u': 'umbrella', 'b': 'bamboo_wood', 'g': 'gold'}, [el([7.5, 0, 7.5], [8.5, 14, 8.5], 'b'), el([0, 11, 0], [16, 11.6, 16], 'u'), el([2, 11.6, 2], [14, 12.8, 14], 'u'), el([4.6, 12.8, 4.6], [11.4, 14, 11.4], 'u'), el([7, 14, 7], [9, 16, 9], 'g')], 'Guarda-sol de Papel', 'Paper Umbrella', (['PPP', 'PDP', ' B '], {'P': 'paper', 'D': 'red_dye', 'B': 'bamboo'}), 1, HOE)
furn('tea_set', {'p': 'blue_china', 'q': 'porcelain', 't': 'tea', 'w': 'lacquer_brown_planks'}, [el([3, 0, 3], [13, .8, 13], 'w'), el([5, .8, 6], [9, 4, 10], 'p'), el([6, 4, 7], [8, 4.8, 9], 'p'), el([9, 2, 7.6], [10.6, 3, 8.4], 'p')] + [el([x, .8, z], [x + 1.8, 2, z + 1.8], 'q', up='t') for x, z in ((10.4, 4), (10.4, 10.2), (3.6, 3.8))], 'Jogo de Chá', 'Tea Set', (['CCC', 'PPP'], {'C': 'clay_ball', 'P': I + 'lacquer_brown_slab'}), 1, HOE)
def pane(n, im, edge, pt, en, rec):
    T(n, im); T(n + '_edge', fin(G((0, light(edge, .1)), (1, dark(edge, .2))), 1)); [model(f'{n}_{p}', 'template_glass_pane_' + p, {'pane': n, **({'edge': n + '_edge'} if 'noside' not in p else {})}) for p in ('post', 'side', 'side_alt', 'noside', 'noside_alt')]; A = lambda p, **k: {'model': f'{I}block/{n}_{p}', **k}
    state(n, {'multipart': [{'apply': A('post')}, {'when': {'north': 'true'}, 'apply': A('side')}, {'when': {'east': 'true'}, 'apply': A('side', y=90)}, {'when': {'south': 'true'}, 'apply': A('side_alt')}, {'when': {'west': 'true'}, 'apply': A('side_alt', y=90)}, {'when': {'north': 'false'}, 'apply': A('noside')}, {'when': {'east': 'false'}, 'apply': A('noside_alt')}, {'when': {'south': 'false'}, 'apply': A('noside_alt', y=90)}, {'when': {'west': 'false'}, 'apply': A('noside', y=270)}]}); m.asset('models/item/' + n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': V(n)}}); m.loot_self(n); name(n, pt, en); AXE.append(n); m.shaped(n, rec[0], rec[1], n, 8)
im = fin(G((0, '#7a3a22'), (1, '#5a2616')), 2); d = ImageDraw.Draw(im); d.ellipse([3, 3, 28, 28], fill=rgb('#f8f0dc') + (255,), outline=rgb('#e0b04a') + (255,), width=2); [d.line(q, fill=rgb('#7a3a22') + (255,), width=1) for q in ((9, 6, 9, 25), (22, 6, 22, 25), (6, 11, 25, 11), (6, 20, 25, 20))]; d.ellipse([11, 11, 20, 20], outline=rgb('#7a3a22') + (255,), width=1); motif(d, 'flower', 15.5, 15.5, 3, rgb('#d85a6a') + (255,), rgb('#f0c050') + (255,)); pane('moon_lattice', im, '#7a3a22', 'Janela da Lua', 'Moon Window', (['SPS', 'PGP', 'SPS'], {'S': 'stick', 'P': 'paper', 'G': 'gold_nugget'}))
im = G((0, '#b8b45a'), (1, '#8a8a3a')); d = ImageDraw.Draw(im); [im.paste(gradient(4 * s, N * s, [(0, '#6a7a2a'), (.4, '#c8d078'), (1, '#5a6a24')], True), (x * s, 0)) for x in range(0, 32, 4)]; [d.line([0, y * s, N * s, y * s], fill=rgb('#4a5a1e'), width=s) for y in (6, 17, 27)]; T('bamboo_poles', fin(im, 3, 3)); f = 'bamboo_fence'; [model(f'{f}_{p}', q, {'texture': 'bamboo_poles'}) for p, q in (('post', 'fence_post'), ('side', 'fence_side'), ('inventory', 'fence_inventory'))]
state(f, {'multipart': [{'apply': {'model': f'{I}block/{f}_post'}}] + [{'when': {d_: 'true'}, 'apply': {'model': f'{I}block/{f}_side', 'uvlock': True, **({'y': y} if y else {})}} for d_, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))]}); im_item(f, f + '_inventory'); m.loot_self(f); name(f, 'Cerca de Bambu Amarrado', 'Bound Bamboo Fence'); AXE.append(f); m.shaped(f, ['BSB', 'BSB'], {'B': 'bamboo', 'S': 'string'}, f, 3)
def straw(seed):
    r = random.Random(seed); im = G((0, '#c8a858'), (1, '#9a7a38')); d = ImageDraw.Draw(im)
    for _ in range(420): x, y, l = r.random() * N * s, r.random() * N * s, r.uniform(4, 11) * s; d.line([x, y, x + r.uniform(-1.5, 1.5) * s, y + l], fill=mix('#7a5a28', '#ecd48a', r.random()), width=max(1, s // 2))
    return fin(im, seed, 4)
for i in range(2): T(f'thatch_{i}', straw(i + 9)); model(f'thatch_{i}', 'cube_all', {'all': f'thatch_{i}'})
state('thatch', {'variants': {'axis=y': variants(['thatch_0', 'thatch_1']), 'axis=z': variants(['thatch_0', 'thatch_1'], x=90), 'axis=x': variants(['thatch_0', 'thatch_1'], x=90, y=90)}}); im_item('thatch', 'thatch_0'); m.loot_self('thatch'); name('thatch', 'Palha de Telhado', 'Thatch'); stairs('thatch', ['thatch_0', 'thatch_1'], 'Palha de Telhado', 'Thatch', full=['thatch_0', 'thatch_1']); HOE += ['thatch', 'thatch_stairs', 'thatch_slab']
m.shaped('thatch', ['WW', 'WW'], {'W': 'wheat'}, 'thatch', 4); m.shaped('thatch_stairs', ['T  ', 'TT ', 'TTT'], {'T': I + 'thatch'}, 'thatch_stairs', 4); m.shaped('thatch_slab', ['TTT'], {'T': I + 'thatch'}, 'thatch_slab', 6)
q = lambda l: [I + x for x in l]
m.tag('block', 'mineable/pickaxe', q(PICK)); m.tag('block', 'mineable/axe', q(AXE)); m.tag('block', 'mineable/hoe', q(HOE)); m.tag('block', 'leaves', q(x for x in HOE if x.endswith('_leaves')))
m.tag('block', 'wooden_fences', q(x for x in AXE if x.endswith('fence'))); m.tag('block', 'fences', q(x for x in AXE if x.endswith('fence'))); m.tag('block', 'wooden_doors', q(['shoji_door', 'lacquer_door'])); m.tag('block', 'doors', q(['shoji_door', 'lacquer_door']))
for t in ('stairs', 'slabs'): m.tag('block', t, q(x for x in PICK + AXE if x.endswith('_' + t.rstrip('s') if t == 'slabs' else '_stairs')))
m.tag('item', 'planks', q(x for x in AXE if x.endswith('_planks')))
m.tr('itemGroup.akujo_decor', 'Akujo: Decoração da Corte', 'Akujo: Court Decor')
# ---------- Texturas de construção
import pixel as px
for k, c in (('white', '#ece6da'), ('cream', '#e8d4a8'), ('rose', '#d8a898'), ('slate', '#8f9aae')):
    for i in range(3): T(f'plaster_{k}_{i}', px.plaster(c, 40 + i * 7 + len(k)))
for k, c in (('red', '#a8241e'), ('black', '#38303e'), ('brown', '#6e3a20'), ('green', '#2a6a50')): T(f'lacquer_{k}_planks', px.planks(c, 5 + len(k), .3)); T(f'lacquer_{k}_pillar', pillar(c,len(k))); T(f'lacquer_{k}_pillar_top', px.pillar_top(c))
for n, c in (('paving_stone', '#b4aea2'), ('dark_paving', '#5e6270')):
    for i in range(3): T(f'{n}_{i}', px.paving(c, 60 + i * 5))
for k, a, b, f in (('ginkgo', '#ffdc5a', '#b8781c', None), ('maple', '#f0602a', '#7a1a18', None), ('plum', '#f0a0b8', '#a84a6a', ('#fff0f4', '#ffd860')), ('wisteria', '#b890e8', '#4a3088', ('#e8d4ff', '#fff0ff'))): T(k + '_leaves', px.leaves(a, b, 9 + len(k), f, cluster=((0, 0), (0, 1), (1, 1), (0, 2)) if k == 'wisteria' else ((0, 0), (1, 0), (1, 1))))
m.done(('#c03028', '#5a1018', 'cloud', '#ffd878', '#ffd878'))
