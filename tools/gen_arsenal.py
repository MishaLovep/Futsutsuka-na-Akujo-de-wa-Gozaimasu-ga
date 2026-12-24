import sys
from pack import *
m = Mod('arsenal')
# metal (claro, médio, escuro), cabo, enfeite, brilho
CL = {'kou': (('#ffe9a8', '#d8a03a', '#7a4a14'), '#6a3a1e', '#c8432a', '#ffd86a', 'Kou'), 'shu': (('#ffd8c0', '#e0503a', '#6e1420'), '#2a1a1e', '#f0a030', '#ff7a3a', 'Shu'), 'kin': (('#ffffff', '#e8dcb8', '#a88a4a'), '#8a6a3a', '#e8b840', '#fff0b0', 'Kin'),
      'ran': (('#d8f4e8', '#5ab0a0', '#1e4a5a'), '#4a6a34', '#8a6ad0', '#9affc0', 'Ran'), 'gen': (('#f0faff', '#8ab8e0', '#26365e'), '#1c2234', '#b8d0f0', '#a0e4ff', 'Gen')}
GR = [('apprentice', 'de Aprendiz', 'Apprentice'), ('master', 'de Mestre', "Master's"), ('legend', 'Lendário', 'Legendary')]
NM = {'guandao': ('Guandao', 'Guandao', 'o'), 'kanabo': ('Kanabō', 'Kanabō', 'o'), 'katana': ('Katana', 'Katana', 'a'), 'twin_blades': ('Lâminas Gêmeas', 'Twin Blades', 'as'), 'jian': ('Jian', 'Jian', 'o'), 'war_fan': ('Leque de Guerra', 'War Fan', 'o'), 'yari': ('Yari', 'Yari', 'a'), 'bo_staff': ('Bastão Bō', 'Bō Staff', 'o'), 'naginata': ('Naginata', 'Naginata', 'a'), 'kama': ('Foice Kama', 'Kama', 'a'),
      'pickaxe': ('Picareta', 'Pickaxe', 'a'), 'axe': ('Machado', 'Axe', 'o'), 'shovel': ('Pá', 'Shovel', 'a'), 'hoe': ('Enxada', 'Hoe', 'a')}
W = {'kou': ('guandao', 'kanabo'), 'shu': ('katana', 'twin_blades'), 'kin': ('jian', 'war_fan'), 'ran': ('yari', 'bo_staff'), 'gen': ('naginata', 'kama')}
def art(kind, c, g, frame=0):
    (a, b, d), wood, orn, glow, _ = CL[c]; i = Icon(); M = [(0, a), (.5, b), (1, d)] if g else [(0, mix(a, '#c8c8c8', .45)), (.6, mix(b, '#8a8a8a', .5)), (1, mix(d, '#4a4a4a', .4))]; gold = '#f0c050' if g else mix(orn, '#8a7a6a', .5)
    def shaft(x0, y0, x1, y1, w=2.6): i.line([(x0, y0), (x1, y1)], dark(wood, .35), w + 1); i.line([(x0, y0), (x1, y1)], wood, w); i.line([(x0 - .5, y0 - .7), (x1 - .5, y1 - .7)], light(wood, .3), w * .3)
    def wrap(n, x0, y0, x1, y1): [i.line([(x0 + (x1 - x0) * t - 1.2, y0 + (y1 - y0) * t - 1.2), (x0 + (x1 - x0) * t + 1.2, y0 + (y1 - y0) * t + 1.2)], orn if q % 2 else gold, 1.1) for q, t in enumerate(k / n for k in range(1, n))]
    def gem(x, y, r=1.9): i.oval(x - r - .7, y - r - .7, x + r + .7, y + r + .7, [(0, '#fff0b0'), (1, '#a8781e')]); i.oval(x - r, y - r, x + r, y + r, [(0, light(glow, .5)), (1, dark(glow, .3))])
    if kind == 'guandao': shaft(3, 29, 20, 12); wrap(5, 4, 28, 13, 19); i.poly([(17, 13), (19, 5), (27, 2), (30, 5), (28, 13), (20, 17)], M); i.poly([(27, 2), (30, 5), (28, 13), (26, 9)], [(0, light(a, .5)), (1, b)]); i.poly([(18, 8), (14, 7), (17, 12)], M); gem(18.6, 14)
    elif kind == 'kanabo': shaft(3, 29, 12, 20); i.poly([(10, 19), (22, 3), (29, 4), (29, 10), (13, 22)], M); [i.oval(x - 1.1, y - 1.1, x + 1.1, y + 1.1, [(0, light(a, .5)), (1, d)]) for x, y in ((15, 17), (18, 13), (21, 16), (22, 9), (25, 12), (26, 6))]; gem(11.5, 20.5, 1.4)
    elif kind == 'katana': i.poly([(9, 22), (22, 7), (29, 2), (27, 8), (12, 24)], M); i.line([(11, 22), (23, 8), (28.4, 3)], light(a, .6), .9); shaft(3, 29, 9, 23, 2.8); wrap(4, 3, 29, 9, 23); i.poly([(7, 19), (9, 18), (14, 24), (12, 26)], [(0, '#ffe898'), (1, '#a8781e')] if g else M)
    elif kind == 'twin_blades':
        for ox in (0, 9): i.poly([(5 + ox, 21), (12 + ox, 6), (17 + ox, 2), (16 + ox, 8), (9 + ox, 23)], M); i.line([(7 + ox, 21), (15.6 + ox, 4)], light(a, .5), .8); shaft(3 + ox, 29, 6 + ox, 23, 2.2); i.line([(3 + ox, 21), (10 + ox, 24)], gold, 1.6)
    elif kind == 'jian': i.poly([(10, 19), (25, 4), (30, 2), (28, 7), (13, 22)], M); i.line([(11, 21), (28, 4)], light(a, .7), 1); shaft(4, 28, 10, 22, 2.6); i.poly([(6, 18), (9, 16), (16, 23), (14, 26)], [(0, '#ffe898'), (1, '#a8781e')] if g else M); gem(3.6, 28.6, 1.5); i.line([(3, 30), (6, 31.4)], orn, 1.2)
    elif kind == 'war_fan': [i.poly([(8, 27), (8 + math.cos(t) * 24, 27 - math.sin(t) * 24), (8 + math.cos(t + .3) * 24, 27 - math.sin(t + .3) * 24)], [(0, a if q % 2 else orn), (1, b if q % 2 else dark(orn, .25))]) for q, t in enumerate(.02 + k * .27 for k in range(6))]; [i.line([(8, 27), (8 + math.cos(t) * 25, 27 - math.sin(t) * 25)], d, .8) for t in (.02 + k * .27 for k in range(7))]; gem(8, 27, 1.8)
    elif kind == 'yari': shaft(3, 29, 22, 10); wrap(6, 5, 27, 18, 14); i.poly([(19, 11), (23, 5), (30, 2), (27, 9), (21, 13)], M); i.line([(20, 12), (29, 3)], light(a, .6), .9); i.poly([(17, 12), (20, 15), (15, 18), (14, 17)], [(0, orn), (1, dark(orn, .4))])
    elif kind == 'bo_staff': shaft(3, 29, 28, 4, 3); [i.line([(x - 1.6, y - 1.6), (x + 1.6, y + 1.6)], b if g else d, 2.4) for x, y in ((4.6, 27.4), (27, 5), (11, 21), (21, 11))]; wrap(5, 12, 20, 20, 12)
    elif kind == 'naginata': shaft(3, 29, 18, 14); wrap(5, 4, 28, 14, 18); i.poly([(16, 14), (19, 7), (29, 1), (30, 4), (26, 10), (19, 17)], M); i.line([(18, 15), (25, 9), (29.4, 3)], light(a, .7), 1); gem(17, 15.4, 1.5)
    elif kind == 'kama': shaft(5, 30, 17, 10); i.poly([(12, 8), (22, 3), (30, 8), (31, 17), (27, 11), (20, 9), (15, 13)], M); i.line([(14, 9), (22, 5), (28.6, 9.6)], light(a, .6), .9); wrap(5, 6, 28, 13, 17)
    else:
        shaft(5, 29, 21, 11)
        if g: wrap(4, 6, 28, 12, 21)
        if kind == 'pickaxe': i.poly([(8, 5), (18, 4), (26, 9), (29, 23), (25, 17), (19, 12), (12, 9)], M); i.line([(10, 5.6), (18, 5.2), (25.4, 10)], light(a, .5), .9)
        elif kind == 'axe': i.poly([(14, 4), (22, 5), (28, 11), (29, 18), (22, 17), (18, 13), (12, 12), (11, 7)], M); i.line([(12, 8), (15, 5), (21, 6)], light(a, .6), .9)
        elif kind == 'shovel': i.poly([(18, 9), (23, 3), (29, 3), (29, 9), (23, 14)], M); i.line([(20, 9), (24, 4.6), (28, 4.4)], light(a, .6), .9)
        else: i.poly([(12, 5), (20, 5), (27, 10), (28, 14), (24, 13), (19, 9), (12, 9)], M); i.line([(13, 6), (20, 6), (26, 10.6)], light(a, .6), .9)
        if g == 2: gem(20.4, 11.4, 1.7)
    # Talão de metal, nó de seda e berloque com o esmalte do clã.
    hx,hy = (8,27) if kind == 'war_fan' else (5,29) if kind in ('pickaxe','axe','hoe','shovel','kama') else (3.5,28)
    i.line([(hx-1.6,hy-1.6),(hx+1.6,hy+1.6)],gold,1.6)
    if g:
        tassel = {'kou':'#e83c33','shu':'#ffac29','ran':'#a886ff','kin':'#e55b81','gen':'#37cdfc'}[c]
        i.line([(hx,hy),(hx+4,hy-2),(hx+7,hy-2),(hx+10,hy+1)],dark(tassel,.5),2.4)
        i.line([(hx,hy),(hx+4,hy-2),(hx+7,hy-2),(hx+11,hy+.5)],tassel,1.3)
        i.line([(hx+6,hy-3),(hx+5,hy-1)],gold,1.2)
        if g==2:
            gem(hx,hy,1.35)
            i.motif({'kou':'peony','shu':'flame','ran':'cloud','kin':'flower','gen':'wave'}[c],
                    hx+12,hy-3,3,tassel,light(glow,.65))
    # Reflexo do fio, mantendo a mesma silhueta em todos os quadros.
    if frame:
        for y in range(1,22):
            for x in range(8,31):
                if abs(x-y+14-frame*6) <= 2:
                    px = i.im.getpixel((x*i.k,y*i.k))
                    if px[3] == 255 and sum(px[:3]) > 350:
                        i.line([(x,y),(x+.85,y)],light(glow,.78),.95)
    return i.out(dark(d,.58))

for c, v in CL.items():
    for k in W[c] + ('pickaxe', 'axe', 'shovel', 'hoe'):
        pt, en, gen = NM[k]
        for g, (gid, gpt, gen_) in enumerate(GR):
            n = f'{c}_{gid}_{k}'; suf = gpt if g < 2 else {'o': 'Lendário', 'a': 'Lendária', 'as': 'Lendárias'}[gen]
            m.item(n, f'{pt} {suf} de {v[4]}', f'{gen_} {v[4]} {en}', art(k, c, g), 'item/handheld')
            if g==2:
                strip = Image.new('RGBA',(32,32*8))
                for frame in range(8):
                    strip.paste(art(k,c,g,frame),(0,32*frame))
                m.tex('item/'+n,strip)
                m.json('assets/akujo_arsenal/textures/item/'+n+'.png.mcmeta',
                       {'animation':{'frametime':2,'frames':[{'index':0,'time':46},1,2,3,4,5,6,7]}})
        E = f'akujo_core:essence_{c}'; P = {'guandao': [' II', 'ES ', 'S  '], 'katana': ['  I', ' I ', 'SE '], 'jian': [' I ', ' I ', 'ESE'], 'yari': [' EI', ' S ', 'S  '], 'naginata': [' EI', ' SI', 'S  '], 'kanabo': [' II', 'EII', 'S  '], 'twin_blades': ['I I', 'I I', 'SES'], 'war_fan': ['III', 'PEP', ' S '], 'bo_staff': ['  S', 'ISE', 'S  '], 'kama': ['II ', 'ES ', ' S '],
             'pickaxe': ['III', 'ES ', ' S '], 'axe': ['II ', 'IS ', 'ES '], 'shovel': [' I ', 'ES ', ' S '], 'hoe': ['II ', 'ES ', ' S ']}[k]
        m.shaped(f'{c}_apprentice_{k}', P, {q: x for q, x in {'I': 'iron_ingot', 'E': E, 'S': 'stick', 'P': 'paper'}.items() if any(q in r for r in P)}, f'{c}_apprentice_{k}', cat='equipment')
        m.shaped(f'{c}_master_{k}', ['EDE', 'QTQ', 'EDE'], {'T': f'akujo_arsenal:{c}_apprentice_{k}', 'D': 'diamond', 'Q': 'akujo_core:qi_crystal', 'E': E}, f'{c}_master_{k}', cat='equipment')
        m.shaped(f'{c}_legend_{k}', ['QEQ', 'NTN', 'QEQ'], {'T': f'akujo_arsenal:{c}_master_{k}', 'N': 'netherite_ingot', 'Q': 'akujo_core:qi_crystal', 'E': E}, f'{c}_legend_{k}', cat='equipment')
allw = lambda ks: [f'akujo_arsenal:{c}_{g[0]}_{k}' for c in CL for k in (W[c] if ks == 'w' else (ks,)) for g in GR]
for t, k in (('swords', 'w'), ('pickaxes', 'pickaxe'), ('axes', 'axe'), ('shovels', 'shovel'), ('hoes', 'hoe')): m.tag('item', t, allw(k))
for g, pt, en in (('apprentice', 'Grau Aprendiz', 'Apprentice grade'), ('master', 'Grau Mestre', 'Master grade'), ('legend', 'Grau Lendário', 'Legendary grade')): m.tr('grade.akujo.' + g, pt, en)
T = '''kou.weapon|Golpes pesam no alvo e o deixam lento|Blows weigh the target down|25% de chance de ganhar absorção|25% chance to gain absorption|25% de chance de tremor em volta|25% chance of a tremor around
shu.weapon|Incendeia o alvo|Sets the target alight|Fogo mais duradouro|Longer fire|20% de chance de explosão de brasas|20% chance of an ember burst
kin.weapon|Chance de corte extra|Chance of an extra cut|Inimigos vencidos podem deixar moedas|Defeated foes may drop coins|Cortes extras bem mais frequentes|Extra cuts far more often
ran.weapon|Envenena o alvo|Poisons the target|Recupera vida ao ferir|Heals as you wound|Veneno forte e mais cura|Strong poison and more healing
gen.weapon|Congela e atrasa o alvo|Chills and slows the target|Congela por mais tempo|Freezes for longer|20% de chance de prender no gelo|20% chance to lock in ice
kou.pickaxe|Firme como a terra|Steady as earth|Quebra também os vizinhos em cruz (agache para evitar)|Also breaks a cross of neighbours (sneak to avoid)|Quebra uma área de 3 por 3|Breaks a 3 by 3 area
kou.shovel|Firme como a terra|Steady as earth|Cava também os vizinhos em cruz|Also digs a cross of neighbours|Cava uma área de 3 por 3|Digs a 3 by 3 area
shu.pickaxe|Sempre morna|Always warm|Entrega o minério já fundido|Yields ore already smelted||
shu.shovel|Sempre morna|Always warm|Entrega areia já como vidro|Turns sand into glass||
kin.pickaxe|Minérios podem render moedas|Ores may yield coins|Mais moedas|More coins|Pode dobrar o minério|May double the ore
ran.pickaxe|Refaz-se sob o sol|Mends itself in sunlight||||
ran.shovel|Refaz-se sob o sol|Mends itself in sunlight||||
ran.axe|Refaz-se sob o sol|Mends itself in sunlight|Derruba a árvore inteira|Fells the whole tree|Derruba até árvores gigantes|Fells even giant trees
ran.hoe|Na mão, apressa as plantas em volta|While held, hastens nearby plants|Efeito maior|Stronger effect|Efeito máximo|Strongest effect
gen.pickaxe|Endurece a lava vizinha|Hardens nearby lava|Cavar acelera o ritmo|Digging quickens your pace|Ritmo ainda maior|Even quicker
gen.shovel|Endurece a lava vizinha|Hardens nearby lava|Cavar acelera o ritmo|Digging quickens your pace|Ritmo ainda maior|Even quicker
gen.axe|Congela quem atinge|Chills whoever it hits|Cortar acelera o ritmo|Chopping quickens your pace|Ritmo ainda maior|Even quicker
kou.axe|Pesa sobre quem atinge|Weighs on whoever it hits||||
shu.axe|Queima quem atinge|Burns whoever it hits||||
kin.axe|Chance de corte extra|Chance of an extra cut||||'''
for l in T.splitlines():
    k, *q = l.split('|')
    for g in range(3):
        if len(q) > g * 2 + 1 and q[g * 2]: m.tr(f'gear.akujo.{k}.{g}', q[g * 2], q[g * 2 + 1])
m.tr('itemGroup.akujo_arsenal', 'Akujo: Arsenal dos Clãs', 'Akujo: Clan Arsenal')
m.done(('#8a2a2a', '#2a0c14', 'flame', '#ffd878', '#fff0c0'))
if len(sys.argv) > 1:
    S_ = Image.new('RGBA', (18 * 66, 5 * 66), (70, 72, 80, 255))
    for r, c in enumerate(CL):
        for j, (k, g) in enumerate((k, g) for k in W[c] + ('pickaxe', 'axe', 'shovel', 'hoe') for g in range(3)): S_.alpha_composite(Image.open(m.path(f'assets/akujo_arsenal/textures/item/{c}_{GR[g][0]}_{k}.png')).crop((0,0,32,32)).resize((64, 64), 0), (j * 66, r * 66))
    S_.save(sys.argv[1])
