"""Montarias: textos, comidas preferidas, saques e o apito."""
from pack import *
m = Mod('mounts'); A, H = 'akujo_mounts:', 'akujo_harvest:'
N = dict(unicorn=('Unicórnio', 'Unicorn', ['golden_carrot', H + 'jade_melon', H + 'amber_grape', 'golden_apple']), kirin=('Kirin', 'Kirin', [H + 'millet', H + 'kabocha', H + 'rice', 'golden_apple']), ember_steed=('Corcel de Brasa', 'Ember Steed', ['blaze_powder', H + 'fire_pepper', H + 'blood_tomato']),
         snow_wolf=('Lobo da Neve', 'Snow Wolf', ['cooked_mutton', 'mutton', 'beef', 'cooked_beef', 'salmon', 'cooked_salmon']), moss_stag=('Cervo de Musgo', 'Moss Stag', [H + 'indigo_berry', H + 'moon_bean', 'sweet_berries', 'moss_block']), celestial_crane=('Grou Celestial', 'Celestial Crane', ['cod', 'salmon', 'tropical_fish', H + 'rice']))
for k, (a, b, f) in N.items():
    m.tr('entity.akujo_mounts.' + k, a, b); m.tr(f'item.akujo_mounts.{k}_spawn_egg', 'Convocar: ' + a, 'Spawn: ' + b); m.asset(f'models/item/{k}_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'}); m.tag('item', k + '_food', [x if ':' in x else 'minecraft:' + x for x in f], 'akujo_mounts')
    m.data('loot_table/entities/' + k, {'type': 'minecraft:entity', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:feather' if 'crane' in k else 'minecraft:leather'}]}]})
i = Icon(); i.poly([(5, 20), (22, 5), (28, 10), (12, 27)], [(0, '#b8f4d0'), (.5, '#4ab888'), (1, '#1e6a4e')]); [i.oval(x, y, x + 3, y + 3, [(0, '#0e3a2a'), (1, '#0e3a2a')]) for x, y in ((12, 17), (16, 13), (20, 9.5))]; i.line([(8, 24), (3, 29), (7, 31)], '#d83a4a', 1.4); i.motif('flower', 26, 7, 3.4, '#f0c850', '#fff0b0')
m.item('jade_whistle', 'Apito de Jade', 'Jade Whistle', i.out('#0a2a1e')); m.shaped('jade_whistle', ['  E', ' B ', 'S  '], {'E': 'emerald', 'B': 'bamboo', 'S': 'string'}, 'jade_whistle')
for l in '''itemGroup.akujo_mounts|Akujo: Montarias|Akujo: Mounts
tooltip.akujo.whistle|Chama a sua montaria mais próxima|Calls your nearest mount
msg.akujo.no_mount|Nenhuma montaria sua ouviu o apito|None of your mounts heard the whistle
msg.akujo.mount_comes|%s vem até você|%s comes to you'''.splitlines(): m.tr(*l.split('|'))
m.done(('#6ab0d8', '#2a4a7a', 'cloud', '#ffffff', '#ffe0a0'))
