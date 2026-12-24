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
# Matas: cada região mistura as árvores do mod de madeiras
import glob
for f_ in glob.glob(m.path('data/akujo_realm/worldgen/configured_feature/*.json')) + glob.glob(m.path('data/akujo_realm/worldgen/placed_feature/*.json')): os.remove(f_)
K = 'akujo_woods:'
def grove(n, count, extra, default, *opts):
    m.data(f'worldgen/placed_feature/{n}_trees', {'feature': {'type': 'minecraft:random_selector', 'config': {'default': {'feature': K + default, 'placement': []}, 'features': [{'chance': c, 'feature': {'feature': K + t, 'placement': []}} for t, c in opts]}}, 'placement': [{'type': 'minecraft:count', 'count': {'type': 'minecraft:weighted_list', 'distribution': [{'data': count, 'weight': 9}, {'data': count + extra, 'weight': 1}]}}, {'type': 'minecraft:in_square'}, {'type': 'akujo_realm:clear'}, {'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0}, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'}, {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:would_survive', 'state': {'Name': 'minecraft:oak_sapling', 'Properties': {'stage': '0'}}}}, {'type': 'minecraft:biome'}]})
grove('imperial', 1, 2, 'plum', ('plum_wide', .25), ('ginkgo', .25), ('sugi', .2))
grove('kou', 1, 2, 'ginkgo', ('ginkgo_wide', .25), ('ginkgo_grand', .08), ('sugi', .25), ('sugi_grand', .06))
grove('shu', 3, 2, 'maple', ('maple_wide', .22), ('maple_lean', .22), ('ember', .22), ('ember_dead', .1))
grove('kin', 2, 2, 'plum', ('plum_wide', .3), ('hinoki', .3), ('hinoki_wide', .2))
grove('ran', 4, 2, 'wisteria', ('wisteria_wide', .28), ('camphor', .2), ('camphor_grand', .07))
grove('gen', 4, 2, 'frost_pine', ('frost_pine_grand', .1), ('black_pine', .25), ('black_pine_wide', .15))
def outcrop(kind, rarity):
    m.data('worldgen/configured_feature/' + kind, {'type': 'akujo_realm:outcrop', 'config': {'kind': kind}}); m.data('worldgen/placed_feature/' + kind, {'feature': B + kind, 'placement': [{'type': 'minecraft:rarity_filter', 'chance': rarity}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR_WG'}, {'type': 'minecraft:biome'}]})
for k_, n_ in (('basalt', 4), ('ember_field', 3), ('hot_spring', 14), ('marble', 9), ('moss', 7), ('ice', 7), ('meadow', 9), ('camp', 60)): outcrop(k_, n_)
ROCKS = dict(imperial=['camp'], kou=['meadow', 'camp'], shu=['ember_field', 'basalt', 'hot_spring', 'camp'], kin=['marble', 'camp'], ran=['moss', 'camp'], gen=['ice', 'camp'])
bb = van('placed_feature/bamboo_light'); m.data('worldgen/placed_feature/bamboo', bb)
m.data('worldgen/configured_feature/road', {'type': 'akujo_realm:road', 'config': {}}); m.data('worldgen/placed_feature/road', {'feature': B + 'road', 'placement': []})
def biome(n, base, veg, eff, temp=None, down=None, drop=()):
    b = van('biome/' + base); f = b['features']; v = [x for x in f[9] if x not in drop]
    f[9] = v + [x for x in veg if x not in v]
    f[8] = f[8] + [B + x for x in ROCKS[n]]
    b['effects'].update({k: int(x[1:], 16) if isinstance(x, str) and x.startswith('#') else x for k, x in eff.items()})
    if temp is not None: b['temperature'] = temp
    if down is not None: b['downfall'] = down
    m.data('worldgen/biome/' + n, b); m.tr('biome.akujo_realm.' + n, *NAMES[n])
part = lambda t, p: {'options': {'type': t}, 'probability': p}
biome('imperial', 'plains', [B + 'imperial_trees'], dict(grass_color='#8fc05a', foliage_color='#86b84e', sky_color='#8cc4ff', fog_color='#dcecff', water_color='#4aa0d8', water_fog_color='#123a5a'), drop=('minecraft:trees_plains', 'minecraft:patch_pumpkin'))
biome('kou', 'sunflower_plains', [B + 'kou_trees'], dict(grass_color='#c8b848', foliage_color='#d0a838', sky_color='#a4ccf4', fog_color='#fff0cc', water_color='#4a9ab8', water_fog_color='#1a3a40'), .8, .4, ('minecraft:trees_plains',))
biome('shu', 'forest', [B + 'shu_trees'], dict(grass_color='#b89a4a', foliage_color='#c8602a', sky_color='#f0b898', fog_color='#ffdcc4', water_color='#3a8a9a', water_fog_color='#2a2a30', ambient_sound='minecraft:ambient.basalt_deltas.loop', additions_sound={'sound': 'minecraft:ambient.basalt_deltas.additions', 'tick_chance': .002}), .9, .3, ('minecraft:trees_birch_and_oak',))
biome('kin', 'meadow', [B + 'kin_trees'], dict(grass_color='#b4cc7a', foliage_color='#c0c878', sky_color='#b8d8ff', fog_color='#fff4ec', water_color='#6ac0d8', water_fog_color='#2a5a6a'), .6, .6, ('minecraft:trees_meadow',))
biome('ran', 'dark_forest', [B + 'ran_trees', B + 'bamboo'], dict(grass_color='#4f9a5a', foliage_color='#3f8a5a', sky_color='#88a8f0', fog_color='#ccd4f8', water_color='#3a6ad0', water_fog_color='#101c4a'), .6, .9, ('minecraft:dark_forest_vegetation',))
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
cursed_shrine|Santuário Amaldiçoado|Cursed Shrine|Amaldiçoado|Cursed
watermill|Moinho d'Água|Watermill|Moinho|Mill
ember_springs|Fontes Termais de Brasa|Ember Hot Springs|Termas|Springs
moon_pavilion|Pavilhão da Lua|Moon Pavilion|Pavilhão|Pavilion
wisteria_treehouse|Casa das Glicínias|Wisteria Treehouse|Casa na Árvore|Treehouse
ice_lodge|Abrigo do Gelo|Ice Lodge|Abrigo|Lodge
lair_kou|Covil da Raposa|Fox Lair|Raposa|Fox
lair_shu|Covil do Rei Oni|Oni King's Lair|Rei Oni|Oni King
lair_kin|Covil da Tecelã|Weaver's Lair|Tecelã|Weaver
lair_ran|Ninho do Tengu|Tengu's Nest|Tengu|Tengu
lair_gen|Trono da Dama da Neve|Snow Lady's Throne|Yuki-onna|Yuki-onna'''
for l in SITES.splitlines(): k, a, b, c, d = l.split('|'); m.tr('site.akujo.' + k, a, b); m.tr(f'site.akujo.{k}.short', c, d)
m.tr('sign.akujo.steps', '%s passos', '%s paces')
for a, b in zip('leste sudeste sul sudoeste oeste noroeste norte nordeste'.split(), 'east southeast south southwest west northwest north northeast'.split()): m.tr('sign.akujo.' + a, a, b)
m.done(('#3a8a6a', '#143a3a', 'cloud', '#f0e0a0', '#f0e0a0'))
