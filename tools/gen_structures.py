from pack import *
m = Mod('structures')
import glob, shutil
for d_ in ('structure', 'structure_set'): shutil.rmtree(m.path(f'data/akujo_structures/worldgen/{d_}/x')[:-2], ignore_errors=True)
shutil.rmtree(m.path('data/akujo_structures/tags/worldgen/biome/x')[:-2], ignore_errors=True)
def struct(n, layout, biomes, placement, clan='', slope=16, adapt='beard_box', site=''):
    m.data(f'worldgen/structure/{n}', {'type': 'akujo_structures:court', 'biomes': biomes, 'spawn_overrides': {}, 'step': 'top_layer_modification', 'terrain_adaptation': adapt, 'layout': layout, 'clan': clan, 'max_slope': slope, 'site': site})
    m.data(f'worldgen/structure_set/{n}', {'structures': [{'structure': f'akujo_structures:{n}', 'weight': 1}], 'placement': placement})
# Dentro do reino: a planta decide o lugar
for n, layout, clan in [('maiden_court', 'maiden_court', '')] + [(f'residence_{c}', 'residence', c) for c in ('kou', 'shu', 'kin', 'ran', 'gen')] + [('rest_stop', 'rest', 'kou'), ('wayside_shrine', 'wayside', ''), ('watermill', 'watermill', 'kou'), ('ember_springs', 'ember_springs', 'shu'), ('moon_pavilion', 'moon_pavilion', 'kin'), ('wisteria_treehouse', 'wisteria_treehouse', 'ran'), ('ice_lodge', 'ice_lodge', 'gen'), ('farmstead', 'farmstead', 'kou'), ('qixi_tower', 'tower', ''), ('southern_village', 'southern_village', ''), ('lion_arena', 'arena', ''), ('shu_storehouse', 'storehouse', ''), ('peony_stage', 'stage', 'kin'), ('tea_house', 'teahouse', ''), ('great_library', 'library', 'ran'), ('dragon_temple', 'dragon', ''), ('cursed_shrine', 'cursed', '')]:
    struct(n, layout, '#akujo_realm:realm', {'type': 'akujo_realm:site', 'site': n}, clan, 90, 'none' if layout == 'dragon' else 'beard_box', n)
# Além do mar: construções soltas, sorteadas
ANY = '#c:is_plains #c:is_forest #c:is_savanna #c:is_desert #c:is_taiga #c:is_jungle'
for n, layout, bio, sp, sep, salt, slope in (('wild_shrine', 'wayside', ANY, 20, 8, 71120403, 14), ('wild_tea_house', 'teahouse', ANY, 28, 10, 71120404, 14), ('wild_cursed_shrine', 'cursed', '#c:is_swamp #c:is_taiga minecraft:dark_forest', 44, 16, 71120401, 16), ('wild_dragon_temple', 'dragon', '#c:is_mountain', 44, 16, 71120402, 60)):
    m.data(f'tags/worldgen/biome/has_{n}', {'values': [b if b[0] == '#' or ':' in b else 'minecraft:' + b for b in bio.split()]}); struct(n, layout, f'#akujo_structures:has_{n}', {'type': 'minecraft:random_spread', 'spacing': sp, 'separation': sep, 'salt': salt}, '', slope, 'none' if layout == 'dragon' else 'beard_thin')
# Baús
C, H, D, B = 'akujo_core:', 'akujo_harvest:', 'akujo_decor:', 'akujo_bestiary:'
def e(i, w=1, a=1, b=1): return {'type': 'minecraft:item', 'name': i if ':' in i else 'minecraft:' + i, 'weight': w, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}]}
SC = [C + 'scroll_' + x for x in 'crimson_flame phoenix_burst messenger_flame earth_guard seismic_pulse golden_blades resonance spring_breeze binding_roots water_step ice_mirror purification'.split()]
def chest(n, *pools): m.data('loot_table/chests/' + n, {'type': 'minecraft:chest', 'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': a, 'max': b}, 'entries': es, **({'conditions': [{'condition': 'minecraft:random_chance', 'chance': ch}]} if ch < 1 else {})} for a, b, ch, es in pools]})
food = [e(H + x, 6, 2, 6) for x in ('rice', 'tea_leaves', 'mantou', 'dango', 'chrysanthemum')]; seeds = [e(H + x + '_seeds', 5, 2, 6) for x in ('rice', 'tea', 'ginger', 'radish', 'sweet_potato', 'chrysanthemum')]
chest('court', (4, 7, 1, [e(C + 'imperial_coin', 12, 5, 16), e('gold_ingot', 8, 2, 6), e(C + 'qi_crystal', 8, 2, 6), e(C + 'qi_elixir', 5, 1, 3), e(C + 'purifying_talisman', 5, 1, 4), e('diamond', 3, 1, 3), e('book', 5, 1, 3)]), (1, 1, .6, [e(x) for x in SC]), (1, 1, .15, [e(C + 'exorcist_bow')]))
chest('residence', (3, 6, 1, [e(C + 'imperial_coin', 10, 3, 10), e(C + 'medicinal_tea', 8, 1, 3), e(C + 'talisman_paper', 8, 2, 6), e('silk_touch' if 0 else 'string', 6, 3, 8), e('gold_ingot', 5, 1, 4)] + food), (1, 1, .35, [e(x) for x in SC]))
chest('village', (3, 6, 1, food + seeds + [e(C + 'imperial_coin', 6, 1, 5), e('bread', 6, 1, 4), e('iron_ingot', 4, 1, 4)])); chest('storehouse', (3, 5, 1, seeds + [e('string', 5, 2, 6), e('cobweb', 4, 1, 3), e(C + 'imperial_coin', 5, 1, 6), e('candle', 5, 1, 4)]), (1, 1, .5, [e(C + 'scroll_butterfly_rat_swap', 1), e(C + 'scroll_messenger_flame', 3)]))
chest('tower', (4, 6, 1, [e(C + 'imperial_coin', 10, 5, 14), e(C + 'qi_crystal', 8, 2, 5), e('firework_rocket', 8, 4, 12), e('emerald', 6, 2, 5), e(D + 'lantern_violet', 6, 2, 4)]), (1, 1, .7, [e(x) for x in SC])); chest('arena', (4, 7, 1, [e(C + 'imperial_coin', 10, 8, 20), e('iron_ingot', 8, 3, 8), e('golden_apple', 4, 1, 2), e('diamond', 4, 1, 3), e('saddle', 4)]), (1, 1, 1, [e(B + 'trial_bell')]))
chest('cursed', (4, 7, 1, [e(C + 'essence_curse', 10, 2, 6), e(C + 'kodoku_jar', 7, 1, 3), e(C + 'imperial_coin', 8, 6, 18), e(C + 'purifying_talisman', 7, 2, 5), e('diamond', 4, 1, 3)]), (1, 1, 1, [e(C + 'scroll_purification', 2), e(C + 'scroll_butterfly_rat_swap'), e(C + 'exorcist_bow')])); chest('dragon', (5, 8, 1, [e(C + 'imperial_coin', 10, 10, 30), e(C + 'qi_crystal', 8, 4, 10), e('diamond', 6, 2, 5), e(C + 'qi_elixir', 6, 1, 4), e('golden_apple', 4, 1, 3)] + [e(C + 'essence_' + k, 3, 2, 4) for k in ('kou', 'shu', 'kin', 'ran', 'gen')]), (1, 1, .5, [e(B + 'dragon_incense')]))
chest('shrine', (2, 4, 1, food + [e(C + 'talisman_paper', 8, 1, 4), e(C + 'imperial_coin', 6, 1, 6), e(C + 'purifying_talisman', 5, 1, 2)]))
chest('rest', (3, 6, 1, food + [e('bread', 6, 1, 4), e(C + 'imperial_coin', 6, 1, 6), e(C + 'medicinal_tea', 5, 1, 2), e('torch', 5, 3, 9), e('lead', 2)]))
chest('library', (4, 7, 1, [e('book', 10, 2, 5), e('paper', 8, 4, 12), e('ink_sac', 6, 2, 5), e(C + 'talisman_paper', 7, 2, 6), e('experience_bottle', 4, 1, 4)]), (1, 2, 1, [e(x) for x in SC]))
m.done(('#d89a2a', '#7a3a10', 'cloud', '#fff4c8', '#fff4c8'))
