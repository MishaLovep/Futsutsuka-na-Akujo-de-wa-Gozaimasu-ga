"""Chefes dos cinco clãs, em blocos. Usado por gen_rigs.py."""
from rig import *
def P(**k): return k

def build(biped, R):
    # Ibaraki-dōji: oni de um braço só, com o outro feito de fogo
    sk = '#5e4a78'; FL = flame('#fff0a0', '#ff9a2a', '#d83a14'); HR = hair('#f4eef8', '#b8a0d0', 3)
    r, lh, ty = biped('ibaraki', dict(leg=(5, 13), torso=(13, 14, 8), arm=(5, 17), head=(9, 9, 9), body=skin(sk, 1), legm=cloth('#8a1a2a', '#4a0a18', '#e8b040', 'flame', '#ff8a3a'), shinm=skin(sk), armm=skin(sk), headm=skin('#6a5486'), face=dict(front=(0, 2, ['.RR...RR.', 'RRKR.RKRR', '.YYK.KYY.', '.YK...KY.', '...RRR...', '.WKKKKKW.', '..KWKWK..'], P(R='#d8304a', K='#1a0818', Y='#ffd83a', W='#fffbe8')))), 256)
    r.cube('foreR', (-9 - 2.5, ty - 18, -3.5), (7, 9, 7), FL, .2); r.cube('armR', (-11, ty - 9, -3), (6, 8, 6), FL, .3); [r.cube('foreR', (x, ty - 21, z), (2, 4, 2), FL) for x, z in ((-11, -2), (-8.5, 1), (-6.5, -2.5))]
    r.cube('head', (-5, ty + 7, -5), (10, 3, 9), HR, .3); r.cube('head', (-5, ty - 1, -6), (10, 10, 4), HR, .3); r.bone('hair', 'head', (0, ty + 7, -5)); r.cube('hair', (-6, ty - 13, -9), (12, 21, 4), HR); r.bone('hair2', 'hair', (0, ty - 12, -7)); r.cube('hair2', (-4, ty - 24, -8), (8, 13, 3), HR)
    r.cube('head', (2, ty + 9, 1), (3, 6, 3), horn('#ff9a6a', '#7a1a2a')); r.cube('head', (3, ty + 15, 0), (2, 5, 2), horn('#ffe0a0', '#d85a3a')); r.cube('head', (-5, ty + 9, 1), (3, 3, 3), horn('#c86a5a', '#6a1a2a')); r.pair('head', (4, ty - 1, 0), (2, 7, 3), HR)
    r.cube('torso', (-7, 13, -4.5), (14, 4, 9), cloth('#d83a3a', '#8a1420', '#f0c050', rows=1), .4); r.cube('hips', (-7, 5, -5), (14, 9, 10), cloth('#a82030', '#5a0c1a', '#f0b848', 'flame', '#ffb04a')); r.pair('torso', (2, 15, 4), (2, 10, 1), cloth('#f0e8e0', '#b8a898')); r.bone('beads', 'torso', (0, ty, 0)); [r.cube('beads', (x - 1.5, y, 3.6), (3, 3, 2), solid(c, .4, True)) for x, y, c in ((-5, ty - 4, '#f0c050'), (-2, ty - 6, '#3a1a4a'), (2, ty - 6, '#3a1a4a'), (5, ty - 4, '#f0c050'))]
    r.cube('foreL', (5.5, ty - 14, -3.5), (7, 5, 7), metal('#c89030')); r.pair('shin{}', (.6, 1, -3.2), (6, 4, 6), cloth('#e8e0d8', '#a89888', rows=1), .1); R['ibaraki'] = r

    # Namazu: bagre de pedra e musgo
    BD = scales('#5a6e78', '#2e3c48', None, '#8ab0b0'); BL = scales('#e0cc98', '#b89a5a'); MS = fur('#5a9a48', '#35682e', tip='#8ac860')
    r = Rig('namazu', 256); r.bone('root'); r.bone('body', 'root', (0, 9, 0)); r.cube('body', (-12, 3, -14), (24, 15, 26), BD); r.cube('body', (-11, 1, -13), (22, 4, 25), BL); r.cube('body', (-10, 17, -11), (20, 3, 20), BD)
    r.bone('head', 'body', (0, 9, 11)); r.cube('head', (-15, 2, 10), (30, 13, 15), BD, front=(3, 3, ['.YYY................YYY.', 'YYKKY..............YKKYY', 'YYKKY..............YKKYY', '.YYY................YYY.'], P(Y='#ffd040', K='#1a1420'))); r.cube('head', (-13, 14, 11), (26, 3, 11), BD); r.bone('jaw', 'head', (0, 3, 13)); r.cube('jaw', (-14, -1, 12), (28, 4, 14), BL); r.cube('head', (-13, 1, 24), (26, 2, 1), solid('#8a3a4a'))
    for s, q in (('L', 1), ('R', -1)): r.bone('whisker' + s, 'head', (13 * q, 7, 24), (0, 40 * q, 0)); r.cube('whisker' + s, (12 if q > 0 else -14, 6, 24), (2, 2, 16), solid('#c89a5a')); r.bone('whisk2' + s, 'whisker' + s, (13 * q, 7, 40), (30, 10 * q, 0)); r.cube('whisk2' + s, (12.5 if q > 0 else -13.5, 6.5, 40), (1, 1, 16), solid('#e8c078'))
    r.bones2('fin{}', 'body', (12, 5, 6), (0, -20, -18)); r.pair('fin{}', (12, 4, 0), (13, 2, 9), scales('#d88a3a', '#8a4a1a')); r.bone('dorsal', 'body', (0, 19, -2)); r.cube('dorsal', (-1, 19, -9), (2, 10, 14), scales('#e09a3a', '#9a4a1a')); r.cube('dorsal', (-1, 27, -11), (2, 6, 6), scales('#f0b04a', '#b05a1a'))
    [r.cube('body', q, s, MS) for q, s in (((-11, 18, -8), (8, 3, 9)), ((3, 19, -3), (7, 3, 8)), ((-5, 19, 5), (8, 2, 5)))]; ST = solid('#8a8a84', 1.4); [r.cube('body', q, s, ST) for q, s in (((4, 20, -10), (6, 7, 6)), ((-9, 20, -2), (5, 5, 5)), ((-2, 20, -12), (5, 4, 4)))]
    r.bone('tail', 'body', (0, 9, -13)); r.cube('tail', (-8, 3, -26), (16, 12, 14), BD); r.cube('tail', (-7, 1, -25), (14, 3, 13), BL); r.bone('tail2', 'tail', (0, 9, -26)); r.cube('tail2', (-5, 4, -38), (10, 9, 13), BD); r.bone('tail3', 'tail2', (0, 9, -38)); r.cube('tail3', (-1, -2, -52), (2, 22, 15), scales('#e09a3a', '#8a3a14')); R['namazu'] = r

    # Musha Dourado: armadura vazia
    GD = metal('#f0c048'); BK = cloth('#2a2430', '#14101a', '#e8b840', rows=2); RD = cloth('#a81c28', '#5e0c18', '#f0c860', 'flower', '#ffe098'); VD = solid('#120a16', .3)
    r, lh, ty = biped('musha', dict(leg=(5, 14), torso=(12, 14, 7), arm=(5, 15), head=(8, 8, 8), body=BK, legm=BK, shinm=GD, armm=RD, forem=GD, headm=VD, face=dict(front=(0, 1, ['........', '.CC..CC.', '.WC..CW.', 'GG....GG', 'GRRRRRRG', '.GWGGWG.', '..GGGG..'], P(C='#6af0ff', W='#ffffff', G='#c89030', R='#8a1420')))), 256)
    r.cube('torso', (-6, 20, -3.5), (12, 8, 7), GD, .6); r.cube('torso', (-6, 14, -3.5), (12, 5, 7), RD, .5); r.cube('torso', (-3, 21, 4), (6, 5, 1), metal('#fff0b0')); r.cube('hips', (-7, 7, -4.5), (14, 7, 9), RD, .2); [r.cube('hips', (x, 5, z), (5, 8, 1), GD) for x, z in ((-7, 4.6), (2, 4.6), (-7, -5.6), (2, -5.6))]; r.pair('hips', (7, 5, -3.5), (1, 8, 7), GD)
    r.pair('arm{}', (5.4, ty - 9, -4), (7, 9, 8), GD); r.pair('arm{}', (5.2, ty - 11, -4.2), (8, 2, 8), RD); r.cube('head', (-5, ty + 5, -5), (10, 4, 10), GD, .2); r.cube('head', (-4, ty + 9, -4), (8, 2, 8), GD); r.cube('head', (-6, ty + 4, -6), (12, 2, 11), metal('#c88a28')); r.cube('head', (-6, ty - 1, -6), (12, 6, 3), BK, .2); r.pair('head', (4.5, ty, -4), (2, 5, 7), RD)
    r.bones2('ant{}', 'head', (1, ty + 9, 4), (0, 0, -28)); r.pair('ant{}', (0, ty + 8, 4.5), (2, 9, 1), metal('#ffe48a')); r.pair('ant{}', (1, ty + 16, 4.5), (2, 5, 1), metal('#fff4c0')); r.cube('head', (-1.5, ty + 7, 5), (3, 3, 1), solid('#d82838', .3, True)); r.bone('hair', 'head', (0, ty + 6, -5)); r.cube('hair', (-4, ty - 10, -7), (8, 16, 2), hair('#e8283a', '#7a0c1a', 4))
    r.bone('blade', 'foreR', (-8.5, ty - 14, 1), (78, 0, 0)); r.cube('blade', (-9, ty - 18, .5), (1, 9, 1), cloth('#3a2a5a', '#1a1030')); r.cube('blade', (-10.5, ty - 9, -1), (4, 1, 4), GD); r.cube('blade', (-9, ty - 8, 0), (1, 27, 2), lambda s, x, y, W, H, z: tone('#f4f8ff' if (y + x) % 7 else '#ffe89a', SIDE[s] * .5 + (1.2 if x == 0 else 0))); r.cube('blade', (-9, ty + 19, .5), (1, 2, 1), solid('#ffffff'))
    r.bone('flag', 'torso', (0, ty - 2, -5), (-6, 0, 0)); r.cube('flag', (-.5, ty - 8, -6), (1, 34, 1), wood('#4a2a18')); r.cube('flag', (0, ty + 9, -6), (9, 16, 1), cloth('#c82030', '#7a1018', '#f0c050', 'flower', '#ffe8a0')); r.cube('torso', (5.5, 14, -9), (2, 3, 20), solid('#1a1420', .4, True)); R['musha'] = r

    # Jubokko: a árvore que bebe sangue
    BK_ = wood('#5a3c2c'); DK = wood('#3e2820'); LF = hair('#d8485e', '#7a1430', 0); LG = fur('#c23a54', '#6a1030', tip='#ff8a90', rough=1.6)
    r, lh, ty = biped('jubokko', dict(leg=(7, 11), torso=(16, 22, 13), arm=(6, 26), head=(12, 8, 12), body=BK_, legm=DK, armm=BK_, forem=DK, headm=BK_), 256)
    r.cube('torso', (-7, lh + 7, 6.6), (14, 11, 1), BK_, front=(1, 0, ['KKKK....KKKK', 'KRRK....KRRK', '.KRYK..KYRK.', '..KK....KK..', '............', '...K.KK.K...', '..KKKKKKKK..', '.KRKRKKRKRK.', '.KKKKKKKKKK.', '..K.K..K.K..'], P(K='#1a0a0e', R='#ff3a4a', Y='#ffe080')))
    [r.cube('head', q, s, LG, seed=i) for i, (q, s) in enumerate((((-13, ty + 5, -12), (26, 9, 24)), ((-9, ty + 13, -9), (18, 6, 18)), ((-17, ty + 2, -7), (8, 7, 14)), ((9, ty + 2, -7), (8, 7, 14)), ((-7, ty + 3, 9), (14, 6, 7)), ((-6, ty + 2, -16), (13, 7, 7))))]
    r.bones2('lock{}', 'head', (12, ty + 5, 6)); r.pair('lock{}', (11, ty - 11, 5), (3, 16, 3), LF); r.bone('hair', 'head', (0, ty + 4, -12)); r.cube('hair', (-7, ty - 14, -14), (14, 19, 3), LF)
    for s, q in (('L', 1), ('R', -1)):
        x = 11 * q; [r.cube('fore' + s, (x - 1 + dx, ty - 33, dz), (2, 9, 2), DK, seed=dx + 5) for dx, dz in ((-3, 0), (0, -3), (3, 0), (0, 2))]; r.cube('arm' + s, (x + (3 if q > 0 else -7), ty - 9, -1), (4, 3, 3), DK); r.cube('arm' + s, (x + (4 if q > 0 else -9), ty - 8, -3), (5, 5, 6), LG)
        r.cube('shin' + s, (4.0 * q - 5, 0, -7), (10, 3, 14), DK); r.cube('shin' + s, (4.0 * q + (4 if q > 0 else -9), 0, -2), (5, 2, 4), DK)
    [r.cube('torso', (x, y, z), (2, h_, 1), solid('#e02a40', .5, True)) for x, y, z, h_ in ((-7, lh + 2, 6.7, 6), (5, lh + 1, 6.7, 8), (0, lh, 6.7, 5))]; R['jubokko'] = r

    # Umibōzu: a sombra do mar
    SE = lambda s, x, y, W, H, z: tone(mix('#1a4a8a', '#0a1430', min(1, y / max(1, H) * 1.3)) if y < H * .8 else '#2a7ac0', SIDE[s] * .5 + (2.6 if (x * 3 + y * 5) % 23 == 0 else 0) + (h2(x, y, z) - .5) * .6); WV = lambda s, x, y, W, H, z: '#e8fbff' if y == 0 or y == 1 and h2(x, z) < .5 else tone('#2a8ad8' if (x + y) % 5 else '#6ac8f8', SIDE[s] * .6)
    r, lh, ty = biped('umibozu', dict(leg=(0, 6), torso=(24, 24, 18), arm=(8, 28), head=(18, 13, 16), body=SE, armm=SE, headm=SE, face=dict(front=(2, 5, ['.WWWW....WWWW.', 'WWCCWW..WWCCWW', 'WWCKWW..WWKCWW', '.WWWW....WWWW.'], P(W='#f4ffff', C='#6ae8ff', K='#0a2a5a')))), 256)
    r.cube('head', (-7, ty + 12, -6), (14, 4, 12), SE); r.cube('head', (-4, ty + 15, -3), (8, 2, 6), SE); r.cube('torso', (-14, lh + 6, -10), (28, 12, 20), SE); [r.cube('torso', (x, y, 9.4), (3, 3, 1), ice('#9af0ff', '#2a9ae0')) for x, y in ((-8, lh + 18), (0, lh + 14), (7, lh + 19), (-4, lh + 9))]
    r.bone('skirt', 'hips', (0, 6, 0)); r.cube('skirt', (-15, 1, -12), (30, 7, 24), WV); r.bone('skirt2', 'skirt', (0, 2, 0)); r.cube('skirt2', (-18, -2, -15), (36, 5, 30), WV)
    r.bone('jaw', 'head', (0, ty + 3, 7)); r.cube('jaw', (-6, ty, 7), (12, 2, 2), solid('#04081a')); r.pair('fore{}', (11, ty - 31, -5.5), (10, 6, 11), SE); [r.pair('fore{}', (x, ty - 35, z), (2, 5, 3), SE) for x, z in ((11, 1), (14, 2), (18, 1))]; r.pair('fore{}', (11.5, ty - 24, -4.5), (9, 2, 9), WV, .3)
    R['umibozu'] = r
