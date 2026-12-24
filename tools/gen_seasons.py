"""Estações e Céus: chuvas e neves de cada região, partículas, ícones e textos."""
import math, random, sys
from pack import *
import pixel as px
m = Mod('seasons')
# ---------- Chuva e neve, 64x256
SK = {'plain': (('#5a78d0', '#a8c0f0'), ('#ffffff', '#dfe8f8')), 'kou': (('#d8942a', '#ffe48a'), ('#fff2c0', '#f0c860')), 'shu': (('#c83a18', '#ffb04a'), ('#ff9a3a', '#ffe08a')), 'kin': (('#a8b0c8', '#ffffff'), ('#ffe0ea', '#ffffff')), 'ran': (('#5a48b8', '#c0a8ff'), ('#e0d0ff', '#b8a0f0')), 'gen': (('#6aa0d8', '#e8f8ff'), ('#ffffff', '#c0e0ff'))}
for k, (rn, sn) in SK.items():
    r = random.Random(k); im = Image.new('RGBA', (64, 256))
    for i in range({'plain': 80, 'gen': 70}.get(k, 62)):
        x, y, l = r.randrange(64), r.randrange(256), r.randrange(6, 20); c = mix(rn[0], rn[1], r.random())
        for q in range(l): im.putpixel((x, (y + q) % 256), tuple(c) + (int(180 * (q + 2) / (l + 2)),))
        if k in ('kou', 'shu', 'kin') and i % 3 == 0: im.putpixel((x, (y + l) % 256), rgb(rn[1]) + (255,)); im.putpixel(((x + 1) % 64, (y + l) % 256), rgb(rn[1]) + (150,))
        if k == 'gen' and i % 2 == 0: [im.putpixel(((x + a) % 64, (y + l + b) % 256), (240, 250, 255, 255)) for a in (0, 1) for b in (0, 1)]
    if k == 'ran':
        for _ in range(16): x, y = r.randrange(62), r.randrange(253); [im.putpixel((x + a, y + b), rgb('#d8b8ff') + (255,)) for a, b in ((0, 1), (1, 0), (1, 1), (2, 1), (1, 2))]
    m.tex('environment/rain_' + k, im)
    im = Image.new('RGBA', (64, 256)); FL = {'plain': ['.x.', 'xxx', '.x.'], 'kou': ['x.x', '.o.', 'x.x'], 'shu': ['.x.', 'xox', 'xxx'], 'kin': ['.xx', 'xox', 'xx.'], 'ran': ['x..', 'xox', '..x'], 'gen': ['x.x.x', '.xxx.', 'xxoxx', '.xxx.', 'x.x.x']}[k]
    for i in range({'gen': 130, 'shu': 46}.get(k, 100)):
        x, y = r.randrange(59), r.randrange(251); s_ = r.random()
        if s_ < .45 and k != 'gen': im.putpixel((x, y), rgb(sn[r.randrange(2)]) + (r.randrange(150, 255),)); continue
        for j, row in enumerate(FL):
            for q, ch in enumerate(row):
                if ch != '.': im.putpixel((x + q, y + j), rgb('#fff8d0' if ch == 'o' else sn[r.randrange(2)]) + (235,))
    m.tex('environment/snow_' + k, im)
# ---------- Partículas 8x8
PT = {
 'ginkgo_leaf': ('#ffd84a', '#c88a1a', ['.xx..xx.', 'xxxxxxxx', 'xxoxxoxx', '.xxooxx.', '..xoox..', '...oo...', '...o....', '..o.....']),
 'maple_leaf': ('#f0582a', '#8a1c18', ['...x....', '.x.x.x..', '.xxxxx..', 'xxxoxxx.', '.xxoxx..', '..xoxx..', '...o....', '...o....']),
 'plum_petal': ('#ffd0de', '#f08aac', ['........', '..xx....', '.xxxx...', '.xxxox..', '..xxoo..', '...xo...', '........', '........']),
 'wisteria_petal': ('#d0b0ff', '#7a50c8', ['........', '..xxx...', '.xxoxx..', '.xo.ox..', '..x.x...', '........', '........', '........']),
 'ember': ('#ffe08a', '#ff7a1a', ['........', '........', '...x....', '..xxo...', '..oxo...', '...o....', '........', '........']),
 'ash': ('#8a8488', '#4a4448', ['........', '..x.....', '..xxo...', '.xxoo...', '...o....', '........', '........', '........']),
 'firefly': ('#f0ff9a', '#9ad83a', ['........', '........', '..oxo...', '..xxx...', '..oxo...', '........', '........', '........']),
 'frost': ('#ffffff', '#a8d8ff', ['...x....', '.x.x.x..', '..oxo...', 'xxxxxxx.', '..oxo...', '.x.x.x..', '...x....', '........']),
 'gold_mote': ('#fff4b0', '#f0b83a', ['........', '...x....', '...o....', '.xoxox..', '...o....', '...x....', '........', '........']),
 'book_page': ('#fff6e0', '#b8a888', ['.xxxxx..', '.xooox..', '.xxxxx..', '.xooxx..', '.xxxxx..', '.xoxxx..', '.xxxxx..', '........'])}
for k, (a, b, g) in PT.items(): m.tex('particle/' + k, px.img(lambda x, y: {'x': a, 'o': b}.get(g[y][x]), 8, 8)); m.asset('particles/' + k, {'textures': ['akujo_seasons:' + k]})
# ---------- Ícones das estações
IC = {'spring': ('plum_petal', '#ffd0de', '#f08aac', '#ffe070'), 'summer': ('sun', '#ffe070', '#f0902a', '#fff8d0'), 'autumn': ('maple_leaf', '#f0702a', '#a82a18', '#ffc050'), 'winter': ('frost', '#ffffff', '#8ac8f8', '#d0ecff')}
G16 = {'spring': ['................', '......xxx.......', '.....xxxxx......', '.....xxoxx......', '..xxx.xox.xxx...', '.xxxxxxoxxxxxx..', '.xxoooxhxooxxx..', '..xxxxhhhxxxx...', '.....xxhxx......', '....xxoxoxx.....', '...xxxoxoxxx....', '...xxox.xoxx....', '...xxx...xxx....', '................', '................', '................'],
 'summer': ['.......x........', '..x....x....x...', '...x.......x....', '.....ooooo......', '....oxxxxxo.....', '...oxxhhxxxo....', 'xx.oxhhxxxxo.xx.', '...oxhxxxxxo....', '...oxxxxxxxo....', '....oxxxxxo.....', '.....ooooo......', '...x.......x....', '..x....x....x...', '.......x........', '................', '................'],
 'autumn': ['.......x........', '......xxx.......', '..x...xhx...x...', '..xx.xxhxx.xx...', '..xxxxxhxxxxx...', '...xxhxhxhxx....', '.xxxxxhhhxxxxx..', '..xxhhhhhhhxx...', '...xxxxhxxxx....', '....xxxhxxx.....', '...xxx.o.xxx....', '.......o........', '.......o........', '......oo........', '................', '................'],
 'winter': ['.......x........', '.....x.x.x......', '......xxx.......', '..x....x....x...', '...x...h...x....', '.x..x..h..x..x..', '..x..x.h.x..x...', 'xxxxhhhhhhhxxxx.', '..x..x.h.x..x...', '.x..x..h..x..x..', '...x...h...x....', '..x....x....x...', '......xxx.......', '.....x.x.x......', '.......x........', '................']}
for k, (_, a, b, h) in IC.items(): m.tex('gui/season_' + k, px.img(lambda x, y: {'x': a if (x + y) % 3 else mix(a, b, .5), 'o': b, 'h': h}.get(G16[k][y][x])))
# ---------- Neve de fogo
r = random.Random(5); P = px.pal('#5a4a4c', 6, .4); m.tex('block/ember_snow', px.img(lambda x, y: ['#ff8a2a', '#ffc850', '#e0481a'][r.randrange(3)] if r.random() < .11 else P[r.choice([1, 2, 2, 3, 3, 4])]))
for i in range(1, 8): m.asset(f'models/block/ember_snow_{i * 2}', {'parent': f'minecraft:block/snow_height{i * 2}', 'textures': {'texture': 'akujo_seasons:block/ember_snow', 'particle': 'akujo_seasons:block/ember_snow'}})
m.asset('models/block/ember_snow_16', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'akujo_seasons:block/ember_snow'}}); m.asset('blockstates/ember_snow', {'variants': {f'layers={i}': {'model': f'akujo_seasons:block/ember_snow_{i * 2}'} for i in range(1, 9)}}); m.asset('models/item/ember_snow', {'parent': 'akujo_seasons:block/ember_snow_2'})
m.data('loot_table/blocks/ember_snow', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:blaze_powder', 'conditions': [{'condition': 'minecraft:random_chance', 'chance': .02}]}]}]}); m.tag('block', 'mineable/shovel', ['akujo_seasons:ember_snow']); m.tag('block', 'replaceable', ['akujo_seasons:ember_snow'])
T = '''season.akujo.spring|Primavera|Spring
season.akujo.summer|Verão|Summer
season.akujo.autumn|Outono|Autumn
season.akujo.winter|Inverno|Winter
hud.akujo.date|%s, dia %s|%s, day %s
banner.akujo.beyond|Além do reino|Beyond the realm
block.akujo_seasons.ember_snow|Neve de Fogo|Fire Snow
sky.akujo.clear|Céu limpo|Clear sky
sky.akujo.rain|Chuva|Rain
sky.akujo.storm|Tempestade|Storm
sky.akujo.snow|Neve|Snow
sky.akujo.wonder|Brisa mansa|Gentle breeze
sky.akujo.kou.clear|Céu limpo|Clear sky
sky.akujo.kou.rain|Chuva dourada|Golden rain
sky.akujo.kou.storm|Tempestade de grãos|Grain storm
sky.akujo.kou.snow|Neve cor de mel|Honey snow
sky.akujo.kou.wonder|Vento dourado|Golden wind
sky.akujo.shu.clear|Céu de brasas|Ember sky
sky.akujo.shu.rain|Chuva de brasas|Ember rain
sky.akujo.shu.storm|Tempestade rubra|Crimson storm
sky.akujo.shu.snow|Neve de fogo|Fire snow
sky.akujo.shu.wonder|Cinzas vivas|Living ashes
sky.akujo.kin.clear|Céu de seda|Silken sky
sky.akujo.kin.rain|Chuva de prata|Silver rain
sky.akujo.kin.storm|Tempestade de prata|Silver storm
sky.akujo.kin.snow|Neve de pétalas|Petal snow
sky.akujo.kin.wonder|Dança das pétalas|Dance of petals
sky.akujo.ran.clear|Céu índigo|Indigo sky
sky.akujo.ran.rain|Chuva de glicínias|Wisteria rain
sky.akujo.ran.storm|Tempestade índigo|Indigo storm
sky.akujo.ran.snow|Neve lilás|Lilac snow
sky.akujo.ran.wonder|Névoa das glicínias|Wisteria mist
sky.akujo.gen.clear|Céu de gelo|Icy sky
sky.akujo.gen.rain|Granizo|Hail
sky.akujo.gen.storm|Tempestade glacial|Glacial storm
sky.akujo.gen.snow|Nevasca|Blizzard
sky.akujo.gen.wonder|Aurora|Aurora'''
for l in T.splitlines(): m.tr(*l.split('|'))
m.done(('#6ab0e0', '#2a4a8a', 'flower', '#ffe0ea', '#ffe070'))
