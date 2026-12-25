from pack import *
r = Mod('rpg')
i = Icon(); [i.line([(x, 26), (x + (x - 16) * .3, 9)], '#c89a5a', 1.4) for x in (13, 16, 19)]; i.poly([(7, 24), (25, 24), (22, 31), (10, 31)], [(0, '#8fd0c0'), (1, '#2e6a60')])
for x in (12, 16, 20): i.oval(x - 1, 7, x + 1, 9.5, [(0, '#ffd060'), (1, '#e04a2a')]); i.line([(x, 6), (x + 1.5, 4), (x - .5, 1.5)], '#e8e4f4', 1)
r.item('forgetting_incense', 'Incenso do Esquecimento', 'Incense of Forgetting', i.out('#1c3a34'))
r.shaped('forgetting_incense', [' S ', 'EQE', ' B '], {'Q': 'akujo_core:qi_crystal', 'S': 'stick', 'E': 'akujo_core:essence_curse', 'B': 'brick'}, 'forgetting_incense')
for l in '''key.akujo.tree|Árvore de habilidades|Skill tree
hud.akujo.level|Nv %s|Lv %s
screen.akujo.level|Nível %s|Level %s
screen.akujo.points|Pontos: %s|Points: %s
screen.akujo.tree_help|Arraste para mover, use a roda para aproximar, clique para aprender|Drag to move, scroll to zoom, click to learn
key.akujo.sheet|Ficha do personagem|Character sheet
key.akujo.technique|Técnica da vocação|Vocation technique
key.akujo.dodge|Esquiva|Dodge
screen.akujo.sheet|Ficha|Sheet
screen.akujo.to_tree|Árvore|Tree
screen.akujo.stats|Atributos|Attributes
screen.akujo.free|%s livres|%s free
screen.akujo.sums|Bônus|Bonuses
screen.akujo.renown|Renome: %s|Renown: %s
screen.akujo.vocation_wait|No nível %s você escolherá uma vocação|At level %s you will choose a vocation
screen.akujo.vocation_pick|Escolha sua vocação|Choose your vocation
msg.akujo.vocation|Você agora segue o caminho: %s. Use a técnica com a tecla X.|You now follow the path of the %s. Use your technique with X.
msg.akujo.wait|Técnica pronta em %s s|Technique ready in %s s
stat.akujo.vigor|Vigor|Vigor
stat.akujo.vigor.desc|Resistência do corpo: mais vida e mais firmeza contra empurrões.|Body endurance: more health and steadiness.
stat.akujo.vigor.0|vida|health
stat.akujo.vigor.1|firmeza|steady
stat.akujo.strength|Força|Strength
stat.akujo.strength.desc|Golpes mais fortes e mineração mais rápida.|Harder blows and faster mining.
stat.akujo.strength.0|dano|damage
stat.akujo.strength.1|minerar|mining
stat.akujo.agility|Agilidade|Agility
stat.akujo.agility.desc|Pés leves: corre mais e ataca mais rápido.|Light feet: run and strike faster.
stat.akujo.agility.0|andar|speed
stat.akujo.agility.1|atacar|attack
stat.akujo.spirit|Espírito|Spirit
stat.akujo.spirit.desc|Mais qi e artes mais fortes.|More qi and stronger arts.
stat.akujo.spirit.0|qi|qi
stat.akujo.spirit.1|artes|arts
stat.akujo.grace|Graça|Grace
stat.akujo.grace.desc|O qi volta depressa e a sorte sorri mais.|Qi returns quickly and luck smiles more.
stat.akujo.grace.0|qi/s|qi/s
stat.akujo.grace.1|sorte|luck
vocation.akujo.blade|Lâmina|Blade
vocation.akujo.blade.art|Corte Relâmpago|Lightning Cut
vocation.akujo.blade.desc|Avança num golpe que fere tudo no caminho. Sempre: 10% mais dano.|Dashes through, cutting all in the way. Always: 10% more damage.
vocation.akujo.onmyoji|Onmyōji|Onmyōji
vocation.akujo.onmyoji.art|Círculo de Talismãs|Talisman Circle
vocation.akujo.onmyoji.desc|Fere e prende os inimigos em volta, sobretudo os amaldiçoados. Sempre: artes 20% mais fortes.|Hurts and binds foes around you, cursed ones most. Always: 20% stronger arts.
vocation.akujo.shadow|Sombra|Shadow
vocation.akujo.shadow.art|Passo de Fumaça|Smoke Step
vocation.akujo.shadow.desc|Some da vista por 5 segundos, veloz e letal. Sempre: 8% mais velocidade.|Vanish for 5 seconds, swift and deadly. Always: 8% more speed.
vocation.akujo.healer|Curandeiro|Healer
vocation.akujo.healer.art|Jardim Interior|Inner Garden
vocation.akujo.healer.desc|Cura você e quem estiver por perto e desfaz o kodoku. Sempre: qi volta mais rápido.|Heals you and those nearby and undoes kodoku. Always: faster qi.
vocation.akujo.guardian|Guardião|Guardian
vocation.akujo.guardian.art|Muralha de Jade|Jade Wall
vocation.akujo.guardian.desc|Empurra os inimigos, chama a atenção deles e endurece por 8 segundos. Sempre: 4 de armadura.|Pushes foes, draws them in and hardens you for 8 seconds. Always: 4 armor.
screen.akujo.unlocked|Dominado|Mastered
screen.akujo.node_cost|Custo: %s ponto(s)|Cost: %s point(s)
screen.akujo.node_level|Requer nível %s|Requires level %s
screen.akujo.node_parent|Aprenda antes uma habilidade ligada a esta|Learn a connected skill first
msg.akujo.level_up|Seu cultivo avançou! Nível %s (+1 ponto de árvore e +2 de atributo, teclas K e N)|Your cultivation advanced! Level %s (+1 tree point and +2 stat points, K and N keys)
msg.akujo.reset|Os caminhos se desfazem: pontos, atributos e vocação devolvidos.|The paths dissolve: points, attributes and vocation refunded.
node.akujo.awakening|Despertar do Qi|Qi Awakening
node.akujo.kou_health|Corpo de Argila|Body of Clay
node.akujo.kou_armor|Muralha Interior|Inner Wall
node.akujo.kou_steady|Raiz da Montanha|Mountain Root
node.akujo.kou_mastery|Coração da Terra|Heart of the Earth
node.akujo.shu_power|Brasa Viva|Living Ember
node.akujo.shu_attack|Punho Ardente|Burning Fist
node.akujo.shu_qi|Fornalha Interior|Inner Furnace
node.akujo.shu_mastery|Coração da Fênix|Heart of the Phoenix
node.akujo.kin_speed|Mão Leve|Light Hand
node.akujo.kin_attack|Fio Afiado|Keen Edge
node.akujo.kin_mining|Ouvido do Metal|Ear of Metal
node.akujo.kin_mastery|Coração da Lâmina|Heart of the Blade
node.akujo.ran_regen|Seiva Corrente|Flowing Sap
node.akujo.ran_luck|Trevo Oculto|Hidden Clover
node.akujo.ran_reach|Galhos Longos|Long Branches
node.akujo.ran_mastery|Coração do Bosque|Heart of the Woods
node.akujo.gen_speed|Correnteza|Current
node.akujo.gen_fall|Queda da Pluma|Feather Fall
node.akujo.gen_qi|Poço Profundo|Deep Well
node.akujo.gen_mastery|Coração do Rio|Heart of the River'''.splitlines(): r.tr(*l.split('|'))
r.done(('#4a3a9a', '#160e38', 'peony', '#e8dcff', '#f0c050'))

j = Mod('jobs')
J = [('farmer', 'Agricultor', 'Farmer', 'Colha plantações maduras.', 'Harvest ripe crops.', '+1 de vida', '+1 health'),
 ('miner', 'Minerador', 'Miner', 'Escave pedra e minérios.', 'Dig stone and ores.', '+8% de mineração', '+8% mining speed'),
 ('lumberjack', 'Lenhador', 'Lumberjack', 'Derrube árvores.', 'Fell trees.', '+4% vel. de ataque', '+4% attack speed'),
 ('hunter', 'Caçador', 'Hunter', 'Derrote monstros.', 'Defeat monsters.', '+0,5 de ataque', '+0.5 attack'),
 ('fisher', 'Pescador', 'Fisher', 'Pesque em rios e mares.', 'Fish in rivers and seas.', '+0,5 de sorte', '+0.5 luck'),
 ('cook', 'Cozinheiro', 'Cook', 'Prepare comidas.', 'Prepare food.', '+2% de velocidade', '+2% speed'),
 ('apothecary', 'Boticário', 'Apothecary', 'Faça chás, elixires e talismãs.', 'Make teas, elixirs, talismans.', '+0,5 de qi', '+0.5 qi regen'),
 ('artisan', 'Artesão', 'Artisan', 'Fabrique blocos e ferramentas.', 'Craft blocks and tools.', '+0,4 de alcance', '+0.4 reach')]
for k, a, b, c, d, e, f in J: j.tr('job.akujo.' + k, a, b); j.tr(f'job.akujo.{k}.desc', c, d); j.tr(f'job.akujo.{k}.perk', e + ' a cada 5 níveis', f + ' per 5 levels')
for l in '''key.akujo.jobs|Ofícios|Jobs
screen.akujo.jobs_title|Ofícios do Reino (%s/%s)|Jobs of the Realm (%s/%s)
screen.akujo.job_join|Aceitar|Join
screen.akujo.job_leave|Deixar|Leave
msg.akujo.jobs_full|Você só pode exercer %s ofícios ao mesmo tempo.|You can only hold %s jobs at once.
msg.akujo.job_level|%s: nível %s!|%s: level %s!
msg.akujo.job_xp|%s +%s|%s +%s
msg.akujo.job_pay|  +%s moeda(s)|  +%s coin(s)
block.akujo_jobs.job_board|Quadro de Ofícios|Job Board'''.splitlines(): j.tr(*l.split('|'))
wood = noise(gradient(32, 32, [(0, '#8a3a2a'), (1, '#5a1e18')]), 5, 1)
im = wood.copy(); d = ImageDraw.Draw(im); d.rectangle([2, 2, 29, 29], fill=rgb('#caa06a')); d.rectangle([2, 2, 29, 29], outline=rgb('#e0b050'))
for x, y, c in ((4, 5, '#fff4d8'), (13, 4, '#f6d8b0'), (21, 6, '#fff0e0'), (6, 17, '#ffe8c0'), (17, 18, '#fff6e4')):
    d.rectangle([x, y, x + 7, y + 9], fill=rgb(c), outline=rgb('#7a5a3a')); d.point([(x + 3, y), (x + 4, y)], fill=rgb('#d02a2a'))
    for q in range(3): d.line([x + 2, y + 3 + q * 2, x + 5, y + 3 + q * 2], fill=rgb('#6a4a3a'))
j.tex('block/job_board', im); j.tex('block/job_board_wood', wood)
face = lambda t, uv=None: {'texture': t, **({'uv': uv} if uv else {})}
j.asset('models/block/job_board', {'parent': 'minecraft:block/block', 'textures': {'b': 'akujo_jobs:block/job_board', 'w': 'akujo_jobs:block/job_board_wood', 'particle': 'akujo_jobs:block/job_board_wood'}, 'elements': [
 {'from': [1, 3, 7], 'to': [15, 15, 9], 'faces': {'north': face('#b', [0, 0, 16, 16]), 'south': face('#b', [0, 0, 16, 16]), 'up': face('#w'), 'down': face('#w'), 'east': face('#w'), 'west': face('#w')}},
 {'from': [0, 0, 6.5], 'to': [2, 16, 9.5], 'faces': {k: face('#w') for k in ('north', 'south', 'up', 'down', 'east', 'west')}}, {'from': [14, 0, 6.5], 'to': [16, 16, 9.5], 'faces': {k: face('#w') for k in ('north', 'south', 'up', 'down', 'east', 'west')}},
 {'from': [0, 14.5, 5.5], 'to': [16, 16, 10.5], 'faces': {k: face('#w') for k in ('north', 'south', 'up', 'down', 'east', 'west')}}]})
j.asset('models/item/job_board', {'parent': 'akujo_jobs:block/job_board'}); j.asset('blockstates/job_board', {'variants': {f'facing={f}': {'model': 'akujo_jobs:block/job_board', 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
j.loot_self('job_board'); j.tag('block', 'mineable/axe', ['akujo_jobs:job_board']); j.shaped('job_board', ['LLL', 'PPP', 'S S'], {'P': 'paper', 'L': '#minecraft:planks', 'S': 'stick'}, 'job_board')
j.tag('item', 'medicines', ['akujo_core:' + x for x in ('medicinal_tea', 'qi_elixir', 'purifying_talisman', 'flame_talisman', 'frost_talisman', 'healing_talisman')] + [{'id': 'akujo_harvest:' + x, 'required': False} for x in ('ginger_tea', 'green_tea')], 'akujo_jobs')
j.done(('#b0763a', '#4a2614', 'coin', '#ffe8a0', '#f0c050'))

h = Mod('harvest')
CR = {'rice': ('Arroz', 'Rice', 'rice', '#e8c860', '#8aa83a'), 'tea': ('Chá', 'Tea', 'tea_leaves', '#7ac85a', '#2e6a34'), 'chrysanthemum': ('Crisântemo', 'Chrysanthemum', 'chrysanthemum', '#ffd23a', '#3e7a34'),
      'ginger': ('Gengibre', 'Ginger', 'ginger', '#e0b070', '#5a9a48'), 'radish': ('Rabanete', 'Radish', 'radish', '#f4f0f4', '#4aa04a'), 'sweet_potato': ('Batata-doce', 'Sweet Potato', 'sweet_potato', '#b04a70', '#4a8a4a')}
def crop(k, st):
    c, g = CR[k][3:]; rnd = random.Random(k); i = Icon(16, 16); H = (3.5, 7, 11, 14.5)[st]
    for n in range(4 + st * 2):
        x = 1.5 + n * 13 / (3 + st * 2); hh = H * (.75 + rnd.random() * .25); lean = (rnd.random() - .5) * 3
        i.line([(x, 16), (x + lean * .4, 16 - hh * .5), (x + lean, 16 - hh)], mix(g, light(g, .35), rnd.random()), .9 if k in ('rice', 'ginger') else 1.1)
        if k != 'rice': i.oval(x + lean - 1.6 - st * .3, 15 - hh, x + lean + 1.4 + st * .3, 17.3 - hh + st * .5, [(0, light(g, .3)), (1, g)])
        if st == 3 or (st == 2 and k in ('rice', 'tea')):
            y = 16 - hh
            if k == 'rice': [i.oval(x + lean + q * .5 - .7, y + q * 1.2, x + lean + q * .5 + .8, y + q * 1.2 + 1.5, [(0, light(c, .3)), (1, dark(c, .15))]) for q in range(4)]
            elif k == 'tea': i.oval(x + lean - 1, y - 1.2, x + lean + 1, y + .6, [(0, light(c, .4)), (1, c)])
            elif k == 'chrysanthemum': i.motif('peony', x + lean, y + .8, 2.3, light(c, .15), '#e8881a')
            else: i.oval(x - 1.3, 13.2, x + 1.3, 16, [(0, light(c, .25)), (1, dark(c, .1))])
    return i.out(None)
for k, (pt, en, prod, c, g) in CR.items():
    for st in range(4): 
        im = crop(k, st); a = im.getchannel('A').point(lambda v: 255 if v > 90 else 0); im.putalpha(a); h.tex(f'block/{k}_stage{st}', im); h.asset(f'models/block/{k}_stage{st}', {'parent': 'minecraft:block/crop', 'textures': {'crop': f'akujo_harvest:block/{k}_stage{st}'}})
    h.asset(f'blockstates/{k}_crop', {'variants': {f'age={a}': {'model': f'akujo_harvest:block/{k}_stage{min(3, a // 2 if a < 7 else 3) if a < 7 else 3}'} for a in range(8)}})
    h.tr(f'block.akujo_harvest.{k}_crop', pt, en); rnd = random.Random(k)
    i = Icon(); [i.oval(x, y, x + 5, y + 7, [(0, light(c, .4)), (.6, c), (1, dark(c, .35))]) for x, y in ((6, 6), (14, 4), (21, 9), (9, 16), (17, 15), (13, 23), (22, 21))]; h.item(k + '_seeds', 'Mudas de ' + pt, en + ' Seeds', i.out('#2a1a10'))
    seed = {'type': 'minecraft:item', 'name': f'akujo_harvest:{k}_seeds'}; ripe = {'condition': 'minecraft:block_state_property', 'block': f'akujo_harvest:{k}_crop', 'properties': {'age': '7'}}
    h.data(f'loot_table/blocks/{k}_crop', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [seed]}, {'rolls': 1, 'conditions': [ripe], 'entries': [{'type': 'minecraft:item', 'name': f'akujo_harvest:{prod}', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}}, {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count', 'parameters': {'bonusMultiplier': 1}}]}]}, {'rolls': 1, 'conditions': [ripe], 'entries': [{**seed, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]}], 'functions': [{'function': 'minecraft:explosion_decay'}]})
h.tag('block', 'crops', [f'akujo_harvest:{k}_crop' for k in CR])
# Produtos e pratos
i = Icon(); [i.line([(16, 30), (12 + q * 3, 14), (6 + q * 6.5, 6)], '#a8b04a', 1.3) for q in range(4)]; [i.oval(4 + q * 6.5 + z * .7, 4 + z * 3.2, 7.5 + q * 6.5 + z * .7, 8 + z * 3.2, [(0, '#fff0a8'), (1, '#d0a038')]) for q in range(4) for z in range(3)]; h.item('rice', 'Arroz', 'Rice', i.out('#4a3a14'))
i = Icon(); [i.poly([(16, 28), (x - 4, y + 6), (x, y), (x + 4, y + 6)], [(0, '#a8e07a'), (1, '#2e7a3a')]) for x, y in ((8, 8), (24, 8), (16, 2))]; h.item('tea_leaves', 'Folhas de Chá', 'Tea Leaves', i.out('#123a18'))
i = Icon(); i.line([(16, 18), (15, 31)], '#3e7a34', 2); i.poly([(15, 27), (22, 22), (24, 25)], [(0, '#6ab050'), (1, '#2e6a2a')]); i.motif('peony', 16, 13, 12, '#ffd84a', '#f09a1a'); h.item('chrysanthemum', 'Crisântemo', 'Chrysanthemum', i.out('#5a3408'))
i = Icon(); i.oval(5, 13, 22, 25, [(0, '#f4d098'), (1, '#b07a3a')]); i.oval(16, 7, 28, 18, [(0, '#f8dca8'), (1, '#c08a48')]); i.oval(8, 7, 15, 17, [(0, '#f4d098'), (1, '#c08a48')]); [i.line([(x, y), (x + 5, y + 1)], '#a06a30', .8) for x, y in ((8, 18), (14, 21), (19, 12), (10, 11))]; h.item('ginger', 'Gengibre', 'Ginger', i.out('#4a2a10'))
i = Icon(); i.poly([(9, 11), (23, 11), (21, 20), (16, 31), (11, 20)], [(0, '#ffffff'), (1, '#d8d0dc')]); [i.line([(16, 12), (x, 2)], '#5ab84a', 2.6) for x in (10, 16, 22)]; h.item('radish', 'Rabanete', 'Radish', i.out('#3a4a3a'))
i = Icon(); i.oval(4, 9, 28, 24, [(0, '#d87a9a'), (.6, '#a83e62'), (1, '#6a1e3a')]); i.poly([(26, 13), (31, 10), (28, 19)], [(0, '#a83e62'), (1, '#6a1e3a')]); [i.line([(x, y), (x + 3, y)], '#7a2a48', .9) for x, y in ((10, 14), (17, 12), (14, 19), (21, 17))]; h.item('sweet_potato', 'Batata-doce', 'Sweet Potato', i.out('#2e0a18'))
def bowl(i, a='#d8484a', b='#6a1218'): i.poly([(4, 16), (28, 16), (22, 28), (10, 28)], [(0, a), (1, b)]); i.motif('cloud', 16, 21.5, 3, '#f0c860', '#f0c860')
i = Icon(); i.oval(5, 6, 27, 22, [(0, '#ffffff'), (1, '#e0dccc')]); bowl(i); h.item('cooked_rice', 'Tigela de Arroz', 'Bowl of Rice', i.out('#2a0a10'))
i = Icon(); i.poly([(16, 4), (28, 26), (24, 29), (8, 29), (4, 26)], [(0, '#ffffff'), (1, '#e0dcd0')]); i.rect(11, 19, 21, 29, [(0, '#2e4a34'), (1, '#122018')]); i.oval(14, 11, 18, 15, [(0, '#ff7a6a'), (1, '#c02a2a')]); h.item('onigiri', 'Onigiri', 'Onigiri', i.out('#3a3a34'))
i = Icon(); i.oval(3, 9, 29, 29, [(0, '#fffdf4'), (.6, '#f4e4c4'), (1, '#cfae7e')]); i.oval(14, 12, 18, 15.5, [(0, '#f05a5a'), (1, '#c02a2a')]); h.item('mantou', 'Mantou no Vapor', 'Steamed Mantou', i.out('#6a4a28'))
i = Icon(); i.line([(6, 30), (26, 3)], '#c89a5a', 1.8); [i.oval(x, y, x + 10, y + 10, [(0, light(c, .5)), (1, dark(c, .1))]) for x, y, c in ((17, 2, '#ff9ab8'), (11.5, 9.5, '#fff4e0'), (6, 17, '#9ad07a'))]; h.item('dango', 'Dango', 'Dango', i.out('#4a2a28'))
i = Icon(); i.oval(3, 9, 29, 24, [(0, '#c8607a'), (1, '#5a1a2a')]); i.poly([(15, 9), (28, 12), (28, 21), (17, 24)], [(0, '#ffd86a'), (1, '#e89a2a')]); [i.line([(x, 7), (x + 1.4, 4), (x, 1.5)], '#ffffff', 1) for x in (11, 17)]; h.item('roasted_sweet_potato', 'Batata-doce Assada', 'Roasted Sweet Potato', i.out('#2e0a10'))
i = Icon(); i.oval(4, 11, 28, 21, [(0, '#ffe8b0'), (1, '#e0b060')]); [i.oval(x, 12.5, x + 6, 17, [(0, '#ffffff'), (1, '#e8e0ea')]) for x in (8, 16)]; [i.line([(x, 13), (x + 3, 14)], '#4aa04a', 1.4) for x in (14, 21)]; bowl(i, '#5a88c0', '#1e3260'); h.item('radish_soup', 'Sopa de Rabanete', 'Radish Soup', i.out('#0e1a34'))
for n, pt, en, liq, cup in (('ginger_tea', 'Chá de Gengibre', 'Ginger Tea', ('#f0c060', '#c07a24'), ('#fff0e0', '#c89a78')), ('green_tea', 'Chá Verde', 'Green Tea', ('#c8e07a', '#6a9a34'), ('#e8f4e0', '#8ab08a'))):
    i = Icon(); i.rect(7, 12, 25, 29, [(0, cup[0]), (1, cup[1])], 5); i.oval(7, 9.5, 25, 16.5, [(0, light(cup[0], .5)), (1, cup[1])]); i.oval(9, 11, 23, 15.5, [(0, liq[0]), (1, liq[1])]); i.motif('bamboo' if n == 'green_tea' else 'flower', 16, 22.5, 3.6, liq[1], liq[0]); [i.line([(x, 8), (x + 1.4, 5), (x, 2)], '#ffffff', 1) for x in (13, 18)]; h.item(n, pt, en, i.out('#3a2a20'))
A = 'akujo_harvest:'
h.smelt('cooked_rice', A + 'rice', 'cooked_rice', food=True); h.smelt('roasted_sweet_potato', A + 'sweet_potato', 'roasted_sweet_potato', food=True)
h.shaped('onigiri', [' R ', 'RSR', ' K '], {'R': A + 'cooked_rice', 'S': 'cooked_salmon', 'K': 'dried_kelp'}, 'onigiri', 4); h.shapeless('onigiri_simple', [A + 'cooked_rice', A + 'cooked_rice', 'dried_kelp'], 'onigiri', 2)
h.shapeless('mantou', ['wheat', 'wheat', 'sugar'], 'mantou', 2); h.shapeless('dango', [A + 'rice', A + 'rice', 'sugar', 'stick'], 'dango', 2)
h.shapeless('radish_soup', ['bowl', A + 'radish', A + 'radish', A + 'ginger'], 'radish_soup'); h.shapeless('ginger_tea', ['glass_bottle', A + 'ginger', 'honey_bottle'], 'ginger_tea'); h.shapeless('green_tea', ['glass_bottle', A + 'tea_leaves', A + 'tea_leaves'], 'green_tea')
h.data('recipe/medicinal_tea', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [ing('bowl'), ing(A + 'chrysanthemum'), ing(A + 'tea_leaves')], 'result': {'id': 'akujo_core:medicinal_tea', 'count': 2}})
for k, v in CR.items(): h.shapeless(f'{k}_seeds', [A + v[2]], f'{k}_seeds')
h.tr('itemGroup.akujo_harvest', 'Akujo: Colheita Imperial', 'Akujo: Imperial Harvest')
import gen_farm
gen_farm.build(h)
h.done(('#9cc048', '#2e5a24', 'flower', '#fff2b0', '#f0a030'))
