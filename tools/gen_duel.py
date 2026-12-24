"""Textos, ícone e receita da Arte do Duelo."""
from pack import *
m = Mod('duel')
i = Icon(); i.oval(7, 15, 25, 31, [(0, '#f8d890'), (.5, '#c8782a'), (1, '#6a3010')]); i.oval(10, 7, 22, 18, [(0, '#ffe8b0'), (.6, '#d08a38'), (1, '#8a4a1a')]); i.rect(14, 2, 18, 8, [(0, '#5a3018'), (1, '#2a1408')], 1); i.line([(9, 16), (23, 16)], '#d8283a', 2.4); i.line([(22, 16), (26, 22)], '#d8283a', 1.4); i.motif('flower', 16, 23, 4.6, '#7cf0b8', '#e8fff4'); i.line([(11, 20), (10, 26)], '#fff4d0', 1.2)
m.item('spirit_gourd', 'Cabaça de Orvalho', 'Dew Gourd', i.glow('#7cf0b8', 1.6, 110).out('#2a140c'))
for l in '''key.akujo.guard|Guarda (no instante certo, apara)|Guard (just in time, parries)
key.akujo.lock|Travar a mira no inimigo|Lock on to enemy
duel.akujo.cue1|Aparado!|Parried!
duel.akujo.cue2|Esquiva perfeita!|Perfect dodge!
duel.akujo.cue3|Guarda quebrada|Guard broken
duel.akujo.cue4|Golpe fatal!|Critical blow!
msg.akujo.gourd_empty|A cabaça está vazia. Durma ou vença um chefe para enchê-la|The gourd is empty. Sleep or defeat a boss to refill it
tooltip.akujo.gourd|Goles: %s de %s|Sips: %s of %s
tooltip.akujo.gourd2|Cura e devolve vigor. Enche ao dormir ou ao vencer um chefe|Heals and restores vigor. Refills when you sleep or defeat a boss'''.splitlines(): m.tr(*l.split('|'))
m.shaped('spirit_gourd', ['SGS', 'G G', 'GQG'], {'S': 'string', 'G': 'pumpkin', 'Q': 'akujo_core:qi_crystal'}, 'spirit_gourd')
m.done(('#3a9a68', '#123a2a', 'flower', '#ffe898', '#ffffff'))
