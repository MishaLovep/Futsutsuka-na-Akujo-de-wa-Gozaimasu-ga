"""Identidade do menu e da barra de atalhos. Requer DejaVu Serif e Sans."""
from PIL import Image, ImageDraw, ImageFont
from pack import Mod, mix

m = Mod('core')
im = Image.new('RGBA',(1280,320))
d = ImageDraw.Draw(im)
for y in range(320):
    opacity = min(1,y/90,(319-y)/90)
    for x in range(0,640,4):
        d.line((x,y,x+3,y), (25,10,35,int(opacity*min(x/260,1)*158)))
        d.line((1279-x,y,1276-x,y), (25,10,35,int(opacity*min(x/260,1)*158)))

def inscription(s,y,size,font,color,stroke):
    face = ImageFont.truetype('DejaVu'+font+'.ttf',size)
    assert face.getlength(s) < 1240
    for offset, ink, edge in ((8,'#3b1426','#200e24'),(0,color,'#4e2132')):
        d.text((640,y+offset),s,font=face,anchor='mm',fill=ink,stroke_width=stroke,stroke_fill=edge)

inscription('Futsutsuka na Akujo',137,103,'Serif-Bold','#ffebba',5)
inscription('C O R T E   D A S   D O N Z E L A S',245,35,'Sans-Bold','#ffd4bf',2)
for side in (-1,1):
    for y,offset,w in ((49,40,305),(247,385,518)):
        d.line((640+side*offset,y,640+side*w,y),'#fbd187',3)
        x=640+side*w
        d.polygon([(x-9,y),(x,y+6),(x+9,y),(x,y-6)],'#ffe6ad')
    for x,y in ((14,38),(10,56)):
        x=640+side*x
        d.ellipse((x-13,y-12,x+13,y+12),'#f99caf','#ffe3bb',3)
d.ellipse((632,39,648,55),'#ffe797')
m.tex('gui/title',im)

def sprite(path, im):
    im.save(m.path('assets/minecraft/textures/gui/sprites/'+path+'.png'))

for state,top,bottom,rim in (
    ('button','#632743','#311532','#d9a769'),
    ('button_highlighted','#b64351','#692547','#ffec99'),
    ('button_disabled','#393040','#241d2b','#766070')):
    im=Image.new('RGBA',(40,20))
    d=ImageDraw.Draw(im)
    for y in range(20):
        d.line((0,y,39,y),mix(top,bottom,y/19))
    d.rectangle((0,0,39,19),outline='#240f23')
    d.rectangle((1,1,38,18),outline=rim)
    for x,q in ((0,1),(39,-1)):
        for y,r in ((0,1),(19,-1)):
            d.point((x,y),(0,0,0,0))
            d.line([(x+6*q,y+r),(x+6*q,y+3*r),(x+3*q,y+3*r),(x+3*q,y+6*r),(x+q,y+6*r)],rim)
    sprite('widget/'+state,im)
    m.json('assets/minecraft/textures/gui/sprites/widget/'+state+'.png.mcmeta',
           {'gui':{'scaling':{'type':'nine_slice','width':40,'height':20,'border':7}}})

bar=Image.new('RGBA',(182,22),'#1d1025')
d=ImageDraw.Draw(bar)
d.rectangle((1,1,180,20),'#2d172eda','#bc804d')
for x in range(1,181,20):
    d.rectangle((x+1,2,x+18,19),'#21142cc0','#66364c')
    d.point((x,1),'#ffe4a2')
    d.point((x,20),'#ffe4a2')
sprite('hud/hotbar',bar)
sel=Image.new('RGBA',(24,23))
d=ImageDraw.Draw(sel)
d.rectangle((0,0,23,22),outline='#7c293d')
d.rectangle((1,1,22,21),outline='#ffdc76')
for x in (1,22):
    for y in (1,21):
        d.rectangle((x-1,y-1,x+1,y+1),'#fff6cd')
sprite('hud/hotbar_selection',sel)
