from pack import *
m = Mod('map')
def scroll_item(): i = Icon(); i.rect(5, 5, 27, 27, [(0, '#f8e8c0'), (1, '#dcbc84')]); i.oval(10, 9, 22, 22, [(0, '#c8d8a0'), (1, '#88a868')]); i.line([(16, 10), (15, 16), (20, 21)], '#a04a2a', 1.2); i.oval(14.4, 14.4, 17.6, 17.6, [(0, '#f05a4a'), (1, '#a01818')]); i.rect(2.5, 3, 6.5, 29, [(0, '#8a2a1e'), (.5, '#c8483a'), (1, '#5a1410')], 1.5); i.rect(25.5, 3, 29.5, 29, [(0, '#8a2a1e'), (.5, '#c8483a'), (1, '#5a1410')], 1.5); [i.oval(x - 1.6, y - 1.4, x + 1.6, y + 1.4, [(0, '#ffe8a0'), (1, '#b07a20')]) for x in (4.5, 27.5) for y in (2.6, 29.4)]; return i.out('#2e1408')
m.item('realm_map', 'Mapa do Reino', 'Map of the Realm', scroll_item())
m.shapeless('realm_map', ['paper', 'paper', 'compass', 'red_dye'], 'realm_map')
# Moldura: rolos de laca nas laterais e filete nas bordas de papel
W, H = 64, 64; im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
for y in range(H):
    for k, x in enumerate(range(3, 14)):
        c = mix('#5a1410', '#e0604a', max(0, 1 - abs(k - 3.5) / 4.5)); cap = y < 7 or y > H - 8
        if cap: c = mix('#7a4a10', '#ffe89a', max(0, 1 - abs(k - 3.5) / 5))
        elif (y + k // 2) % 16 in (0, 1): c = mix(c, '#f0c860', .55)
        for xx in (x, W - 1 - x): im.putpixel((xx, y), c + (255,))
    for xx in (2, 14, W - 3, W - 15): im.putpixel((xx, y), rgb('#2a0a08') + (255,)) if 1 < y < H - 2 else None
for y0 in (8, 9, 10, H - 11, H - 10, H - 9): d.line([15, y0, W - 16, y0], fill=rgb({8: '#5a3a1c', 9: '#c89a4a', 10: '#7a5228', H - 11: '#7a5228', H - 10: '#c89a4a', H - 9: '#5a3a1c'}[y0]) + (255,))
m.tex('gui/sprites/scroll', im); m.json('assets/akujo_map/textures/gui/sprites/scroll.png.mcmeta', {'gui': {'scaling': {'type': 'nine_slice', 'width': 64, 'height': 64, 'border': {'left': 16, 'right': 16, 'top': 12, 'bottom': 12}}}})
# Selos dos lugares (20x20, na ordem usada pela tela)
from gen_core import CL
def seal(bg, fn): i = Icon(20, 10); i.oval(.5, .5, 19.5, 19.5, [(0, '#5a3418'), (1, '#2e180a')]); i.oval(1.6, 1.6, 18.4, 18.4, [(0, '#f8e4b0'), (1, '#d8b070')]); i.oval(2.8, 2.8, 17.2, 17.2, [(0, light(bg, .25)), (1, dark(bg, .15))]); fn(i); return i.out(None)
def house(roof, wall='#f8ecd0', n=1):
    def f(i):
        for k in range(n): y = 14.6 - k * 4.2; s_ = 1 - k * .22; i.rect(10 - 3.6 * s_, y - 3.4, 10 + 3.6 * s_, y, [(0, wall), (1, dark(wall, .15))]); i.poly([(10 - 6.4 * s_, y - 2.8), (10 - 2.4 * s_, y - 6), (10 + 2.4 * s_, y - 6), (10 + 6.4 * s_, y - 2.8)], [(0, light(roof, .2)), (1, dark(roof, .2))])
    return f
mot = lambda k, a, b: (lambda i: i.motif(k, 10, 10.4, 5, a, b))
def tori(i): [i.rect(x, 6, x + 1.8, 15.5, [(0, '#e04a3a'), (1, '#a01c18')]) for x in (6, 12.2)]; i.rect(4, 4.6, 16, 6.6, [(0, '#2a1a1a'), (1, '#c03028')]); i.rect(5.2, 8, 14.8, 9.4, [(0, '#e04a3a'), (1, '#a01c18')])
def bed(i): i.rect(4.4, 9, 15.6, 14, [(0, '#f8f0e0'), (1, '#c83a30')], 1); i.rect(4.4, 6.4, 7, 14.8, [(0, '#8a5a30'), (1, '#5a3418')]); i.motif('flame', 13, 6.6, 2.4, '#ffb040', '#fff0b0')
def swords(i): i.line([(5.4, 14.8), (14, 5.4)], '#f0f4f8', 1.7); i.line([(14.6, 14.8), (6, 5.4)], '#d0d8e0', 1.7); i.line([(5, 12.4), (8, 15)], '#e0b040', 1.4); i.line([(15, 12.4), (12, 15)], '#e0b040', 1.4)
def cup(i): i.poly([(5, 8), (15, 8), (13, 14.6), (7, 14.6)], [(0, '#ffffff'), (1, '#a8c8b8')]); i.oval(5.4, 6.8, 14.6, 9.6, [(0, '#c8d87a'), (1, '#8aa040')]); [i.line([(x, 6), (x + .8, 4)], '#ffffff', .9) for x in (8.4, 11.4)]
def book(i): i.poly([(4, 6), (10, 7.4), (10, 15), (4, 13.6)], [(0, '#fff8e4'), (1, '#e0cc9c')]); i.poly([(16, 6), (10, 7.4), (10, 15), (16, 13.6)], [(0, '#f4e8c8'), (1, '#c8b080')]); [i.line([(5.2, y), (8.8, y + .8)], '#6a5a4a', .6) for y in (8.4, 10.2, 12)]
def rice(i): [i.line([(10, 16), (10 + k * 2.6, 6)], '#d8a830', 1) for k in (-1, 0, 1)]; [i.oval(9 + k * 2.9, 4 + j * 1.9, 11 + k * 2.9, 6.4 + j * 1.9, [(0, '#fff0a0'), (1, '#d09a28')]) for k in (-1, 0, 1) for j in range(3)]
icons = [seal('#c03028', house('#e8b040', n=2))] + [seal(CL[k][0] if k != 'gen' else '#5a6a88', mot(mt, '#fffbe8' if k != 'kin' else '#b07a20', '#ffe090' if k != 'kin' else '#fff8e0')) for k, mt in (('kou', 'peony'), ('shu', 'flame'), ('kin', 'flower'), ('ran', 'bamboo'), ('gen', 'wave'))]
icons += [seal('#b8783a', bed), seal('#8ac0d0', tori), seal('#a8b858', rice), seal('#7a5ab0', house('#d8403a', n=3)), seal('#9ab868', house('#8a6a3a')), seal('#d8a850', swords), seal('#8a7a6a', house('#4a4450', '#b8a890')), seal('#f0b8c8', mot('peony', '#e0567a', '#fff0c0')), seal('#a8c8a0', cup), seal('#6a8ad0', book), seal('#3a88b0', mot('dragon', '#ffe898', '#ffffff')), seal('#5a2a70', mot('butterfly', '#d08aff', '#ff5a7a'))]
icons += [seal('#c8a040', house('#8a5a2a')), seal('#6a2a24', mot('flame', '#ff9a3a', '#ffe08a')), seal('#f0e0b0', mot('coin', '#c89a2a', '#fff8d8')), seal('#8a6ac0', mot('bamboo', '#a8e0a0', '#e8d0ff')), seal('#6a94b8', mot('cloud', '#ffffff', '#d8f0ff'))]
icons += [seal(a, mot(k, b, c)) for a, k, b, c in (('#8a1e18', 'flame', '#fff0dc', '#ffb040'), ('#2a0a0a', 'flame', '#ff5a2a', '#ffd070'), ('#2a1230', 'butterfly', '#e0b030', '#ff5a7a'), ('#1e1e3e', 'cloud', '#a88af0', '#ffe090'), ('#3a6ab0', 'flower', '#ffffff', '#c8e8ff'))]
sheet = Image.new('RGBA', (120, 100)); [sheet.paste(ic, (i % 6 * 20, i // 6 * 20)) for i, ic in enumerate(icons)]; m.tex('gui/icons', sheet)
for l in '''key.akujo.map|Abrir o Mapa do Reino|Open the Map of the Realm
tooltip.akujo.realm_map|Leve-o consigo: ele se desenha conforme você explora|Carry it with you: it draws itself as you explore
msg.akujo.no_realm|Este mundo não tem o reino. Crie um mundo novo para explorá-lo.|This world has no realm. Create a new world to explore it.
msg.akujo.no_map|Você não está com o Mapa do Reino.|You are not carrying the Map of the Realm.
msg.akujo.arrived|Você chegou ao destino marcado.|You reached the marked place.
msg.akujo.no_fare|A carroça custa %s moedas.|The cart costs %s coins.
msg.akujo.travelled|Você viajou de carroça (%s moedas).|You travelled by cart (%s coins).
notice.akujo.region|Você entrou nesta região|You entered this region
notice.akujo.site|Lugar descoberto|Place discovered
hud.akujo.target|%s: %s passos|%s: %s paces
screen.akujo.mark|Marcar destino|Mark destination
screen.akujo.unmark|Desmarcar|Unmark
screen.akujo.travel|Carroça: %s moedas|Cart: %s coins
screen.akujo.travel_no|Sem carroça aqui|No cart here
screen.akujo.explored|Reino explorado: %s%%   Lugares: %s de %s|Realm explored: %s%%   Places: %s of %s'''.splitlines(): m.tr(*l.split('|'))
m.done(('#b8803a', '#5a2a14', 'cloud', '#fff0c8', '#fff0c8'))
r = Mod('recipes')
i = Icon(); i.rect(5, 3, 27, 29, [(0, '#a83028'), (1, '#5a1014')], 2); i.rect(8, 4.6, 26, 27.4, [(0, '#c84438'), (1, '#7a1a1c')], 1); i.rect(5, 3, 8.6, 29, [(0, '#e0b050'), (1, '#8a5a1a')], 1); i.rect(11.5, 7, 22.5, 16, [(0, '#fff6dc'), (1, '#e8cc94')]); i.motif('peony', 17, 11.6, 3.6, '#c8382c', '#f0c050'); [i.line([(12, y), (22, y)], '#f0c860', 1) for y in (20, 23)]; i.poly([(20, 27), (24, 27), (24, 32), (22, 30), (20, 32)], [(0, '#f0c860'), (1, '#b07a20')])
r.item('compendium', 'Compêndio da Corte', 'Court Compendium', i.out('#2a0608')); r.tr('item.akujo_recipes.compendium.short', 'Compêndio', 'Compendium'); r.shapeless('compendium', ['book', 'gold_nugget', 'red_dye'], 'compendium')
for l in '''key.akujo.compendium|Abrir o Compêndio|Open the Compendium
key.akujo.item_recipes|Receita do item sob o cursor|Recipe of hovered item
key.akujo.item_uses|Usos do item sob o cursor|Uses of hovered item
tooltip.akujo.compendium|Todas as receitas do reino. No inventário: Y mostra a receita, U os usos|Every recipe of the realm. In the inventory: Y for recipe, U for uses
screen.akujo.search|Buscar...|Search...
screen.akujo.recipes_tab|Receitas|Recipes
screen.akujo.uses_tab|Usos|Uses
screen.akujo.assemble|Montar|Assemble
screen.akujo.no_uses|Não entra em nenhuma receita conhecida.|Not used in any known recipe.
screen.akujo.no_recipe|Sem receita conhecida. Procure em baús, com mercadores ou derrotando criaturas.|No known recipe. Look in chests, ask merchants or defeat creatures.
screen.akujo.compendium_hint|Escolha um item à esquerda. Clique num ingrediente para ver como fazê-lo; com o botão direito, para que ele serve. Backspace volta.|Pick an item on the left. Click an ingredient to see how to make it; right click for its uses. Backspace goes back.
screen.akujo.cooking|%s s, %s de experiência|%s s, %s experience
screen.akujo.shapeless|Em qualquer posição|Any arrangement
tab.akujo.realm|Do reino|Of the realm
tab.akujo.magic|Magia e talismãs|Magic and talismans
tab.akujo.decor|Construção da corte|Court building
tab.akujo.food|Cozinha e colheita|Kitchen and harvest
tab.akujo.gear|Armas e ferramentas|Weapons and tools
tab.akujo.blocks|Blocos|Blocks
tab.akujo.all|Tudo|Everything
station.akujo.crafting|Bancada|Crafting table
station.akujo.smelting|Fornalha|Furnace
station.akujo.blasting|Alto-forno|Blast furnace
station.akujo.smoking|Defumador|Smoker
station.akujo.campfire_cooking|Fogueira|Campfire
station.akujo.stonecutting|Cortador de pedras|Stonecutter
hint.akujo.qi_crystal|Minere cristais de qi no subsolo, com picareta de ferro ou melhor.|Mine qi crystals underground with an iron pickaxe or better.
hint.akujo.imperial_coin|Ganhe em ofícios (tecla O), missões, baús e com mercadores.|Earn from jobs (O key), quests, chests and merchants.
hint.akujo.essence_curse|Deixada por larvas de kodoku, ratos amaldiçoados e onryō.|Dropped by kodoku larvae, cursed rats and onryō.
hint.akujo.dragon_scale|Deixada pelo Dragão Celestial, no templo da região de Gen.|Dropped by the Celestial Dragon, at the temple in Gen's region.
hint.akujo.lion_fang|Deixada pelo Leão da Provação, na arena da região de Shu.|Dropped by the Trial Lion, at the arena in Shu's region.
hint.akujo.queen_chitin|Deixada pela Rainha Kodoku, no santuário da região de Gen.|Dropped by the Kodoku Queen, at the shrine in Gen's region.
hint.akujo.rice|Plante mudas de arroz em terra arada. As mudas saem da grama.|Plant rice seeds on farmland. Seeds come from grass.
hint.akujo.tea_leaves|Plante mudas de chá em terra arada. As mudas saem da grama.|Plant tea seeds on farmland. Seeds come from grass.
hint.akujo.chrysanthemum|Plante mudas de crisântemo em terra arada. As mudas saem da grama.|Plant chrysanthemum seeds on farmland. Seeds come from grass.'''.splitlines(): r.tr(*l.split('|'))
r.done(('#a83028', '#4a0c12', 'flower', '#ffe8b0', '#f0c050'))
