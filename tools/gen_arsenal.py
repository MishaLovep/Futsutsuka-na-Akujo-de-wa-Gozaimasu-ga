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
# O eixo longitudinal vai do pomo (0) à ponta (80). Todas as peças são
# montadas já em diagonal para preservar a nitidez dos pixels no inventário.
METAL = {
 'kou': ('#381933','#984030','#ef842f','#ffe891','#fff4bd','#f63245'),
 'shu': ('#250e30','#831739','#e92935','#ff9239','#fff3bc','#ffcc30'),
 'kin': ('#271330','#623063','#d09952','#fff4af','#fffffe','#ed4590'),
 'ran': ('#092439','#0b625b','#25b978','#bafa89','#ffffd0','#e079ff'),
 'gen': ('#101840','#2c3690','#2778df','#54e9ff','#efffff','#a18cff')
}

def art(kind,c,g,frame=0):
    ink,low,mid,ice,white,jewel=METAL[c]
    gold='#ffcb53' if g else '#c08e5d'
    if g==0: mid,ice,white='#8592ad','#c9e1e9','#f0f7ee'
    im=Image.new('RGBA',(64,64))
    d=ImageDraw.Draw(im)
    def xy(s,w): return round(4+.7*(s+w)),round(59+.7*(w-s))
    def poly(pts,color): d.polygon([xy(*p) for p in pts],fill=color)
    def line(pts,color,w=1): d.line([xy(*p) for p in pts],fill=color,width=w)
    def gem(s,v,r):
        for size,col in ((r+1,ink),(r,gold),(r-1,low),(r-2,jewel)):
            if size>0: poly([(s-size,v),(s,v-size),(s+size,v),(s,v+size)],col)
        line([(s,v-1),(s+1,v-1)],white)
    def facet(pts):
        poly(pts,low)
        line(pts,ice,3)
        line(pts,white)
    tools=kind in ('pickaxe','shovel','axe','hoe')
    h=49 if tools else dict(katana=23,jian=22,war_fan=25,kanabo=33,twin_blades=19,kama=47,bo_staff=53).get(kind,39)
    line([(1,0),(h+3,0)],ink,7)
    line([(2,0),(h,0)],low,5)
    line([(3,-1),(h,-1)],mid,2)
    for s in range(6,h-1,4):
        line([(s-2,2),(s+1,-2)],gold if s%12==6 else ice,1)
    gem(4,0,3+g)
    if kind in ('katana','jian','naginata','guandao','yari'):
        # Chama, gume duplo, lua de gelo, alabarda e lança.
        if kind=='katana': edge=[(h,-3),(41,-4),(60,-6),(73,-10),(76,-9),(68,-3),(45,3),(h,4)]
        elif kind=='jian': edge=[(h,-4),(34,-7),(60,-4),(79,0),(60,4),(34,7),(h,4)]
        elif kind=='naginata': edge=[(h,-2),(52,-9),(65,-13),(72,-11),(63,-9),(54,-2),(h,4)]
        elif kind=='guandao': edge=[(h,-4),(49,-14),(59,-17),(70,-10),(78,-2),(64,-5),(55,1),(h,4)]
        else: edge=[(h,-2),(57,-8),(79,0),(57,8),(h,2)]
        facet(edge)
        poly([edge[0],edge[1],edge[2],(h+9,-1),(h,1)],mid)
        line(edge[:4],white,2)
        line([(h,0),edge[2]],ice,2)
        if kind=='katana':
            for s in range(32,63,9):
                poly([(s,-3),(s+3,-10),(s+10,-14),(s+6,-9),(s+12,-6)],mid)
                line([(s,-3),(s+5,-9),(s+9,-13)],gold)
        if kind=='yari':
            for i in (-1,1): facet([(h+1,0),(50,13*i),(62,14*i),(53,9*i),(h+7,0)])
        if g>0:
            for i in (-1,1):
                poly([(h-1,0),(h-5,i*(8+g*2)),(h+8,i*(9+g*2)),(h+1,i*5)],gold)
                line([(h-2,0),(h-2,i*9),(h+5,i*11)],low,2)
    elif kind=='twin_blades':
        for i in (-1,1):
            edge=[(7,15*i),(25,9*i),(47,4*i),(63,-11*i),(73,-8*i),(54,4*i),(25,14*i),(10,19*i)]
            facet(edge)
            line([(6,16*i),(28,11*i)],gold,4)
            line([(6,16*i),(28,11*i)],ink,2)
            line([(24,4*i),(29,19*i)],gold,3)
            gem(27,11*i,4)
        h=44
    elif kind=='war_fan':
        import math
        for i in range(11):
            def arc(j,r):
                a=(j-5.5)*.21
                return h+math.cos(a)*r,math.sin(a)*r
            pts=[(h,0),arc(i,36),arc(i+.5,39+g*2),arc(i+1,36)]
            poly(pts,mid if i%2 else low)
            line(pts[1:],gold,3)
            line([(h,0),pts[1]],ice,1)
            line([arc(i,25),arc(i+1,25)],jewel,3)
        line([(h,0),arc(11,36)],white,2)
    elif kind=='kanabo':
        facet([(32,-5),(62,-10),(72,-7),(76,0),(72,7),(62,10),(32,5)])
        line([(33,0),(72,0)],mid,7)
        for s in range(39,70,8):
            line([(s,-7),(s,7)],gold,2)
            for i in (-1,1):
                poly([(s-4,6*i),(s,15*i),(s+4,6*i)],ice)
            gem(s,0,3)
    elif kind=='bo_staff':
        line([(2,0),(73,0)],low,5)
        for s in range(7,71,7): line([(s,-2),(s+2,2)],gold,2)
        for s,i in ((16,-1),(58,1)):
            for side in (-1,1): facet([(s,0),(s+7*i,10*side),(s+13*i,7*side),(s+6*i,5*side),(s,0)])
            gem(s+8*i,0,6)
        h=58
    elif kind=='kama':
        facet([(45,0),(58,-6),(57,-19),(46,-31),(27,-36),(39,-28),(46,-16),(43,-6)])
        line([(50,0),(52,-16),(45,-27)],mid,4)
        line([(50,0),(52,-16),(45,-27)],gold)
    elif kind=='axe':
        for i in ([-1,1] if g==2 else [-1]):
            facet([(43,0),(42,12*i),(34,21*i),(51,23*i),(63,16*i),(64,8*i),(55,11*i),(56,0)])
            line([(40,21*i),(52,19*i),(61,14*i)],mid,4)
            line([(47,0),(50,16*i)],gold,2)
        line([(47,0),(68,0)],ice,4)
    elif kind=='pickaxe':
        for i in (-1,1):
            facet([(47,0),(48,13*i),(37,28*i),(53,18*i),(58,5*i),(55,0)])
            line([(51,0),(53,12*i),(46,20*i)],mid,3)
            line([(50,0),(50,12*i)],gold)
        gem(60,0,5)
    elif kind=='hoe':
        facet([(46,6),(58,5),(58,-10),(50,-21),(29,-24),(39,-18),(47,-8)])
        line([(51,4),(53,-10),(47,-17),(34,-22)],mid,3)
        if g: facet([(48,-3),(42,-10),(33,-13),(44,-14),(52,-9)])
    elif kind=='shovel':
        facet([(46,-5),(52,-12),(64,-12),(77,0),(64,12),(52,12),(46,5)])
        poly([(47,0),(55,-9),(64,-8),(73,0),(62,7)],mid)
        line([(50,0),(71,0)],ice,3)
        line([(9,-1),(12,-6),(17,0),(12,6),(9,1)],gold,2)
    line([(h-2,-6),(h-2,6)],ink,4)
    line([(h-2,-6),(h-2,6)],gold,2)
    if g:
        # Adornos do clã: espigões, labaredas, aros, folhas e pingentes de gelo.
        for side in (-1,1):
            q=lambda pts:[(x,y*side) for x,y in pts]
            if c=='ran': facet(q([(h,3),(h-5,12),(h-17,14),(h-11,6),(h,3)]))
            elif c=='gen': facet(q([(h,4),(h-4,11),(h-17,17),(h-8,6),(h,4)]))
            elif c=='shu': poly(q([(h,4),(h-3,12),(h-16,16),(h-10,11),(h-20,10),(h-9,6)]),mid)
            elif c=='kin': line(q([(h,4),(h-9,12),(h-14,7),(h-7,4),(h,4)]),gold,2)
            else: poly(q([(h,4),(h-6,14),(h-11,14),(h-9,7)]),mid)
        line([(h,2),(h-5,9),(h-13,14),(h-16,22)],jewel,2)
        gem(h-16,22,3)
    gem(h,0,4+g)
    if g==2:
        # Brilho percorre a arma sem iluminar os pixels transparentes.
        for x in range(64):
            for y in range(64):
                p=im.getpixel((x,y))
                if p[3] and abs(x-y+48-14*frame)<3 and frame>0:
                    im.putpixel((x,y),tuple(mix(p[:3],white,.75))+(255,))
        for s,v in [(h+8,-15),(h-8,17),(h+19,9)]:
            if 3<s<68:
                x,y=xy(s,v)
                d.line((x-2,y,x+2,y),ice)
                d.line((x,y-2,x,y+2),ice)
                d.point((x,y),white)
    outline=im.getchannel('A').filter(ImageFilter.MaxFilter(3))
    base=Image.new('RGBA',(64,64),ink)
    base.putalpha(outline)
    return Image.alpha_composite(base,im)

for c, v in CL.items():
    for k in W[c] + ('pickaxe', 'axe', 'shovel', 'hoe'):
        pt, en, gen = NM[k]
        for g, (gid, gpt, gen_) in enumerate(GR):
            n = f'{c}_{gid}_{k}'; suf = gpt if g < 2 else {'o': 'Lendário', 'a': 'Lendária', 'as': 'Lendárias'}[gen]
            m.item(n, f'{pt} {suf} de {v[4]}', f'{gen_} {v[4]} {en}', art(k, c, g), 'item/handheld')
            if g==2:
                strip = Image.new('RGBA',(64,64*8))
                for frame in range(8):
                    strip.paste(art(k,c,g,frame),(0,64*frame))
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
        for j, (k, g) in enumerate((k, g) for k in W[c] + ('pickaxe', 'axe', 'shovel', 'hoe') for g in range(3)): S_.alpha_composite(Image.open(m.path(f'assets/akujo_arsenal/textures/item/{c}_{GR[g][0]}_{k}.png')).crop((0,0,64,64)).resize((64, 64), 0), (j * 66, r * 66))
    S_.save(sys.argv[1])
