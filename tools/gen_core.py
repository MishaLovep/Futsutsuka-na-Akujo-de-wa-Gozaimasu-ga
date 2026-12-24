from pack import *
m = Mod('core')
CL = {'kou': ('#ffd35a', '#a8661a', 'Kou', 'Terra', 'Earth'), 'shu': ('#ff6a4a', '#8a1220', 'Shu', 'Fogo', 'Fire'), 'kin': ('#fff6da', '#b8923c', 'Kin', 'Metal', 'Metal'),
      'ran': ('#7fb0ff', '#24408e', 'Ran', 'Madeira', 'Wood'), 'gen': ('#8a96b4', '#1a1e30', 'Gen', 'Água', 'Water')}
DESC = {'kou': ('Firmes e protetores, guardam o centro do reino. Absorção e defesa.', 'Steady guardians of the central lands. Shields and defence.'),
        'shu': ('Intensos como a chama do sul. Dano e fogo.', 'Fierce as the southern flame. Fire and damage.'),
        'kin': ('Apreciam a beleza e o brilho do oeste. Lâminas e reforços.', 'Lovers of beauty from the west. Blades and boosts.'),
        'ran': ('Estudiosos dos bosques do leste. Cura e plantas.', 'Scholars of the eastern woods. Healing and plants.'),
        'gen': ('Calmos e profundos como as águas do norte. Mobilidade e gelo.', 'Calm and deep as northern waters. Mobility and ice.')}
for k, (a, b, n, pt, en) in CL.items():
    m.tr('clan.akujo.' + k, 'Clã ' + n, n + ' Clan'); m.tr('element.akujo.' + k, pt, en); m.tr(f'clan.akujo.{k}.desc', *DESC[k])
MOT = {'kou': 'coin', 'shu': 'flame', 'kin': 'peony', 'ran': 'bamboo', 'gen': 'wave'}
def orb(a, b, kind, c1, c2):
    i = Icon(); i.oval(5, 5, 27, 27, [(0, light(a, .5)), (.45, a), (1, b)]); i.motif(kind, 16, 17, 6.5, c1, c2); i.oval(9, 7, 15, 11, [(0, '#ffffff'), (1, light(a, .6))]); return i.out(dark(b, .6))
for k, (a, b, n, pt, en) in CL.items(): m.item('essence_' + k, 'Essência de ' + pt, en + ' Essence', orb(a, b, MOT[k], light(a, .75), dark(b, .1)))
m.item('essence_curse', 'Essência Amaldiçoada', 'Cursed Essence', orb('#9a4ab8', '#260a34', 'flame', '#e08aff', '#3a0e4a'))
i = Icon(); i.poly([(16, 2), (22, 10), (20, 28), (16, 30), (12, 28), (10, 10)], [(0, '#f0fbff'), (.5, '#7fd4f0'), (1, '#3a78c8')]); i.poly([(16, 2), (16, 30), (12, 28), (10, 10)], [(0, '#ffffff'), (1, '#5aa8e0')])
i.poly([(24, 12), (28, 17), (26, 28), (21, 28), (22, 16)], [(0, '#d8f4ff'), (1, '#4a88d0')]); i.poly([(8, 16), (10, 20), (11, 28), (6, 28), (4, 20)], [(0, '#c8ecff'), (1, '#3a70c0')]); m.item('qi_crystal', 'Cristal de Qi', 'Qi Crystal', i.out('#12264a'))
i = Icon(); i.oval(4, 4, 28, 28, [(0, '#ffe998'), (.5, '#d8a438'), (1, '#8a5a18')]); i.oval(6.5, 6.5, 25.5, 25.5, [(0, '#c08a28'), (1, '#f0c860')]); i.rect(12, 12, 20, 20, [(0, '#5a3810'), (1, '#8a5a18')]); i.rect(13.5, 13.5, 18.5, 18.5, [(0, '#1e1018'), (1, '#2e1a14')])
for x, y in ((16, 9), (16, 23), (9, 16), (23, 16)): i.line([(x - 1.5, y), (x + 1.5, y)], '#fff2b8', 1.2)
m.item('imperial_coin', 'Moeda Imperial', 'Imperial Coin', i.out('#3a220a'))
def talis(a, b, ink, kind=None):
    i = Icon(); i.poly([(10, 2), (23, 4), (22, 30), (9, 28)], [(0, a), (1, b)])
    i.line([(12, 6), (21, 7.2)], ink, 1.2); i.line([(11.2, 25), (20.4, 26.3)], ink, 1.2)
    if kind: i.motif(kind, 16, 13.5, 4.4, ink, light(ink, .35))
    i.line([(13, 19), (19, 19.6)], ink, 1); i.line([(16, 18), (15.6, 24)], ink, 1); i.line([(13, 22), (18.6, 22.4)], ink, 1); return i.out('#3a2414')
m.item('talisman_paper', 'Papel de Talismã', 'Talisman Paper', talis('#fff6d8', '#e6cc92', '#c8a868'))
m.item('purifying_talisman', 'Talismã Purificador', 'Purifying Talisman', talis('#fffbea', '#f0dca4', '#c09020', 'flower'))
m.item('flame_talisman', 'Talismã da Fênix', 'Phoenix Talisman', talis('#ffe6b0', '#f0b070', '#b81c1c', 'flame'))
m.item('frost_talisman', 'Talismã do Espelho de Gelo', 'Ice Mirror Talisman', talis('#eef8ff', '#a8cbe8', '#24508e', 'wave'))
m.item('healing_talisman', 'Talismã da Primavera', 'Spring Talisman', talis('#f2ffe2', '#b4d890', '#2e7a3a', 'bamboo'))
i = Icon(); i.poly([(5, 8), (27, 6), (28, 24), (6, 27)], [(0, '#fff8e4'), (1, '#e8cfa0')]); i.poly([(5, 8), (27, 6), (17, 18)], [(0, '#f8e4b8'), (1, '#d8b478')]); i.oval(12.5, 13.5, 20.5, 21.5, [(0, '#f05a48'), (1, '#8a1018')]); i.motif('butterfly', 16.5, 17.5, 2.8, '#ffe9a0', '#f0c050'); m.item('court_invitation', 'Convite da Corte das Donzelas', 'Maiden Court Invitation', i.out('#4a2814'))
i = Icon(); i.oval(6, 10, 26, 30, [(0, '#7a4a8a'), (.5, '#4a2458'), (1, '#1e0a28')]); i.rect(10, 5, 22, 12, [(0, '#8a5a9a'), (1, '#3a1a48')], 2); i.rect(8.5, 3, 23.5, 7, [(0, '#c8a060'), (1, '#6a4420')], 1.5); i.rect(13, 12, 19, 26, [(0, '#fff0c8'), (1, '#dcb878')]); i.line([(14.5, 15), (17.5, 15)], '#a01818', 1); i.line([(16, 14), (16, 24)], '#a01818', 1); i.line([(14.2, 20), (17.8, 21.5)], '#a01818', 1); m.item('kodoku_jar', 'Jarro de Kodoku', 'Kodoku Jar', i.out('#12041a'))
i = Icon(); i.oval(4, 12, 28, 20, [(0, '#e8fff0'), (1, '#8ac8a8')]); i.poly([(4, 16), (28, 16), (23, 27), (9, 27)], [(0, '#f4fffa'), (1, '#7ab89c')]); i.oval(6.5, 13, 25.5, 19, [(0, '#d8a850'), (1, '#a86a24')]); i.motif('flower', 13, 16, 2.4, '#fff2b0', '#f0a030'); i.motif('cloud', 16, 22.5, 3, '#4a9a78', '#4a9a78')
for x in (11, 16, 21): i.line([(x, 10), (x + 1.4, 7.5), (x - .6, 5), (x + .8, 2.5)], '#ffffff', 1)
m.item('medicinal_tea', 'Chá Medicinal de Crisântemo', 'Medicinal Chrysanthemum Tea', i.out('#24483a'))
i = Icon(); i.oval(7, 12, 25, 30, [(0, '#a8f0ff'), (.5, '#3aa8e0'), (1, '#1a4a9a')]); i.rect(12.5, 6, 19.5, 15, [(0, '#e8f8ff'), (1, '#7ac8f0')], 1); i.rect(11.5, 2.5, 20.5, 7, [(0, '#e8b04a'), (1, '#8a5a1a')], 1.5); i.oval(10, 15, 15, 20, [(0, '#ffffff'), (1, '#b8f0ff')]); i.line([(11, 13), (21, 13)], '#d83a3a', 1.6); m.item('qi_elixir', 'Elixir de Qi', 'Qi Elixir', i.out('#0e2248'))
SP = {
 'crimson_flame': ('shu', 'Chama Rubra', 'Crimson Flame', 'Lança uma chama que incendeia o alvo.', 'Hurls a flame that sets its target alight.'),
 'phoenix_burst': ('shu', 'Explosão da Fênix', 'Phoenix Burst', 'Fogo em espiral atinge todos os inimigos ao redor.', 'Spiralling fire strikes every foe around you.'),
 'messenger_flame': ('shu', 'Chama Mensageira', 'Messenger Flame', 'O fogo sussurra onde estão os seres vivos próximos.', 'The fire whispers where nearby living beings are.'),
 'earth_guard': ('kou', 'Guarda da Terra', 'Earth Guard', 'Concede absorção e resistência.', 'Grants absorption and resistance.'),
 'seismic_pulse': ('kou', 'Pulso Sísmico', 'Seismic Pulse', 'Ergue e fere os inimigos próximos.', 'Lifts and wounds nearby foes.'),
 'golden_blades': ('kin', 'Lâminas Douradas', 'Golden Blades', 'Dispara cinco lâminas em leque.', 'Fires a fan of five blades.'),
 'resonance': ('kin', 'Ressonância do Sino', 'Bell Resonance', 'Fortalece você e seus aliados.', 'Empowers you and your allies.'),
 'spring_breeze': ('ran', 'Brisa da Primavera', 'Spring Breeze', 'Cura aliados e faz as plantações crescerem.', 'Heals allies and grows crops.'),
 'binding_roots': ('ran', 'Raízes Atadoras', 'Binding Roots', 'Prende os inimigos próximos ao chão.', 'Binds nearby foes to the ground.'),
 'water_step': ('gen', 'Passo da Água', 'Water Step', 'Um salto veloz na direção do olhar.', 'A swift dash where you look.'),
 'ice_mirror': ('gen', 'Espelho de Gelo', 'Ice Mirror', 'Congela e fere os inimigos ao redor.', 'Freezes and wounds foes around you.'),
 'purification': (None, 'Purificação', 'Purification', 'Desfaz maldições e protege contra novas.', 'Lifts curses and wards off new ones.'),
 'butterfly_rat_swap': (None, 'Troca Borboleta-Rato', 'Butterfly-Rat Swap', 'Troca de lugar e de vitalidade com o alvo.', 'Swaps place and vitality with the target.')}
def spell_icon(k):
    c = SP[k][0]; a, b = CL[c][:2] if c else ('#f0c0ff', '#6a3aa0'); L = light(a, .8); i = Icon()
    if k == 'crimson_flame': i.motif('flame', 16, 17, 12, '#ff7a3a', '#ffe28a')
    elif k == 'phoenix_burst':
        for s in (-1, 1): i.poly([(16, 20), (16 + s * 6, 8), (16 + s * 14, 4), (16 + s * 12, 13), (16 + s * 9, 20)], [(0, '#ffd66a'), (1, '#e03a24')])
        i.poly([(16, 4), (20, 13), (18, 29), (14, 29), (12, 13)], [(0, '#fff2b0'), (.5, '#ff9a3a'), (1, '#c01c1c')])
    elif k == 'messenger_flame': i.motif('flame', 11, 18, 8, '#ff9a4a', '#fff0b0'); [i.line([(20 + q * 3, 10 - q), (22.5 + q * 3.2, 16), (20 + q * 3, 22 + q)], '#ffd68a', 1.5) for q in range(3)]
    elif k == 'earth_guard': i.poly([(16, 3), (28, 7), (26, 20), (16, 30), (6, 20), (4, 7)], [(0, '#ffe08a'), (1, '#8a5218')]); i.poly([(16, 7), (24, 10), (22.5, 19), (16, 26), (9.5, 19), (8, 10)], [(0, '#b87a2a'), (1, '#f0c860')])
    elif k == 'seismic_pulse': [i.poly([(16 + s * x, 28 - h), (16 + s * x + 3, 28), (16 + s * x - 3, 28)], [(0, '#ffe6a0'), (1, '#8a5218')]) for s in (-1, 1) for x, h in ((4, 20), (9, 14), (13, 8))]
    elif k == 'golden_blades': [i.poly([(16 + (x - 16) * .15, 29), (x - 1.8, 10), (x, 3 + abs(x - 16) * .35), (x + 1.8, 10)], [(0, '#ffffff'), (.6, '#f0d070'), (1, '#8a6420')]) for x in (5, 10.5, 16, 21.5, 27)]
    elif k == 'resonance': i.poly([(12, 6), (20, 6), (24, 24), (8, 24)], [(0, '#fff2b8'), (.6, '#d8a83a'), (1, '#8a5a1a')]); i.oval(13, 23, 19, 29, [(0, '#f0c860'), (1, '#6a4212')]); i.rect(14, 2, 18, 7, [(0, '#d8a83a'), (1, '#8a5a1a')], 2)
    elif k == 'spring_breeze': i.motif('flower', 16, 15, 11, '#ffc0d8', '#ffe88a'); i.line([(4, 27), (12, 25), (20, 28), (28, 26)], '#9ae08a', 2)
    elif k == 'binding_roots': [i.line([(16 + s * 2, 3), (16 + s * 9, 11), (16 + s * 1, 18), (16 + s * 10, 29)], ('#7ac86a' if s > 0 else '#4a8a4a'), 3) for s in (-1, 1)]
    elif k == 'water_step': [i.motif('wave', 9 + q * 7, 25 - q * 6, 8, '#8ad4ff', '#e8faff') for q in range(3)]
    elif k == 'ice_mirror':
        i.oval(5, 3, 27, 25, [(0, '#d8f0ff'), (1, '#5a88c0')]); i.oval(8, 6, 24, 22, [(0, '#ffffff'), (.6, '#a8dcff'), (1, '#6aa8e0')]); i.rect(14, 24, 18, 31, [(0, '#8aa8c8'), (1, '#2a3a5a')], 1)
        for t in range(3): x, y = math.cos(t * 1.047) * 6, math.sin(t * 1.047) * 6; i.line([(16 - x, 14 - y), (16 + x, 14 + y)], '#ffffff', 1.2)
    elif k == 'purification': [i.poly([(16 + math.cos(q * .785) * 14, 16 + math.sin(q * .785) * 14), (16 + math.cos(q * .785 + .3) * 5, 16 + math.sin(q * .785 + .3) * 5), (16 + math.cos(q * .785 - .3) * 5, 16 + math.sin(q * .785 - .3) * 5)], [(0, '#fff8d0'), (1, '#f0c860')]) for q in range(8)]; i.oval(10.5, 10.5, 21.5, 21.5, [(0, '#ffffff'), (1, '#ffe08a')])
    else: i.motif('butterfly', 16, 15, 12, '#ff9ad4', '#b07aff'); i.oval(5, 23, 14, 30, [(0, '#b8a8a0'), (1, '#5a4a48')]); i.line([(5, 27), (2, 24)], '#8a7a78', 1.2); i.oval(11, 21, 14, 24, [(0, '#d8c0b8'), (1, '#8a7068')])
    return i.out(dark(b, .55)), a, b
for k, (c, pt, en, dpt, den) in SP.items():
    im, a, b = spell_icon(k); m.tex('spell/' + k, im); m.tr('spell.akujo.' + k, pt, en); m.tr(f'spell.akujo.{k}.desc', dpt, den)
    i = Icon(); i.rect(6, 6, 26, 26, [(0, '#fff4d4'), (1, '#e0c288')]); i.rect(3, 3, 29, 8, [(0, light(a, .2)), (1, b)], 2); i.rect(3, 24, 29, 29, [(0, light(a, .1)), (1, dark(b, .2))], 2)
    im2 = i.out('#2e1a10'); s = im.resize((14, 14), Image.LANCZOS); im2.alpha_composite(s, (9, 9)); m.item('scroll_' + k, 'Pergaminho', 'Scroll', im2)
m.tr('item.akujo_core.scroll', 'Pergaminho: %s', 'Scroll: %s')
# Arco Exorcista: parado e três estágios de tensão
def bow(pull):
    # Arco de duas fênix. A corda e a flecha compartilham o mesmo entalhe.
    i=Icon()
    q=(15-3.4*pull,17+3.4*pull)
    tip=4+pull
    i.line([(tip,5),q,(27,32-tip)],'#ffe3ba',.88)
    for side in [0,1]:
        def reflect(pts): return [(32-y,32-x) if side else (x,y) for x,y in pts]
        arm=reflect([(tip,5),(10,7),(15,4),(20,6),(24,9)])
        i.line(arm,'#471327',3.6)
        i.line(arm,'#e34532',2.2)
        i.line(arm,'#ffda77',.88)
        for x,y in [(8,5),(14,4),(19,6)]:
            i.poly(reflect([(x-5,y-3),(x+1,y-2),(x+3,y+2),(x,y+1)]),[(0,'#fff69c'),(1,'#ed3828')])
        i.poly(reflect([(14,6),(18,10),(11,9),(7,12),(10,7)]),[(0,'#ffe594'),(1,'#b61343')])
    i.line([(19,6),(26,13)],'#2f203d',3)
    for k in (0,3,6):
        i.line([(18+k,7+k),(20+k,5+k)],'#ffc751',1.4)
    if pull:
        i.line([q,(29,3)],'#fd9664',1.6)
        i.line([q,(29,3)],'#fff4bf',.7)
        i.poly([(30,2),(28,9),(26,6),(23,4)],[(0,'#ffffff'),(1,'#71e3f7')])
    else:
        i.oval(19.5,7,25,12,[(0,'#ffffcc'),(1,'#1fcbd0')])
    return i.out('#210c2a')
m.item('exorcist_bow', 'Arco Exorcista', 'Exorcist Bow', bow(0), 'item/bow')
b = json.load(open(m.path('assets/akujo_core/models/item/exorcist_bow.json'))); b['overrides'] = [{'predicate': {'pulling': 1, **({'pull': p} if p else {})}, 'model': f'akujo_core:item/exorcist_bow_pulling_{n}'} for n, p in ((0, 0), (1, .65), (2, .9))]; m.asset('models/item/exorcist_bow', b)
for n in range(3): m.tex(f'item/exorcist_bow_pulling_{n}', bow(n + 1)); m.asset(f'models/item/exorcist_bow_pulling_{n}', {'parent': 'minecraft:item/bow', 'textures': {'layer0': f'akujo_core:item/exorcist_bow_pulling_{n}'}})
# Minério
def ore(base, seed):
    r = random.Random(seed); im = noise(gradient(16, 16, [(0, light(base, .08)), (1, dark(base, .12))]).convert('RGBA'), 7, seed); d = ImageDraw.Draw(im)
    for x, y in ((3, 3), (10, 2), (7, 8), (2, 11), (12, 11)):
        d.polygon([(x, y - 2), (x + 2, y), (x + 1, y + 3), (x - 1, y + 2)], fill=rgb('#5ab8ec') + (255,)); d.point([(x, y - 1), (x, y)], fill=(230, 250, 255, 255)); d.point([(x + 1, y + 2)], fill=rgb('#2a60a8') + (255,))
    return im
for n, c, pt, en in (('qi_crystal_ore', '#7f7f82', 'Minério de Cristal de Qi', 'Qi Crystal Ore'), ('deepslate_qi_crystal_ore', '#4c4c54', 'Minério Profundo de Cristal de Qi', 'Deepslate Qi Crystal Ore')):
    m.tex('block/' + n, ore(c, len(n))); m.asset('models/block/' + n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'akujo_core:block/{n}'}}); m.asset('models/item/' + n, {'parent': f'akujo_core:block/{n}'}); m.asset('blockstates/' + n, {'variants': {'': {'model': f'akujo_core:block/{n}'}}}); m.tr('block.akujo_core.' + n, pt, en)
    silk = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}
    m.data('loot_table/blocks/' + n, {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': 'akujo_core:' + n, 'conditions': [silk]}, {'type': 'minecraft:item', 'name': 'akujo_core:qi_crystal', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}, {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'function': 'minecraft:explosion_decay'}]}]}]}]})
ores = ['akujo_core:qi_crystal_ore', 'akujo_core:deepslate_qi_crystal_ore']; m.tag('block', 'mineable/pickaxe', ores); m.tag('block', 'needs_iron_tool', ores)
m.data('worldgen/configured_feature/qi_crystal_ore', {'type': 'minecraft:ore', 'config': {'size': 7, 'discard_chance_on_air_exposure': 0, 'targets': [{'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:stone_ore_replaceables'}, 'state': {'Name': ores[0]}}, {'target': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:deepslate_ore_replaceables'}, 'state': {'Name': ores[1]}}]}})
m.data('worldgen/placed_feature/qi_crystal_ore', {'feature': 'akujo_core:qi_crystal_ore', 'placement': [{'type': 'minecraft:count', 'count': 7}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:trapezoid', 'min_inclusive': {'absolute': -48}, 'max_inclusive': {'absolute': 56}}}, {'type': 'minecraft:biome'}]})
# Efeitos
for k, pt, en, a, b, kind in (('kodoku', 'Kodoku', 'Kodoku', '#b05ad0', '#2a0a38', 'flame'), ('frailty', 'Corpo Frágil', 'Frail Body', '#c8d4e8', '#5a6a8a', 'flower'), ('ill_omen', 'Mau Agouro', 'Ill Omen', '#c04a4a', '#3a0a14', 'butterfly'), ('purity', 'Pureza', 'Purity', '#fff2b0', '#d8a030', 'peony')):
    i = Icon(18, 12); i.oval(1, 1, 17, 17, [(0, a), (1, b)]); i.motif(kind, 9, 9.3, 5.2, light(a, .6), dark(b, .2)); m.tex('mob_effect/' + k, i.out(None)); m.tr('effect.akujo_core.' + k, pt, en)
# Etiquetas
opt = lambda i: {'id': i, 'required': False}
NPC = 'reirin keigetsu gyoumei shinu leelee tousetsu seika houshun kasui kenshuu gabi unran keikou keishou court_lady eagle_guard southern_villager merchant innkeeper traveler clan_man clan_woman'.split()
m.tag('entity_type', 'court', [opt('akujo_characters:' + n) for n in NPC], 'akujo_core')
m.tag('entity_type', 'cursed', [opt('akujo_bestiary:' + n) for n in ('kodoku_queen', 'kodoku_larva', 'onryo', 'cursed_rat', 'oni', 'karakasa', 'shuten', 'jorogumo')] + ['#minecraft:undead'], 'akujo_core')
m.tag('entity_type', 'swap_immune', [opt('akujo_bestiary:' + n) for n in ('celestial_dragon', 'kodoku_queen', 'trial_lion', 'yuki_onna', 'kyuubi', 'shuten', 'tengu', 'jorogumo')] + ['minecraft:ender_dragon', 'minecraft:wither', 'minecraft:warden', 'minecraft:armor_stand'] + [opt('akujo_characters:' + n) for n in NPC], 'akujo_core')
m.tag('item', 'enchantable/bow', ['akujo_core:exorcist_bow']); m.tag('item', 'enchantable/durability', ['akujo_core:exorcist_bow'])
# Receitas
m.shaped('talisman_paper', ['PPP', 'PQP', 'PPP'], {'Q': 'akujo_core:qi_crystal', 'P': 'paper'}, 'talisman_paper', 8)
R = [('kou', 'clay_ball', 'gold_nugget'), ('shu', 'blaze_powder', 'charcoal'), ('kin', 'iron_nugget', 'gold_nugget'), ('ran', '#minecraft:saplings', 'bone_meal'), ('gen', 'prismarine_shard', 'ice')]
for c, x, y in R: m.shapeless('essence_' + c, ['akujo_core:qi_crystal', x], 'essence_' + c, 2)
m.shapeless('essence_shu_from_charcoal', ['akujo_core:qi_crystal', 'charcoal', 'charcoal'], 'essence_shu', 1); m.shapeless('essence_gen_from_water', ['akujo_core:qi_crystal', 'snowball', 'lapis_lazuli'], 'essence_gen', 1)
for t, e in (('purifying', 'kin'), ('flame', 'shu'), ('frost', 'gen'), ('healing', 'ran')): m.shapeless(t + '_talisman', ['akujo_core:talisman_paper', f'akujo_core:essence_{e}', 'red_dye' if t != 'healing' else 'green_dye'], t + '_talisman', 2)
m.shaped('exorcist_bow', [' LS', 'L S', ' LS'], {'L': '#minecraft:logs', 'S': 'string'}, 'exorcist_bow') if False else m.shaped('exorcist_bow', ['TGS', 'GBS', 'TGS'], {'B': 'bow', 'G': 'gold_ingot', 'T': 'akujo_core:purifying_talisman', 'S': 'string'}, 'exorcist_bow', cat='equipment')
m.shapeless('kodoku_jar', ['akujo_core:essence_curse', 'spider_eye', 'flower_pot'], 'kodoku_jar', 2)
m.shapeless('medicinal_tea', ['bowl', 'oxeye_daisy', 'honey_bottle'], 'medicinal_tea'); m.shapeless('qi_elixir', ['glass_bottle', 'akujo_core:qi_crystal', 'glow_berries'], 'qi_elixir')
m.shapeless('court_invitation', ['paper', 'red_dye', 'gold_nugget'], 'court_invitation')
for k, v in SP.items(): m.shapeless('scroll_' + k, ['akujo_core:talisman_paper', 'book'] + [f'akujo_core:essence_{v[0]}' if v[0] else 'akujo_core:qi_crystal'] * (2 if v[0] else 3) + [{'crimson_flame': 'fire_charge', 'phoenix_burst': 'feather', 'messenger_flame': 'ender_eye', 'earth_guard': 'shield', 'seismic_pulse': 'tnt', 'golden_blades': 'iron_sword', 'resonance': 'bell', 'spring_breeze': 'golden_apple', 'binding_roots': 'vine', 'water_step': 'feather', 'ice_mirror': 'glass_pane', 'purification': 'golden_carrot', 'butterfly_rat_swap': 'ender_pearl'}[k]], 'scroll_' + k)
T = '''itemGroup.akujo_core|Akujo: Conceitos e Magia|Akujo: Concepts and Magic
attribute.akujo_core.max_qi|Qi Máximo|Max Qi
attribute.akujo_core.qi_regen|Recuperação de Qi|Qi Regeneration
attribute.akujo_core.spell_power|Poder das Artes|Art Power
entity.akujo_core.spirit_bolt|Projétil de Qi|Qi Bolt
key.categories.akujo|Akujo|Akujo
key.akujo.cast|Lançar arte|Cast art
key.akujo.next|Próxima arte (agachado: anterior)|Next art (sneak: previous)
key.akujo.wheel|Roda de artes|Art wheel
screen.akujo.clan|A Corte das Donzelas convida você|The Maiden Court invites you
screen.akujo.clan.sub|A escolha é única: define sua primeira arte e barateia as artes do elemento.|You choose once: it sets your first art and lowers the cost of that element.
screen.akujo.swear|Entrar no %s|Join the %s
screen.akujo.element|Elemento: %s|Element: %s
screen.akujo.first_art|Primeira arte|First art
screen.akujo.clan.hint|Cinco clãs sustentam o reino. Toque num brasão à esquerda para conhecer sua terra, sua gente e sua arte.|Five clans uphold the realm. Pick a crest on the left to see its land, people and art.
clan.akujo.kou.land|Planícies douradas do reino|Golden plains of the realm
clan.akujo.shu.land|Colinas de bordos vermelhos|Hills of red maples
clan.akujo.kin.land|Vales de ameixeiras em flor|Vales of blooming plums
clan.akujo.ran.land|Bosques de glicínia e bambu|Woods of wisteria and bamboo
clan.akujo.gen.land|Neve, montanhas e rios escuros|Snow, mountains and dark rivers
clan.akujo.kou.motto|"Raiz funda não teme vento."|"Deep roots fear no wind."
clan.akujo.shu.motto|"A chama não pede licença."|"A flame asks no leave."
clan.akujo.kin.motto|"Beleza é disciplina."|"Beauty is discipline."
clan.akujo.ran.motto|"Quem lê, vê duas vezes."|"Who reads sees twice."
clan.akujo.gen.motto|"Água calma guarda o fundo."|"Still water, deep bed."
screen.akujo.no_spells|Você ainda não conhece nenhuma arte.|You do not know any arts yet.
msg.akujo.welcome|Um mensageiro deixou um Convite da Corte com você. Use-o para escolher seu clã.|A messenger left you a Court Invitation. Use it to choose your clan.
msg.akujo.joined|Você agora tem o apadrinhamento do %s. Primeira arte: %s (tecla R).|You are now sponsored by the %s. First art: %s (R key).
msg.akujo.already_clan|Você já pertence ao %s.|You already belong to the %s.
msg.akujo.cooldown|Aguarde %s s|Wait %s s
msg.akujo.no_qi|Qi insuficiente. Agache-se parado para meditar.|Not enough qi. Sneak while still to meditate.
msg.akujo.no_target|Nenhum alvo ao alcance|No target in range
msg.akujo.messenger|A chama revela %s seres por perto|The flame reveals %s beings nearby
msg.akujo.learned|Você aprendeu: %s|You learned: %s
msg.akujo.already_known|Você já conhece esta arte.|You already know this art.
msg.akujo.backlash|A maldição voltou contra você!|The curse rebounds on you!
tooltip.akujo.invitation|Clique direito para escolher seu clã|Right click to choose your clan
tooltip.akujo.cost|Custo: %s de qi|Cost: %s qi
tooltip.akujo.restores|Restaura %s de qi|Restores %s qi
tooltip.akujo.kodoku|Uma maldição feita de insetos. Pode voltar contra quem a lança.|A curse made of insects. It may rebound on its caster.
tooltip.akujo.exorcist_bow|O som da corda dissipa maldições ao redor|The sound of its string dispels curses nearby'''
for l in T.splitlines(): m.tr(*l.split('|'))
m.done(('#8a2a5a', '#2a1030', 'butterfly', '#ffd0e8', '#f0a0ff'))
