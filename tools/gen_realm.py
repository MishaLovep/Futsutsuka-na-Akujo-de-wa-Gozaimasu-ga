"""Biomas, relevo e árvores do reino. Parte dos biomas do jogo (VANILLA aponta para os dados extraídos do jar)."""
import copy, sys
from pack import *
V = (sys.argv[1] if len(sys.argv) > 1 else os.environ['VANILLA']) + '/data/minecraft/worldgen/'
m = Mod('realm'); van = lambda p: json.load(open(V + p + '.json'))
for n, ch in (('continents', 'continents'), ('erosion', 'erosion'), ('ridges', 'ridges')):
    j = van('density_function/overworld/' + n); j['argument'] = {'type': 'akujo_realm:shape', 'channel': ch, 'argument': j['argument']}; m.json(f'data/minecraft/worldgen/density_function/overworld/{n}.json', j)
B = 'akujo_realm:'; NAMES = dict(imperial=('Campos Imperiais', 'Imperial Fields'), kou=('Planícies Douradas de Kou', 'Golden Plains of Kou'), shu=('Colinas Rubras de Shu', 'Crimson Hills of Shu'), kin=('Vales de Ameixeira de Kin', 'Plum Vales of Kin'), ran=('Bosques de Glicínia de Ran', 'Wisteria Woods of Ran'), gen=('Terras Nevadas de Gen', 'Snowlands of Gen'))
preset = van('world_preset/normal'); src = preset['dimensions']['minecraft:overworld']['generator']['biome_source']
preset['dimensions']['minecraft:overworld']['generator']['biome_source'] = {'type': 'akujo_realm:realm', 'base': src, 'biomes': {**{k: B + k for k in NAMES}, 'river': 'minecraft:river', 'frozen_river': 'minecraft:frozen_river', 'beach': 'minecraft:beach'}}
m.json('data/minecraft/worldgen/world_preset/normal.json', preset)
# Árvores com as folhas do mod de decoração
def leaf(n): return {'type': 'minecraft:simple_state_provider', 'state': {'Name': f'akujo_decor:{n}_leaves', 'Properties': {'distance': '7', 'persistent': 'false', 'waterlogged': 'false'}}}
def log(n): return {'type': 'minecraft:simple_state_provider', 'state': {'Name': f'minecraft:{n}_log', 'Properties': {'axis': 'y'}}}
oak = lambda l, lg, h=5: {'type': 'minecraft:tree', 'config': {'decorators': [], 'dirt_provider': {'type': 'minecraft:simple_state_provider', 'state': {'Name': 'minecraft:dirt'}}, 'foliage_placer': {'type': 'minecraft:blob_foliage_placer', 'height': 3, 'offset': 0, 'radius': 2}, 'foliage_provider': leaf(l), 'force_dirt': False, 'ignore_vines': True, 'minimum_size': {'type': 'minecraft:two_layers_feature_size', 'limit': 1, 'lower_size': 0, 'upper_size': 1}, 'trunk_placer': {'type': 'minecraft:straight_trunk_placer', 'base_height': h, 'height_rand_a': 2, 'height_rand_b': 1}, 'trunk_provider': log(lg)}}
cherry = van('configured_feature/cherry')
def ch(l, lg): c = copy.deepcopy(cherry); c['config']['foliage_provider'] = leaf(l); c['config']['trunk_provider'] = log(lg); return c
big = van('configured_feature/cherry'); T = {}
for n, l, lg in (('ginkgo', 'ginkgo', 'oak'), ('maple', 'maple', 'dark_oak'), ('plum', 'plum', 'cherry'), ('wisteria', 'wisteria', 'dark_oak')):
    m.data(f'worldgen/configured_feature/{n}', oak(l, lg)); m.data(f'worldgen/configured_feature/{n}_wide', ch(l, lg))
def place(n, count, extra=0, chance=.1):
    m.data(f'worldgen/placed_feature/{n}_trees', {'feature': {'type': 'minecraft:random_selector', 'config': {'default': {'feature': B + n, 'placement': []}, 'features': [{'chance': .3, 'feature': {'feature': B + n + '_wide', 'placement': []}}]}}, 'placement': [{'type': 'minecraft:count', 'count': {'type': 'minecraft:weighted_list', 'distribution': [{'data': count, 'weight': 9}, {'data': count + extra, 'weight': 1}]}}, {'type': 'minecraft:in_square'}, {'type': 'akujo_realm:clear'}, {'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0}, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'}, {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:would_survive', 'state': {'Name': 'minecraft:oak_sapling', 'Properties': {'stage': '0'}}}}, {'type': 'minecraft:biome'}]})
for a in (('ginkgo', 1, 2), ('maple', 3, 2), ('plum', 2, 2), ('wisteria', 4, 2)): place(*a)
bb = van('placed_feature/bamboo_light'); m.data('worldgen/placed_feature/bamboo', bb)
m.data('worldgen/configured_feature/road', {'type': 'akujo_realm:road', 'config': {}}); m.data('worldgen/placed_feature/road', {'feature': B + 'road', 'placement': []})
def biome(n, base, veg, eff, temp=None, down=None, drop=()):
    b = van('biome/' + base); f = b['features']; v = [x for x in f[9] if x not in drop]
    f[9] = v + [x for x in veg if x not in v]
    b['effects'].update({k: int(x[1:], 16) if isinstance(x, str) and x.startswith('#') else x for k, x in eff.items()})
    if temp is not None: b['temperature'] = temp
    if down is not None: b['downfall'] = down
    m.data('worldgen/biome/' + n, b); m.tr('biome.akujo_realm.' + n, *NAMES[n])
part = lambda t, p: {'options': {'type': t}, 'probability': p}
biome('imperial', 'plains', [B + 'plum_trees'], dict(grass_color='#8fc05a', foliage_color='#86b84e', sky_color='#8cc4ff', fog_color='#dcecff', water_color='#4aa0d8', water_fog_color='#123a5a'), drop=('minecraft:trees_plains', 'minecraft:patch_pumpkin'))
biome('kou', 'sunflower_plains', [B + 'ginkgo_trees'], dict(grass_color='#c8b848', foliage_color='#d0a838', sky_color='#a4ccf4', fog_color='#fff0cc', water_color='#4a9ab8', water_fog_color='#1a3a40'), .8, .4, ('minecraft:trees_plains',))
biome('shu', 'forest', [B + 'maple_trees'], dict(grass_color='#b89a4a', foliage_color='#c8602a', sky_color='#f0b898', fog_color='#ffdcc4', water_color='#3a8a9a', water_fog_color='#2a2a30', particle=part('minecraft:ash', .002)), .9, .3, ('minecraft:trees_birch_and_oak',))
biome('kin', 'meadow', [B + 'plum_trees'], dict(grass_color='#b4cc7a', foliage_color='#c0c878', sky_color='#b8d8ff', fog_color='#fff4ec', water_color='#6ac0d8', water_fog_color='#2a5a6a'), .6, .6, ('minecraft:trees_meadow',))
biome('ran', 'dark_forest', [B + 'wisteria_trees', B + 'bamboo'], dict(grass_color='#4f9a5a', foliage_color='#3f8a5a', sky_color='#88a8f0', fog_color='#ccd4f8', water_color='#3a6ad0', water_fog_color='#101c4a'), .6, .9, ('minecraft:dark_forest_vegetation',))
tg = van('placed_feature/trees_taiga'); tg['placement'].insert(2, {'type': 'akujo_realm:clear'}); m.data('worldgen/placed_feature/gen_trees', tg)
biome('gen', 'snowy_taiga', [B + 'gen_trees'], dict(grass_color='#7a9a96', foliage_color='#5a7a7a', sky_color='#9ab0d8', fog_color='#dce4f4', water_color='#2f4f9a', water_fog_color='#0a1030', particle=part('minecraft:white_ash', .003)), -.4, .5, ('minecraft:trees_taiga',))
j = json.load(open(m.path('data/akujo_realm/worldgen/biome/ran.json'))); j['effects'].pop('grass_color_modifier', None); m.data('worldgen/biome/ran', j)
allb = [B + k for k in NAMES]
m.data('tags/worldgen/biome/realm', {'values': allb + ['minecraft:river', 'minecraft:frozen_river', 'minecraft:beach']})
for t in ('is_overworld', 'has_structure/mineshaft'): m.tag('worldgen/biome', t, allb)
m.tag('worldgen/biome', 'is_plains', [B + 'imperial', B + 'kou', B + 'kin'], 'c'); m.tag('worldgen/biome', 'is_forest', [B + 'shu', B + 'ran']); m.tag('worldgen/biome', 'is_taiga', [B + 'gen'])
SITES = '''maiden_court|Corte das Donzelas|Maiden Court|Corte Imperial|Imperial Court
residence_kou|Sede do Clã Kou|Kou Clan Seat|Clã Kou|Kou Clan
residence_shu|Sede do Clã Shu|Shu Clan Seat|Clã Shu|Shu Clan
residence_kin|Sede do Clã Kin|Kin Clan Seat|Clã Kin|Kin Clan
residence_ran|Sede do Clã Ran|Ran Clan Seat|Clã Ran|Ran Clan
residence_gen|Sede do Clã Gen|Gen Clan Seat|Clã Gen|Gen Clan
rest_stop|Pousada da Estrada|Roadside Inn|Pousada|Inn
wayside_shrine|Santuário do Caminho|Wayside Shrine|Santuário|Shrine
farmstead|Celeiros de Kou|Kou Granaries|Celeiros|Granaries
qixi_tower|Torre do Festival Qixi|Qixi Festival Tower|Torre Qixi|Qixi Tower
southern_village|Aldeia do Sul|Southern Village|Aldeia do Sul|South Village
lion_arena|Arena da Provação|Trial Arena|Arena|Arena
shu_storehouse|Armazém Abandonado|Abandoned Storehouse|Armazém|Storehouse
peony_stage|Palco das Peônias|Peony Stage|Palco|Stage
tea_house|Casa de Chá|Tea House|Casa de Chá|Tea House
great_library|Grande Biblioteca|Great Library|Biblioteca|Library
dragon_temple|Templo do Dragão Celestial|Celestial Dragon Temple|Templo Dragão|Dragon Temple
cursed_shrine|Santuário Amaldiçoado|Cursed Shrine|Amaldiçoado|Cursed'''
for l in SITES.splitlines(): k, a, b, c, d = l.split('|'); m.tr('site.akujo.' + k, a, b); m.tr(f'site.akujo.{k}.short', c, d)
m.tr('sign.akujo.steps', '%s passos', '%s paces')
for a, b in zip('leste sudeste sul sudoeste oeste noroeste norte nordeste'.split(), 'east southeast south southwest west northwest north northeast'.split()): m.tr('sign.akujo.' + a, a, b)
m.done(('#3a8a6a', '#143a3a', 'cloud', '#f0e0a0', '#f0e0a0'))
