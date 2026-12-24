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
# Relíquias com silhuetas próprias: chifres duplos, uma presa recurva e ferrão de lótus.
def relic(name, pt, en, kind, tone):
    i = Icon(64,4)
    ink,low,mid,hi,glint=tone
    i.line([(5,58),(26,37)],ink,8)
    i.line([(5,58),(26,37)],low,5)
    for x in range(6,23,4):
        i.line([(x-2,61-x),(x+2,65-x)],'#ffd28b',2)
    if kind=='dragon':
        i.poly([(18,40),(31,23),(32,28),(45,10),(45,15),(61,2),(55,21),(51,18),(40,35),(39,31),(26,47)],[(0,glint),(.4,mid),(1,low)])
        i.line([(23,40),(42,25),(56,9)],hi,3)
        i.line([(27,37),(42,24),(56,8)],glint,1)
        for a in range(3):
            x=30+a*7
            i.poly([(x,61-x),(x+6,57-x),(x+4,63-x)],[(0,glint),(1,glint)])
        for f in (lambda x,y:(x,y), lambda x,y:(63-y,63-x)):
            i.poly([f(*p) for p in [(23,42),(13,32),(12,20),(17,27),(21,24),(19,33),(27,39)]],[(0,'#fff3ad'),(1,'#c25117')])
            i.line([f(14,25),f(17,34),f(22,38)],'#fff4b3',2)
        i.line([(6,56),(4,37),(10,26)],'#47fdf5',2)
        i.line([(7,56),(13,48),(9,36)],mid,2)
    elif kind=='fang':
        i.poly([(18,36),(30,18),(39,23),(52,21),(61,12),(57,28),(44,40),(27,47)],[(0,glint),(.5,hi),(1,low)])
        i.poly([(24,40),(36,28),(51,26),(40,35)],[(0,mid),(1,mid)])
        i.line([(28,45),(46,36),(58,23)],glint,2)
        i.poly([(9,30),(20,33),(21,22),(30,30),(36,42),(45,49),(32,49),(30,58),(20,45)],[(0,'#fff5a4'),(.48,'#ed8d26'),(1,'#80253b')])
        i.motif('flame',25,39,10,'#9a2520','#ffe749')
    else:
        i.line([(5,57),(55,8)],'#ffe49a',5)
        i.line([(5,57),(55,8)],glint,1)
        for j in range(6):
            a=j*math.pi/3
            b=math.cos(a); c=math.sin(a)
            i.poly([(42,21),(42+8*b-7*c,21+8*c+7*b),(42+19*b,21+19*c),(42+8*b+7*c,21+8*c-7*b)],[(0,glint),(.48,mid),(1,low)])
        i.motif('peony',42,21,11,low,hi)
        i.line([(45,31),(49,44),(43,51)],'#ecc45e',2)
        i.poly([(43,46),(48,53),(42,61),(39,54)],[(0,glint),(1,low)])
    x,y=(42,21) if kind=='lotus' else (23,40)
    i.oval(x-6,y-6,x+6,y+6,[(0,'#fffaaf'),(1,'#d77939')])
    i.poly([(x,y-6),(x+4,y),(x,y+5),(x-4,y)],[(0,glint),(.3,mid),(1,ink)])
    i.oval(2,54,10,62,[(0,glint),(.5,mid),(1,low)])
    m.item(name,pt,en,i.out(ink),'item/handheld')

relic('celestial_blade','Lâmina do Dragão Celestial','Celestial Dragon Blade','dragon',('#181738','#382c88','#2672dd','#44ffff','#f3ffff'))
relic('lion_dagger','Adaga da Presa','Fang Dagger','fang',('#341930','#a44427','#f07c26','#ffda78','#fffde4'))
relic('venom_hairpin','Grampo Envenenado','Venom Hairpin','lotus',('#20081e','#5c1266','#ed3b85','#ff9ab6','#fff6cb'))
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
m.data('tags/entity_type/guardians', {'values': [B + x for x in O]})
from gen_medallions import themes, atlas
for k, colors in themes.items():
    m.tex('gui/boss_' + k, atlas(k, colors))
if len(sys.argv) > 3:
    sheet = Image.new('RGBA', (576, len(themes)*88), '#201b2e')
    for i, (k, colors) in enumerate(themes.items()):
        sheet.alpha_composite(atlas(k,colors).crop((0,0,288,44)).resize((576,88),0), (0,i*88))
    sheet.save(sys.argv[3])
# Ordem dos golpes corresponde aos códigos de ação usados pelo servidor.
for boss, cues in {
    'yuki_onna': [('Estilhaços · saia da mira','Shards · sidestep'), ('Nevasca · afaste-se','Blizzard · back away'), ('Prisão de gelo · saia do círculo','Frost prison · leave the ring')],
    'shuten': [('Esmagamento · recue','Smash · retreat'), ('Investida · saia da faixa','Charge · sidestep'), ('Sopro de fogo · vá para o flanco','Fire breath · flank'), ('Chamado dos oni','Call of the oni')],
    'kyuubi': [('Fogo-fátuo · mova-se','Foxfire · keep moving'), ('Bote · desvie de lado','Pounce · sidestep'), ('Nove caudas · recue','Nine tails · retreat'), ('Miragem · procure a raposa','Mirage · find the fox')],
    'jorogumo': [('Fio de seda · saia da linha','Silk · sidestep'), ('Salto · saia do círculo','Leap · leave the ring'), ('Chuva de veneno · corra','Venom rain · run'), ('Ninhada','Brood')],
    'tengu': [('Rajada · flanqueie','Gust · flank'), ('Penas cortantes · desvie','Feathers · dodge'), ('Mergulho · saia do círculo','Dive · leave the ring'), ('Turbilhão · afaste-se','Whirlwind · move away')],
    'kodoku_queen': [('Veneno · desvie de lado','Venom · sidestep'), ('Eclosão · prepare-se','Hatching · get ready')],
    'trial_lion': [('Rugido · recue','Roar · retreat'), ('Salto · desvie de lado','Leap · sidestep')],
    'celestial_dragon': [('Mergulho · saia do círculo','Dive · leave the ring'), ('Sopro celeste · corra','Sky breath · run'), ('Raios · evite os círculos','Lightning · avoid the rings'), ('Cinco selos · entre as rajadas','Five seals · weave between bursts')]
}.items():
    for i, (pt, en) in enumerate(cues,1):
        m.tr(f'cue.akujo.{boss}.{i}',pt,en)
# ================================================ 0.8: chefes de clã, altares e domínios
CH = {'ibaraki': ('Ibaraki-dōji', 'Ibaraki-dōji', 'O Braço em Chamas de Shu', 'The Burning Arm of Shu', 'sake_offering', 'shu', [('Palma ardente · saia da frente', 'Burning palm · sidestep'), ('Salto · afaste-se e pule', 'Leap · back off, then jump'), ('Braço errante · ele volta', 'Stray arm · it comes back'), ('Três socos · o último demora', 'Three fists · the last one waits')]),
 'namazu': ('Namazu', 'Namazu', 'O Bagre que Sacode Kou', 'The Catfish that Shakes Kou', 'fox_offering', 'kou', [('Sob a terra · continue andando', 'Burrowed · keep moving'), ('Terremoto · pule os anéis', 'Earthquake · jump the rings'), ('Cauda · recue', 'Tail · retreat'), ('Chuva de rochas · evite os círculos', 'Falling rocks · avoid the rings')]),
 'musha': ('Musha Dourado', 'Golden Musha', 'A Armadura sem Dono de Kin', 'The Ownerless Armor of Kin', 'silk_offering', 'kin', [('Saque relâmpago · esquive de lado', 'Flash draw · sidestep'), ('Cinco cortes · conte o ritmo', 'Five cuts · count the rhythm'), ('Guarda · não ataque agora', 'Guard · do not strike now'), ('Espadas de ouro · saia da cruz', 'Golden swords · leave the cross')]),
 'jubokko': ('Jubokko', 'Jubokko', 'A Árvore Sedenta de Ran', 'The Thirsting Tree of Ran', 'feather_offering', 'ran', [('Raízes · fique entre elas', 'Roots · stand between them'), ('Sementes · evite os círculos', 'Seeds · avoid the rings'), ('Aperto · não pare', 'Grasp · do not stop'), ('Pólen · afaste-se', 'Pollen · move away'), ('Sob a terra · olhe para o chão', 'Rooted · watch the ground')]),
 'umibozu': ('Umibōzu', 'Umibōzu', 'A Sombra do Mar de Gen', 'The Sea Shadow of Gen', 'ice_offering', 'gen', [('Marés · esquive através', 'Tides · dodge through'), ('Colunas de água · continue andando', 'Water spouts · keep moving'), ('Redemoinho · fuja do centro', 'Maelstrom · flee the center'), ('Murros · o terceiro é maior', 'Fists · the third is bigger')])}
for k, (pt, en, a, b, of, c, cues) in CH.items():
    m.tr('entity.akujo_bestiary.' + k, pt, en); m.tr(f'item.akujo_bestiary.{k}_spawn_egg', 'Convocar: ' + pt, 'Spawn: ' + en); m.asset(f'models/item/{k}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'}); m.tr('boss.akujo.' + k, a, b)
    for i, (x, y) in enumerate(cues, 1): m.tr(f'cue.akujo.{k}.{i}', x, y)
    m.data('loot_table/entities/' + k, {'type': 'minecraft:entity', 'pools': [drop(B + of, 1, 1), drop(K + 'qi_crystal', 3, 6), drop(K + 'imperial_coin', 18, 36), drop(K + 'essence_' + c, 4, 8), drop('minecraft:diamond', 1, 2, .5)]})
m.data('tags/entity_type/champions', {'values': [B + x for x in CH]}); m.tag('entity_type', 'can_breathe_under_water', [B + 'kappa', B + 'umibozu', B + 'namazu']); m.tag('entity_type', 'fall_damage_immune', [B + x for x in list(CH) + list(O)])
for boss, k, pt, en in (('yuki_onna', 4, 'Jardim de gelo · fique nos vãos', 'Ice garden · stand in the gaps'), ('yuki_onna', 5, 'Lança de gelo · esquive através', 'Ice lance · dodge through'), ('yuki_onna', 6, 'Lua congelada · vá ao centro e saia', 'Frozen moon · to the center, then out'), ('shuten', 5, 'Pisões · pule os anéis', 'Stomps · jump the rings'), ('shuten', 6, 'Clava giratória · corra', 'Spinning club · run'), ('shuten', 7, 'Erupção · não pare', 'Eruption · do not stop'), ('kyuubi', 5, 'Três travessias · saia da faixa', 'Three rushes · leave the lane'), ('kyuubi', 6, 'Estrelas de raposa · não pare', 'Fox stars · do not stop'), ('tengu', 5, 'Luas de vento · esquive através', 'Wind moons · dodge through'), ('tengu', 6, 'Três cortes · saia da linha', 'Three cuts · leave the line'), ('jorogumo', 5, 'Teia cortante · fique entre os fios', 'Cutting web · stand between threads'), ('jorogumo', 6, 'Patas em leque · vá para o flanco', 'Fanned legs · flank'), ('trial_lion', 3, 'Patadas · vá para o flanco', 'Paw strikes · flank'), ('kodoku_queen', 3, 'Poças · não pare', 'Pools · do not stop'), ('kodoku_queen', 4, 'Bote em espiral · recue e pule', 'Coil · back off and jump'),
 ('celestial_dragon', 5, 'Maré · pule os anéis', 'Tide · jump the rings'), ('celestial_dragon', 6, 'Sob o espelho · olhe para baixo', 'Beneath the mirror · look down'), ('celestial_dragon', 7, 'Cansado · ataque agora!', 'Exhausted · strike now!'), ('celestial_dragon', 8, 'Cerco · fique entre os feixes', 'Coil · stand between the beams')): m.tr(f'cue.akujo.{boss}.{k}', pt, en)
m.tr('boss.akujo.celestial_dragon', 'O Fim do Caminho entre os Mundos', 'The End of the Path between Worlds')
DM = {'kyuubi': ('Colina dos Mil Portões', 'Hill of a Thousand Gates', 'Cada portão guarda um olhar', 'Behind every gate, a gaze'), 'shuten': ('Fornalha do Rei Oni', "The Oni King's Furnace", 'O saquê ferve, e ele ri', 'The sake boils, and he laughs'), 'jorogumo': ('Palácio de Seda', 'Palace of Silk', 'Não toque nos fios', 'Do not touch the threads'), 'tengu': ('Pico das Tempestades', 'Peak of Storms', 'Acima das nuvens só há vento', 'Above the clouds, only wind'), 'yuki_onna': ('Vale do Silêncio Branco', 'Vale of White Silence', 'Aqui até o som congela', 'Here even sound freezes'), 'celestial_dragon': ('Mar do Firmamento', 'Sea of the Firmament', 'Onde o céu se deita sobre a água', 'Where the sky lies upon the water')}
FG = {'kyuubi': (0x8A4A34, 6000, .22), 'shuten': (0x8C3618, 18000, .32), 'jorogumo': (0x5A2844, 18000, .3), 'tengu': (0xE0D4C0, 6000, .2), 'yuki_onna': (0x5A88B0, 18000, .34), 'celestial_dragon': (0xE8B498, 13000, .55)}
for k, (pt, en, a, b) in DM.items():
    m.tr('domain.akujo.' + k, pt, en); m.tr(f'domain.akujo.{k}.line', a, b); m.tr(f'biome.akujo_bestiary.{k}', pt, en); fog, tm, amb = FG[k]
    m.data('dimension_type/' + k, {'ultrawarm': False, 'natural': False, 'piglin_safe': False, 'respawn_anchor_works': False, 'bed_works': False, 'has_raids': False, 'has_skylight': True, 'has_ceiling': False, 'coordinate_scale': 1.0, 'ambient_light': amb, 'fixed_time': tm, 'logical_height': 192, 'effects': B + k, 'infiniburn': '#minecraft:infiniburn_overworld', 'min_y': 0, 'height': 192, 'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0})
    m.data('dimension/' + k, {'type': B + k, 'generator': {'type': 'minecraft:flat', 'settings': {'biome': B + k, 'lakes': False, 'features': False, 'layers': [{'height': 1, 'block': 'minecraft:air'}], 'structure_overrides': []}}})
    part = {'yuki_onna': ('minecraft:snowflake', .012), 'shuten': ('minecraft:ash', .03), 'kyuubi': ('minecraft:cherry_leaves', .002), 'jorogumo': ('minecraft:white_ash', .006), 'tengu': ('minecraft:white_ash', .004), 'celestial_dragon': ('minecraft:end_rod', .0006)}[k]
    m.data('worldgen/biome/' + k, {'has_precipitation': False, 'temperature': .8, 'downfall': .4, 'effects': {'fog_color': fog, 'sky_color': fog, 'water_color': 0x3A6AC0, 'water_fog_color': 0x0A1430, 'grass_color': {'kyuubi': 0xB08A3A, 'tengu': 0x6A9A5A}.get(k, 0x7A8A5A), 'particle': {'options': {'type': part[0]}, 'probability': part[1]}}, 'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})
for l in '''block.akujo_bestiary.altar|Altar do Véu|Altar of the Veil
block.akujo_bestiary.gate|Passagem de volta|Way back
block.akujo_bestiary.mirror|Espelho d'água|Water mirror
tooltip.akujo.offering|Use no chão ou num altar para abrir o domínio de %s|Use on the ground or an altar to open the domain of %s
msg.akujo.altar|O altar espera uma oferenda: %s|The altar awaits an offering: %s
msg.akujo.peaceful|No modo pacífico o guardião não aparece|On Peaceful, the guardian will not appear
msg.akujo.no_domain|Este mundo ainda não tem os domínios. Feche e abra o mundo de novo|This world does not have the domains yet. Close and reopen the world
msg.akujo.closing|A passagem se fecha em %s segundos|The way closes in %s seconds
domain.akujo.fell|VOCÊ CAIU|YOU FELL
domain.akujo.won|GUARDIÃO VENCIDO|GUARDIAN FELLED'''.splitlines(): m.tr(*l.split('|'))
# Altar, passagem e espelho
from pixel import *
import numpy as np
def px(n, f): im = Image.new('RGBA', (16, 16)); [im.putpixel((x, y), rgb(c) + (al,)) for x in range(16) for y in range(16) for c, al in [f(x, y)]]; m.tex('block/' + n, im)
def nz(x, y, s=0): return ((x * 73 + y * 151 + s * 37 + (x * y * 13)) % 17) / 17 - .5
px('altar_stone', lambda x, y: (light(mix('#4a4252', '#2e2836', y / 15), nz(x, y) * .16 + (.18 if y in (0, 8) else -.14 if y in (7, 15) else 0)), 255))
px('altar_gold', lambda x, y: (light('#d8a83e', nz(x, y) * .3 + (.25 if (x + y) % 6 == 0 else 0) - (.25 if y % 5 == 4 else 0)), 255))
px('altar_red', lambda x, y: (light('#9a2430', nz(x, y) * .2 + (.2 if y == 0 else 0)), 255))
def bowl(x, y):
    d = math.hypot(x - 7.5, y - 7.5); return ('#ffffff' if d < 2 else '#b8fff0' if d < 4 else '#5ad8d0' if d < 5.4 else '#2a7a8a', 255)
px('altar_flame', bowl); px('altar_ash', lambda x, y: (light('#3a3238', nz(x, y, 3) * .5), 255))
def wat(x, y): v = math.sin((x + y * .6) * .8) + math.sin((x * .5 - y) * .78); return ('#d8f0ff' if v > 1.55 else '#8ab8e8', 92 if v > 1.55 else 58)
px('mirror', wat)
px('gate', lambda x, y: ('#fffbe0' if abs(x - 7.5) < 2 else '#ffe08a' if abs(x - 7.5) < 5 else '#f0b040', 255))
def el(a, b, t, **k): return {'from': a, 'to': b, 'faces': {f: {'texture': k.get(f, t)} for f in ('up', 'down', 'north', 'south', 'east', 'west')}}
def altar(lit): return {'ambientocclusion': False, 'textures': {'particle': '#s', 's': B + 'block/altar_stone', 'g': B + 'block/altar_gold', 'r': B + 'block/altar_red', 'f': B + ('block/altar_flame' if lit else 'block/altar_ash')}, 'elements': [el([1, 0, 1], [15, 3, 15], '#s'), el([2, 3, 2], [14, 4, 14], '#g'), el([4, 4, 4], [12, 10, 12], '#r'), el([3.5, 6, 3.5], [12.5, 7, 12.5], '#g'), el([2, 10, 2], [14, 12, 14], '#s'), el([1, 12, 1], [15, 14, 15], '#g'), el([3, 13.5, 3], [13, 14.5, 13], '#f')] + [el([x, 14, z], [x + 2, 16, z + 2], '#g') for x in (1, 13) for z in (1, 13)]}
m.asset('models/block/altar', altar(False)); m.asset('models/block/altar_lit', altar(True)); m.asset('models/item/altar', {'parent': B + 'block/altar_lit', 'display': {'gui': {'rotation': [30, 225, 0], 'scale': [.62, .62, .62]}, 'ground': {'scale': [.3, .3, .3], 'translation': [0, 3, 0]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [.375, .375, .375]}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [.4, .4, .4]}}})
m.asset('blockstates/altar', {'variants': {'lit=false': {'model': B + 'block/altar'}, 'lit=true': {'model': B + 'block/altar_lit'}}})
m.asset('models/block/mirror', {'ambientocclusion': False, 'textures': {'particle': B + 'block/mirror', 't': B + 'block/mirror'}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False, 'faces': {'up': {'texture': '#t', 'cullface': 'up'}}}]}); m.asset('blockstates/mirror', {'variants': {'': [{'model': B + 'block/mirror', 'y': r_} for r_ in (0, 90, 180, 270)]}})
m.asset('models/block/gate', {'ambientocclusion': False, 'textures': {'particle': B + 'block/gate', 't': B + 'block/gate', 'g': B + 'block/altar_gold'}, 'elements': [el([3, 0, 3], [13, 1, 13], '#g'), el([6, 1, 6], [10, 14, 10], '#t'), el([5, 14, 5], [11, 15, 11], '#g')]}); m.asset('blockstates/gate', {'variants': {'': {'model': B + 'block/gate'}}})
m.loot_self('altar'); m.tag('block', 'mineable/pickaxe', [B + 'altar']); m.shaped('altar', ['GQG', 'RSR', 'SSS'], {'G': 'gold_ingot', 'Q': K + 'qi_crystal', 'R': 'red_terracotta', 'S': 'polished_blackstone'}, 'altar')
# Nuvens (quatro, empilhadas) e lua do céu dos domínios
def cloud(seed):
    from scipy.ndimage import gaussian_filter
    g = np.random.default_rng(seed); W, H = 256, 128; Y, X = np.mgrid[0:H, 0:W]; hgt = np.zeros((H, W))
    towers = [(128 + g.normal() * 46, 30 + g.random() * 34) for _ in range(5)]
    for i in range(170):
        tx, ty = towers[i % 5]; k = g.random(); cx = tx + g.normal() * (10 + 34 * k); cy = ty + k * (100 - ty) + abs(cx - 128) * .12; R = 5 + g.random() * 9 + k * 8
        d = 1 - ((X - cx) ** 2 + ((Y - cy) * 1.1) ** 2) / R ** 2; hgt = np.maximum(hgt, np.where(d > 0, np.sqrt(np.maximum(d, 0)) * R + 6 * (1 - k), 0))
    solid = hgt > 0; h2_ = gaussian_filter(hgt, 1.3); gy, gx = np.gradient(h2_); L = .66 + gy * .24 + gx * .11 + (62 - Y) * .0052
    q = np.clip(np.round((L + ((X + Y) % 2) * .03) * 9) / 9, .22, 1); base = 100 + 5 * np.sin(X * .09 + seed) + 3 * np.sin(X * .23 + seed); al = np.where(solid, 255 * np.clip((base + 8 - Y) / 18, 0, 1), 0) * np.clip(np.minimum(X, W - 1 - X) / 14, 0, 1); al = np.round(al / 32) * 32
    v = (q * 255).astype('uint8'); return Image.merge('RGBA', [Image.fromarray(v)] * 3 + [Image.fromarray(np.clip(al, 0, 255).astype('uint8'))])
sheet_ = Image.new('RGBA', (256, 512)); [sheet_.paste(cloud(11 + i * 5), (0, 128 * i)) for i in range(4)]; m.tex('environment/clouds', sheet_)
def moon():
    N = 96; im = Image.new('RGBA', (N, N)); g = np.random.default_rng(4); cr = [(g.uniform(20, 76), g.uniform(20, 76), g.uniform(3, 9)) for _ in range(13)]
    for x in range(N):
        for y in range(N):
            d = math.hypot(x - 47.5, y - 47.5)
            if d < 34: v = 1 - .1 * (d / 34) ** 3 - sum(.09 for a, b, r_ in cr if math.hypot(x - a, y - b) < r_) + (.05 if (x + y) % 2 else 0); im.putpixel((x, y), tuple(int(255 * min(1, max(.6, round(v * 12) / 12))) for _ in range(3)) + (255,))
            elif d < 47: im.putpixel((x, y), (255, 255, 255, int(120 * (1 - (d - 34) / 13) ** 2)))
    return im
m.tex('environment/moon', moon())
m.done(('#2a88b8', '#2a1a6a', 'dragon', '#ffe898', '#ffffff'))
