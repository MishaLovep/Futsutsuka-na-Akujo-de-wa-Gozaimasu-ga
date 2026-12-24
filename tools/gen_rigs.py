"""Chefes, criaturas e montarias em blocos."""
import sys
from pack import *
from rig import *
b_ = Mod('bestiary'); R = {}
E3 = ['WI', 'IK']                       # olho 2x2
def P(**k): return k
# ------------------------------------------------ quadrúpedes
def quad(name, body, legs, neck, head, size=128, tail=None, hoof=None, stance=None, ly=None):
    """body=(w,h,l,mat) legs=(w,h,mat) ly=altura do quadril"""
    r = Rig(name, size); w, h, l, bm = body; lw, lh, lm = legs; y = ly or lh
    r.bone('root'); r.bone('body', 'root', (0, y + h / 2, 0)); r.cube('body', (-w / 2, y, -l / 2), (w, h, l), bm)
    sx = w / 2 - lw / 2 - .2; half = lh // 2
    for f, z in (('f', l / 2 - lw / 2 - 1), ('b', -l / 2 + lw / 2 + 1)):
        for s, q in (('l', 1), ('r', -1)):
            n = f + s; r.bone('leg_' + n, 'root', (sx * q, y + 1, z)); r.cube('leg_' + n, (sx * q - lw / 2, y - half, z - lw / 2), (lw, half + 1, lw), lm, .15 if f == 'b' else 0, seed=3 + (q > 0))
            r.bone('shin_' + n, 'leg_' + n, (sx * q, y - half, z)); r.cube('shin_' + n, (sx * q - lw / 2, 0, z - lw / 2), (lw, lh - half, lw), lm, -.15, seed=5 + (q > 0))
            if hoof: r.cube('shin_' + n, (sx * q - lw / 2, 0, z - lw / 2), (lw, 2, lw), hoof, .12, seed=6)
    return r, y + h, l / 2
def face4(P_, l, r_=None): return l
FUR = lambda *a, **k: fur(*a, **k)

# Leão da Provação, um komainu de crina em caracóis
gold, mane, dk = '#e0a848', '#b04a20', '#5a1e14'
r, top, hz = quad('trial_lion', (14, 13, 24, fur(gold, '#b87a30', '#fff0cc')), (6, 13, fur(gold, '#a86a28', tip='#fff0cc')), None, None, 192, ly=12)
r.bone('head', 'body', (0, 22, 12)); r.cube('head', (-6, 17, 12), (12, 11, 10), fur(gold, '#c08a38'), front=(1, 2, ['.BB....BB.', 'BWOK..KOWB', '.OK....KO.', '...nnnn...', '..nNNNNn..', '...nnnn...'], P(B='#7a2a14', W='#fff8e0', O='#ffc020', K='#200808', n='#6a2a20', N='#3a1010')))
r.bone('jaw', 'head', (0, 18, 14)); r.cube('head', (-4, 17, 22), (8, 5, 5), fur('#f4dca0', '#d8a858'), front=(0, 0, ['.NNNNNN.', '..NNNN..', '...NN...'], P(N='#3a1414'))); r.cube('jaw', (-4, 14, 13), (8, 3, 13), fur('#f0d090', '#c89048'), front=(0, 0, ['W.W..W.W'], P(W='#ffffff')))
for x in (-4, 3): r.cube('head', (x, 15, 25), (1, 3, 1), solid('#fffdf0', .2))
r.bone('mane', 'head', (0, 22, 14)); MN = fur(mane, dk, tip='#f08a3a')
r.cube('mane', (-9, 13, 6), (18, 19, 7), MN)
for x, y in ((-11, 26), (-11, 20), (-11, 14), (7, 26), (7, 20), (7, 14), (-6, 31), (2, 31), (-2, 32), (-6, 10), (2, 10)): r.cube('mane', (x, y, 8), (4, 4, 6), MN)
r.pair('mane', (5, 28, 13), (4, 4, 2), fur(gold, mane)); r.cube('body', (-8, 14, 2), (16, 12, 11), MN)
r.bone('tail', 'body', (0, 22, -12), (-35, 0, 0)); r.cube('tail', (-2, 20, -20), (4, 4, 9), fur(gold, mane)); r.bone('tail2', 'tail', (0, 22, -20), (60, 0, 0)); [r.cube('tail2', q, s, MN) for q, s in (((-4, 18, -29), (8, 9, 9)), ((-3, 26, -27), (6, 6, 6)), ((-3, 21, -34), (6, 6, 6)))]
[r.cube('shin_' + n, (x, 0, z), (7, 3, 3), fur(gold, tip='#fff0cc')) for n, x, z in (('fl', .3, 11), ('fr', -7.3, 11), ('bl', .3, -5), ('br', -7.3, -5))]
r.cube('body', (-7, 24, -11), (14, 2, 12), cloth('#b02828', '#701018', '#f0c050', rows=1)); r.cube('body', (-1, 25, -10), (2, 2, 20), MN); R['trial_lion'] = r

# Kitsune de nove caudas
wh, rd = '#fbf4e8', '#d83a2a'
r, top, hz = quad('kyuubi', (11, 11, 25, fur(wh, '#e8d8c0', '#ffffff')), (4, 16, fur(wh, '#ecd8c0', tip='#d8503a')), None, None, 256, ly=15)
r.bone('neck', 'body', (0, 23, 11), (-25, 0, 0)); r.cube('neck', (-4, 20, 8), (8, 13, 8), fur(wh, '#f0e0cc', tip='#ffffff')); r.cube('neck', (-5, 18, 11), (10, 9, 6), fur('#ffffff', '#f4e4d0', tip='#ffd8b0'))
r.bone('head', 'neck', (0, 32, 13), (25, 0, 0)); r.cube('head', (-5, 29, 10), (10, 9, 9), fur(wh, '#f4e8d8'), front=(0, 0, ['...RR.....', '....RR....', '.RR....RR.', 'RYYR..RYYR', '.KYR..RYK.', '..R....R..', 'R........R', '.R......R.'], P(R=rd, Y='#ffd040', K='#201010')), left=(2, 5, ['RR...', '.RRR.', 'RR...'], P(R=rd)), right=(2, 5, ['...RR', '.RRR.', '...RR'], P(R=rd)))
r.cube('head', (-2, 29, 19), (4, 4, 7), fur(wh), front=(1, 0, ['KK'], P(K='#201010'))); r.bone('jaw', 'head', (0, 30, 17)); r.cube('jaw', (-2, 28, 17), (4, 1, 8), fur('#f0d8c8'))
r.bones2('ear{}', 'head', (3.5, 38, 12), (0, 0, -8)); r.pair('ear{}', (2, 37, 11), (4, 7, 2), fur(wh, tip=None), front=(1, 2, ['RR', 'RR', 'RR', 'RR'], P(R='#e8705a'))); r.pair('ear{}', (3, 44, 11), (2, 2, 1), solid(rd))
r.cube('neck', (-5, 25, 7), (10, 2, 10), solid('#c02028', .5), .3); r.cube('neck', (-1, 22, 17), (3, 3, 2), metal('#f0c040'))
for i in range(9):
    a = (i - 4) * 19; n = f't{i}'; e = 46 - abs(i - 4) * 5
    r.bone(n + 'a', 'body', (0, 23, -11), (e, a, 0)); r.cube(n + 'a', (-2, 21, -20), (4, 4, 10), fur(wh, '#f0dcc8'), seed=i); r.bone(n + 'b', n + 'a', (0, 23, -20), (-14, 0, 0)); r.cube(n + 'b', (-3, 20, -31), (6, 6, 12), fur(wh, '#f4dcc4'), seed=i + 20); r.bone(n + 'c', n + 'b', (0, 23, -31), (-16, 0, 0)); r.cube(n + 'c', (-2, 21, -40), (4, 4, 10), fur('#ff9a4a', rd), seed=i + 40); r.cube(n + 'c', (-1, 22, -44), (2, 2, 4), fur('#ffd070', '#ff7a2a'), seed=i + 60)
R['kyuubi'] = r

# ------------------------------------------------ bípedes
def biped(name, H, size=128, z=1):
    """H=dict(leg,torso=(w,h,d),arm=(w,h),head=(w,h,d),mats)."""
    r = Rig(name, size, z); lw, lh = H['leg']; w, h, d = H['torso']; aw, ah = H['arm']; hw, hh, hd = H['head']; gap = H.get('gap', 0)
    r.bone('root'); r.bone('hips', 'root', (0, lh, 0)); r.bone('torso', 'hips', (0, lh, 0)); r.cube('torso', (-w / 2, lh, -d / 2), (w, h, d), H['body'])
    if lw:
        half = lh // 2
        for s, q in (('L', 1), ('R', -1)):
            x = (w / 4 + gap) * q; r.bone('leg' + s, 'hips', (x, lh, 0)); r.cube('leg' + s, (x - lw / 2, lh - half, -lw / 2), (lw, half, lw), H['legm'], seed=2); r.bone('shin' + s, 'leg' + s, (x, lh - half, 0)); r.cube('shin' + s, (x - lw / 2, 0, -lw / 2), (lw, lh - half, lw), H.get('shinm', H['legm']), -.1, seed=3)
    ty = lh + h
    for s, q in (('L', 1), ('R', -1)):
        x = (w / 2 + aw / 2) * q; u = ah // 2; r.bone('arm' + s, 'torso', (x, ty - 1.5, 0)); r.cube('arm' + s, (x - aw / 2, ty - u, -aw / 2), (aw, u, aw), H['armm'], .1, seed=8); r.bone('fore' + s, 'arm' + s, (x, ty - u, 0)); r.cube('fore' + s, (x - aw / 2, ty - ah, -aw / 2), (aw, ah - u, aw), H.get('forem', H['armm']), seed=9)
    r.bone('head', 'torso', (0, ty, 0)); r.cube('head', (-hw / 2, ty, -hd / 2), (hw, hh, hd), H['headm'], **H.get('face', {})); return r, lh, ty

# Yuki-onna
sk, sh_ = '#eaf4ff', '#c8dcf4'; HR = hair('#e4eefc', '#9ab8e0', 3); KM = cloth('#ffffff', '#a8c8f0', '#5a8ad0', 'flake', '#7ab0f0')
r, lh, ty = biped('yuki_onna', dict(leg=(0, 14), torso=(8, 12, 4), arm=(3, 12), head=(8, 8, 8), body=cloth('#ffffff', '#d8e8fa', None, 'flake', '#a8ccf4'), armm=cloth('#ffffff', '#c0d8f6'), forem=skin(sk), headm=skin(sk), face=dict(front=(2, 4, ['BBBB....BBBB', '............', 'LLLL....LLLL', 'WCDL....LDCW', 'WCDL....LDCW', '............', '............', '.....MM.....'], P(B='#a8c4e8', L='#3a5a9a', W='#ffffff', C='#6ae0ff', D='#2a7ac8', M='#7a9ad8')))), 192, 2)
r.cube('head', (-4, ty + 6, -4), (8, 2, 8), hair('#eef6ff', '#c8dcf6'), .4); r.cube('head', (-4, ty, -4), (8, 8, 3), hair('#e8f2ff', '#a8c4e8'), .45); r.pair('head', (3, ty - 1, -2), (1, 9, 6), HR, .4)
r.bone('hair', 'head', (0, ty + 5, -4)); r.cube('hair', (-5, ty - 18, -6), (10, 23, 2), HR); r.bone('hair2', 'hair', (0, ty - 16, -5)); r.cube('hair2', (-4, ty - 30, -6), (8, 14, 1), HR); r.bones2('lock{}', 'head', (4, ty + 3, 3)); r.pair('lock{}', (3, ty - 11, 2), (2, 14, 2), HR)
for x, h_ in ((-4, 3), (-2, 5), (0, 7), (2, 5), (4, 3)): r.cube('head', (x - .5, ty + 8, 1), (1, h_, 1), ice('#d8f6ff', '#6ac0f0'))
r.pair('head', (4, ty + 3, -1), (1, 3, 3), ice('#c8f0ff', '#8ad0f8')); r.cube('torso', (-4, 16, -2), (8, 4, 4), cloth('#4a7ac8', '#2a4a98', '#d8f0ff', rows=1), .45); r.cube('torso', (-3, 15, -5), (6, 6, 2), cloth('#5a8ad8', '#3a5aa8'))
r.bone('skirt', 'hips', (0, 14, 0)); r.cube('skirt', (-5, 7, -3), (10, 7, 6), KM); r.bone('skirt2', 'skirt', (0, 7, 0)); r.cube('skirt2', (-6, 0, -4), (12, 7, 8), KM); r.bone('mist', 'skirt2', (0, 0, 0)); r.cube('mist', (-7, -6, -5), (14, 6, 10), hair('#d8ecff', '#7ab0ea', 5))
r.pair('fore{}', (3, ty - 17, -3), (5, 10, 6), cloth('#ffffff', '#8ab4ec', '#5a8ad0', 'flake', '#7ab0f0')); r.bone('orb', 'root', (0, 30, 9)); r.cube('orb', (-2, 28, 7), (4, 4, 4), ice('#ffffff', '#7ad4ff'))
r.bones2('shard{}', 'root', (13, 30, 0)); r.pair('shard{}', (12, 25, -1), (2, 10, 2), ice('#e8fbff', '#6ac0f0')); R['yuki_onna'] = r

# Shuten-dōji, o rei dos oni
rs = '#c83428'; r, lh, ty = biped('shuten', dict(leg=(8, 15), torso=(20, 18, 12), arm=(8, 22), head=(11, 11, 11), gap=1, body=skin(rs, 1), legm=skin(rs), armm=skin(rs), headm=skin('#d03c2c'), face=dict(front=(0, 2, ['.BBB...BBB.', 'B.BBB.BBB.B', '.YYK...KYY.', '.YKK...KKY.', '....RRR....', '..KKKKKKK..', '.WKWKKKWKW.', '.W.KKKKK.W.', '...bbbbb...'], P(B='#2a0a0a', Y='#ffd830', K='#1a0404', R='#8a1a14', W='#fffbe8', b='#3a1010')))), 256)
HK = hair('#3a1416', '#8a2a1a', 3); r.cube('head', (-6, ty + 9, -6), (12, 4, 12), HK, .3); r.cube('head', (-6, ty - 1, -7), (12, 11, 5), HK, .3); r.bone('hair', 'head', (0, ty + 8, -6)); r.cube('hair', (-8, ty - 14, -10), (16, 22, 5), HK); r.pair('head', (5, ty + 1, -4), (2, 8, 5), HK)
r.pair('head', (2, ty + 12, 1), (3, 5, 3), horn('#ffe8b0', '#8a5a2a')); r.pair('head', (3, ty + 17, 0), (2, 5, 2), horn('#fff6d8', '#d8a860')); r.cube('head', (-2, ty - 3, 4), (4, 3, 2), HK)
TG = lambda s, x, y, W, H, z: tone('#2a1608' if (x + int(h2(y // 2, z) * 3) + (y // 3) * 2) % 6 < 2 else '#e8a030', SIDE[s] + (h2(x, y, z) - .5))
r.cube('hips', (-11, 9, -7), (22, 7, 14), TG); r.cube('hips', (-5, 4, 6), (10, 9, 2), TG); r.cube('torso', (-10, 15, -6), (20, 3, 12), solid('#6a4a9a', .8), .7); r.cube('torso', (-3, 14, 6), (6, 5, 3), metal('#e8b840'))
r.pair('torso', (7, ty - 4, -6), (8, 5, 12), fur('#4a2a1a', '#2a140c', tip='#8a5a3a')); r.pair('fore{}', (9.5, ty - 19, -4.5), (9, 5, 9), metal('#5a5a68'))
r.bone('beads', 'torso', (0, ty, 0)); [r.cube('beads', (x - 1.5, y, 6), (3, 3, 2), solid(c, .4, True)) for x, y, c in ((-8, ty - 4, '#6a1a7a'), (-5, ty - 7, '#e8c050'), (-2, ty - 9, '#6a1a7a'), (2, ty - 9, '#6a1a7a'), (5, ty - 7, '#e8c050'), (8, ty - 4, '#6a1a7a'))]
r.bone('club', 'foreR', (-14, ty - 21, 0), (80, 0, 0)); IR = lambda s, x, y, W, H, z: tone('#e8e0d0' if x % 3 == 1 and y % 4 == 1 and s not in ('top', 'bottom') else '#3a3a44', SIDE[s] + (h2(x, y, z) - .5)); r.cube('club', (-15, ty - 25, -1), (2, 8, 2), wood('#6a3a1e')); r.cube('club', (-17, ty - 17, -3), (6, 16, 6), IR); r.cube('club', (-18, ty - 1, -4), (8, 14, 8), IR)
r.bone('gourd', 'hips', (12, 14, -3)); r.cube('gourd', (10, 4, -6), (6, 7, 6), wood('#d8903a')); r.cube('gourd', (11, 11, -5), (4, 4, 4), wood('#e8a850')); r.cube('gourd', (12, 15, -4), (2, 2, 2), solid('#a82020')); R['shuten'] = r

# Dai-Tengu
r, lh, ty = biped('tengu', dict(leg=(5, 14), torso=(12, 14, 7), arm=(5, 15), head=(9, 9, 9), body=cloth('#f4ecd8', '#d8c8a0'), legm=cloth('#3a3a5a', '#22223a'), shinm=cloth('#f0e8d8', '#c8b890'), armm=cloth('#f4ecd8', '#d0bc90', '#2a2a4a'), forem=skin('#c83a2a'), headm=skin('#d0402e'), face=dict(front=(0, 2, ['WWW...WWW', '.WWW.WWW.', 'YK.....KY', '.Y.....Y.', '.........', 'WWW...WWW', '.WWWWWWW.'], P(W='#ffffff', Y='#ffe040', K='#200808')))), 256)
r.cube('head', (-1, ty + 3, 4), (2, 2, 9), skin('#e04a34')); r.cube('head', (-5, ty + 6, -5), (10, 4, 8), hair('#f4f4f8', '#c8c8d4', 0), .2); r.cube('head', (-5, ty - 2, -6), (10, 11, 3), hair('#ffffff', '#b8b8c8', 3), .2); r.cube('head', (-2, ty + 9, 0), (4, 3, 4), solid('#1e1e2a')); r.cube('head', (-3, ty - 5, 3), (6, 5, 2), hair('#ffffff', '#d0d0dc', 3))
r.cube('torso', (-6, 14, -4), (12, 4, 7), cloth('#c89030', '#8a5a18', '#fff0b0', rows=1), .4); [r.cube('torso', (x, y, 3), (3, 3, 2), solid('#f0a030', .8)) for x in (-5, 2) for y in (ty - 5, ty - 10)]; r.cube('hips', (-7, 5, -4), (14, 9, 8), cloth('#4a4a72', '#26264a', '#d8a848', 'feather', '#7a7ab0'))
FT = feather('#3a3a4e', '#14141e', '#7a4ab0')
r.bones2('wing{}', 'torso', (4, ty - 3, -4), (0, -25, 12)); r.pair('wing{}', (4, ty - 13, -6), (12, 13, 2), FT); r.bones2('tip{}', 'wing{}', (16, ty - 1, -5), (0, 20, -8)); r.pair('tip{}', (16, ty - 19, -6), (15, 19, 1), FT); r.pair('tip{}', (16, ty - 2, -6), (13, 3, 2), feather('#4a4a60', '#2a2a3a'))
r.pair('shin{}', (.5, -3, -3), (5, 1, 6), wood('#8a5a30')); r.pair('shin{}', (2.5, -5, -2), (1, 2, 4), wood('#6a4020'))
r.bone('fan', 'foreR', (-8.5, ty - 14, 1), (70, 0, 0)); r.cube('fan', (-9, ty - 18, 0), (1, 7, 1), wood('#6a3a1e')); [r.cube('fan', (-9 + x, ty - 11 + y, 0), (2, h_, 1), feather('#ffffff', '#d8503a', '#ffd060')) for x, y, h_ in ((-5, 0, 8), (-3, 1, 10), (-1, 1, 12), (1, 1, 10), (3, 0, 8))]
r.bone('staff', 'foreL', (8.5, ty - 14, 1), (75, 0, 0)); r.cube('staff', (8, ty - 34, 0), (1, 44, 1), wood('#7a4a26')); r.cube('staff', (6, ty + 9, 0), (5, 5, 1), metal('#f0c848')); R['tengu'] = r

# Jorōgumo
r = Rig('jorogumo', 256); SP = fur('#3a1a3a', '#1a0a1e', rough=1.4); r.bone('root'); r.bone('body', 'root', (0, 14, 0)); r.cube('body', (-8, 10, -8), (16, 10, 16), SP); r.bone('abdomen', 'body', (0, 17, -7), (12, 0, 0))
r.cube('abdomen', (-12, 9, -33), (24, 20, 26), lambda s, x, y, W, H, z: tone('#f0c030' if (s in ('left', 'right', 'top') and (x if s != 'top' else y) % 9 in (3, 4) and abs((y if s != 'top' else x) - (H if s != 'top' else W) / 2) < 8) else '#c02a4a' if s in ('top', 'back') and abs(x - W / 2) + abs(y - H / 2) < 5 else '#2a1230', SIDE[s] + (h2(x, y // 2, z) - .5) * 1.6)); r.cube('abdomen', (-8, 12, -38), (16, 14, 5), SP); r.cube('abdomen', (-2, 14, -41), (4, 5, 3), solid('#e8e0f0'))
for i, (z, a) in enumerate(((5, 38), (2, 14), (-2, -14), (-6, -40))):
    for s, q in (('L', 1), ('R', -1)): r.bone(f'l{i}{s}', 'body', (7 * q, 15, z), (0, -a * q, 32 * q)); r.cube(f'l{i}{s}', (7 if q > 0 else -25, 13.5, z - 1.5), (18, 3, 3), fur('#4a2248', '#241028'), seed=i); r.bone(f'k{i}{s}', f'l{i}{s}', (24 * q, 15, z), (0, 0, -92 * q)); r.cube(f'k{i}{s}', (24 if q > 0 else -50, 14, z - 1), (26, 2, 2), lambda s_, x, y, W, H, z_: tone('#f0c030' if x % 8 < 2 else '#2a1230', SIDE[s_]), seed=i)
r.bone('torso', 'body', (0, 19, 5)); kb = cloth('#e8c050', '#a02a5a', None, 'web', '#fff0c0'); r.cube('torso', (-5, 19, 2), (10, 14, 6), kb); r.cube('torso', (-5, 20, 2), (10, 4, 6), cloth('#3a1a4a', '#20102a', '#f0c050', rows=1), .4); r.cube('torso', (-7, 16, 0), (14, 5, 10), cloth('#b8304a', '#5a1030', '#f0c050', 'web', '#f0c050'))
for s, q in (('L', 1), ('R', -1)): r.bone('arm' + s, 'torso', (6.5 * q, 31, 5)); r.cube('arm' + s, (5 if q > 0 else -9, 26, 3), (4, 7, 4), kb, .1, seed=5); r.bone('fore' + s, 'arm' + s, (7 * q, 26, 5)); r.cube('fore' + s, (5.5 if q > 0 else -8.5, 18, 3.5), (3, 8, 3), skin('#f8e8e4'), seed=6); r.cube('fore' + s, (4 if q > 0 else -10, 17, 1), (6, 9, 8), cloth('#e8c050', '#8a1a4a', '#fff0b0', 'web', '#fff0c0'), seed=7)
r.bone('head', 'torso', (0, 33, 5)); r.cube('head', (-4, 33, 1), (8, 8, 8), skin('#fbeae6'), front=(0, 2, ['..R..R..', 'KKK..KKK', 'KRW..WRK', '........', 'R......R', '...MM...'], P(K='#1a0818', R='#e02040', W='#ffffff', M='#c01030'))); JH = hair('#1e1022', '#5a1a4a', 3); r.cube('head', (-4, 39, 1), (8, 3, 8), JH, .4); r.cube('head', (-4, 32, 0), (8, 9, 4), JH, .45); r.pair('head', (4, 30, 4), (1, 10, 3), JH, .2)
r.bone('hair', 'head', (0, 38, 1)); r.cube('hair', (-6, 16, -2), (12, 22, 3), JH); [r.cube('head', q, s, JH) for q, s in (((-3, 42, 2), (6, 4, 5)), ((-6, 41, 3), (3, 4, 3)), ((3, 41, 3), (3, 4, 3)))]; r.cube('head', (-8, 43, 4), (16, 1, 1), metal('#f0c848')); r.pair('head', (7, 40, 4), (1, 3, 1), solid('#e02848')); R['jorogumo'] = r

# Rainha Kodoku: partes soltas que o jogo encadeia
r = Rig('kodoku_queen', 192); CH = scales('#8a3aa8', '#3a1248', '#d88ab0', '#f080ff'); r.bone('seg'); r.cube('seg', (-8, -5, -6), (16, 10, 12), CH); r.cube('seg', (-9, 3, -5), (18, 3, 10), scales('#b050c8', '#5a1a70', None, '#ffb0ff')); r.cube('seg', (-1, 6, -3), (2, 4, 4), horn('#ff9af0', '#6a1a7a'))
for s, q in (('L', 1), ('R', -1)): r.bone('leg' + s, 'seg', (8 * q, -2, 0), (0, 0, -20 * q)); r.cube('leg' + s, (8 if q > 0 else -17, -3, -1), (9, 2, 2), solid('#c83a7a', 1)); r.bone('foot' + s, 'leg' + s, (16 * q, -2, 0), (0, 0, -55 * q)); r.cube('foot' + s, (16 if q > 0 else -25, -3, -1), (9, 2, 2), horn('#ffd0a0', '#c83a7a'))
r.bone('head'); r.cube('head', (-9, -6, -4), (18, 12, 13), scales('#a040c0', '#4a1660', '#e8a0b8', '#ff90ff'), front=(1, 1, ['.RR..........RR.', 'RYYR..RRRR..RYYR', 'RYYR..RYYR..RYYR', '.RR...RRRR...RR.', '................', '..RR........RR..'], P(R='#5a0418', Y='#ff3a5a'))); r.cube('head', (-10, 4, -5), (20, 4, 11), scales('#c060d8', '#6a2080', None, '#ffc0ff'))
r.pair('head', (4, 8, 2), (2, 8, 2), horn('#ff9af0', '#6a1a7a')); r.bones2('ant{}', 'head', (4, 6, 8), (-40, 10, -12)); r.pair('ant{}', (3, 6, 7), (1, 18, 1), solid('#ff80c0'))
for s, q in (('L', 1), ('R', -1)): r.bone('jaw' + s, 'head', (6 * q, -3, 8), (0, -12 * q, 0)); r.cube('jaw' + s, (5 if q > 0 else -9, -5, 8), (4, 4, 9), horn('#ffb070', '#8a2a3a')); r.cube('jaw' + s, (2 if q > 0 else -6, -4, 15), (4, 2, 3), horn('#fff0d0', '#e08a4a'))
r.bone('tail'); r.cube('tail', (-6, -4, -6), (12, 8, 11), CH); r.pair('tail', (3, -1, -20), (2, 2, 15), horn('#ffb070', '#8a2a3a')); R['kodoku_queen'] = r

# Dragão Celestial: também encadeado
TL = scales('#3aa8c8', '#1e5a98', None, '#a8f4ff'); GB = scales('#f4dc98', '#d8a848', '#f4dc98'); FL = hair('#fff0c0', '#ff9a4a', 4)
r = Rig('celestial_dragon', 256); r.bone('seg'); r.cube('seg', (-8, -7, -9), (16, 15, 18), TL); r.cube('seg', (-6, -9, -9), (12, 3, 18), GB); r.cube('seg', (-1, 8, -8), (2, 7, 6), hair('#ffe8a0', '#f07a3a', 0)); r.cube('seg', (-1, 8, 1), (2, 5, 6), hair('#ffe8a0', '#f07a3a', 0)); r.pair('seg', (8, 2, -5), (2, 3, 10), scales('#6ad0e8', '#2a7ab0'))
r.bone('thin'); r.cube('thin', (-5, -5, -9), (10, 10, 18), TL); r.cube('thin', (-4, -6, -9), (8, 2, 18), GB); r.cube('thin', (-1, 5, -6), (2, 6, 8), hair('#ffe8a0', '#f07a3a', 0))
r.bone('tail'); r.cube('tail', (-3, -3, -8), (6, 6, 16), TL); [r.cube('tail', (x, y, -24), (w, h_, 16), FL) for x, y, w, h_ in ((-1, -6, 2, 14), (-6, -1, 12, 2))]
for s, q in (('L', 1), ('R', -1)): r.bone('leg' + s, None, (8 * q, -3, 0)); r.cube('leg' + s, (6 if q > 0 else -12, -12, -3), (6, 11, 6), TL, seed=3); r.bone('claw' + s, 'leg' + s, (9 * q, -12, 0), (30, 0, 0)); r.cube('claw' + s, (7 if q > 0 else -11, -21, -2), (4, 9, 4), GB, seed=4); [r.cube('claw' + s, ((7 if q > 0 else -11) + i * 1.5, -24, 0), (1, 3, 4), horn('#ffffff', '#d8a848'), seed=5) for i in range(3)]
r.bone('head'); r.cube('head', (-8, -5, -6), (16, 13, 14), TL, front=(0, 0, ['.GGG........GGG.', 'GGGGG......GGGGG', '.WYYK......KYYW.', '.WYKK......KKYW.', '..WW........WW..'], P(G='#f0c850', W='#ffffff', Y='#ffd020', K='#0a1a3a'))); r.cube('head', (-6, -4, 8), (12, 8, 13), scales('#5ac0dc', '#2a78b0', None, '#c8fbff'), front=(1, 1, ['.KK....KK.', '.KK....KK.'], P(K='#0a2a4a'))); r.cube('head', (-6, 4, 16), (12, 3, 5), scales('#6ad0e8', '#2a7ab0'))
r.bone('jaw', 'head', (0, -4, 4)); r.cube('jaw', (-5, -7, 4), (10, 3, 16), GB); [r.cube('head', (x, -6, z), (1, 3, 1), solid('#ffffff', .2)) for x in (-6, 5) for z in (10, 14, 18)]; r.pair('jaw', (4, -4, 17), (1, 3, 1), solid('#ffffff', .2)); r.cube('jaw', (-3, -13, 8), (6, 7, 4), FL)
AN = horn('#fff4c8', '#c88a30'); r.pair('head', (3, 8, -4), (3, 9, 3), AN); r.pair('head', (5, 14, -8), (3, 9, 3), AN); r.pair('head', (7, 17, -4), (2, 7, 2), AN); r.pair('head', (4, 22, -11), (2, 6, 2), AN)
r.bone('mane', 'head', (0, 0, -5)); [r.cube('mane', q, s, FL) for q, s in (((-10, -9, -14), (20, 22, 9)), ((-12, -5, -10), (3, 14, 8)), ((9, -5, -10), (3, 14, 8)))]; r.bones2('whisker{}', 'head', (6, 0, 19), (0, 35, 0)); r.pair('whisker{}', (6, 0, 19), (1, 1, 16), solid('#ffe890', .3)); r.bones2('whisk2{}', 'whisker{}', (6, 0, 35), (15, 30, 0)); r.pair('whisk2{}', (6, 0, 35), (1, 1, 14), solid('#ffb050', .3)); r.cube('head', (-2, 9, 4), (4, 4, 4), solid('#a8f0ff', .4, True)); R['celestial_dragon'] = r

# ------------------------------------------------ criaturas menores
r = Rig('kodoku_larva', 64); LV = scales('#b070d0', '#5a2a78', '#f0c0e0', '#f0b0ff'); r.bone('root'); r.bone('head', 'root', (0, 3, 3)); r.cube('head', (-3, 1, 3), (6, 5, 5), LV, front=(0, 1, ['RR..RR', 'RK..KR'], P(R='#ff4a6a', K='#3a0414'))); r.pair('head', (1, 1, 8), (1, 2, 2), horn('#fff0d0', '#c86a5a')); r.pair('head', (1, 6, 5), (1, 4, 1), solid('#ff80c0'))
for i, (z, w, h_) in enumerate(((-2, 8, 6), (-7, 7, 5), (-11, 5, 4))): p = 'root' if i == 0 else f's{i - 1}'; r.bone(f's{i}', p, (0, 3, z + 5)); r.cube(f's{i}', (-w / 2, 1, z), (w, h_, 5), LV); r.pair(f's{i}', (w / 2, 0, z + 1), (2, 2, 2), horn('#ffb070', '#c83a7a')); r.cube(f's{i}', (-.5, h_ + 1, z + 1), (1, 2, 2), horn('#ff9af0', '#6a1a7a'))
R['kodoku_larva'] = r
r = Rig('cursed_rat', 64); RT = fur('#6a5a6a', '#3a2e3c', '#a08a98'); r.bone('root'); r.bone('body', 'root', (0, 4, 0)); r.cube('body', (-3, 2, -5), (6, 6, 9), RT); r.cube('body', (-1, 8, -4), (2, 1, 7), solid('#a040e0')); r.bone('head', 'body', (0, 5, 4)); r.cube('head', (-2, 3, 4), (5, 4, 5), RT, front=(0, 1, ['P...P', 'P...P'], P(P='#e060ff'))) if 0 else r.cube('head', (-2.5, 3, 4), (5, 4, 5), RT, front=(0, 1, ['PP.PP', 'K...K'], P(P='#e060ff', K='#40105a'))); r.cube('head', (-1, 3, 9), (2, 2, 2), fur('#8a7888'), front=(0, 0, ['kk'], P(k='#f0a0a8'))); r.cube('head', (-.5, 2, 9), (1, 1, 1), solid('#fff8e0')); r.bones2('ear{}', 'head', (2, 7, 5)); r.pair('ear{}', (1, 6, 5), (3, 3, 1), fur('#7a6878'), front=(1, 1, ['kk', 'kk'], P(k='#f0a0a8')))
for f, z in (('f', 2), ('b', -4)):
    for s, q in (('l', 1), ('r', -1)): r.bone(f'leg_{f}{s}', 'root', (2 * q, 3, z + 1)); r.cube(f'leg_{f}{s}', (1 if q > 0 else -3, 0, z), (2, 3, 2), fur('#5a4a5a', tip='#f0a0a8'))
r.bone('tail', 'body', (0, 5, -5), (10, 0, 0)); r.cube('tail', (-.5, 4.5, -12), (1, 1, 7), solid('#e8a0a8')); r.bone('tail2', 'tail', (0, 5, -12), (-20, 0, 0)); r.cube('tail2', (-.5, 4.5, -18), (1, 1, 6), solid('#d08a98')); R['cursed_rat'] = r

r, lh, ty = biped('onryo', dict(leg=(0, 12), torso=(8, 12, 4), arm=(3, 13), head=(8, 8, 8), body=cloth('#f4f6fc', '#c8d0e4'), armm=cloth('#eef2fa', '#b8c4dc'), forem=skin('#d0d8e8'), headm=skin('#dce4f0'), face=dict(front=(0, 5, ['....KKKK....KKKK', '....KRRK....KRRK', '.....KK......KK.', '......D......D..', '......D......D..', '.......KKKK.....', '.......KRRK.....'], P(K='#0a0610', R='#ff2a3a', D='#5a1a2a')))), 128, 2)
OH = hair('#1a1424', '#3a2e4e', 4); r.cube('head', (-4, ty + 6, -4), (8, 2, 8), OH, .4); r.cube('head', (-4, ty, -4), (8, 8, 4), OH, .45); r.cube('head', (-4, ty - 4, 3), (3, 11, 1), OH, .5); r.cube('head', (2, ty - 7, 3), (2, 14, 1), OH, .5); r.bone('hair', 'head', (0, ty + 6, -4)); r.cube('hair', (-5, ty - 16, -6), (10, 22, 2), OH); r.bone('skirt', 'hips', (0, 12, 0)); r.cube('skirt', (-5, 4, -3), (10, 8, 6), cloth('#dce4f2', '#8a9ac0')); r.bone('mist', 'skirt', (0, 4, 0)); r.cube('mist', (-6, -4, -4), (12, 8, 8), hair('#b8c4e0', '#4a5a90', 7)); r.pair('fore{}', (3.5, ty - 16, -2.5), (4, 7, 5), cloth('#e4eaf6', '#9aa8cc')); r.cube('torso', (-4, 13, -2), (8, 2, 4), solid('#6a1a2a'), .3); R['onryo'] = r

r, lh, ty = biped('oni', dict(leg=(4, 10), torso=(10, 11, 6), arm=(4, 13), head=(8, 8, 8), body=skin('#4a7ac8', .8), legm=skin('#4a7ac8'), armm=skin('#4a7ac8'), headm=skin('#5286d4'), face=dict(front=(0, 2, ['BB....BB', '.YK..KY.', '........', '.W.KK.W.', '.WKKKKW.'], P(B='#101a3a', Y='#ffe040', K='#0a1028', W='#ffffff')))), 128)
r.cube('hips', (-6, 6, -4), (12, 5, 8), TG); r.cube('head', (-4, ty + 6, -4), (8, 3, 8), hair('#e8e0f0', '#a090c0', 0), .4); r.cube('head', (-4, ty, -5), (8, 7, 3), hair('#e8e0f0', '#a090c0', 2), .3); r.pair('head', (1, ty + 9, 1), (2, 4, 2), horn('#fff0c0', '#c89048')); r.bone('club', 'foreR', (-7, ty - 13, 0), (80, 0, 0)); r.cube('club', (-7.5, ty - 16, -.5), (1, 5, 1), wood('#6a3a1e')); r.cube('club', (-9, ty - 11, -2), (4, 13, 4), IR); R['oni'] = r

r = Rig('karakasa', 128); PU = lambda s, x, y, W, H, z: tone('#f8ecd0' if (x // 3) % 4 == 0 else '#7a3aa0', SIDE[s] + (-.8 if x % 3 == 0 else .2)); r.bone('root'); r.bone('body', 'root', (0, 8, 0)); [r.cube('body', (-w / 2, y, -w / 2), (w, h_, w), PU, front=((w - 8) // 2, 1, ['..WWWW..', '.WWIIWW.', 'WWIKKIWW', '.WWIIWW.', '..WWWW..'], P(W='#ffffff', I='#e8a020', K='#100810')) if i == 0 else None) if i == 0 else r.cube('body', (-w / 2, y, -w / 2), (w, h_, w), PU) for i, (y, w, h_) in enumerate(((8, 14, 8), (16, 10, 4), (20, 6, 3)))]; r.cube('body', (-1, 23, -1), (2, 4, 2), wood('#8a5a30'))
r.bone('tongue', 'body', (0, 10, 7), (55, 0, 0)); r.cube('tongue', (-2, 9, 7), (4, 1, 6), solid('#e84a6a')); r.bone('tongue2', 'tongue', (0, 9.5, 13), (35, 0, 0)); r.cube('tongue2', (-1.5, 9, 13), (3, 1, 6), solid('#f06a84')); r.bone('leg', 'root', (0, 9, 0)); r.cube('leg', (-1, 2, -1), (2, 7, 2), skin('#f0c8a0')); r.cube('leg', (-2, 1, -2), (4, 1, 6), wood('#8a5a30')); r.cube('leg', (-2, 0, 2), (4, 1, 1), wood('#6a4020')); r.cube('leg', (-2, 0, -1), (4, 1, 1), wood('#6a4020')); r.bones2('arm{}', 'body', (7, 13, 0), (0, 0, -30)); r.pair('arm{}', (7, 12, -1), (7, 2, 2), skin('#f0c8a0')); R['karakasa'] = r

r, lh, ty = biped('kappa', dict(leg=(4, 7), torso=(9, 9, 6), arm=(3, 10), head=(8, 7, 8), body=scales('#e8d890', '#c8b060'), legm=scales('#5aa84a', '#2a6a3a'), armm=scales('#5aa84a', '#2a6a3a'), headm=scales('#6aba54', '#3a7a40'), face=dict(front=(0, 1, ['WW....WW', 'WK....KW', '........', '.YYYYYY.', '.YOOOOY.'], P(W='#ffffff', K='#102010', Y='#f0c040', O='#c88a20')))), 128)
r.cube('head', (-3, ty + 1, 4), (6, 3, 3), solid('#f0c040')); r.cube('head', (-5, ty + 5, -5), (10, 2, 10), hair('#2a2a1a', '#4a4a2a', 1)); r.cube('head', (-3, ty + 7, -3), (6, 1, 6), solid('#7ad0f0', .5, True)); SH = scales('#7a5a34', '#4a3420', None, '#c8a060'); r.cube('torso', (-5, lh - 1, -6), (10, 11, 3), SH); r.cube('torso', (-4, lh, -7), (8, 9, 1), SH); [r.cube('shin' + s, (x, 0, 1), (5, 1, 4), solid('#e0b040')) for s, x in (('L', 0), ('R', -5))]; R['kappa'] = r

r = Rig('spirit_butterfly', 64, 2); r.bone('root'); r.bone('body', 'root', (0, 3, 0)); r.cube('body', (-.5, 2.5, -2), (1, 1, 5), solid('#4a3a5a')); r.pair('body', (.2, 3, 3), (1, 1, 2), solid('#4a3a5a'), -.35)
def wing(s, x, y, W, H, z):
    if s not in ('top', 'bottom'): return None
    a, b = (x + .5) / W, (y + .5) / H; e = min(a, 1 - a, b, 1 - b)
    if (a > .86 and (b < .14 or b > .86)) or (a < .2 and (b < .1 or b > .9)): return None
    ring = math.hypot(a-.55,b-.5)
    if e < .12: return '#443369'
    if ring < .09: return '#fff0a4'
    if ring < .19: return '#835bc1'
    return '#b4efff' if (x+y)%5==0 else '#f6edff'
for s, q in (('L', 1), ('R', -1)): r.bone('wing' + s, 'body', (.5 * q, 3.4, 0)); r.cube('wing' + s, (.5 if q > 0 else -6.5, 3.2, -1), (6, 1, 5), wing, -.45, seed=2) if q < 0 else r.cube('wing' + s, (.5, 3.2, -1), (6, 1, 5), lambda s_, x, y, W, H, z: wing(s_, x, y, W, H, z), -.45, seed=2); r.bone('hind' + s, 'body', (.5 * q, 3.3, -1)); r.cube('hind' + s, (.5 if q > 0 else -4.5, 3.1, -5), (4, 1, 4), wing, -.46, seed=3)
R['spirit_butterfly'] = r
from gen_champions import build
build(biped, R)
# Adereços em relevo. As peças pequenas acompanham o osso que as sustenta.
brass = metal('#edbb58')
jade = ice('#c0fbdd','#19968d')
frost = ice('#eeffff','#57bcf9')
r = R['yuki_onna']
r.bones2('drop{}','head',(5,31,3.9))
r.pair('drop{}',(4.5,27,3.9),(1,4,1),metal('#accfff'),-.18)
r.pair('drop{}',(4,25.5,3.5),(2,2,2),frost,-.15)
r.cube('torso',(-1.5,16,2.5),(3,3,1),metal('#e6fbff'))
r.cube('torso',(-1,16.5,3.4),(2,2,1),frost)
r.pair('shard{}',(11.5,27,-1.5),(3,4,3),frost,-.15)
r = R['jorogumo']
r.bones2('drop{}','head',(5,40,9))
r.pair('drop{}',(4.5,33,9),(1,7,1),brass,-.22)
r.pair('drop{}',(4,31.5,8.5),(2,2,2),metal('#db2652'))
r.pair('head',(4,39,8),(3,2,2),brass)
r = R['kyuubi']
r.pair('neck',(2,22,16.7),(1,4,1),brass)
r.pair('neck',(1.5,20.5,16.6),(2,2,2),metal('#df4130'))
r.pair('ear{}',(5,39,12),(2,1,2),brass)
r = R['trial_lion']
r.pair('mane',(8,21,13),(3,3,2),brass)
r.pair('mane',(8.5,21.5,15),(2,2,1),jade)
r.cube('mane',(-2,29,14),(4,3,2),brass)
r = R['celestial_dragon']
r.cube('head',(-2,6,6),(4,4,3),brass)
r.cube('head',(-1.5,6.5,8.8),(3,3,2),jade)
r.pair('head',(7,2,1),(4,2,6),brass)
r = R['kodoku_queen']
r.pair('ant{}',(2.5,22,6.5),(2,3,2),ice('#ffa8df','#bc39f9'))
r.pair('head',(7,-2,2),(4,3,3),horn('#e592ff','#7632a0'))
r = R['tengu']
r.pair('wing{}',(5,22,-6),(4,4,4),brass)
r.pair('wing{}',(6,22.5,-2.1),(2,3,1),metal('#bd2345'))
r.cube('head',(-1,38,.8),(2,2,1),brass)
for name, y, w, z in (('shuten',30,10,6), ('oni',19,5,3), ('kappa',14,4,3)):
    r = R[name]
    for x in range(1,w,2):
        r.pair('torso',(x-.8,y-2+(x*2)//w,z-.2),(2,2,2),jade if name=='kappa' else brass,-.1)
    r.cube('torso',(-1,y-3,z+.2),(2,2,2),brass if name=='kappa' else metal('#731832'))
r = R['karakasa']
r.cube('body',(-7,8,-7),(14,1,14),brass,.14)
r.pair('body',(5,5,6),(1,3,1),metal('#e33b52'))
r = R['onryo']
r.pair('torso',(2,16,1.7),(2,4,1),cloth('#914459','#452247','#ebb871'))
r = R['cursed_rat']
r.pair('head',(1,3,9),(3,1,1),solid('#edcddd'),-.32)
r = R['kodoku_larva']
r.pair('head',(1,5,6),(1,3,1),horn('#ffc0e2','#9038bd'))
for r in R.values(): r.export(b_)
if len(sys.argv) > 1 and sys.argv[1] != '-': preview(list(R.values()), sys.argv[1], b_)
print(len(R), 'criaturas')

# ================================================ montarias
mt = Mod('mounts'); Q = {}
def horse(name, coat, coat2, mane, hoof, eye='#2a1a3a', belly=None, size=192, sad=True, legm=None, mz=None):
    f = fur(coat, coat2, belly, rough=.7); r, top, hz = quad(name, (10, 10, 22, f), (4, 13, legm or fur(coat, coat2, rough=.7)), None, None, size, hoof=solid(hoof, .4, True), ly=12)
    r.bone('neck', 'body', (0, 20, 9), (28, 0, 0)); r.cube('neck', (-2.5, 17, 6), (5, 15, 7), f); r.bone('head', 'neck', (0, 30, 9), (-6, 0, 0)); K = P(W='#ffffff', E=eye, K='#1a1018')
    r.cube('head', (-3, 28, 5), (6, 6, 9), f, left=(1, 1, ['WE', 'EE'], K), right=(6, 1, ['EW', 'EE'], K)); r.cube('head', (-2.5, 28, 14), (5, 4, 6), fur(light(coat, .15), coat2, rough=.5), front=(0, 1, ['K...K'], K)); r.bones2('ear{}', 'head', (2, 34, 6)); r.pair('ear{}', (1, 33, 6), (2, 4, 1), fur(coat))
    r.bone('mane', 'neck', (0, 30, 5)); r.cube('mane', (-1, 15, 3), (2, 19, 4), mane); r.cube('head', (-1.5, 33, 6), (3, 2, 7), mane); r.bone('tail', 'body', (0, 21, -11), (28, 0, 0)); r.cube('tail', (-1.5, 11, -13), (3, 11, 3), mane); r.bone('tail2', 'tail', (0, 11, -11.5), (-12, 0, 0)); r.cube('tail2', (-2, 0, -13.5), (4, 12, 4), mz or mane)
    if sad: saddle(r, 10, 22)
    return r
def saddle(r, w, y, z=-5, c=('#b02838', '#6a1424', '#f0c050')):
    r.bone('saddle', 'body', (0, y, 0)); r.cube('saddle', (-w / 2 - 1, y - 9, z), (w + 2, 10, 11), cloth(*c, 'flower', '#ffd890', rows=1), .1); r.cube('saddle', (-4, y + 1, z + 1), (8, 2, 9), solid('#6a3a20', .6)); r.cube('saddle', (-3, y + 3, z + 1), (6, 2, 2), solid('#8a5028', .6)); r.cube('saddle', (-2, y + 2, z + 8), (4, 3, 2), metal('#e8b840'))
u = horse('unicorn', '#ffffff', '#ece4f6', hair('#ffd8ec', '#c89af0', 3), '#f0c860', '#7a4ac0', mz=hair('#e8b8f0', '#8ac0ff', 4)); u.bone('horn', 'head', (0, 34, 12), (35, 0, 0)); u.cube('horn', (-1, 34, 11), (2, 6, 2), horn('#fff8d8', '#f0c050')); u.cube('horn', (-.5, 40, 11.5), (1, 5, 1), horn('#ffffff', '#ffe08a')); u.cube('neck', (-3, 17, 5), (6, 2, 9), metal('#f0c850'), .2); Q['unicorn'] = u
e = horse('ember_steed', '#2e2226', '#18101a', flame('#ff5a1a', '#ff9a2a', '#ffe08a'), '#ff8a2a', '#ffb030', mz=flame('#ffe08a', '#ff9a2a', '#ff4a1a'), legm=lambda s, x, y, W, H, z: '#ff8a2a' if h2(x, y // 2, z) < .12 else fur('#2e2226', '#18101a', tip='#ff7a20')(s, x, y, W, H, z))
for x, y, z in ((-4, 22, -6), (2, 22, -2), (-1, 22, 3)): e.cube('body', (x, y, z), (2, 4, 2), flame('#ffe08a', '#ff9a2a', '#ff4a1a'))
Q['ember_steed'] = e
k = horse('kirin', '#e8b84a', '#c8862a', hair('#fff0b0', '#f07a2a', 4), '#8a4a1a', '#2a6a3a', legm=scales('#e8b84a', '#c07a28', None, '#fff0a8')); k.cube('body', (-5, 12, -11), (10, 10, 22), scales('#f0c860', '#c88a30', '#fff0c8', '#fff6c0'), .15); k.pair('head', (1, 33, 8), (2, 7, 2), horn('#ffffff', '#5ab09a')); k.pair('head', (2, 39, 5), (2, 5, 2), horn('#ffffff', '#5ab09a')); k.cube('head', (-2, 25, 15), (4, 3, 2), hair('#fff0b0', '#f07a2a', 2)); k.cube('neck', (-3.5, 16, 11), (7, 9, 3), hair('#ffffff', '#ffd890', 3)); Q['kirin'] = k
# Lobo da neve
f = fur('#f0f6ff', '#a8bcd8', '#ffffff'); r, top, hz = quad('snow_wolf', (11, 11, 22, f), (4, 12, fur('#f0f6ff', '#b8c8e0', tip='#ffffff')), None, None, 192, ly=11); r.cube('body', (-7, 10, 1), (14, 14, 11), fur('#ffffff', '#b0c4e0', tip='#ffffff')); r.bone('head', 'body', (0, 20, 12)); r.cube('head', (-5, 16, 11), (10, 9, 8), f, front=(0, 2, ['.BB....BB.', '.CK....KC.', '..........'], P(B='#6a84a8', C='#4ad0ff', K='#0a2030'))); r.cube('head', (-2.5, 16, 19), (5, 5, 6), fur('#ffffff', '#c8d6ea'), front=(1, 0, ['KKK', '.K.'], P(K='#1a2030')))
r.bone('jaw', 'head', (0, 16, 18)); r.cube('jaw', (-2, 15, 18), (4, 1, 6), fur('#dce6f4')); r.bones2('ear{}', 'head', (3.5, 25, 13)); r.pair('ear{}', (2, 24, 12), (3, 5, 2), f, front=(1, 2, ['b', 'b', 'b'], P(b='#8aa4c8'))); r.pair('head', (5, 14, 11), (2, 9, 4), fur('#ffffff', '#c0d0e8', tip='#ffffff')); r.bone('tail', 'body', (0, 20, -11), (-40, 0, 0)); r.cube('tail', (-3, 17, -20), (6, 6, 10), f); r.bone('tail2', 'tail', (0, 20, -20), (-20, 0, 0)); r.cube('tail2', (-2, 18, -28), (4, 4, 9), fur('#c8d8ee', '#7a94bc')); saddle(r, 13, 23, -8, ('#2a4a8a', '#182a58', '#d8ecff')); Q['snow_wolf'] = r
# Cervo de musgo
r, top, hz = quad('moss_stag', (10, 11, 22, fur('#8a6a4a', '#5a4430', '#d8c4a0')), (3, 15, fur('#7a5c40', '#4a3626', tip='#2a2018')), None, None, 192, ly=14); r.cube('body', (-5, 24, -11), (10, 2, 22), fur('#5aa04a', '#3a7a3a', rough=1.6), .3); r.bone('neck', 'body', (0, 23, 9), (24, 0, 0)); r.cube('neck', (-3, 20, 6), (6, 14, 7), fur('#a08058', '#6a5038', '#e8d8b8')); r.cube('neck', (-3.5, 18, 10), (7, 9, 4), hair('#f0e4c8', '#c8b48a', 3)); r.bone('head', 'neck', (0, 33, 9), (-8, 0, 0)); K = P(W='#c8f0c0', E='#2a1a10', K='#1a100a')
r.cube('head', (-3, 32, 5), (6, 6, 8), fur('#8a6a4a', '#6a5038'), left=(1, 1, ['WE', 'EE'], K), right=(5, 1, ['EW', 'EE'], K)); r.cube('head', (-2, 32, 13), (4, 4, 5), fur('#a08058', '#6a5038'), front=(0, 0, ['KKKK'], K)); r.bones2('ear{}', 'head', (3, 36, 6), (0, 0, -35)); r.pair('ear{}', (3, 35, 5), (5, 3, 1), fur('#a08058')); AN = wood('#8a7050')
r.pair('head', (1, 38, 6), (2, 8, 2), AN); r.pair('head', (3, 44, 6), (6, 2, 2), AN); r.pair('head', (7, 46, 6), (2, 8, 2), AN); r.pair('head', (3, 46, 6), (2, 6, 2), AN); WI = hair('#d8b8ff', '#8a5ac8', 5); r.pair('head', (7, 37, 6), (2, 9, 2), WI); r.pair('head', (4, 40, 6), (2, 5, 2), WI); r.pair('head', (6, 52, 5), (4, 3, 4), fur('#b890e8', '#7a4ab8', rough=1.6)); r.pair('head', (2, 50, 5), (4, 3, 4), fur('#5aa04a', '#3a7a3a', rough=1.6))
r.bone('tail', 'body', (0, 24, -11), (30, 0, 0)); r.cube('tail', (-1.5, 19, -13), (3, 6, 3), fur('#f0e4c8', '#c8b48a')); saddle(r, 10, 25, -5, ('#3a5a9a', '#22346a', '#c8a8f0')); Q['moss_stag'] = r
# Grou celestial, montaria voadora
r = Rig('celestial_crane', 256); W_ = feather('#ffffff', '#dce6f4'); BK = feather('#3a3a50', '#14141e'); r.bone('root'); r.bone('body', 'root', (0, 24, 0)); r.cube('body', (-6, 18, -10), (12, 11, 20), W_); r.cube('body', (-4, 20, -17), (8, 7, 7), W_); r.bone('neck', 'body', (0, 27, 9), (22, 0, 0)); r.cube('neck', (-2.5, 25, 7), (5, 12, 5), W_); r.bone('neck2', 'neck', (0, 36, 9), (-14, 0, 0)); r.cube('neck2', (-2, 36, 7.5), (4, 12, 4), feather('#2a2a3a', '#ffffff'))
r.bone('head', 'neck2', (0, 47, 9)); r.cube('head', (-2.5, 46, 6), (5, 5, 7), W_, left=(1, 1, ['KK', 'KG'], P(K='#14141e', G='#f0c040')), right=(4, 1, ['KK', 'GK'], P(K='#14141e', G='#f0c040'))); r.cube('head', (-2, 51, 7), (4, 1, 5), solid('#e02838')); r.bone('jaw', 'head', (0, 47, 13)); r.cube('head', (-1, 47.5, 13), (2, 1, 9), solid('#e8c060', .4)); r.cube('jaw', (-1, 46.5, 13), (2, 1, 8), solid('#c89a40', .4))
r.bones2('wing{}', 'body', (6, 27, 2)); r.pair('wing{}', (6, 26, -8), (16, 2, 13), lambda s, x, y, W, H, z: feather('#ffffff', '#d8e4f4')(s, y if s in ('top', 'bottom') else x, x if s in ('top', 'bottom') else y, H, W, z)); r.bones2('tip{}', 'wing{}', (22, 27, 2)); r.pair('tip{}', (22, 26.5, -10), (18, 1, 14), lambda s, x, y, W, H, z: tone('#1e1e2c' if s in ('top', 'bottom') and (y > H - 7 or x > W - 6) else '#f4f8ff', SIDE[s] * .6 + (-1 if x % 4 == 0 else .3)))
r.bone('tail', 'body', (0, 25, -16), (10, 0, 0)); r.cube('tail', (-4, 23, -27), (8, 2, 12), BK); [r.cube('tail', (x, 23.5, -33), (2, 1, 7), solid(c)) for x, c in ((-4, '#f0c050'), (-1, '#e02838'), (2, '#f0c050'))]
for s, q in (('l', 1), ('r', -1)): r.bone('leg_b' + s, 'root', (3 * q, 19, 0)); r.cube('leg_b' + s, (2 if q > 0 else -4, 9, -1), (2, 10, 2), solid('#3a3a44')); r.bone('shin_b' + s, 'leg_b' + s, (3 * q, 9, 0)); r.cube('shin_b' + s, (2 if q > 0 else -4, 0, -1), (2, 9, 2), solid('#2a2a34')); r.cube('shin_b' + s, (1 if q > 0 else -5, 0, -1), (4, 1, 6), solid('#2a2a34'))
saddle(r, 12, 28, -6, ('#c82838', '#7a1424', '#ffe090')); Q['celestial_crane'] = r
for r in Q.values(): r.export(mt)
if len(sys.argv) > 2 and sys.argv[2] != '-': preview(list(Q.values()), sys.argv[2], mt, cols=3)
print(len(Q), 'montarias')
