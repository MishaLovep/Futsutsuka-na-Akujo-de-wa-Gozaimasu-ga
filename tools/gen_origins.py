"""Renascer: cenas da história e textos."""
import math, random, sys
from pack import *
m = Mod('origins'); W, H = 384, 216
def save(n, im): m.tex('gui/story/' + n, im.convert('RGB').quantize(110, dither=Image.Dither.NONE).convert('RGB'))
def person(d, x, y, s, c='#0a0810', umb=None):
    d.ellipse([x - 3 * s, y - 20 * s, x + 3 * s, y - 14 * s], fill=rgb(c)); d.polygon([(x - 4 * s, y - 13 * s), (x + 4 * s, y - 13 * s), (x + 5 * s, y), (x - 5 * s, y)], fill=rgb(c))
    if umb: d.line([x + 4 * s, y - 28 * s, x + 4 * s, y - 8 * s], fill=rgb(c), width=max(1, int(s))); d.pieslice([x - 10 * s, y - 36 * s, x + 18 * s, y - 14 * s], 180, 360, fill=rgb(umb)); [d.line([x + 4 * s, y - 36 * s, x + 4 * s + q * s, y - 25 * s], fill=dark(umb, .3)) for q in (-7, 0, 7)]
def torii(d, x, y, s, c):
    d.rectangle([x - 14 * s, y - 34 * s, x - 11 * s, y], fill=rgb(c)); d.rectangle([x + 11 * s, y - 34 * s, x + 14 * s, y], fill=rgb(c)); d.rectangle([x - 16 * s, y - 28 * s, x + 16 * s, y - 25 * s], fill=dark(c, .15))
    d.polygon([(x - 22 * s, y - 40 * s), (x + 22 * s, y - 40 * s), (x + 19 * s, y - 34 * s), (x - 19 * s, y - 34 * s)], fill=light(c, .12)); d.polygon([(x - 24 * s, y - 43 * s), (x + 24 * s, y - 43 * s), (x + 22 * s, y - 40 * s), (x - 22 * s, y - 40 * s)], fill=dark(c, .45))
def glow(im, x, y, r, c, a=.5):
    px = im.load()
    for j in range(max(0, int(y - r)), min(H, int(y + r))):
        for i in range(max(0, int(x - r)), min(W, int(x + r))):
            t = 1 - math.hypot(i - x, j - y) / r
            if t > 0: px[i, j] = mix(px[i, j][:3], c, round(t * 5) / 5 * a)
def s0():
    q = random.Random(4); im = gradient(W, H, [(0, '#0a1020'), (.6, '#27304e'), (1, '#4a4468')]).convert('RGB'); d = ImageDraw.Draw(im)
    for lay, (y0, c) in enumerate(((60, '#1c2440'), (84, '#141a30'), (104, '#0c1020'))):
        x = -8
        while x < W:
            w = q.randrange(22, 46); top = y0 + q.randrange(-30, 26); d.rectangle([x, top, x + w, 176], fill=rgb(c))
            for yy in range(top + 5, 160, 7):
                for xx in range(x + 4, x + w - 4, 6):
                    if q.random() < .3 + lay * .08: d.rectangle([xx, yy, xx + 2, yy + 3], fill=mix(c, q.choice(['#ffd88a', '#ffe8c0', '#8ac0ff']), .35 + lay * .22))
            x += w + q.randrange(0, 5)
    for x, y, c, t in ((58, 104, '#e0407a', 34), (300, 92, '#40c0d0', 44), (236, 116, '#f0a030', 26)): d.rectangle([x, y, x + 9, y + t], fill=rgb(c)); [d.rectangle([x + 2, y + 3 + k * 8, x + 7, y + 7 + k * 8], fill=light(c, .7)) for k in range(t // 8)]
    d.rectangle([0, 168, W, H], fill=rgb('#10121e')); [d.polygon([(x, 178), (x + 16, 178), (x + 8, 212), (x - 12, 212)], fill=rgb('#5a5c70')) for x in range(20, W, 34)]
    for _ in range(90): x, y = q.randrange(W), q.randrange(170, H); d.line([x, y, x + q.randrange(3, 14), y], fill=mix('#10121e', q.choice(['#ffd88a', '#e0407a', '#40c0d0', '#8ac0ff']), .4))
    glow(im, 348, 150, 60, '#fff4d0', .75); d = ImageDraw.Draw(im); person(d, 188, 194, 1.7, umb='#c83040')
    for _ in range(420): x, y = q.randrange(W), q.randrange(H); l = q.randrange(4, 10); d.line([x, y, x - l // 3, y + l], fill=mix(im.getpixel((x, y)), '#b8c8f0', .35))
    save('scene_0', im)
def s1():
    q = random.Random(8); im = gradient(W, H, [(0, '#05040c'), (.5, '#100c24'), (1, '#05040c')]).convert('RGB'); glow(im, 192, 60, 130, '#5a4a9a', .5); d = ImageDraw.Draw(im)
    for _ in range(170): x, y = q.randrange(W), q.randrange(H); d.point([x, y], fill=mix('#100c24', '#c8d0ff', q.random()))
    pts = [(192 + math.sin(t * .22) * (12 + t * 1.5) + math.sin(t * .07) * 40, t * 2.2) for t in range(100)]; d.line(pts, fill=rgb('#7a0a20'), width=4); d.line(pts, fill=rgb('#ff4a5e'), width=2)
    x, y = 214, 132; d.polygon([(x - 8, y - 22), (x + 6, y - 26), (x + 10, y - 6), (x - 6, y + 4)], fill=rgb('#4a3a7a')); d.ellipse([x - 5, y - 24, x + 5, y - 14], fill=rgb('#f0e4f0')); d.polygon([(x - 6, y - 13), (x + 6, y - 13), (x + 8, y + 6), (x + 22, y + 30), (x + 2, y + 34), (x - 6, y + 8)], fill=rgb('#c8b8f0')); d.polygon([(x - 6, y - 12), (x - 4, y - 4), (x - 26, y - 10), (x - 28, y - 18)], fill=rgb('#b0a0e0')); d.line([x - 7, y - 1, x + 8, y - 1], fill=rgb('#e0506a'), width=3)
    for _ in range(50): xx, yy = x + q.gauss(0, 34), y + q.gauss(0, 34); d.rectangle([xx, yy, xx + 1, yy + 1], fill=rgb(q.choice(['#ffd0ec', '#ffffff', '#c8b8f0'])))
    save('scene_1', im)
def s2():
    q = random.Random(15); im = gradient(W, H, [(0, '#0c1236'), (.55, '#4a3a7a'), (.62, '#c87a9a'), (1, '#1a1a44')]).convert('RGB'); d = ImageDraw.Draw(im)
    for _ in range(200): x, y = q.randrange(W), q.randrange(100); d.point([x, y], fill=mix('#2a2a5a', '#ffffff', q.random()))
    d.polygon([(0, 132), (60, 104), (120, 128), (190, 112), (270, 130), (330, 100), (W, 126), (W, 140), (0, 140)], fill=rgb('#2e2458')); im.paste(gradient(W, 82, [(0, '#8a5a92'), (.3, '#3a2e68'), (1, '#0e0e2a')]).convert('RGB'), (0, 134)); d = ImageDraw.Draw(im)
    torii(d, 192, 176, 2.1, '#c8303a'); [d.line([192 - q.randrange(20, 40), y, 192 + q.randrange(20, 40), y], fill=mix('#3a2e68', '#c8303a', .5)) for y in range(180, 206, 4)]
    for _ in range(46):
        y = 140 + q.random() ** 1.5 * 70; s = .6 + (y - 140) / 45; x = q.randrange(W); glow(im, x, y, 9 * s, '#ffb050', .45); d = ImageDraw.Draw(im); d.rectangle([x - 2 * s, y - 4 * s, x + 2 * s, y], fill=rgb('#ffe0a0')); d.rectangle([x - 2 * s, y, x + 2 * s, y + s], fill=rgb('#7a3a1a')); d.line([x - 3 * s, y + 3 * s, x + 3 * s, y + 3 * s], fill=mix('#3a2e68', '#ffb050', .5))
    person(d, 192, 198, 1.3, '#120c20'); save('scene_2', im)
def s3():
    q = random.Random(21); im = gradient(W, H, [(0, '#140c24'), (.7, '#3a1e4a'), (1, '#0c0814')]).convert('RGB'); d = ImageDraw.Draw(im)
    for i, c in enumerate(('#e8b23a', '#e8402f', '#f4e8c8', '#4a86e8', '#8ab0d8')):
        x = 44 + i * 74; y = 160 - (12 if i in (1, 3) else 22 if i == 2 else 0); glow(im, x, y - 24, 46, c, .8); d = ImageDraw.Draw(im); d.rectangle([x - 14, y - 44, x + 14, y], fill=light(c, .5)); torii(d, x, y, 1.25, '#a82832'); d.polygon([(x - 13, y), (x + 13, y), (x + 13 + (x - 192) * -.12 + 16, H), (x - 13 + (x - 192) * -.12 - 16, H)], fill=mix('#1c1028', c, .3))
    for _ in range(80): x, y = q.randrange(W), q.randrange(H); d.point([x, y], fill=light('#c8a0e0', q.random()))
    save('scene_3', im)
for f in (s0, s1, s2, s3): f()
for l in '''story.akujo.0|Naquela noite chovia. Você voltava para casa com o guarda-chuva vermelho, pensando no que faria no dia seguinte. O dia seguinte não veio.|It was raining that night. You were walking home under a red umbrella, thinking about tomorrow. Tomorrow never came.
story.akujo.1|Não doeu. Houve silêncio, e depois um fio vermelho, fino e quente, puxando você com cuidado pela mão.|It did not hurt. There was silence, and then a red thread, thin and warm, gently pulling you by the hand.
story.akujo.2|Num rio de lanternas, uma voz perguntou: "Se pudesse florescer outra vez, em solo desconhecido, você aceitaria?"|On a river of lanterns, a voice asked: "If you could bloom again, in unknown soil, would you accept?"
story.akujo.3|Você disse que sim. Cinco portas se abriram: terra, fogo, metal, madeira e água. O destino, e não você, escolheria uma.|You said yes. Five doors opened: earth, fire, metal, wood and water. Fate, not you, would choose one.
story.akujo.wheel|O fio vermelho gira entre os cinco clãs...|The red thread spins among the five clans...
story.akujo.chosen|%s. O seu elemento é %s.|%s. Your element is %s.
story.akujo.child_common|Você nasceu numa casa simples da vila do %s. Cresceu com as mãos na terra e o riso fácil. Hoje, aos vinte anos, acordou lembrando de tudo.|You were born in a humble village house of the %s. You grew up with your hands in the soil. Today, at twenty, you woke up remembering everything.
story.akujo.child_court|Sua família, do %s, serve na Corte. Você cresceu entre corredores, chás e segredos. Hoje, aos vinte anos, acordou lembrando de tudo.|Your family, of the %s, serves at the Court. You grew up among corridors, tea and secrets. Today, at twenty, you woke up remembering everything.
story.akujo.child_noble|Você nasceu numa casa nobre do %s, entre sedas e regras. Hoje, aos vinte anos, acordou lembrando de tudo.|You were born to a noble house of the %s, among silk and rules. Today, at twenty, you woke up remembering everything.
story.akujo.child_heir|Você nasceu na casa principal do %s. Todo o clã observa os seus passos. Hoje, aos vinte anos, acordou lembrando de tudo.|You were born to the main house of the %s. The whole clan watches your steps. Today, at twenty, you woke up remembering everything.
rank.akujo.common|Gente do Povo|Commoner
rank.akujo.court|Gente da Corte|Courtier
rank.akujo.noble|Nobreza do Clã|Clan Nobility
rank.akujo.heir|Casa Principal|Main House
rank.akujo.common.desc|Mãos fortes e nada a perder: 2 corações a mais e 20% mais experiência, para sempre.|Strong hands and nothing to lose: 2 extra hearts and 20% more experience, forever.
rank.akujo.court.desc|Criação entre a etiqueta e o chá: seu qi volta mais depressa.|Raised on etiquette and tea: your qi recovers faster.
rank.akujo.noble.desc|Berço de seda e tutores: mais qi, moedas e uma arma do clã.|A silk cradle and tutors: more qi, coins and a clan weapon.
rank.akujo.heir.desc|O sangue da casa principal: muito qi, artes mais fortes e uma arma de mestre.|Blood of the main house: great qi, stronger arts and a master weapon.
story.akujo.epilogue_0|O dragão se desfaz em luz. No lugar dele, o fio vermelho aparece outra vez, esticado entre dois mundos.|The dragon dissolves into light. In its place the red thread appears again, stretched between two worlds.
story.akujo.epilogue_1|"Você ficou de pé", diz uma voz antiga. "A passagem é sua. De um lado, a vida que acabou. Do outro, a que você construiu."|"You stood your ground," says an ancient voice. "The passage is yours. On one side, the life that ended. On the other, the one you built."
story.akujo.epilogue_2|O que você faz?|What do you do?
story.akujo.epilogue_3|Você olha uma última vez. A chuva parou. Alguém deixou flores no cruzamento e sorriu, como quem sente que está tudo bem. Você solta o ar e fecha a porta com carinho.|You look one last time. The rain has stopped. Someone left flowers at the crossing and smiled, as if knowing all is well. You breathe out and gently close the door.
story.akujo.epilogue_4|Lá embaixo, sua mãe já pôs a mesa. Alguém chama o seu nome, este nome, e você responde sem pensar: "Já vou!"|Down below, your mother has set the table. Someone calls your name, this name, and you answer without thinking: "Coming!"
story.akujo.end|Fim|The End
story.akujo.end_stay|E o começo de todo o resto|And the beginning of everything else
story.akujo.end_peek|Dois mundos, um só lar|Two worlds, one home
screen.akujo.stay|Meu lar é aqui|My home is here
screen.akujo.peek|Olhar uma última vez|Look one last time
screen.akujo.live|Continuar a viver|Keep living
kin.akujo.father|Pai|Father
kin.akujo.mother|Mãe|Mother
kin.akujo.grandmother|Avó|Grandmother
kin.akujo.brother|Irmão|Brother
kin.akujo.sister|Irmã|Sister
screen.akujo.skip|Pular|Skip
screen.akujo.click|Clique para continuar|Click to continue
screen.akujo.wake|Abrir os olhos|Open your eyes
screen.akujo.birth|Registro de Nascimento|Birth Record
screen.akujo.of_clan|%s, elemento %s|%s, element %s
screen.akujo.family|Família|Family
screen.akujo.born|Nascimento: %s|Born as: %s
msg.akujo.awake|Você acordou na sua nova vida. Sua família está por perto: converse com a mãe e com a avó.|You woke up in your new life. Your family is near: talk to your mother and grandmother.
msg.akujo.promoted|Sua posição no reino subiu|Your standing in the realm has risen
msg.akujo.promoted_long|Seu renome correu o reino. Você agora é: %s.|Your renown has spread. You are now: %s.'''.splitlines(): m.tr(*l.split('|'))
m.done(('#3a2a6a', '#0e0a24', 'butterfly', '#ff6a80', '#ffe0f0'))
if len(sys.argv) > 1:
    S_ = Image.new('RGB', (W * 2, H * 2)); [S_.paste(Image.open(m.path(f'assets/akujo_origins/textures/gui/story/scene_{i}.png')), (i % 2 * W, i // 2 * H)) for i in range(4)]; S_.resize((W * 4, H * 4), 0).save(sys.argv[1])
