"""Itens, saques, textos e barras dos chefes. Os modelos vêm de gen_rigs.py."""
import glob, math, os, sys
from pack import *
import gen_rigs
m = Mod('bestiary'); s = SS
for f in glob.glob(m.path('assets/akujo_bestiary/textures/entity/*.mcmeta')) + glob.glob(m.path('assets/akujo_bestiary/textures/entity/*_body.png')): os.remove(f)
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
N = dict(celestial_dragon=('Dragão Celestial', 'Celestial Dragon'), kodoku_queen=('Rainha Kodoku', 'Kodoku Queen'), trial_lion=('Leão da Provação', 'Trial Lion'), kodoku_larva=('Larva de Kodoku', 'Kodoku Larva'), cursed_rat=('Rato Amaldiçoado', 'Cursed Rat'), onryo=('Onryō', 'Onryō'), yuki_onna=('Yuki-onna', 'Yuki-onna'), kyuubi=('Kyūbi no Kitsune', 'Kyūbi no Kitsune'), shuten=('Shuten-dōji', 'Shuten-dōji'), tengu=('Dai-Tengu', 'Dai-Tengu'), jorogumo=('Jorōgumo', 'Jorōgumo'), oni=('Oni', 'Oni'), karakasa=('Karakasa', 'Karakasa'), kappa=('Kappa', 'Kappa'), spirit_butterfly=('Borboleta Espiritual', 'Spirit Butterfly'))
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
m.shapeless('dragon_incense', [B + 'seal_' + c for c in ('kou', 'shu', 'kin', 'ran', 'gen')] + ['diamond', K + 'qi_crystal'], 'dragon_incense'); m.shapeless('queen_jar', [K + 'kodoku_jar', K + 'essence_curse', K + 'essence_curse', K + 'essence_curse', 'fermented_spider_eye'], 'queen_jar'); m.shapeless('trial_bell', ['bell', 'beef', 'beef', 'red_dye'], 'trial_bell')
m.tag('item', 'swords', [B + x for x in ('celestial_blade', 'lion_dagger', 'venom_hairpin')])

# ---------- Oferendas e selos
i = Icon(); i.poly([(4, 20), (28, 20), (25, 28), (7, 28)], [(0, '#c8302a'), (1, '#6a1218')]); [i.poly([(x, 20), (x + 5, 8), (x + 10, 20)], [(0, '#f8d890'), (.6, '#d89a40'), (1, '#a8641e')]) for x in (5, 11, 17)]; [i.line([(x + 3, 17), (x + 7, 17)], '#fff0c0', 1) for x in (5, 11, 17)]; m.item('fox_offering', 'Oferenda de Inari', "Inari's Offering", i.out('#3a1410'))
i = Icon(); i.oval(5, 13, 27, 30, [(0, '#f8f0e0'), (.6, '#d8c8a8'), (1, '#8a7458')]); i.rect(12, 5, 20, 14, [(0, '#e8dcc4'), (1, '#a89070')], 2); i.line([(11, 12), (21, 12)], '#b8302a', 2.4); i.rect(11, 17, 21, 26, [(0, '#c8302a'), (1, '#8a1a1a')], 1); i.motif('flame', 16, 21.5, 3.4, '#ffd070', '#fff4c0'); m.item('sake_offering', 'Saquê do Rei Oni', "Oni King's Sake", i.out('#3a2a1a'))
i = Icon(); i.rect(6, 7, 26, 26, [(0, '#f8e0a0'), (.5, '#e0b050'), (1, '#b0702a')], 4); [i.line([(6, y), (26, y + 3)], '#fff4d0', .9) for y in range(8, 25, 3)]; i.rect(3, 5, 29, 9, [(0, '#8a5a30'), (1, '#4a2a14')], 2); i.rect(3, 24, 29, 28, [(0, '#8a5a30'), (1, '#4a2a14')], 2); i.motif('butterfly', 16, 16, 4.6, '#a8203a', '#ff90a0'); m.item('silk_offering', 'Seda Encarnada', 'Crimson Silk', i.out('#2e1408'))
i = Icon(); [i.poly([(16, 29), (16 + dx - 4, 10 + abs(dx) * .4), (16 + dx, 3 + abs(dx) * .5), (16 + dx + 4, 10 + abs(dx) * .4)], [(0, a_), (1, b_)]) for dx, a_, b_ in ((-9, '#ffffff', '#6a6a8a'), (9, '#ffffff', '#6a6a8a'), (0, '#8a5ad8', '#2a1a5a'))]; [i.line([(16, 28), (16 + dx, 6 + abs(dx) * .5)], '#1e1e34', .8) for dx in (-9, 0, 9)]; i.rect(12, 24, 20, 28, [(0, '#f0c850'), (1, '#a8741e')], 1.4); m.item('feather_offering', 'Leque de Penas', 'Feather Fan Offering', i.out('#14142a'))
i = Icon(); i.motif('peony', 16, 15, 12, '#c8f0ff', '#ffffff'); [i.line([(16, 15), (16 + math.cos(t) * 13, 15 + math.sin(t) * 13)], '#7ac0f0', 1.1) for t in [q * math.pi / 3 for q in range(6)]]; i.line([(16, 24), (16, 31)], '#5a9ad0', 2); m.item('ice_offering', 'Flor que Não Derrete', 'Unmelting Flower', i.out('#1e3a6a'))
SL = {'kou': ('#ffe08a', '#c8861e', 'peony', 'Kou'), 'shu': ('#ff9a5a', '#a81a1a', 'flame', 'Shu'), 'kin': ('#ffffff', '#c8a860', 'flower', 'Kin'), 'ran': ('#a8d0ff', '#3a4ab0', 'bamboo', 'Ran'), 'gen': ('#c8dcf4', '#2e3e60', 'wave', 'Gen')}
for c, (a_, b_, k, nm) in SL.items():
    i = Icon(); i.poly([(16, 1), (27, 6), (31, 16), (27, 26), (16, 31), (5, 26), (1, 16), (5, 6)], [(0, '#fff0b0'), (.5, '#d8a838'), (1, '#8a5a18')]); i.oval(5, 5, 27, 27, [(0, a_), (1, b_)]); i.motif(k, 16, 16, 7.4, '#fff8e0', a_); m.item('seal_' + c, f'Selo de {nm}', f'Seal of {nm}', i.out('#2a1a0a'))
m.tr('tooltip.akujo.seal', 'Um dos cinco selos que despertam o Dragão Celestial', 'One of the five seals that awaken the Celestial Dragon')
O = {'kyuubi': ('fox_offering', 'kou', [drop('minecraft:gold_ingot', 6, 12), drop(K + 'essence_shu', 6, 12)]), 'shuten': ('sake_offering', 'shu', [drop('minecraft:netherite_scrap', 1, 3), drop('minecraft:blaze_rod', 6, 12)]), 'jorogumo': ('silk_offering', 'kin', [drop('minecraft:string', 16, 32), drop(K + 'essence_kin', 6, 12)]), 'tengu': ('feather_offering', 'ran', [drop('minecraft:phantom_membrane', 3, 6), drop(K + 'essence_ran', 6, 12)]), 'yuki_onna': ('ice_offering', 'gen', [drop('minecraft:blue_ice', 8, 16), drop(K + 'essence_gen', 6, 12)])}
for k, (of, c, ex) in O.items(): m.data('loot_table/entities/' + k, {'type': 'minecraft:entity', 'pools': [drop(B + 'seal_' + c, 1, 1), drop(K + 'qi_crystal', 6, 12), drop(K + 'imperial_coin', 30, 60), drop('akujo_core:scroll_purification', 1, 1, .25)] + ex})
m.data('loot_table/entities/oni', {'type': 'minecraft:entity', 'pools': [drop('minecraft:iron_ingot', 0, 2, None, True), drop(K + 'essence_shu', 0, 2), drop(K + 'imperial_coin', 1, 4, .6)]}); m.data('loot_table/entities/karakasa', {'type': 'minecraft:entity', 'pools': [drop('minecraft:paper', 0, 2, None, True), drop('minecraft:stick', 0, 2), drop(K + 'essence_curse', 0, 1, .4)]}); m.data('loot_table/entities/kappa', {'type': 'minecraft:entity', 'pools': [drop('minecraft:slime_ball', 0, 2, None, True), drop('minecraft:turtle_scute', 1, 1, .15), drop(K + 'essence_ran', 0, 1, .5)]})
m.shapeless('fox_offering', ['akujo_harvest:rice', 'akujo_harvest:rice', 'golden_carrot', K + 'essence_kou', K + 'essence_kou'], 'fox_offering'); m.shapeless('sake_offering', ['akujo_harvest:rice', 'akujo_harvest:rice', 'magma_cream', K + 'essence_shu', K + 'essence_shu', 'glass_bottle'], 'sake_offering'); m.shapeless('silk_offering', ['string', 'string', 'string', 'spider_eye', K + 'essence_kin', K + 'essence_kin'], 'silk_offering'); m.shapeless('feather_offering', ['feather', 'feather', 'feather', 'phantom_membrane', K + 'essence_ran', K + 'essence_ran'], 'feather_offering'); m.shapeless('ice_offering', ['blue_ice', 'blue_orchid', K + 'essence_gen', K + 'essence_gen'], 'ice_offering')
for l in '''celestial_dragon|Guardião da passagem entre os mundos|Guardian of the passage between worlds
kodoku_queen|A última a sair do pote|The last one out of the jar
trial_lion|O juiz da arena de Shu|Judge of the Shu arena
yuki_onna|A Dama da Neve de Gen|The Snow Lady of Gen
kyuubi|A Raposa de Nove Caudas de Kou|The Nine-Tailed Fox of Kou
shuten|O Rei dos Oni de Shu|The Oni King of Shu
tengu|O Senhor dos Ventos de Ran|The Lord of Winds of Ran
jorogumo|A Tecelã Carmesim de Kin|The Crimson Weaver of Kin'''.splitlines(): k, a_, b_ = l.split('|'); m.tr('boss.akujo.' + k, a_, b_)
m.tag('entity_type', 'can_breathe_under_water', [B + 'kappa'])
m.data('tags/entity_type/guardians', {'values': [B + x for x in O]})
# ---------- Molduras das barras, 256x40; o vão útil vai de (28, 19) a (228, 26)
FR = {'celestial_dragon': ('#1a4a7a', '#f0c850', '#a8f4ff', 'scale'), 'kodoku_queen': ('#3a1248', '#a04ac0', '#ff90d0', 'spike'), 'trial_lion': ('#5a2412', '#e0a040', '#fff0c0', 'curl'), 'yuki_onna': ('#3a6ab0', '#c8e8ff', '#ffffff', 'ice'), 'kyuubi': ('#8a1e18', '#fff0dc', '#ffb040', 'fire'), 'shuten': ('#2a0a0a', '#b83020', '#ffd070', 'horn'), 'tengu': ('#1e1e3e', '#8a5ad8', '#ffe090', 'wing'), 'jorogumo': ('#2a1230', '#e0b030', '#ff5a7a', 'web')}
def frame(k):
    d1, d2, d3, kind = FR[k]; im = Image.new('RGBA', (256, 40), (0, 0, 0, 0)); d = ImageDraw.Draw(im); c1, c2, c3 = (tuple(rgb(x)) + (255,) for x in (d1, d2, d3)); bk = tuple(dark(d1, .55)) + (255,)
    for a, c in ((4, bk), (3, c2), (2, c1), (1, bk)): d.rectangle([28 - a, 19 - a, 227 + a, 25 + a], outline=c)
    d.rectangle([64, 3, 191, 15], fill=tuple(dark(d1, .25)) + (235,), outline=c2); d.rectangle([62, 5, 193, 13], outline=bk); d.line([66, 5, 189, 5], fill=tuple(light(d1, .2)) + (255,))
    for sx in (0, 1):
        X = lambda x: 255 - x if sx else x
        def R(x0, y0, x1, y1, c): d.rectangle([min(X(x0), X(x1)), y0, max(X(x0), X(x1)), y1], fill=c)
        def T(pts, c): d.polygon([(X(x), y) for x, y in pts], fill=c)
        d.ellipse([min(X(4), X(28)), 10, max(X(4), X(28)), 34], fill=bk); d.ellipse([min(X(5), X(27)), 11, max(X(5), X(27)), 33], fill=c2); d.ellipse([min(X(7), X(25)), 13, max(X(7), X(25)), 31], fill=c1); d.ellipse([min(X(12), X(20)), 18, max(X(12), X(20)), 26], fill=c3); d.ellipse([min(X(14), X(17)), 20, max(X(14), X(17)), 23], fill=(255, 255, 255, 255))
        if kind == 'scale': [T([(30 + i * 9, 16), (34 + i * 9, 9 - i % 2 * 2), (38 + i * 9, 16)], c3 if i % 2 else c2) for i in range(4)]; T([(10, 12), (4, 2), (14, 8)], c2); T([(18, 11), (16, 0), (22, 9)], c2); [d.line([X(28), 32 + q, X(56), 36 - q], fill=c3) for q in (0, 1)]
        elif kind == 'spike': [T([(30 + i * 7, 28), (33 + i * 7, 36 - i), (36 + i * 7, 28)], c2) for i in range(9)]; T([(6, 14), (0, 4), (12, 11)], c3); T([(22, 12), (26, 2), (26, 13)], c3)
        elif kind == 'curl': [(d.ellipse([min(X(a), X(a + 9)), b, max(X(a), X(a + 9)), b + 9], fill=c1, outline=c2), d.ellipse([min(X(a + 3), X(a + 6)), b + 3, max(X(a + 3), X(a + 6)), b + 6], fill=c3)) for a, b in ((0, 5), (8, 1), (17, 3), (0, 27), (9, 30), (19, 29))]
        elif kind == 'ice': [T([(a, 14), (a + 2, h_), (a + 5, 14)], c3 if i % 2 else c2) for i, (a, h_) in enumerate(((2, 4), (8, 0), (14, 3), (20, 6), (32, 9), (40, 11), (48, 12)))]; [T([(30 + i * 8, 29), (32 + i * 8, 38 - i % 3 * 3), (35 + i * 8, 29)], c2) for i in range(10)]
        elif kind == 'fire': [T([(4 + i * 5, 14), (2 + i * 7, 1 + abs(i - 2) * 2), (10 + i * 5, 13)], ('#ff7a2a', '#ffb040', '#fff0dc')[i % 3]) for i in range(5)]; T([(30, 16), (36, 8), (46, 12), (58, 15)], c3); T([(30, 28), (36, 36), (46, 33), (58, 29)], c3)
        elif kind == 'horn': T([(6, 14), (0, 0), (5, 2), (13, 11)], c3); T([(20, 11), (30, 0), (30, 6), (26, 15)], c3); [d.line([X(32 + i * 6), 29, X(35 + i * 6), 34], fill=c2, width=2) for i in range(7)]; R(30, 13, 58, 14, c2)
        elif kind == 'wing': [T([(8 + i * 3, 13), (i * 7 - 2, 1 + i), (14 + i * 4, 11)], c2 if i % 2 else c1) for i in range(5)]; [T([(28, 29), (32 + i * 9, 38 - i * 2), (36 + i * 8, 29)], c2 if i % 2 else tuple(light(d1, .15)) + (255,)) for i in range(4)]
        else: [d.line([X(16), 12, X(a), b], fill=c2) for a, b in ((0, 2), (10, 0), (24, 0), (40, 6), (56, 14))]; d.line([X(5), 5, X(12), 3, X(22), 4, X(34), 9], fill=c3); [d.line([X(16), 32, X(a), b], fill=c2) for a, b in ((0, 39), (12, 39), (28, 38), (48, 33))]
    m.tex('gui/boss_' + k, im)
for k in FR: frame(k)
if len(sys.argv) > 3:
    S_ = Image.new('RGBA', (512, len(FR) * 84), (70, 80, 90, 255)); [S_.alpha_composite(Image.open(m.path(f'assets/akujo_bestiary/textures/gui/boss_{k}.png')).resize((512, 80), 0), (0, i * 84)) for i, k in enumerate(FR)]; S_.save(sys.argv[3])
m.done(('#2a88b8', '#2a1a6a', 'dragon', '#ffe898', '#ffffff'))
