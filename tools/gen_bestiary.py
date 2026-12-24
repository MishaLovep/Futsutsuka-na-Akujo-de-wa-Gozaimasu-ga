from pack import *
m = Mod('bestiary'); s = SS
def scales(im, a, b, step=11, hi=.35):
    d = ImageDraw.Draw(im); w, h = im.size; k = step * s
    for r, y in enumerate(range(-k, h + k, int(k * .62))):
        for x in range(-k, w + k, k):
            x0 = x + (k // 2 if r % 2 else 0); c = im.getpixel((min(w - 1, max(0, x0 + k // 2)), min(h - 1, max(0, y + k // 2))))
            d.ellipse([x0, y, x0 + k, y + k], fill=mix(c, b, .12), outline=dark(c, .28), width=s); d.arc([x0 + 2 * s, y + 2 * s, x0 + k - 2 * s, y + k - 2 * s], 30, 150, fill=mix(c, a, hi), width=int(1.4 * s))
    return im
def fur(w, h, stops, seed, amt=.22):
    im = gradient(w * s, h * s, stops); arr = np.asarray(im).astype(float); r = np.random.default_rng(seed); W = arr.shape[1]
    n = np.interp(np.arange(W), np.linspace(0, W, w // 2), r.normal(0, amt / 2, w // 2)) + np.interp(np.arange(W), np.linspace(0, W, w // 6), r.normal(0, amt / 2, w // 6))
    return Image.fromarray(np.clip(arr * (1 + n)[None, :, None], 0, 255).astype('uint8'), 'RGB')
def eye(c, slit=False):
    im = gradient(64 * s, 64 * s, [(0, dark(c, .3)), (.4, c), (1, light(c, .6))]); d = ImageDraw.Draw(im)
    # A frente do elipsoide fica em u = 0.5
    if slit: d.ellipse([29 * s, 10 * s, 35 * s, 54 * s], fill=(18, 8, 20))
    else: d.ellipse([25 * s, 22 * s, 39 * s, 44 * s], fill=(18, 8, 20))
    d.ellipse([35 * s, 16 * s, 42 * s, 26 * s], fill=(255, 255, 255)); return im
def sheet(name, body, a, b, c, d, e, f, ey, g):
    im = Image.new('RGBA', (256, 384), (0, 0, 0, 255)); P = lambda t, x, y: im.paste(down(t).convert('RGBA'), (x, y))
    P(body, 0, 0)
    for t, (x, y) in zip((a, b, c, d, e, f, ey, g), ((0, 192), (64, 192), (128, 192), (192, 192), (0, 256), (64, 256), (128, 256), (192, 256))): P(t, x, y)
    m.tex('entity/' + name, im); open(m.path(f'assets/{m.id}/textures/entity/{name}.png.mcmeta'), 'w').write('{"texture":{"blur":true}}\n')
G = lambda *st: gradient(64 * s, 64 * s, list(st)); BONE = G((0, '#fffdf0'), (1, '#d8c8a0')); GOLD = G((0, '#fff4b8'), (.5, '#e8b848'), (1, '#8a5a18'))
# O U do tubo começa na lateral: 0.25 é o dorso e 0.75 o ventre
def dragon_body():
    W, H = 256 * s, 192 * s; u = gradient(W, H, [(0, '#2a8ab8'), (.25, '#58d0dc'), (.5, '#2a8ab8'), (.62, '#e8dcae'), (.75, '#fff6d8'), (.88, '#e8dcae'), (1, '#2a8ab8')], True)
    v = gradient(W, H, [(0, '#7ae0e8'), (.4, '#3a78d8'), (.75, '#6a4ac8'), (1, '#e87ab8')]); u = Image.blend(u, v, .38); u = scales(u, '#fff0b0', '#ffffff', 11, .5); d = ImageDraw.Draw(u)
    for y in range(0, H, 9 * s): d.line([int(W * .63), y, int(W * .87), y], fill=rgb('#c8a860'), width=int(1.5 * s))
    return u
sheet('celestial_dragon', dragon_body(), fur(64, 64, [(0, '#ffffff'), (.5, '#cfe8ff'), (1, '#f0a8d8')], 1), GOLD, G((0, '#fff6d8'), (1, '#e0c890')), G((0, '#f8dc88'), (.6, '#d8a040'), (1, '#fff4c8')), G((0, '#ff9ab0'), (1, '#b02a50')), GOLD, eye('#ffd030', True), BONE)
W, H = 256 * s, 1024 * s
u = gradient(W, H, [(0, '#2a8ab8'), (.25, '#58d0dc'), (.5, '#2a8ab8'), (.62, '#e8dcae'), (.75, '#fff6d8'), (.88, '#e8dcae'), (1, '#2a8ab8')], True)
u = Image.blend(u, gradient(W, H, [(0, '#7ae0e8'), (.4, '#3a78d8'), (.75, '#6a4ac8'), (1, '#e87ab8')]), .38); u = scales(u, '#fff0b0', '#ffffff', 16, .5); d = ImageDraw.Draw(u)
for y in range(0, H, 20 * s): d.rounded_rectangle([int(W * .62), y, int(W * .88), y + 17 * s], 5 * s, fill=mix('#fff6d8', '#e8b8d8', y / H), outline=rgb('#c8a058'), width=int(1.6 * s))
m.tex('entity/celestial_dragon_body', down(u)); open(m.path(f'assets/{m.id}/textures/entity/celestial_dragon_body.png.mcmeta'), 'w').write('{"texture":{"blur":true}}\n')
def queen_body(): return scales(gradient(256 * s, 192 * s, [(0, '#c06ae0'), (.25, '#6a2a88'), (.6, '#32103e'), (1, '#160620')]), '#ff9af0', '#d08aff', 30, .3)
sheet('kodoku_queen', queen_body(), G((0, '#b06ad0'), (1, '#2a0a38')), G((0, '#ff8ad0'), (.4, '#b02a90'), (1, '#3a0a48')), G((0, '#e8b8c8'), (1, '#8a4a78')), G((0, '#5a2a70'), (.6, '#c83a8a'), (1, '#ffc0a0')), GOLD, GOLD, eye('#ff3a5a', True), G((0, '#e8e0d0'), (.5, '#5a8aa8'), (1, '#f8f4e8')))
sheet('kodoku_larva', scales(gradient(256 * s, 192 * s, [(0, '#e0a8f0'), (.5, '#8a4aa0'), (1, '#3a1a4a')]), '#ffffff', '#f0c0ff', 40, .3), GOLD, G((0, '#ff9ad0'), (1, '#6a1a60')), G((0, '#f0d0f0'), (1, '#9a5aa8')), G((0, '#6a3a80'), (1, '#f0a0c0')), GOLD, GOLD, eye('#ff4a6a'), BONE)
sheet('cursed_rat', fur(256, 192, [(0, '#7a6a78'), (.5, '#4a3e4c'), (1, '#8a7888')], 4), GOLD, GOLD, GOLD, G((0, '#5a2a70'), (1, '#e080ff')), G((0, '#f0b8b8'), (1, '#a86a72')), GOLD, eye('#c040ff'), BONE)
lb = fur(256, 192, [(0, '#e8b860'), (.5, '#d09040'), (1, '#f0d090')], 6, .14); lb = Image.blend(lb, gradient(256 * s, 192 * s, [(0, '#d09848'), (.25, '#a86a28'), (.5, '#d09848'), (.75, '#fff0c8'), (1, '#d09848')], True), .5)
sheet('trial_lion', lb, fur(64, 64, [(0, '#f0b048'), (.5, '#b85a20'), (1, '#6a2412')], 7), fur(64, 64, [(0, '#8a3a18'), (.6, '#4a1810'), (1, '#d88a38')], 8), fur(64, 64, [(0, '#fff6e0'), (1, '#e8c890')], 9, .1), G((0, '#4a2a28'), (1, '#1a0c10')), GOLD, GOLD, eye('#ffb820', True), BONE)
rb = folds(gradient(256 * s, 192 * s, [(0, '#f4f8ff'), (.5, '#c8d4e8'), (.8, '#8a9ac0'), (1, '#4a5a90')]), 14, .2, True, 3); scatter(rb, 'flower', 12, 9 * s, '#a8b4d8', '#d8a0b8', 2, (0, .2, 1, .8))
sheet('onryo', rb, G((0, '#f0f4fc'), (1, '#c0c8dc')), fur(64, 64, [(0, '#14101c'), (.7, '#2a2438'), (1, '#4a4468')], 3), GOLD, G((0, '#4a0a18'), (1, '#1a0408')), GOLD, GOLD, eye('#ff2a3a'), GOLD)
w = Image.new('RGBA', (64 * 4, 32 * 4), (0, 0, 0, 0)); d = ImageDraw.Draw(w)  # asa direita fica em u 0.5..1
for sd in (0, 1):
    X = lambda v: (128 + v) if sd else (128 - v)
    for pts, c in (([(2, 60), (30, 14), (80, 0), (116, 10), (112, 50), (60, 72)], (255, 255, 255, 235)), ([(2, 62), (60, 72), (92, 84), (84, 116), (50, 126), (18, 100)], (235, 235, 255, 215))): d.polygon([(X(a), b) for a, b in pts], fill=c, outline=(70, 50, 90, 255), width=5)
    for a, b, r in ((80, 24, 11), (54, 40, 7), (58, 98, 9)): d.ellipse([X(a) - r, b - r, X(a) + r, b + r], fill=(120, 90, 160, 210))
    d.line([(X(0), 40), (X(0), 90)], fill=(50, 36, 70, 255), width=9)
m.tex('entity/spirit_butterfly', w.resize((64, 32), Image.LANCZOS))
# Itens
i = Icon(); i.poly([(16, 2), (27, 9), (26, 21), (16, 31), (6, 21), (5, 9)], [(0, '#a8f4ff'), (.5, '#3a98d8'), (1, '#5a3ab8')]); i.poly([(16, 6), (23, 11), (16, 26)], [(0, '#e0fcff'), (1, '#4aa8e8')]); [i.line([(8, y), (16, y + 5), (24, y)], '#f0d070', 1) for y in (12, 17)]; m.item('dragon_scale', 'Escama Celestial', 'Celestial Scale', i.out('#0e2450'))
i = Icon(); i.poly([(7, 4), (20, 4), (22, 14), (15, 31), (12, 18)], [(0, '#fffdf0'), (.6, '#f0dcb0'), (1, '#c8a468')]); i.rect(5, 2, 22, 7, [(0, '#f8d870'), (1, '#9a6a20')], 2); m.item('lion_fang', 'Presa do Leão', 'Lion Fang', i.out('#4a2e10'))
i = Icon(); i.oval(3, 6, 29, 27, [(0, '#d07af0'), (.5, '#6a2a88'), (1, '#1e0828')]); [i.line([(6 + q * 5, 25), (9 + q * 4.4, 9)], '#f0a0ff', 1) for q in range(5)]; i.oval(8, 9, 16, 14, [(0, '#ffffff'), (1, '#c080e0')]); m.item('queen_chitin', 'Quitina da Rainha', 'Queen Chitin', i.out('#10021a'))
def blade(n, pt, en, a, b, g1, g2, L=1, curve=0):
    i = Icon(); i.poly([(9, 21), (24 * L + 3 * (1 - L), 4 + 6 * (1 - L)), (29 * L + 1.5 * (1 - L), 2 + 6 * (1 - L)), (28 * L + 2 * (1 - L), 8 + 6 * (1 - L)), (12, 24)], [(0, a), (1, b)]); i.line([(11, 22), (27 * L + 2 * (1 - L), 4 + 6 * (1 - L))], '#ffffff', .9)
    i.line([(6, 18), (15, 27)], g1, 3.4); i.line([(3, 30), (10, 23)], g2, 3); i.oval(1.5, 27, 6, 31.5, [(0, light(g1, .5)), (1, g1)]); i.line([(4, 29), (2, 22), (4, 18)], '#d83a3a', 1); m.item(n, pt, en, i.out('#141020'), 'item/handheld')
blade('celestial_blade', 'Lâmina do Dragão Celestial', 'Celestial Dragon Blade', '#d8fcff', '#3a88e0', '#f0c050', '#3a2a7a'); blade('lion_dagger', 'Adaga da Presa', 'Fang Dagger', '#fffbe8', '#d8b070', '#c8862a', '#6a2a18', .72)
i = Icon(); i.line([(4, 29), (22, 10)], '#c89a3a', 2.4); i.line([(4, 29), (22, 10)], '#fff0a8', .8); i.motif('peony', 24, 8, 7, '#c040c0', '#ffb0f0'); i.line([(20, 13), (22, 20)], '#d8a840', .9); i.oval(20, 19, 24, 24, [(0, '#ff80c0'), (1, '#8a1a60')]); m.item('venom_hairpin', 'Grampo Envenenado', 'Venom Hairpin', i.out('#20081e'), 'item/handheld')
def incense(n, pt, en, a, b, k, c1, c2): i = Icon(); i.oval(5, 14, 27, 30, [(0, a), (1, b)]); i.rect(7, 12, 25, 17, [(0, '#f8dc80'), (1, '#9a6a20')], 1.5); i.motif(k, 16, 23, 4.6, c1, c2); [i.line([(x, 11), (x + 2, 8), (x - 1, 5), (x + 1.4, 1.5)], c1, 1.4) for x in (11, 16, 21)]; m.item(n, pt, en, i.out('#1a1020'))
incense('dragon_incense', 'Incenso do Dragão', 'Dragon Incense', '#4ac0d8', '#1e4a98', 'dragon', '#ffe898', '#ffffff'); incense('queen_jar', 'Jarro da Rainha', "Queen's Jar", '#8a4aa0', '#280a38', 'flame', '#ff9af0', '#ffe0ff')
i = Icon(); i.poly([(11, 7), (21, 7), (26, 25), (6, 25)], [(0, '#fff0a8'), (.6, '#d8a038'), (1, '#8a5a1a')]); i.oval(13, 23, 19, 30, [(0, '#c8862a'), (1, '#5a2a0a')]); i.rect(13.5, 2, 18.5, 8, [(0, '#d83a3a'), (1, '#7a1218')], 2); i.motif('coin', 16, 17, 4, '#7a4a12', '#fff4b8'); m.item('trial_bell', 'Sino da Provação', 'Trial Bell', i.out('#3a1e08'))
N = dict(celestial_dragon=('Dragão Celestial', 'Celestial Dragon'), kodoku_queen=('Rainha Kodoku', 'Kodoku Queen'), trial_lion=('Leão da Provação', 'Trial Lion'), kodoku_larva=('Larva de Kodoku', 'Kodoku Larva'), cursed_rat=('Rato Amaldiçoado', 'Cursed Rat'), onryo=('Onryō', 'Onryō'), spirit_butterfly=('Borboleta Espiritual', 'Spirit Butterfly'))
for k, (a, b) in N.items(): m.tr('entity.akujo_bestiary.' + k, a, b); m.tr(f'item.akujo_bestiary.{k}_spawn_egg', 'Convocar: ' + a, 'Spawn: ' + b); m.asset(f'models/item/{k}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})
for l in '''itemGroup.akujo_bestiary|Akujo: Bestiário|Akujo: Bestiary
tooltip.akujo.celestial_blade|25% de chance de invocar um raio no alvo|25% chance to call lightning on the target
tooltip.akujo.lion_dagger|Golpes concedem velocidade|Hits grant speed
tooltip.akujo.venom_hairpin|Golpes aplicam Kodoku|Hits inflict Kodoku
tooltip.akujo.summon|Use no chão para invocar: %s|Use on the ground to summon: %s'''.splitlines(): m.tr(*l.split('|'))
def drop(n, lo, hi, ch=None, loot=False):
    e = {'type': 'minecraft:item', 'name': n, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}] + ([{'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}] if loot else [])}
    return {'rolls': 1, 'entries': [e], **({'conditions': [{'condition': 'minecraft:random_chance', 'chance': ch}]} if ch else {})}
B, K = 'akujo_bestiary:', 'akujo_core:'
for k, p in {'celestial_dragon': [drop(B + 'dragon_scale', 5, 9), drop(B + 'celestial_blade', 1, 1, .35), drop(K + 'imperial_coin', 30, 60), drop(K + 'qi_crystal', 8, 16)],
 'kodoku_queen': [drop(B + 'queen_chitin', 4, 7), drop(B + 'venom_hairpin', 1, 1, .35), drop(K + 'essence_curse', 6, 12), drop(K + 'imperial_coin', 20, 40)], 'trial_lion': [drop(B + 'lion_fang', 2, 4), drop(B + 'lion_dagger', 1, 1, .35), drop('minecraft:leather', 3, 6), drop(K + 'imperial_coin', 12, 25)],
 'kodoku_larva': [drop(K + 'essence_curse', 0, 1, None, True), drop('minecraft:string', 0, 1)], 'cursed_rat': [drop(K + 'essence_curse', 0, 1, .4, True), drop('minecraft:leather', 0, 1, .3)], 'onryo': [drop(K + 'essence_curse', 1, 2, None, True), drop(K + 'talisman_paper', 0, 2), drop(K + 'imperial_coin', 1, 3, .5)]}.items(): m.data('loot_table/entities/' + k, {'type': 'minecraft:entity', 'pools': p})
m.shaped('celestial_blade', [' SS', 'SDS', 'ES '], {'D': 'diamond_sword', 'S': B + 'dragon_scale', 'E': K + 'essence_gen'}, 'celestial_blade', cat='equipment'); m.shaped('lion_dagger', [' F', 'S '], {'F': B + 'lion_fang', 'S': 'stick'}, 'lion_dagger', cat='equipment') if False else m.shaped('lion_dagger', ['F', 'F', 'S'], {'F': B + 'lion_fang', 'S': 'stick'}, 'lion_dagger', cat='equipment')
m.shaped('venom_hairpin', ['Q', 'G', 'G'], {'Q': B + 'queen_chitin', 'G': 'gold_ingot'}, 'venom_hairpin', cat='equipment')
m.shaped('dragon_incense', ['GRG', 'NCN', ' N '], {'G': K + 'essence_gen', 'R': 'lightning_rod', 'C': 'diamond', 'N': 'gold_ingot'}, 'dragon_incense'); m.shapeless('queen_jar', [K + 'kodoku_jar', K + 'essence_curse', K + 'essence_curse', K + 'essence_curse', 'fermented_spider_eye'], 'queen_jar'); m.shapeless('trial_bell', ['bell', 'beef', 'beef', 'red_dye'], 'trial_bell')
m.tag('item', 'swords', [B + x for x in ('celestial_blade', 'lion_dagger', 'venom_hairpin')])
m.done(('#2a88b8', '#2a1a6a', 'dragon', '#ffe898', '#ffffff'))
