"""Miniaturas originais, molduras e faixas de vida. Um atlas por encontro."""
from math import sin, cos, pi
from random import Random
from PIL import Image, ImageDraw
from pack import Mod, mix

# esmalte, luz, metal, fundo
themes = {
    'yuki_onna': ('#2779c6', '#abfaff', '#c6eeff', '#102649'),
    'shuten': ('#a81d23', '#ff8031', '#ffbb45', '#350e21'),
    'kyuubi': ('#d62d1c', '#ffbc49', '#ffe096', '#461528'),
    'jorogumo': ('#9c124c', '#ff6583', '#f7c059', '#290d28'),
    'tengu': ('#452d99', '#be9dfd', '#dfd4ff', '#181332'),
    'trial_lion': ('#b95916', '#ffd455', '#ffe3a3', '#36142a'),
    'kodoku_queen': ('#691089', '#f169f3', '#edabff', '#2b0b39'),
    'ibaraki': ('#7a2a4a', '#ff9a3a', '#f0b858', '#26101e'),
    'namazu': ('#4a6a78', '#ffd06a', '#d8b878', '#1a2228'),
    'musha': ('#b8882a', '#fff0a8', '#ffe28a', '#2a1c10'),
    'jubokko': ('#8a2438', '#ff8a8a', '#c8905a', '#24100e'),
    'umibozu': ('#1a4a9a', '#7ae4ff', '#a8d8f0', '#0a1430'),
    'celestial_dragon': ('#1261a3', '#39f6ee', '#ffd777', '#10214b')
}


def champion(im, name):
    """Rosto recortado do próprio modelo."""
    import os, tempfile, gen_rigs
    from rig import preview
    f = tempfile.mktemp('.png'); preview([gen_rigs.R[name]], f, gen_rigs.b_, scale=7, yaw=8 if name != 'namazu' else 0, pitch=2, cols=1, cell=520); p = Image.open(f).convert('RGBA'); os.remove(f); bg = p.getpixel((0, 0)); px = p.load()
    for x in range(p.width):
        for y in range(p.height):
            if px[x, y] == bg: px[x, y] = (0, 0, 0, 0)
    b = p.getbbox(); w, h = b[2] - b[0], b[3] - b[1]; k, cx, cy = {'ibaraki': (.42, .5, .27), 'namazu': (.62, .5, .62), 'musha': (.34, .5, .37), 'jubokko': (.5, .5, .5), 'umibozu': (.42, .5, .17)}[name]; s = int(max(w, h) * k); x, y = int(b[0] + w * cx), int(b[1] + h * cy)
    face = p.crop((x - s // 2, y - s // 2, x - s // 2 + s, y - s // 2 + s)).resize((34, 34), Image.LANCZOS); mask = Image.new('L', (34, 34)); ImageDraw.Draw(mask).ellipse((0, 0, 33, 33), fill=255); im.paste(face, (5, 4), Image.composite(face.getchannel('A'), Image.new('L', (34, 34)), mask))


def portrait(d, name, base, bright, gold, dark):
    # Desenho bilateral em torno do eixo x=22.
    ink, white, red = '#1b0e22', '#fff9e7', '#e83936'
    ice = name == 'yuki_onna'
    for sign in (-1, 1):
        def poly(color, *xy):
            d.polygon([(22 + sign*x, 21+y) for x,y in xy], color)
        def line(color, *xy):
            d.line([(22 + sign*x, 21+y) for x,y in xy], color)
        if name in ('yuki_onna', 'jorogumo'):
            hair, shade, eye = ('#f1fbff','#80aee4','#2058b3') if ice else ('#422041','#190d26',red)
            poly(shade,(0,-11),(7,-10),(11,-5),(13,12),(7,15),(0,13))
            poly(hair,(0,-11),(7,-9),(10,-5),(11,10),(6,5),(0,6))
            poly('#edb5b9',(0,-6),(8,-6),(7,6),(2,10),(0,10))
            poly('#fff1e4',(0,-6),(7,-5),(6,5),(2,8),(0,9))
            poly(gold,(0,12),(6,7),(11,11),(5,15),(0,15))
            poly(base,(0,13),(6,8),(7,9),(0,15))
            poly(shade,(0,-9),(8,-7),(9,6),(6,-3),(5,-1),(4,-4),(2,-1),(0,-2))
            poly(hair,(0,-10),(8,-7),(9,2),(6,-5),(5,-2),(4,-5),(2,-2),(0,-3))
            line(ink,(2,1),(6,1),(7,0))
            poly(eye,(2,2),(5,2),(4,4),(3,4))
            line(white,(3,2),(3,2))
            line('#ffacb1',(5,5),(6,5))
            line('#c34b69',(0,7),(1,7))
            for x in (0,4,8):
                h = 16-x//2
                if ice:
                    poly('#63cbff',(x-2,-8),(x,-h),(x+2,-8),(x,-6))
                    line(white,(x-1,-9),(x,-h))
                else:
                    line(gold,(x,-7),(x+3,-h+2))
                    d.ellipse((20+sign*x,10,24+sign*x,14),red,gold)
            line(gold,(10,-3),(10,4))
            poly(bright,(10,3),(12,5),(10,7),(8,5))
        elif name in ('shuten','tengu'):
            oni = name == 'shuten'
            poly(ink if oni else white,(0,-13),(9,-11),(14,-5),(11,0),(14,9),(5,13),(0,15))
            poly('#972039',(0,-7),(9,-6),(10,4),(6,10),(0,11))
            poly('#ef4831',(0,-7),(8,-6),(8,3),(5,8),(0,8))
            if oni:
                poly(gold,(5,-7),(9,-15),(10,-8),(7,-4))
                poly(white,(3,8),(6,4),(6,9))
                line(ink,(0,7),(3,6))
            else:
                poly(ink,(0,-15),(4,-14),(5,-10),(0,-9))
                poly(white,(0,5),(5,6),(9,4),(5,10),(0,14))
            poly(ink,(1,2),(8,-2),(6,3),(2,3))
            line('#ffec61',(3,2),(6,1))
            poly(ink if oni else white,(1,0),(5,-5),(10,-4),(2,1))
            if not oni:
                poly('#ae1930',(0,2),(2,3),(2,9),(0,11))
                line('#ff8257',(0,2),(0,8))
        elif name == 'kodoku_queen':
            poly(base,(0,-11),(7,-8),(11,1),(7,8),(0,10))
            for x,y in ((3,-5),(6,0),(3,4)):
                d.ellipse((20+x*sign,19+y,24+x*sign,23+y),ink,gold)
                line(bright,(x,y),(x,y+1))
            line(bright,(5,-7),(10,-13),(13,-10))
            poly(gold,(7,4),(10,6),(8,11),(2,14),(6,9))
            for y in (-4,1,6):
                line(bright,(8,y),(13,y-4),(15,y))
        else:
            fox, dragon = name == 'kyuubi', name == 'celestial_dragon'
            fur = white if fox else '#40c0ce' if dragon else '#ed9c32'
            for y in (-7,-1,5):
                poly(gold,(4,y),(14,y-3),(10,y+2),(14,y+4),(6,y+6))
            poly(fur,(0,-9),(6,-8),(12,-13),(10,-2),(13,4),(5,10),(0,12))
            poly(red if fox else base,(7,-7),(11,-11),(9,-4))
            if dragon:
                line(gold,(4,-6),(7,-15),(7,-11),(12,-12))
                line(white,(5,-7),(8,-14))
            poly(base,(0,-7),(3,-4),(0,-1))
            poly(ink,(1,2),(9,-3),(7,2),(3,4))
            line(bright,(3,2),(6,1))
            line(red if fox else gold,(5,5),(10,3))
            poly(white,(0,4),(6,6),(4,9),(0,10))
            poly(ink,(0,5),(3,5),(0,7))
            if dragon:
                line(gold,(2,7),(11,10),(14,7))
            elif not fox:
                d.ellipse((19+sign*8,10,25+sign*8,16),base,white)

def atlas(name, colors):
    base, light, gold, dark = colors
    im = Image.new('RGBA',(288,64))
    d = ImageDraw.Draw(im)
    rng = Random(name)
    d.polygon([(30,6),(236,6),(249,18),(276,18),(283,23),(275,30),(30,30)],dark,gold)
    d.line([(34,16),(243,16)],base)
    d.rectangle((39,18,246,28),dark,gold)
    d.rectangle((41,20,244,26),'#120e20')
    for x in range(46,244,10):
        if name == 'yuki_onna':
            y = rng.randint(32,40)
            d.polygon([(x-5,29),(x+3,29),(x,y)],base)
            d.polygon([(x-3,29),(x+1,29),(x,y)],light)
            d.line((x-3,29,x,y-2),'#ffffff')
        elif name == 'jorogumo':
            d.line([(x-5,29),(x,36),(x+5,29)],gold)
            d.line([(x-5,32),(x,34),(x+5,32)],base)
        elif name in ('shuten','kyuubi'):
            d.polygon([(x-6,29),(x+1,31),(x+5,29),(x+1,34),(x-4,37),(x-2,34)],base)
            d.line((x-4,29,x,32,x+3,29),light)
        elif name in ('celestial_dragon','tengu'):
            d.polygon([(x-6,29),(x+6,29),(x+9,36),(x,33)],base,gold)
        else:
            d.polygon([(x-5,29),(x+5,29),(x,34)],dark,gold)
            d.point((x,31),light)
    for r,c in ((12,dark),(10,gold),(8,base),(5,light),(2,'#ffffff')):
        d.polygon([(260-r,23),(260,23-r),(260+r,23),(260,23+r)],c)
    for r,c in ((21,dark),(20,gold),(19,base),(17,dark)):
        d.ellipse((22-r,21-r,22+r,21+r),c)
    if name in ('ibaraki','namazu','musha','jubokko','umibozu'): champion(im,name)
    else: portrait(d,name,*colors)
    # Faixa contínua de 204 px, com 84 px de sobra para rolagem.
    for x in range(288):
        for y in range(7):
            wave = sin(2*pi*(x+y)/21)*.16 + sin(2*pi*(x-2*y)/28)*.11
            c = mix(base,light,min(1,max(0,.85-y*.11+wave)))
            d.point((x,44+y),mix(c,'#ffffff',.5) if y == 0 else c)
    for i in range(8):
        x = i*10+4
        if name == 'yuki_onna':
            for a in range(6):
                angle = i*pi/12 + a*pi/3
                d.line((x,57,round(x+4*cos(angle)),round(57+4*sin(angle))),light)
        elif name in ('shuten','kyuubi'):
            d.polygon([(x-2,60),(x-2,57),(x+int(2*sin(i*pi/4)),53),(x+2,59),(x,61)],light)
        elif name == 'tengu':
            d.arc((x-4,54,x+4,60),i*45,i*45+210,light)
        else:
            r = 1 + round(1+sin(i*pi/4))
            d.polygon([(x-r,57),(x,57-r),(x+r,57),(x,57+r)],light)
        d.point((x,57),'#ffffff')
    return im

if __name__ == '__main__':
    for name, colors in themes.items():
        Mod('bestiary').tex('gui/boss_'+name,atlas(name,colors))
