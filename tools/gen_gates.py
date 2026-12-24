"""Portões da Corte: desenho do portão, das folhas, ícone e textos."""
from pack import *
m = Mod('gates')
def R(d, a, b, c, e, col): d.rectangle((a, b, c, e), fill=rgb(col) + (255,))
g = Image.new('RGBA', (126, 126)); d = ImageDraw.Draw(g)
# pilares e vigas
for x in (17, 99):
    R(d, x, 44, x + 9, 122, '#5a1420'); R(d, x + 1, 44, x + 8, 122, '#b03038'); R(d, x + 2, 44, x + 3, 122, '#d85048'); R(d, x + 7, 44, x + 8, 122, '#8a2030')
    for y in (54, 108): R(d, x, y, x + 9, y + 3, '#d8a840'); R(d, x, y + 3, x + 9, y + 3, '#8a5a20')
    R(d, x - 3, 118, x + 12, 125, '#6a6474'); R(d, x - 2, 118, x + 11, 119, '#a09aa8')
for y, c in ((44, '#8a2030'), (45, '#c03a3c'), (46, '#b03038'), (47, '#b03038'), (48, '#a02a34'), (49, '#7a1c2a'), (50, '#d8a840'), (51, '#8a5a20')): R(d, 6, y, 119, y, c)
for x in range(12, 118, 9): R(d, x, 45, x + 2, 48, '#3a9a88'); R(d, x + 1, 46, x + 1, 47, '#a8f0d8')
# placa
R(d, 48, 38, 77, 53, '#6a4210'); R(d, 49, 39, 76, 52, '#e0b850'); R(d, 51, 41, 74, 50, '#2a1430')
motif(d, 'flower', 62.5, 45.5, 4.6, rgb('#ffd8ec') + (255,), rgb('#ffe898') + (255,))
# telhado: linhas curvas que se abrem até o beiral
for i in range(26):
    y = 16 + i; f = i / 25; half = 26 + 35 * f ** 1.5 + (3 if i > 22 else 0); lift = 0
    for x in range(max(0, int(63 - half)), min(126, int(63 + half))):
        u = abs(x - 62.5) / half; yy = y - int(5 * u ** 4 * f); k = (x - 63) % 5
        c = ('#1c5a60', '#2c7f80', '#48aaa0', '#2f8886', '#1f666a')[k]
        if i in (0, 1): c = '#e8c058'
        if i >= 24: c = '#8a5a20' if i == 25 else '#e0b850'
        for q in range(yy, y + 1 if i < 24 else yy + 1):
            if q == yy or g.getpixel((x, q))[3] == 0: g.putpixel((x, q), rgb(c) + (255,))
R(d, 36, 11, 89, 16, '#1c5a60'); R(d, 36, 11, 89, 12, '#48aaa0'); R(d, 36, 16, 89, 16, '#8a5a20')
for s in (1, -1):
    for px, py in ((28, 14), (27, 13), (27, 12), (28, 11), (28, 10), (29, 9), (29, 8), (28, 7), (27, 7), (27, 8)):
        x = int(62.5 + s * px); R(d, x, py, x + 1, py + 1, '#e8c058')
# lanternas
for x in (10, 111):
    R(d, x + 2, 52, x + 2, 59, '#3a2418'); d.ellipse((x - 2, 59, x + 6, 71), fill=rgb('#c8302c') + (255,)); d.ellipse((x, 60, x + 4, 70), fill=rgb('#ff8a50') + (255,)); R(d, x, 59, x + 4, 59, '#e8c058'); R(d, x, 71, x + 4, 71, '#e8c058'); R(d, x + 2, 72, x + 2, 76, '#e8c058')
m.tex('gui/gate', g)
p = Image.new('RGBA', (72, 70)); d = ImageDraw.Draw(p)
for s in (0, 36):
    R(d, s, 0, s + 35, 69, '#4a1018'); R(d, s + 1, 1, s + 34, 68, '#a02a32')
    for x in range(s + 1, s + 35, 6): R(d, x, 1, x, 68, '#7a1c28'); R(d, x + 1, 1, x + 1, 68, '#bc3c40')
    for y in (10, 56): R(d, s + 1, y, s + 34, y + 4, '#d8a840'); R(d, s + 1, y, s + 34, y, '#ffe090'); R(d, s + 1, y + 4, s + 34, y + 4, '#8a5a20')
    for y in range(20, 52, 9):
        for x in range(s + 6, s + 33, 8): R(d, x, y, x + 2, y + 2, '#c89030'); R(d, x, y, x + 1, y + 1, '#ffe090')
    k = s + (29 if s == 0 else 4); d.ellipse((k - 3, 31, k + 5, 39), fill=rgb('#e0b850') + (255,)); d.ellipse((k - 1, 33, k + 3, 37), fill=rgb('#5a3410') + (255,))
m.tex('gui/door', p)
for l in '''gate.akujo.title|Portões da Corte|Court Gates
gate.akujo.open|Abrir os portões|Open the gates
gate.akujo.close|Fechar os portões|Close the gates
gate.akujo.manage|Portões abertos|Gates are open
gate.akujo.intro|Abra este mundo para amigos que tenham o modpack. Você recebe um código e manda para eles.|Open this world to friends who have the modpack. You get a code to send them.
gate.akujo.note|O mundo fica aberto só enquanto você joga.|The world stays open only while you play.
gate.akujo.who1|Entrada: eu decido quem entra|Entry: I decide who enters
gate.akujo.who0|Entrada: qualquer um com o código|Entry: anyone with the code
gate.akujo.pvp1|Duelos entre jogadores: sim|Player duels: on
gate.akujo.pvp0|Duelos entre jogadores: não|Player duels: off
gate.akujo.commands1|Comandos para visitas: sim|Commands for guests: on
gate.akujo.commands0|Comandos para visitas: não|Commands for guests: off
gate.akujo.opening|Abrindo|Opening
gate.akujo.opening2|Pedindo um código ao servidor de ligação.|Asking the relay for a code.
gate.akujo.slow|Está demorando mais que o normal. Veja sua internet ou tente de novo.|This is taking longer than usual. Check your internet or try again.
gate.akujo.local|Aberto só na sua rede|Open on your network only
gate.akujo.local2|Não consegui um código. Quem está na mesma casa entra por Multijogador.|Could not get a code. People at home can join through Multiplayer.
gate.akujo.local3|Falta o mod e4mc para jogar pela internet. Quem está na mesma casa entra por Multijogador.|The e4mc mod is missing. People at home can join through Multiplayer.
gate.akujo.retry|Tentar de novo|Try again
gate.akujo.your_code|Seu código, para mandar aos amigos:|Your code, to send to friends:
gate.akujo.copied|Código copiado!|Code copied!
gate.akujo.copy|Copiar código|Copy code
gate.akujo.empty|Ninguém chegou ainda. Quando alguém bater, um cartão aparece na tela.|No one is here yet. A card will show up when someone knocks.
gate.akujo.kick|Despedir|Send away
gate.akujo.let_in|Abrir|Let in
gate.akujo.turn_away|Recusar|Refuse
gate.akujo.knock|%s bate aos portões|%s is at the gates
gate.akujo.knock_keys|[%s] abrir   [%s] recusar   %s s|[%s] let in   [%s] refuse   %s s
gate.akujo.knock_menu|Feche esta tela para responder (%s s)|Close this screen to answer (%s s)
gate.akujo.knock_chat|%s bate aos portões.|%s is at the gates.
gate.akujo.opened|Portões abertos. Código, já copiado: %s|Gates open. Code, already copied: %s
gate.akujo.failed|Não consegui um código para jogar pela internet. O mundo está aberto só na sua rede.|Could not get a code. The world is open on your network only.
gate.akujo.join|Entrar com código|Join with code
gate.akujo.join_intro|Peça o código a quem abriu os portões e escreva aqui.|Ask whoever opened the gates for the code and type it here.
gate.akujo.join_note|É preciso ter a mesma versão do modpack (%s). Seu progresso fica guardado no mundo do seu amigo.|You need the same modpack version (%s). Your progress is kept in your friend's world.
gate.akujo.code|Código|Code
gate.akujo.paste|Colar|Paste
gate.akujo.enter|Bater aos portões|Knock on the gates
gate.akujo.friend_world|Mundo de um amigo|A friend's world
gate.akujo.waiting|Você bateu aos portões. Esperando %s abrir...|You knocked. Waiting for %s to open...
gate.akujo.version|O mundo usa o modpack %s e você tem o %s. Usem a mesma versão.|The world uses modpack %s and you have %s. Use the same version.
gate.akujo.closed|Os portões estão fechados.|The gates are closed.
gate.akujo.refused|Os portões não se abriram para você.|The gates did not open for you.
gate.akujo.no_answer|Ninguém atendeu. Avise seu amigo e tente de novo.|No one answered. Tell your friend and try again.
gate.akujo.again|Você bateu de novo por outra janela.|You knocked again from another window.
gate.akujo.kicked|A visita terminou.|The visit is over.
key.akujo.gate_yes|Abrir para quem bate|Let the visitor in
key.akujo.gate_no|Recusar quem bate|Refuse the visitor'''.splitlines(): m.tr(*l.split('|'))
m.done(('#b03038', '#4a1018', 'flower', '#ffe898', '#ffffff'))
