"""Família do jogador, pretendentes adultos e conversa do dia a dia. Texto original. Chamado por gen_personas.py."""
COIN = 'akujo_core:imperial_coin'; H, B, K, L = 'akujo_harvest:', 'akujo_bestiary:', 'akujo_core:', 'akujo_structures:'

def lines(t):
    d = {}
    for l in t.strip().splitlines():
        k, v = l.split('|', 1); d.setdefault(k.strip(), []).append(v.strip())
    return d

PLAYER = lines('''
empathy|Deve ter sido difícil. Quer descansar um pouco?
empathy|Estou aqui para ouvir, sem pressa.
empathy|Isso também me tocaria.
humor|Pelo menos ninguém caiu no poço hoje.
humor|Se serve de consolo, meu cabelo está pior.
humor|Posso cobrar entrada por essa história?
praise|Pouca gente faria isso tão bem quanto você.
praise|Admiro a sua dedicação.
praise|Dá gosto ver alguém como você trabalhar.
direct|Então resolva logo e siga em frente.
direct|O que falta para isso terminar?
direct|Fale sem rodeios. Eu aguento.
curious|E por que você acha que é assim?
curious|Conte mais. Como isso começou?
curious|O que você aprendeu com isso?
love_empathy|Quando você fala, o resto do dia fica mais leve.
love_empathy|Eu notei que você cuida de todos. Quem cuida de você?
love_humor|Treinei uma frase bonita, mas esqueci ao ver você.
love_humor|Se tropeçar hoje, a culpa é do seu sorriso.
love_praise|Você é a melhor parte desta região inteira.
love_praise|Nem os jardins da Corte me prendem o olhar assim.
love_direct|Gosto de você. Achei melhor dizer.
love_direct|Vim até aqui só para ver você.
love_curious|Com o que você sonha quando ninguém está olhando?
love_curious|Quero saber tudo de que você gosta. Comece por qualquer parte.
''')
MOOD = {}
def mood(id, likes, hates, t): d = lines(t); d['likes'] = likes.split(); d['hates'] = hates.split(); MOOD[id] = d
mood('gentle', 'empathy curious', 'direct', '''
chat|Claro. O tempo passa melhor com companhia.
chat|Sente-se. Eu tenho ouvidos e um pouco de chá.
back|Sobre o que quer falar?
back|Diga, estou ouvindo.
day|Uma criança me trouxe um passarinho caído. Passei a manhã inteira tentando convencê-lo a comer.
day|Acordei antes do sol e fiquei escutando a casa respirar. Foi um bom dia, sem nada de grandioso.
day|Plantei três mudas. Uma já murchou. Pedi desculpas a ela.
advice|Quando não souber o que fazer, cuide de algo pequeno. A resposta costuma aparecer enquanto as mãos trabalham.
advice|Não responda com raiva antes de comer. Metade das brigas é fome.
worry|Tenho medo de não perceber quando alguém precisa de mim. As pessoas escondem tão bem...
worry|Às vezes ajudo tanto os outros que esqueço de perguntar o que eu quero.
private|Ah... é bobagem. Quando nos conhecermos melhor, eu conto.
good_empathy|Obrigada por dizer isso. Eu precisava ouvir, e nem sabia.
good_curious|Que pergunta boa. Ninguém tinha se interessado pelo começo da história.
ok|É verdade. Vou pensar nisso com carinho.
bad|Ah... sim. Talvez eu tenha falado demais.
gossip|Não é bem fofoca, é uma gentileza: {other} fica de olhos brilhando quando ganha {item}.
gossip|Se quiser alegrar {other}, leve {item}. Funciona sempre.
rank_common|Mãos que trabalham são mãos bonitas. Seja bem-vinda a sua visita.
rank_court|Você serve à Corte, não é? Então merece sentar um pouco.
rank_noble|Não precisava vir até aqui em pessoa... Fico contente que tenha vindo.
rank_heir|Dizem que você vai decidir muitas coisas um dia. Lembre-se dos pequenos.
''')
mood('proud', 'praise direct', 'humor', '''
chat|Você tem alguns minutos do meu tempo. Use-os bem.
chat|Conversar? Muito bem. Que seja interessante.
back|E então? Prossiga.
back|Ainda estou aqui. Fale.
day|Corrigi o trabalho de quatro pessoas e refiz o de uma quinta. Um dia como os outros.
day|Alguém ousou dizer que estava "bom o suficiente". Não existe tal coisa.
day|Treinei até acertar. Depois treinei até não conseguir errar.
advice|Se vai fazer, faça de modo que ninguém precise fazer de novo.
advice|Postura. O mundo ouve primeiro as costas, depois a boca.
worry|Todos esperam que eu acerte. Ninguém pergunta quanto custa.
worry|E se um dia o meu melhor não bastar? ...Esqueça que ouviu isso.
private|Não costumo discutir isso com quem mal conheço.
good_praise|Naturalmente. ...Mas é agradável ouvir de alguém que entende.
good_direct|Finalmente alguém que não enrola. Gosto disso.
ok|Hm. Aceitável.
bad|Isso era para ser engraçado?
gossip|Não sou de comentários, mas {other} perde toda a pose diante de {item}. Faça o que quiser com isso.
gossip|{other} fingiria desinteresse, porém guarda {item} como tesouro.
rank_common|Origem humilde não é defeito. Trabalho malfeito, sim. Mostre-me qual dos dois você é.
rank_court|Gente da Corte. Então sabe dobrar uma manga direito. Já é um começo.
rank_noble|Sangue nobre. Espero que os modos acompanhem.
rank_heir|Uma linhagem dessas pesa. Carregue sem reclamar, como eu.
''')
mood('stern', 'direct empathy', 'praise', '''
chat|Pode falar. Continuo atento ao redor.
chat|Tenho um momento.
back|Mais alguma coisa?
back|Prossiga.
day|Três rondas, nenhum incidente. É assim que um bom dia deve ser: sem história para contar.
day|Afiei as lâminas. Revi as saídas. Dormi pouco.
day|Encontrei pegadas onde não deveria haver. Já resolvi.
advice|Olhe para as mãos de quem fala com você. A boca mente antes.
advice|Quem corre primeiro cansa primeiro. Espere o outro errar.
worry|Um dia vou chegar tarde. Todo guarda pensa nisso.
worry|Não sei fazer outra coisa além de vigiar. Às vezes isso me incomoda.
private|Assunto meu.
good_direct|Certo. Palavras contadas. Assim eu gosto.
good_empathy|...Obrigado. Não estou acostumado a que perguntem.
ok|Entendo.
bad|Elogios não protegem ninguém.
gossip|Observei que {other} sempre procura por {item}. Informação sua agora.
gossip|{other}. Leve {item}. Não diga que fui eu.
rank_common|Venho de baixo também. Mantenha as costas retas.
rank_court|Conheço seu posto. Faça-o bem e não teremos problemas.
rank_noble|Com sua licença. Ande sempre com escolta.
rank_heir|Dobrei a guarda por sua causa. Não discuta.
''')
mood('cheerful', 'humor curious', 'direct', '''
chat|Oba, conversa! Puxe um banco. Ou uma pedra. A pedra é mais firme.
chat|Eu estava justamente procurando uma desculpa para parar de trabalhar!
back|Vamos, vamos, o que mais?
back|Ainda tenho fôlego. Pergunte!
day|O galo cantou, eu respondi, ele ficou ofendido. Desde então não nos falamos.
day|Vendi um balde furado como regador. Os dois lados saíram felizes!
day|Perdi o chapéu, achei o chapéu, era de outra pessoa. Um dia cheio.
advice|Leve sempre comida a mais. Você nunca sabe se vai encontrar um amigo ou um dia ruim.
advice|Se a estrada tiver lanternas, siga. Se tiver olhos roxos, corra.
worry|Rio alto porque o silêncio me assusta um pouco. Pronto, falei. Não espalhe!
worry|Acha que as pessoas se lembram de mim depois que eu viro a esquina?
private|Segredo! Pague com amizade e eu vendo barato.
good_humor|Ha! Essa eu vou roubar e contar como se fosse minha!
good_curious|Ah, você QUER mesmo saber? Então preste atenção, porque melhora!
ok|Pois é, pois é!
bad|Eita. Quanta seriedade. Alguém pisou no seu pé?
gossip|Você não ouviu de mim, mas {other} ficou louco de alegria com {item}. LOUCO!
gossip|Quer moleza com {other}? {item}. Pronto. De nada!
rank_common|Gente como a gente! Venha cá, tem lugar no banco!
rank_court|Olha só, alguém da Corte! Conte tudo, o que servem lá no almoço?
rank_noble|Nossa, que roupa! Posso encostar? Brincadeira. Ou não.
rank_heir|Preciso me curvar? Minhas costas estão péssimas, vale um aceno?
''')
mood('scholarly', 'curious praise', 'humor', '''
chat|Conversar é ler uma pessoa em voz alta. Comece.
chat|Deixe-me só marcar a página. Pronto.
back|Há outro capítulo?
back|Onde estávamos?
day|Encontrei uma nota de rodapé que contradiz o livro inteiro. Não durmo há dois dias.
day|Copiei doze páginas. Na nona, percebi que o autor havia se apaixonado. A letra muda.
day|Passei a tarde discutindo com um morto por escrito. Ele tinha razão.
advice|Anote o que sente antes de decidir. Metade evapora no papel, e a que fica é a verdadeira.
advice|Pergunte duas vezes. A primeira resposta é educação.
worry|Conheço mil histórias e quase nenhuma aconteceu comigo.
worry|E se eu passar a vida preparando a pergunta certa e ninguém estiver lá para ouvir?
private|Esse volume ainda não está aberto ao público.
good_curious|Ah! Era exatamente aí que eu queria chegar. Você lê nas entrelinhas.
good_praise|Vindo de você, vou transcrever isso para não esquecer.
ok|Interessante. Vou anotar.
bad|Não entendi a piada. Há uma versão comentada?
gossip|Consta em meus registros que {other} aprecia {item} acima do razoável.
gossip|Fonte confiável: {other}, comovido, segurando {item}.
rank_common|Os melhores versos que li foram escritos por lavradores. Fique à vontade.
rank_court|Você ouve muito, trabalhando na Corte. Já pensou em escrever memórias?
rank_noble|Sua família aparece em três volumes. Um deles é até elogioso.
rank_heir|Um dia escreverão sobre você. Tente render um bom capítulo.
''')
mood('rustic', 'humor empathy', 'praise', '''
chat|Bora. Só não repara a bagunça.
chat|Senta aí. Tá limpo. Mais ou menos.
back|Que mais?
back|Diga lá.
day|A cerca caiu, eu levantei. Caiu de novo, eu xinguei. Aí ela ficou.
day|Choveu bem na hora de secar o arroz. O céu tem um senso de humor danado.
day|Trabalhei, comi, trabalhei. E vi um pôr do sol que valeu os três.
advice|Terra não tem pressa e dá tudo na hora certa. Faz igual.
advice|Desconfia de quem promete colheita sem sujar a mão.
worry|O corpo já não aguenta como antes. E quem vai cuidar disto aqui depois?
worry|Tem inverno que a comida fica curta. A gente ri, mas conta os grãos.
private|Ih, deixa quieto. Coisa minha.
good_humor|Hahaha! Essa foi boa. Leva um rabanete.
good_empathy|Pois é... Bom falar com quem entende.
ok|É, por aí.
bad|Ih, elogio demais. Tá querendo o quê?
gossip|Escuta essa: {other} derrete com {item}. Vi com estes olhos.
gossip|Se quer agradar {other}, arruma {item}. Certeza.
rank_common|Dá pra ver pela mão: você é dos nossos.
rank_court|Da Corte? E veio até aqui a pé? Respeito.
rank_noble|Cuidado com a barra da roupa, a lama aqui não conhece sobrenome.
rank_heir|Se o senhorio perguntar, a gente paga em dia, viu?
''')
mood('cold', 'direct curious', 'humor', '''
chat|Se for breve.
chat|...Está bem.
back|Continue.
back|E?
day|Nevou. Parou. Nevou de novo.
day|Fiquei em silêncio no lago por quatro horas. Foi a melhor parte da semana.
day|Um lobo me observou de longe. Ninguém correu. Nos entendemos.
advice|O gelo avisa antes de quebrar. As pessoas também. Escute.
advice|Não lute contra o frio. Respire com ele.
worry|Dizem que não sinto nada. É mais fácil deixar que pensem assim.
worry|Quando a neve derrete, sempre aparece alguma coisa que eu tinha enterrado.
private|Não.
good_direct|Bom. Sem enfeites.
good_curious|...Você quer mesmo saber. Isso é raro.
ok|Talvez.
bad|Não achei graça.
gossip|{other}. {item}. É tudo o que direi.
gossip|Vi {other} sorrir uma vez. Havia {item} envolvido.
rank_common|O frio trata todos igual. Eu também.
rank_court|A Corte fala demais. Você, nem tanto. Fique.
rank_noble|Seu sobrenome não aquece ninguém aqui.
rank_heir|Muitos olhos seguem você. Cuidado com o gelo fino.
''')

BASE = lines('''
foe|Hoje não. Preciso de distância de você.
apology|Aceito. Mas palavras são sementes: mostre o que cresce delas.
heart_shy|Do coração? Você... me pegou sem jeito. Fale.
love_wait|Uma promessa assim pede um gesto à altura. Dizem que uma carta escrita à mão abre portas, e que o fio vermelho as une.
love_early|Gosto de estar com você, mas ainda estamos na primeira página. Vamos com calma?
flirt_ask|O que você vê em mim, afinal?
flirt_ok|É gentil. Obrigado por dizer.
flirt_bad|Não sei se isso combina com a gente.
wed_early|Casar é para a vida toda. Vamos caminhar mais um pouco juntos antes disso.
wed_family|Antes, conte à sua família. Quero entrar pela porta da frente, com a bênção deles.
come|Vou com você.
stay|Espero aqui. Não demore.
settle|Então este é o nosso lar. Vou fazer dele um bom lugar.
gift_loved|{item}! Como você sabia? Obrigado, {player}, de coração.
gift_liked|{item}. Que escolha boa. Vou usar.
gift_neutral|Um presente é sempre uma lembrança. Obrigado.
gift_disliked|Ah... {item}. Agradeço a intenção.
gift_again|Outro hoje? Guarde para amanhã, assim tenho mais um dia para esperar.
memory_gift|Ainda penso no que você me deu.
memory_helped|Você cumpriu o que prometeu. Isso vale muito para mim.
memory_refused|Tudo bem não ter podido ajudar. Sério.
memory_abandoned|Esperei por você naquele favor. Da próxima vez, avise.
memory_struck|Você me feriu. Não só na pele.
struck|Ei! O que foi isso?
bye|Até mais.
bye_friend|Volte logo, {player}.
keepsake|Quero que fique com isto. É uma parte de mim.
''')
FEM = [('Obrigado', 'Obrigada'), ('obrigado', 'obrigada')]
def suitor(P, T, Q, key, name, title, clan, md, loved, liked, disliked, uniq, topics, quests, dowry, fem):
    d = {k: [next((s.replace(a, b) for a, b in FEM if a in s), s) if fem else s for s in v] for k, v in BASE.items()}; d.update(lines(uniq))
    P(key, name, title, clan, loved, liked, disliked, d, topics, quests, dowry, mood=md, status='single', romance=True)

def build(m, P, T, Q):
    for k, v in MOOD.items(): m.data('akujo_smalltalk/' + k, v)
    m.data('akujo_smalltalk/player', PLAYER)
    # ---------- Família
    P('mother', 'Mãe', 'Sua mãe', 'kou', ['minecraft:peony', H+'chrysanthemum'], ['minecraft:bread', H+'rice', '#minecraft:flowers'], ['minecraft:rotten_flesh'], lines('''
family|sim
stranger|Está calado hoje... digo, mais quieto do que de costume. Dormiu mal?
known|{player}! Já comeu? Não minta, eu conheço essa cara.
friend|{player}, meu tesouro! Você acordou falando de carros sem cavalos e luzes sem fogo. Foi um sonho?
friend|Sua avó disse para não estranhar se você parecer outra pessoa. Para mim, continua sendo quem eu carreguei no colo.
friend|Penteou o cabelo? Claro que não. Venha cá.
close|Não importa onde sua alma já esteve. O seu lugar à mesa é este.
foe|Estou magoada. Mas ainda há um prato para você.
apology|Mãe não guarda essas coisas. Só não me assuste mais.
rain|Entre, entre! Vai se molhar!
morning|Bom dia, dorminhoco coração. O arroz já está no fogo.
night|É tarde. A noite tem ratos de olho roxo. Durma em casa hoje.
wounded|Quem fez isso?! Sente-se já. SENTE.
cursed|Você está pálido... Tem algo ruim agarrado aí. Procure crisântemo para o chá, depressa!
gift_loved|{item}... Seu pai me deu um igual quando éramos jovens. Não me faça chorar.
gift_liked|Para mim? Que lindeza.
gift_neutral|Tudo que vem de você eu guardo.
gift_disliked|Hm... Vou deixar lá fora, está bem?
gift_again|Outro? Economize suas moedas!
memory_gift|Mostrei seu presente para a vila inteira. Duas vezes.
memory_helped|Você é um orgulho nesta casa.
memory_refused|Eu dei um jeito sozinha, não se preocupe.
struck|{player}! Eu sou sua mãe!
bye|Leve um casaco!
bye_friend|Volte para o jantar. Ou para o próximo. Mas volte.
keepsake|Isto era da minha mãe. Agora é seu.
blessing|Alguém especial? Eu sabia! Mãe sempre sabe. Têm a nossa bênção, meu amor. Só me deixem cuidar da comida da festa!
'''), [T('birth', 0, 'Como foi o dia em que nasci?', ['Nevava, ventava e fazia sol, tudo na mesma tarde. A parteira disse que era sinal de alma viajante. Eu disse que era só o tempo.'], ('E se eu for mesmo uma alma viajante?', 5, 'Então que sorte a minha, ela ter escolhido a minha porta.'), ('O tempo daqui é estranho.', 2, 'Aqui cada região faz o que quer com o céu. Você se acostuma.')),
        T('dream', 0, 'Mãe, eu me lembro de outra vida.', ['...Você falava dormindo quando era criança. Palavras que ninguém conhecia. Quer me contar como era?'], ('Era barulhenta, e eu me sentia só.', 5, 'Aqui também há barulho. Mas só, você não fica mais.', 'dream2'), ('Eu tinha outra família lá.', 5, 'Então vamos acender um incenso por eles hoje, e agradecer por terem cuidado de você.', 'dream2')),
        T('dream2', 999, '', ['Vai querer procurar um jeito de voltar?'], ('Meu lar é aqui.', 6, 'Venha cá me dar um abraço. Agora!'), ('Ainda não sei.', 3, 'Não precisa saber hoje. A porta fica aberta dos dois lados.')),
        T('father', 0, 'Como você conheceu o pai?', ['Ele caiu no rio tentando me impressionar. Tive de pescá-lo. Até hoje diz que foi de propósito.'], ('Foi amor à primeira queda.', 4, 'Hahaha! Vou contar essa para ele!'), ('Vocês são felizes?', 3, 'Nos dias bons, muito. Nos ruins, estamos juntos. É quase a mesma coisa.'))],
      [Q('first_meal', 'A primeira refeição', 'Traga 3 pães para o almoço da família.', 'collect', 'minecraft:bread', 3, 'Você acordou de um sono tão estranho... Ajude em casa hoje, vai clarear a cabeça. Traz uns pães para o almoço?', 'Isso. Nada como um passo pequeno.', 'Está bem. Descanse, então.', 'Falta pouco para a mesa ficar cheia.', 'Todos à mesa! {player} trouxe o pão!', 40, 8, [(H+'mantou', 4), (COIN, 8)]),
       Q('flowers', 'Flores para o altar', 'Traga 5 crisântemos para o altar da família.', 'collect', H+'chrysanthemum', 5, 'O altar dos antepassados está sem flores. Traria uns crisântemos?', 'Eles vão gostar.', 'Outro dia, então.', 'O altar ainda está vazio.', 'Ficou lindo. Acendi um incenso para a sua outra família também.', 60, 10, [(COIN, 16), (K+'medicinal_tea', 2)], requires='first_meal', repeat=True)],
      [('minecraft:golden_apple', 2), (K+'purifying_talisman', 4)], mood='gentle', status='married')
    P('father', 'Pai', 'Seu pai', 'kou', ['minecraft:iron_axe', 'minecraft:honey_bottle'], ['minecraft:cooked_beef', 'minecraft:oak_log', H+'dango'], ['minecraft:poppy'], lines('''
family|sim
known|Hm. Acordou.
friend|{player}. Suas mãos lembram de você melhor do que a sua cabeça. Trabalhe um pouco que passa.
friend|Sua mãe se preocupa. Eu não. ...Está bem, um pouco.
friend|Vi você olhando as próprias mãos como se fossem novas. Elas são boas mãos. Use bem.
close|Não sou bom de falar. Fique mais um pouco. Assim, sem falar.
foe|Vá esfriar a cabeça.
apology|Hm. Está esquecido.
rain|Telhado aguenta. Fui eu que fiz.
night|Tranque a porta quando entrar.
wounded|Mostre o ferimento. ...Já tive piores. Mas sente.
gift_loved|{item}?! ...Tem fumaça no meu olho.
gift_liked|Coisa boa. Obrigado.
gift_neutral|Hm. Obrigado.
gift_disliked|O que eu faço com isso?
gift_again|Guarde seu dinheiro.
memory_helped|Contei ao vizinho o que você fez. Ele não perguntou. Contei mesmo assim.
memory_gift|Estou usando o que você me deu.
struck|Levante essa guarda. Se é para bater, bata direito.
bye|Cuidado na estrada.
bye_friend|Volte inteiro. Ou inteira. Volte.
keepsake|Era do seu avô. Ele diria que você demorou.
blessing|Alguém especial, hein? Traga para eu conhecer. ...Têm minha bênção. Se fizer você chorar, eu tenho um machado.
'''), [T('work', 0, 'Quer ajuda com o trabalho?', ['Quero companhia. Ajuda eu contrato.'], ('Então vou ficar aqui.', 5, 'Hm. Bom.'), ('E pagam bem?', 3, 'Pagam em sopa.')),
        T('world', 0, 'O que há além da nossa casa?', ['A Corte no meio, cinco clãs em volta, rios no lugar de muros. Lá no norte de Gen dorme o Dragão Celestial. Quando ele acordar de vez, muita coisa se decide.'], ('Um dia vou enfrentá-lo.', 4, 'Então coma mais. E aprenda a cair antes de aprender a bater.'), ('Que ele continue dormindo.', 3, 'É o que todos pedem. Mas o céu anda inquieto.')),
        T('blade', 30, 'Me ensina a lutar?', ['Pés, depois quadril, depois braço. A lâmina é só o fim da frase. O que você quer proteger?'], ('Esta família.', 6, '...Então vai ser bom nisso.'), ('A mim.', 3, 'Honesto. É por aí que se começa.'))],
      [Q('wood', 'Lenha para a semana', 'Leve 16 troncos de carvalho para o seu pai.', 'collect', 'minecraft:oak_log', 16, 'A lenha acabou. Dezesseis troncos. Consegue?', 'Dobre os joelhos ao carregar.', 'Eu mesmo vou.', 'Ainda está frio aqui dentro.', 'Bom corte. Fique com isto.', 45, 10, [(COIN, 12), ('minecraft:iron_ingot', 4)]),
       Q('rats', 'Olhos roxos no quintal', 'Derrote 5 ratos amaldiçoados à noite.', 'kill', B+'cursed_rat', 5, 'Tem rato de olho roxo rondando a casa. Não quero sua mãe assustada. Cuida disso?', 'Leve luz. Volte com os dez dedos.', 'Certo. Fico eu de vigia.', 'Ainda ouço arranhões.', 'Hm. Fez bem feito. Fez melhor do que eu faria.', 90, 14, [(COIN, 24), (K+'qi_elixir', 1)], requires='wood')],
      [('minecraft:diamond', 3)], mood='stern', status='married')
    P('grandmother', 'Avó', 'Sua avó', 'kou', [K+'qi_crystal', H+'tea_leaves'], [K+'medicinal_tea', 'minecraft:honey_bottle', H+'dango'], ['minecraft:rotten_flesh'], lines('''
family|sim
known|Ah, a alma viajante acordou de vez.
friend|Eu soube no dia em que você nasceu. Chorou como quem já tinha chorado antes.
friend|Chegue mais perto, {player}. Os olhos falham, mas o resto enxerga.
friend|O fio vermelho não une só amantes. Une mundos também.
close|Vou lhe contar um segredo: eu também sonhava com luzes sem fogo quando era jovem.
foe|Teimosia. Veio de mim, então perdoo.
apology|Já passou, já passou.
night|É à noite que os dois mundos ficam mais finos.
rain|Meus joelhos avisaram desta chuva ontem.
cursed|Isso é kodoku! Fique longe do poço e beba chá, criatura!
gift_loved|{item}! Ora, ora. Alguém andou prestando atenção.
gift_liked|Que mimo. Sente e tome chá comigo.
gift_neutral|Obrigada, minha luz.
gift_disliked|Eu sou velha, não sou lixeira.
gift_again|Assim eu fico mal-acostumada.
memory_helped|Você deu mais um passo. O fio puxou de leve. Sentiu?
struck|Ai! Na minha idade!
bye|Vá, vá. O caminho não anda sozinho.
bye_friend|Vá com os deuses. E com um lanche.
keepsake|Guardei isto por quarenta anos, para a pessoa certa. Demorou, hein?
blessing|O fio puxou, foi? Eu já estava bordando o presente. Vão com a minha bênção.
'''), [T('soul', 0, 'A senhora sabe de onde eu vim?', ['Sei que veio de longe, com pressa e sem despedida. Uma alma assim não cai aqui por acaso. O céu deste reino está rachando, e alguém teceu um fio até você.'], ('Quem teceu?', 5, 'Isso nem eu sei. Mas o Dragão Celestial sabe. Quando for forte, pergunte a ele.', 'soul2'), ('Eu não pedi por isso.', 3, 'Ninguém pede para nascer, meu bem. Nem da primeira, nem da segunda vez.', 'soul2')),
        T('soul2', 999, '', ['Vá devagar. Faça amigos, aprenda sua arte, conheça os cinco clãs. O dragão não respeita quem chega sem história.'], ('Vou me preparar.', 5, 'Essa é a minha criança.'), ('E se eu só quiser viver em paz?', 5, 'Então viva! Também é uma resposta. Talvez a melhor.')),
        T('clans', 0, 'Fale dos cinco clãs.', ['Kou alimenta, Shu aquece, Kin enfeita, Ran lembra e Gen resiste. Tire um e os outros quatro tropeçam.'], ('E o nosso?', 3, 'O nosso é o melhor, claro. Só não repita isso na Corte.'))],
      [Q('c1', 'Capítulo 1: A Corte', 'Vá à Corte das Donzelas e converse com Kou Reirin.', 'talk', 'reirin', 1, 'Seu destino começa no meio do reino. Há uma donzela na Corte que também sabe o que é viver num corpo que não é seu. Vá conhecê-la. Chama-se Reirin.', 'Siga as lanternas e não aceite carona de rato.', 'O fio espera. Eu também.', 'Já foi ver a donzela Reirin?', 'E então? Ela falou de batatas, não foi? Boa menina. Alma forte em corpo fraco.', 80, 10, [(COIN, 20), (K+'qi_elixir', 2)]),
       Q('c2', 'Capítulo 2: Sombra sob o assoalho', 'Derrote 6 ratos amaldiçoados.', 'kill', B+'cursed_rat', 6, 'Sinto cheiro de maldição nas estradas. Comece pelo pequeno: limpe os ratos de olho roxo.', 'O pequeno mal alimenta o grande. Vá.', 'Descanse antes, então.', 'Ainda há sombra sob o assoalho.', 'O ar ficou mais leve. Mas ratos não se amaldiçoam sozinhos...', 110, 10, [(K+'purifying_talisman', 6), (COIN, 24)], requires='c1'),
       Q('c3', 'Capítulo 3: O pote de insetos', 'Derrote 8 larvas de kodoku.', 'kill', B+'kodoku_larva', 8, 'Alguém trancou insetos num pote até sobrar o pior. Kodoku. As larvas já andam soltas. Queime-as.', 'Leve o arco exorcista, se tiver.', 'Medo é sabedoria. Volte quando ele diminuir.', 'O pote ainda zumbe.', 'Bom. Mas se há larvas, há uma rainha.', 160, 12, [(K+'qi_crystal', 6), (COIN, 40)], requires='c2'),
       Q('c4', 'Capítulo 4: A Rainha Kodoku', 'Derrote a Rainha Kodoku no Santuário Amaldiçoado, em Gen.', 'kill', B+'kodoku_queen', 1, 'No santuário que ninguém varre, em Gen, ela fez ninho. A Rainha Kodoku. Enquanto viver, o céu continua rachando.', 'Leve amigos, chá e coragem. Nessa ordem.', 'Prepare-se melhor. Ela não tem pressa.', 'A rainha ainda vive.', 'Você conseguiu mesmo... Escute: agora só resta quem vigia a rachadura lá de cima. E os cinco que guardam o caminho.', 400, 20, [(K+'qi_crystal', 12), (COIN, 120), ('minecraft:netherite_ingot', 1)], requires='c3'),
       Q('seals', 'Capítulo 5: Os cinco selos', 'Vença os cinco guardiões. Em cada covil, perto da costa, um chefe de clã protege o altar. Derrote-o, entregue a oferenda ao altar e atravesse para o domínio do guardião.', 'kill', '#akujo_bestiary:guardians', 5, 'O dragão dorme atrás de cinco selos, um em cada terra. Quem os guarda são lendas com dentes: uma raposa, um rei oni, uma tecelã, um tengu e uma dama de neve. Traga os cinco selos e saberei fazer o incenso.', 'Leia o mapa, escolha a arma e respeite cada um deles.', 'As lendas não têm pressa. Volte quando tiver coragem.', 'Ainda faltam guardiões.', 'Cinco! Junte os selos com um diamante e um cristal de qi. O incenso acorda até os céus.', 600, 25, [(K+'qi_crystal', 16), (COIN, 200)], requires='c4'),
       Q('c5', 'Capítulo final: O Dragão Celestial', 'Entregue o Incenso do Dragão a um altar, atravesse o véu e vença o Dragão Celestial no Mar do Firmamento. O templo dele fica no norte de Gen, mas o incenso também abre um altar em qualquer chão.', 'kill', B+'celestial_dragon', 1, 'Chegou a hora. O Dragão Celestial guarda a passagem entre os mundos. Ele não é mau. Mas só responde a quem consegue ficar de pé diante dele.', 'Vá, minha alma viajante. Haja o que houver, você tem casa.', 'Ele espera há mil anos. Espera mais um pouco.', 'O céu ainda troveja no norte.', 'O céu fechou... e você voltou para casa. Voltou. Escolheu a gente. Venha, sua mãe fez comida para vinte.', 1000, 40, [(K+'qi_crystal', 24), (COIN, 300), ('minecraft:nether_star', 1)], requires='seals')],
      [(K+'qi_crystal', 8)], mood='gentle', status='widowed')
    P('brother', 'Irmão', 'Seu irmão mais velho', 'kou', ['minecraft:iron_sword', H+'onigiri'], ['minecraft:cooked_beef', 'minecraft:arrow', 'minecraft:bow'], ['minecraft:poppy'], lines('''
family|sim
known|E aí, dorminhoco. Digo, dorminhoca. Digo... você.
friend|{player}! Aposto uma corrida até a ponte. Quem perder lava a louça.
friend|Você acordou estranho hoje. Mais esperto. Não gostei, quero de volta quem perdia para mim.
friend|Se alguém mexer com você, me fala. Eu também não faço nada, mas a gente faz junto.
close|Eu reclamo, mas você sabe. Certo? Certo.
foe|Não estou falando com você. Isto não conta.
apology|Tá, tá. Mas a louça é sua por uma semana.
rain|Luta na lama?
wounded|Você está sangrando! A mãe vai ME matar!
gift_loved|SÉRIO?! {item}?! Retiro tudo o que falei hoje!
gift_liked|Opa! Valeu!
gift_neutral|Hm, legal.
gift_disliked|Isso é troco daquela vez do sapo, né?
gift_again|De novo? O que você quebrou?
memory_helped|Contei para todo mundo que fui eu que ensinei.
struck|Ah, é assim?! A mãe está vendo?
bye|Vai lá!
bye_friend|Traz alguma coisa!
keepsake|Toma. Treinei a vida toda com isto. Você vai usar melhor.
blessing|VOCÊ está namorando? Quem é? É cego? Brincadeira! Estou feliz por você. De verdade.
'''), [T('dream', 0, 'O que você quer ser?', ['Guarda dos Olhos de Águia! Ou cozinheiro. Os dois têm facas.'], ('Seja os dois.', 5, 'Guarda-cozinheiro! Ninguém nunca pensou nisso!'), ('Você dorme em serviço.', 3, 'Ei! Uma vez! Está bem, três.')),
        T('race', 0, 'Lembra de quando éramos crianças?', ['Você me salvou do ganso. Jurei nunca contar a ninguém. Então: nunca aconteceu.'], ('Que ganso?', 5, 'Exato. É por isso que você é meu parente favorito.'), ('O ganso ainda vive.', 5, 'NÃO DIGA ISSO.'))],
      [Q('spar', 'Treino de verdade', 'Derrote 10 zumbis.', 'kill', 'minecraft:zombie', 10, 'Quero ver se você serve para a guarda. Dez mortos-vivos. Topa?', 'Vou contar, hein!', 'Medo? Eu também teria.', 'Só isso até agora?', 'Dez! Está bem, você é mais forte que eu. Não conta para ninguém.', 80, 12, [(COIN, 18), ('minecraft:arrow', 32)], repeat=True)], [('minecraft:diamond_sword', 1)], mood='cheerful', status='single')
    P('sister', 'Irmã', 'Sua irmã caçula', 'kou', ['minecraft:cookie', H+'dango'], ['#minecraft:flowers', 'minecraft:sweet_berries', 'minecraft:feather'], ['minecraft:spider_eye'], lines('''
family|sim
known|Você acordou! Você acordou! Eu pulei na sua cama e nada!
friend|{player}! Eu vi uma borboleta do tamanho da minha cara!
friend|Conta de novo a história da caixa que mostra gente pequena dentro!
friend|Quando eu crescer vou ser donzela. Ou dragão. Ainda não decidi.
close|Você é meu melhor adulto.
foe|Hmpf! Não falo com você! ...Você está triste?
apology|Tá bom. Dedinho?
rain|Posso pular na poça? Só essa? E essa?
night|Não estou com sono. *boceja*
gift_loved|{item}!!! É todo meu? TODO?
gift_liked|Uau, que lindo!
gift_neutral|Obrigada! O que é isso?
gift_disliked|Eca! Eca! Eca!
gift_again|Mais?! A mãe disse que só um por dia.
memory_gift|Dormi com o seu presente debaixo do travesseiro!
struck|...Vou contar para a mamãe!
bye|Tchau! Tchau! Tchau!
bye_friend|Volta logo? Promete? De dedinho?
keepsake|É o meu tesouro número um. Pode ficar. Eu tenho o número dois.
blessing|Vai casar?! EU JOGO AS PÉTALAS! EU! Já está decidido!
'''), [T('story', 0, 'Quer uma história?', ['Quero a do lugar sem magia, onde as pessoas voam sentadas!'], ('Era uma vez um pássaro de ferro...', 5, 'E ele tinha fome? O que pássaro de ferro come?!'), ('Hoje a história é sua.', 5, 'Era uma vez EU. Fim. Gostou?')),
        T('brave', 0, 'Você tem medo de alguma coisa?', ['De rato de olho roxo. E de você ir embora de novo dormindo.'], ('Eu não vou a lugar nenhum.', 6, 'Dedinho? ...Dedinho.'), ('Eu protejo você.', 5, 'E eu protejo você! Sou pequena, mas mordo.'))],
      [Q('sweets', 'Operação bolinho', 'Traga 4 dangos sem a mãe perceber.', 'collect', H+'dango', 4, 'Psiu! Missão secreta! Quatro dangos. A mamãe não pode saber!', 'Fale baixo! Ela tem ouvido de coruja!', 'Covarde! Brincadeira, eu te amo.', 'Cadê os dangos?', 'MISSÃO CUMPRIDA! Digo... missão cumprida. Shhh.', 50, 14, [('minecraft:sweet_berries', 6), (COIN, 6)], repeat=True)], [('minecraft:emerald', 5)], mood='cheerful')
    P('kin_guest', 'Parente', 'Gente da casa', 'kou', [], [], [], dict(first=['Boa tarde. Procura alguém da casa?'], stranger=['Boa tarde. Esteja à vontade no quintal.', 'Está tudo bem por aqui, obrigado por perguntar.'], known=['De volta? Aceita um chá?'], bye=['Vá em paz.']), [], [], mood='rustic')

    # ---------- Pretendentes: adultos, de 23 a 29 anos
    s = lambda *a: suitor(P, T, Q, *a)
    s('suitor_man_0', 'Haruto', 'Mestre dos canais de Kou, 26 anos', 'kou', 'cheerful', ['minecraft:clay_ball', H+'onigiri'], ['minecraft:water_bucket', H+'rice', 'minecraft:bread'], ['minecraft:dead_bush'], '''
first|Cuidado com a vala! Ah, tarde demais. Sou Haruto. Eu cavo as valas. Desculpe pela vala.
stranger|A água sempre acha o caminho. Já eu me perco dentro da vila.
known|{player}! Quer ver um dique? Ninguém nunca quer ver um dique.
friend|Você veio ver o dique! Quer dizer, me ver. Quer dizer, os dois.
close|Desviei um riacho inteiro para passar na frente da sua casa. Era para ser surpresa.
heart_open|Sabe quando a comporta abre e a água vem toda de uma vez? É mais ou menos o que acontece quando você chega.
flirt_good|Eu... tropecei parado. Você viu isso? Repete o que disse?
love_yes|Sim! SIM! Espera, preciso contar para o rio. RIO! A GENTE ESTÁ NAMORANDO!
lover|Trouxe flores. Têm um pouco de lama. Eu também.
lover|Fiz um barquinho com o seu nome. Já deu a volta em três arrozais.
date|Vamos! Conheço um lugar onde a água fica parada feito espelho. Eu mostro o caminho. Provavelmente.
wed_yes|O fio vermelho... Minhas mãos estão tremendo e olha que já segurei uma barragem. Sim. Mil vezes sim!
spouse|Bom dia, meu lar com pernas.
spouse|Consertei o telhado. E a cerca. E quebrei a cadeira. Saldo positivo!
spouse_gift|Colhi isto pensando em você. Está torto, mas é de coração.
hug|Cuidado, estou molhado. ...Ah, você não ligou.
breakup|Entendi. A água também muda de curso. Só dói na curva.
''', [T('water', 0, 'Você constrói canais?', ['Três gerações de canais! Meu avô dizia que quem doma a água tem de saber perder para ela. O que você faz quando perde?'], ('Rio e tento de novo.', 5, 'Isso! Eu rio tanto que acham que ganhei.', 'water2'), ('Procuro onde errei.', 4, 'Também! É sempre na emenda. Sempre.', 'water2')),
       T('water2', 999, '', ['Meu sonho é um canal que ligue os cinco clãs. Dizem que é impossível.'], ('Eu ajudo a cavar.', 6, 'Você... falou sério? Vou buscar outra pá!'), ('Vão ter que discutir a pintura das pontes.', 4, 'Hahaha! Kin vai querer tudo dourado!')),
       T('fear', 45, 'Do que você tem medo?', ['De seca. E de falar tanto que ninguém perceba quando estou falando a verdade.'], ('Eu percebo.', 6, '...É. Você percebe mesmo.'), ('Então fale menos.', 0, 'Hã. Justo. ...Está difícil.'))],
      [Q('clay', 'Barro para o dique', 'Traga 20 bolas de argila para Haruto.', 'collect', 'minecraft:clay_ball', 20, 'O dique está chorando. Preciso de argila. Ajuda um cavador de valas?', 'Você salvou o arrozal! Bom, quase. Vá!', 'Sem problema, eu tapo com o pé.', 'Meu pé já está enrugado.', 'Perfeito! Este dique agora tem o seu nome.', 60, 14, [(COIN, 18), (H+'rice_seeds', 6)], repeat=True)], [(H+'onigiri', 3), (H+'rice', 6), ('minecraft:cod', 3)], False)
    s('suitor_woman_0', 'Minori', 'Guardiã dos celeiros de Kou, 25 anos', 'kou', 'stern', ['minecraft:golden_carrot', 'minecraft:shield'], [H+'mantou', 'minecraft:wheat', 'minecraft:cooked_chicken'], ['minecraft:poisonous_potato'], '''
first|Pare aí. Nome e motivo. ...Visita? Certo. Sou Minori, guardo os celeiros. Ninguém passa fome no meu turno.
stranger|Conte os sacos se quiser. São quatrocentos e doze.
known|{player}. Pode passar. Você não tem cara de rato.
friend|Guardei um pão para você. Ainda está quente. Não comente.
close|Durmo melhor nos dias em que você aparece. Isso é um relatório, não um elogio. ...É um elogio.
heart_open|Eu guardo coisas. É o que sei fazer. E ando com vontade de guardar você.
flirt_good|...Repita. Mais baixo. Tem gente olhando.
love_yes|Aceito. Vou anotar no livro do celeiro: entrada, um coração. Saída, nenhuma.
lover|Revistei a estrada antes de você chegar. Precaução.
lover|Sua mão está fria. Dê aqui.
date|Uma ronda juntos. Chame de passeio, se preferir. Eu levo a lança.
wed_yes|Um fio não é uma corrente. Gosto disso. Sim, {player}. No meu turno e fora dele.
spouse|Portas trancadas, fogo baixo, você em casa. Tudo em ordem.
spouse|Descobri que rio dormindo. A culpa é sua.
spouse_gift|Separei a melhor parte da despensa. Ordem da chefia, que sou eu.
hug|...Mais um pouco. Ainda não terminei de conferir.
breakup|Entendido. Pode ir. Eu fico de guarda mais um pouco. É só o vento nos olhos.
''', [T('hunger', 0, 'Por que guardar celeiros?', ['Quando eu tinha nove anos, faltou comida em um inverno. Decorei o som de um celeiro vazio. Prometi não ouvir de novo.'], ('Sinto muito por aquele inverno.', 5, 'Já passou. Mas obrigada. Pouca gente fica em silêncio na hora certa.', 'hunger2'), ('E conseguiu?', 5, 'Dezesseis invernos sem faltar. Vou manter assim.', 'hunger2')),
       T('hunger2', 999, '', ['Se um dia precisar, bata três vezes na porta dos fundos. Não pergunto nada.'], ('Digo o mesmo da minha porta.', 6, '...Vou me lembrar.'), ('Obrigado por confiar em mim.', 3, 'Não me faça arrepender.')),
       T('rest', 45, 'Você descansa alguma vez?', ['Descansar é deixar a porta sozinha.'], ('Eu fico na porta. Durma.', 6, 'Uma hora. Só uma. ...Obrigada.'), ('Você é incrível.', 1, 'Sou responsável. É diferente.'))],
      [Q('rats', 'Dentes no celeiro', 'Derrote 6 ratos amaldiçoados.', 'kill', B+'cursed_rat', 6, 'Ratos amaldiçoados roeram três sacos. Três. Ajude-me a fechar essa conta.', 'Bom. Mire nos olhos.', 'Compreendo. Dobro a ronda.', 'Ainda faltam dentes na conta.', 'Conta fechada. Você luta com cabeça. Gosto disso.', 90, 15, [(COIN, 24), ('minecraft:golden_carrot', 4)], repeat=True)], [('minecraft:bread', 4), (H+'mantou', 4), ('minecraft:golden_carrot', 2)], True)
    s('suitor_man_1', 'Renji', 'Mestre espadeiro de Shu, 28 anos', 'shu', 'stern', ['minecraft:netherite_scrap', K+'essence_shu'], ['minecraft:coal', 'minecraft:iron_ingot', 'minecraft:cooked_beef'], ['minecraft:snowball'], '''
first|Não toque na lâmina, ainda está vermelha. Renji. Faço espadas. Falo pouco.
stranger|O aço conta tudo se você souber bater.
known|{player}. Puxe o fole, já que está aí.
friend|Forjei três lâminas esta semana. Pensei em você em duas. Na terceira queimei o dedo.
close|Dizem que sou frio, no meio de tanto fogo. Você nunca disse isso.
heart_open|Aço bom se faz dobrando sobre si mesmo. Eu vivia assim, dobrado. Aí você apareceu e abriu a porta da forja.
flirt_good|...O fogo está alto hoje. É isso. É o fogo.
love_yes|Não sei fazer discurso. Sei fazer isto: *segura sua mão com cuidado, como quem segura algo recém-forjado* Sim.
lover|Gravei uma marca nova nas espadas. É a sua inicial. Ninguém percebeu.
lover|Fique perto do fogo. Está frio lá fora.
date|Tem um morro de onde se vê a vila inteira acesa. Venha. Eu levo a lanterna.
wed_yes|Passei a vida unindo metais diferentes. Nenhum me deixou nervoso assim. Sim, {player}. Para sempre, se o aço quiser. E ele quer.
spouse|A casa cheira a carvão. Você nunca reclamou. Casei bem.
spouse|Afiei suas ferramentas. Todas. Até a colher.
spouse_gift|Fiz isto na última brasa do dia. É sempre a melhor.
hug|Tenho fuligem na roupa. ...Você também, agora.
breakup|Toda lâmina tem um ponto de quebra. Eu devia ter visto o nosso.
''', [T('sword', 0, 'O que faz uma boa espada?', ['Saber para que serve. Já me recusei a forjar para gente que queria apenas ferir. E você, para que ergueria uma?'], ('Para proteger alguém.', 5, 'Então ela não vai quebrar. As que quebram são as outras.', 'sword2'), ('Para sobreviver.', 4, 'Resposta limpa. Sem ferrugem.', 'sword2')),
       T('sword2', 999, '', ['A primeira que fiz sozinho entortou. Está pendurada ali. Não deixo ninguém tirar.'], ('Por que a guarda?', 5, 'Para lembrar que eu também entortei, e continuo aqui.'), ('Eu ficaria com ela.', 5, '...Um dia, quem sabe.')),
       T('keigetsu', 45, 'Você defende a senhora Keigetsu?', ['Ela acendeu a forja da vila em pleno inverno, de graça, e mandou não contar. Estou contando.'], ('Ela não é o que dizem.', 5, 'Não. Quase ninguém é.'))],
      [Q('iron', 'Ferro para a forja', 'Traga 12 lingotes de ferro para Renji.', 'collect', 'minecraft:iron_ingot', 12, 'A mina atrasou. Doze lingotes. Pago justo.', 'Bom.', 'Certo.', 'A forja está esfriando.', 'Metal limpo. Você escolhe bem. Leve isto.', 80, 15, [(COIN, 30), (K+'essence_shu', 3)], repeat=True)], [('minecraft:iron_ingot', 4), ('minecraft:cooked_beef', 4), (K+'essence_shu', 1)], False)
    s('suitor_woman_1', 'Kaede', 'Mestra dos fogos de Shu, 24 anos', 'shu', 'cheerful', ['minecraft:firework_rocket', 'minecraft:gunpowder'], ['minecraft:blaze_powder', 'minecraft:red_dye', H+'dango'], ['minecraft:wet_sponge'], '''
first|Três, dois... ABAIXE-SE! ...Hm. Falhou. Oi! Sou Kaede, faço fogos de artifício. E buracos no telhado.
stranger|Minhas sobrancelhas? Estão crescendo. Obrigada por perguntar.
known|{player}! Chegou na hora da parte perigosa!
friend|Fiz um foguete com a cor da sua roupa. Explodiu lindamente. Isso é bom!
close|Quando está tudo escuro, antes de o foguete abrir, sabe em quem eu penso? Adivinhou.
heart_open|É assim: tem um pavio aqui dentro e você vive chegando perto com um fósforo.
flirt_good|BUM! Ouviu? Foi aqui dentro. Não tem conserto, não.
love_yes|SIM! Todo mundo para trás, vou soltar TODOS de uma vez!
lover|Você ainda tem as duas sobrancelhas. Que sorte namorar você.
lover|Inventei uma cor nova. Chamei de {player}. É barulhenta e bonita.
date|Vamos para um lugar bem escuro! ...Para ver os fogos! Os fogos!
wed_yes|Um fio vermelho! Parece um pavio! Acende comigo? Sim, sim, SIM!
spouse|Bom dia! Só explodiu uma coisa hoje!
spouse|Nossa casa é a única do reino com saída de emergência em todos os cômodos.
spouse_gift|Fiz para você! Não aponte para o rosto. Nem para o meu.
hug|Cuidado com o bolso esquerdo. É sério.
breakup|Ah. Então apagou... Está tudo bem. Fogo de artifício é assim, né? Bonito e depois escuro.
''', [T('spark', 0, 'Como você começou com fogos?', ['Meu pai fazia pólvora para guerra. Eu quis saber se dava para usar a mesma coisa para fazer gente sorrir. Dá!'], ('Isso é lindo.', 4, 'Né?! E barulhento!', 'spark2'), ('Quantos dedos você tem?', 5, 'Dez! Hoje! Hahaha!', 'spark2')),
       T('spark2', 999, '', ['Na Festa Qixi quero abrir uma flor que cubra o reino inteiro, para as cinco regiões verem ao mesmo tempo.'], ('Quero estar ao seu lado nesse dia.', 6, '...Vou guardar o melhor lugar. O segundo melhor é o meu.'), ('E se chover?', 3, 'Aí eu invento fogos que gostam de água. Boa ideia! Anota!')),
       T('quiet', 45, 'Você fica quieta alguma vez?', ['Depois do último estouro. Tem um silêncio de um segundo em que ninguém respira. Eu faço tudo isso por aquele segundo.'], ('Eu também amo esse segundo.', 6, 'Então vamos dividir. Meio segundo para cada.'), ('Quem diria.', 3, 'Shhh. Segredo.'))],
      [Q('powder', 'Pólvora colorida', 'Traga 10 pólvoras para Kaede.', 'collect', 'minecraft:gunpowder', 10, 'Acabou a pólvora! Tem uns bichos verdes que andam por aí cheios dela. Consegue dez?', 'Não deixe eles abraçarem você!', 'Sábio. Muito sábio.', 'Já ouvi estouros. Foi você?', 'Você está sem chamuscar! Impressionante! Toma!', 80, 15, [('minecraft:firework_rocket', 16), (COIN, 20)], repeat=True)], [('minecraft:firework_rocket', 8), (H+'dango', 3), (K+'flame_talisman', 2)], True)
    s('suitor_man_2', 'Souma', 'Músico do palco de Kin, 25 anos', 'kin', 'proud', ['minecraft:music_disc_cat', 'minecraft:amethyst_shard'], ['minecraft:gold_ingot', 'minecraft:peony', 'minecraft:note_block'], ['minecraft:goat_horn'], '''
first|Silêncio, por favor. ...Pronto, a nota acabou. Souma. Toco para o palco das peônias. Você pisou no compasso.
stranger|Seus passos estão em três tempos. Curioso.
known|{player}. Cheguei a reconhecer sua sombra. Não se envaideça.
friend|Compus algo. É sobre ninguém em particular. Por que está sorrindo?
close|Afino o instrumento quando sei que você vem. E quando não sei também.
heart_open|Há uma pausa na música em que tudo pode acontecer. Ultimamente vivo nela, esperando você falar.
flirt_good|...Perdi o tom. Eu nunca perco o tom. O que você fez?
love_yes|Sim. E saiba que recusei duas orquestras e uma condessa. ...Está bem, uma orquestra.
lover|Errei uma nota pensando em você. O público aplaudiu de pé.
lover|Endireite a gola. Assim. Perfeito. Você, digo. A gola também.
date|Caminhe comigo. Sem falar. Quero ouvir como o mundo soa ao seu lado.
wed_yes|Passei a vida em busca do acorde final. Era você. Sim. Que toquem alguma coisa! Não, eu mesmo toco!
spouse|Bom dia, minha melhor plateia.
spouse|Escrevi três compassos enquanto você dormia. Você ronca em lá menor.
spouse_gift|Um admirador me deu isto. Prefiro que fique com quem eu admiro.
hug|Cuidado com o instrumento. ...Dane-se o instrumento.
breakup|Toda música termina. Eu só achava que a nossa tinha mais um movimento.
''', [T('music', 0, 'Você toca há muito tempo?', ['Desde os quatro anos. Meu mestre dizia que talento é educação dos dedos. Os meus são muito bem-educados.'], ('Dá para ouvir a dedicação.', 5, 'Hm. Você ouve, então. A maioria só escuta.', 'music2'), ('Toque alguma coisa.', 4, 'Direto. Muito bem. ...Notou o que mudou no fim?', 'music2')),
       T('music2', 999, '', ['Já toquei para mil pessoas sem tremer. Tremi uma vez, tocando para minha mãe, quando ela já não ouvia.'], ('Ela sentiu.', 6, '...É o que eu escolho acreditar.'), ('Sinto muito.', 4, 'Obrigado. Guarde isso com você.')),
       T('perfect', 45, 'Precisa ser sempre perfeito?', ['Precisava. Você tem o péssimo hábito de aplaudir meus erros.'], ('São as minhas partes favoritas.', 6, 'Insuportável. Continue.'))],
      [Q('shard', 'Cristais para o carrilhão', 'Traga 8 fragmentos de ametista para Souma.', 'collect', 'minecraft:amethyst_shard', 8, 'Meu carrilhão perdeu a voz. Só ametista tem o timbre certo. Oito peças, sem lascas.', 'Embrulhe em seda. Ou no que tiver.', 'Que pena. Tocarei com o que resta.', 'O silêncio está desafinado.', 'Ouça... Sim. Este é o som. Obrigado.', 80, 15, [(COIN, 32), ('minecraft:gold_ingot', 3)], repeat=True)], [('minecraft:gold_ingot', 2), ('minecraft:cake', 1), (COIN, 10)], False)
    s('suitor_woman_2', 'Ayame', 'Primeira atriz de Kin, 27 anos', 'kin', 'proud', ['minecraft:diamond', 'minecraft:peony'], ['minecraft:gold_ingot', H+'tea_leaves', 'minecraft:honey_bottle'], ['minecraft:cobweb'], '''
first|Autógrafos depois do espetáculo. Ah, não me conhece? Que alívio. Ayame. Sente-se antes que eu mude de ideia.
stranger|No palco já morri quarenta vezes. Fora dele, ainda estou aprendendo a viver.
known|{player}. Hoje sou eu mesma. Aproveite, é uma apresentação rara.
friend|Guardei para você o lugar da frente. E o de trás do palco, que é onde a verdade mora.
close|Conheço todas as falas de amor já escritas. Com você, esqueço o texto.
heart_open|Já declarei amor a cem atores. Nunca com as mãos frias deste jeito.
flirt_good|Isso não está no roteiro... Continue improvisando.
love_yes|Sim. Sem cortina, sem maquiagem, sem ensaio. Só sim.
lover|Hoje tropecei na deixa. O motivo está bem na minha frente.
lover|Tire esse fio de palha do cabelo. Pronto. Agora sim, protagonista.
date|Vamos sair pela porta dos fundos. Quero ser ninguém, com você, por uma tarde.
wed_yes|Quarenta finais trágicos no palco. Quero um feliz fora dele. Sim, {player}. Sim!
spouse|Bom dia. Esta é a cena de que mais gosto: nada acontece, e você está nela.
spouse|Recusei uma turnê. Diga que fiz bem. ...Eu sei que fiz.
spouse_gift|Jogaram isto no palco para mim. Achei que combinava mais com você.
hug|Assim. Mais três segundos. O público que espere.
breakup|Então esta é a última fala. Deixe-me sair de cena com elegância.
''', [T('stage', 0, 'Como é viver no palco?', ['Todos olham e ninguém vê. É um esconderijo muito bem iluminado. Você se esconde onde?'], ('Atrás de trabalho.', 4, 'Clássico. Já interpretei esse papel.', 'stage2'), ('Não me escondo.', 5, 'Mentira bonita. Gosto da entrega.', 'stage2')),
       T('stage2', 999, '', ['Comecei varrendo o chão deste teatro. Decorei as peças de tanto ouvir. Um dia a atriz faltou.'], ('E o reino ganhou você.', 6, '...Isso foi muito bem dito. Vou roubar.'), ('Sorte ou preparo?', 5, 'As duas se vestem iguais. Só uma dura.')),
       T('mask', 45, 'Quem é você sem a máscara?', ['Alguém que gosta de pão amanhecido e dorme com as janelas abertas. Decepcionante?'], ('É a sua melhor versão.', 6, 'Pare. Vou borrar a pintura.'))],
      [Q('peony', 'Peônias para a estreia', 'Traga 8 peônias para Ayame.', 'collect', 'minecraft:peony', 8, 'A estreia é hoje e o cenário parece um depósito. Oito peônias. Salve a arte.', 'Meu nome estará em dívida com o seu.', 'Tudo bem. Farei o público imaginar flores.', 'A cortina sobe em breve.', 'Magnífico. Esta cena é sua também.', 70, 15, [(COIN, 30), ('minecraft:gold_ingot', 2)], repeat=True)], [('minecraft:cake', 1), ('minecraft:gold_ingot', 2), ('minecraft:honey_bottle', 2)], True)
    s('suitor_man_3', 'Itsuki', 'Médico e botânico de Ran, 27 anos', 'ran', 'gentle', ['minecraft:blue_orchid', K+'medicinal_tea'], ['minecraft:bamboo', H+'ginger', H+'tea_leaves', '#minecraft:flowers'], ['minecraft:rotten_flesh'], '''
first|Ah! Não se mexa, há uma lagarta raríssima no seu ombro. ...Pronto. Itsuki, médico. Você está bem? A lagarta está ótima.
stranger|Coma folhas verdes. É meu conselho para quase tudo.
known|{player}, suas olheiras melhoraram. Fico contente. Reparei como médico. Principalmente.
friend|Batizei uma orquídea. Leva o seu nome. É teimosa e floresce fora de época.
close|Sei o nome de quatro mil plantas e nenhuma palavra para isto que sinto.
heart_open|Meu pulso acelera quando você chega. Medi três vezes. O diagnóstico é constrangedor.
flirt_good|Preciso... me sentar. Os sintomas pioraram. No melhor sentido.
love_yes|Sim. Receita: você, todos os dias, por tempo indeterminado.
lover|Trouxe chá. E um casaco. E outro casaco, caso perca o primeiro.
lover|Hoje a orquídea abriu mais uma flor. Contei a ela sobre nós.
date|Há uma clareira onde as glicínias tocam o chão. Só levo quem anda devagar.
wed_yes|O fio vermelho... há lendas, tratados, uma bibliografia inteira. E eu só consigo dizer sim.
spouse|Bebeu água hoje? Pergunto como marido e como médico. Um deles está preocupado.
spouse|Plantei um canteiro com tudo de que você gosta. Vai florir em qualquer estação.
spouse_gift|Preparei isto para você. Faz bem e, por milagre, tem gosto bom.
hug|Um abraço por dia reduz a dor em um terço. Dado científico. Mais um?
breakup|Há feridas em que não se deve mexer. Vou deixar esta respirar. Cuide-se, por favor.
''', [T('plants', 0, 'Você prefere plantas ou pessoas?', ['Plantas avisam onde dói. Pessoas dizem "não é nada" sangrando. Onde dói em você?'], ('Na saudade.', 5, 'Ah. Para isso não há folha. Só companhia.', 'plants2'), ('Não é nada.', 3, '...Viu só? Vou ficar de olho em você.', 'plants2')),
       T('plants2', 999, '', ['Perdi um paciente no primeiro ano. Desde então planto uma muda para cada pessoa que salvo. Quero que o bosque ganhe da lembrança.'], ('O bosque está enorme.', 6, '...Está, não está? Obrigado por reparar.'), ('Posso plantar uma?', 6, 'Escolha o lugar. Eu trago a água.')),
       T('fear', 45, 'Você tem medo de alguma coisa?', ['De chegar tarde. E de borboletas grandes, mas isso fica entre nós.'], ('Seu segredo está seguro.', 5, 'Obrigado. Elas ouvem tudo.'))],
      [Q('ginger', 'Remédio para o inverno', 'Traga 8 gengibres para Itsuki.', 'collect', H+'ginger', 8, 'A tosse chegou à vila. Com gengibre eu faço xarope para todos. Pode me ajudar?', 'Escolha as raízes mais feias, são as mais fortes.', 'Está tudo bem, vou procurar no bosque.', 'Ainda ouço tosse lá fora.', 'Você acabou de curar umas vinte pessoas. Como se sente?', 80, 15, [(K+'medicinal_tea', 4), (COIN, 18)], repeat=True)], [(K+'medicinal_tea', 2), ('minecraft:golden_apple', 1), (H+'ginger', 4)], False)
    s('suitor_woman_3', 'Shiori', 'Bibliotecária-mor de Ran, 26 anos', 'ran', 'scholarly', ['minecraft:writable_book', 'minecraft:enchanted_book'], ['minecraft:book', 'minecraft:feather', 'minecraft:ink_sac', H+'tea_leaves'], ['minecraft:flint_and_steel'], '''
first|O livro que procura está na terceira estante. ...Como sei? Todos procuram o mesmo na primeira visita. Shiori, muito prazer.
stranger|Devoluções à esquerda. Confissões à direita.
known|{player}. Separei um volume para você. Não me pergunte por que pensei em você ao lê-lo.
friend|Hoje reorganizei uma ala inteira só para passar o tempo até você chegar.
close|Você é a única pessoa que eu deixo dobrar o canto da página. Pense na gravidade disso.
heart_open|Li todos os romances desta biblioteca. Nenhum avisou que as mãos suam tanto.
flirt_good|Um momento. Vou anotar a data. ...E a hora. ...E a luz que fazia.
love_yes|A carta tem dois erros de ortografia. É a coisa mais bonita que já li. Sim.
lover|Escrevi seu nome na margem de um livro proibido. Agora somos dois segredos.
lover|Leia para mim hoje. Qualquer coisa. Até a lista de compras.
date|Vamos ver se o mundo confere com os livros. Eu levo o mapa, você leva a coragem.
wed_yes|"E viveram..." Não, detesto finais. Vamos chamar de prólogo. Sim, {player}.
spouse|Nossa casa tem sete livros na cozinha. É um começo.
spouse|Sonhei com um capítulo em que nada dava errado. Acordei e você estava aqui.
spouse_gift|Encontrei isto entre duas páginas. Os livros também dão presentes.
hug|*fecha o livro sem marcar a página* Isto é mais importante.
breakup|Alguns livros a gente devolve antes do fim. Vou sentir falta das páginas que não li.
''', [T('secret', 0, 'Há livros proibidos aqui?', ['Onze. Nove são chatos, um é perigoso, e o último fala de almas que chegam de outros mundos. Por que ficou sem cor?'], ('Fale mais do último.', 5, 'Diz que elas acordam aos vinte anos, sentindo falta de um lugar que ninguém conhece.', 'secret2'), ('Impressão sua.', 2, 'Hm. Vou deixar o livro sobre esta mesa e olhar para outro lado.', 'secret2')),
       T('secret2', 999, '', ['O autor termina assim: "Se encontrar uma, não pergunte de onde veio. Pergunte se quer ficar." Você quer?'], ('Quero.', 6, 'Então está em casa. E o livro está atrasado, devolva quando quiser.'), ('Estou descobrindo.', 5, 'Bons leitores não pulam páginas.')),
       T('write', 45, 'Você também escreve?', ['Um só livro, há seis anos. Falta o personagem principal. Ou faltava.'], ('Posso ler?', 5, 'Quando você parar de aparecer em todos os capítulos.'))],
      [Q('ink', 'Tinta que não apaga', 'Traga 8 bolsas de tinta para Shiori.', 'collect', 'minecraft:ink_sac', 8, 'Três crônicas estão desbotando. Preciso de tinta fresca antes que o passado suma.', 'A história agradece. Literalmente.', 'Então vou escrever mais fininho.', 'O século passado já perdeu duas linhas.', 'Salvamos um século, você e eu. Tome, com meus cumprimentos.', 80, 15, [('minecraft:experience_bottle', 6), (COIN, 18)], repeat=True)], [('minecraft:book', 3), ('minecraft:experience_bottle', 3), (K+'talisman_paper', 3)], True)
    s('suitor_man_4', 'Touya', 'Capitão das neves de Gen, 29 anos', 'gen', 'cold', ['minecraft:blue_ice', K+'essence_gen'], ['minecraft:cooked_salmon', 'minecraft:leather', 'minecraft:arrow'], ['minecraft:magma_cream'], '''
first|Você faz barulho demais na neve. ...Touya. Patrulho a montanha. Pise onde eu piso.
stranger|O vento mudou. Feche o casaco.
known|{player}. Reconheci seus passos. Continuam barulhentos.
friend|Deixei lenha na sua porta. Não foi nada.
close|Havia silêncio na montanha antes de você. Agora só há falta de você. É diferente.
heart_open|Não sei dizer isso direito. Quando neva, olho para o lado para ver se você está com frio. Mesmo quando você não está lá.
flirt_good|...O gelo está rangendo. Ou sou eu.
love_yes|Sim. *ele tira a própria luva e coloca na sua mão*
lover|Você sorriu. Valeu a subida.
lover|Encontrei uma flor sob a neve. Não colhi. Quero levar você até ela.
date|Lá em cima dá para ver o céu dançar. Não fale. Só olhe comigo.
wed_yes|Nunca prometi nada que não pudesse cumprir. Prometo você. Prometo nós. Sim.
spouse|A casa está quente. Estranho. Gosto.
spouse|Voltei mais cedo. A montanha entende.
spouse_gift|Trouxe da patrulha. Pensei... Enfim. É seu.
hug|...Não solte ainda.
breakup|Entendo. A neve cobre tudo. Só leva tempo.
''', [T('mountain', 0, 'Como é a montanha?', ['Não perdoa e não mente. Prefiro isso a muita gente.'], ('Eu também não minto.', 5, 'Veremos. ...Acho que é verdade.', 'mountain2'), ('Por que patrulhar sozinho?', 5, 'Já tive companhia. A avalanche teve mais pressa do que eu.', 'mountain2')),
       T('mountain2', 999, '', ['Há um templo no alto, onde o dragão dorme. Quem sobe por orgulho não volta. Não vá sem me avisar.'], ('Você iria comigo?', 6, 'Na frente. Para quebrar o vento.'), ('Eu aviso.', 5, 'Bom.')),
       T('smile', 45, 'Você já sorriu alguma vez?', ['Uma. Você estava de costas.'], ('Vou me virar mais rápido.', 6, '...Duas, então.'))],
      [Q('frost', 'Caça ao onryō', 'Derrote 3 onryō.', 'kill', B+'onryo', 3, 'Espíritos rancorosos no desfiladeiro. Três. Posso ir só. Prefiro não ir.', 'Fique à minha esquerda.', 'Entendido.', 'Ainda choram lá em cima.', 'Descansaram. Você também devia.', 130, 16, [(COIN, 34), (K+'essence_gen', 3)], repeat=True)], [('minecraft:cooked_salmon', 4), ('minecraft:leather', 3), (K+'essence_gen', 1)], False)
    s('suitor_woman_4', 'Fubuki', 'Caçadora do gelo de Gen, 23 anos', 'gen', 'cold', ['minecraft:spectral_arrow', 'minecraft:rabbit_foot'], ['minecraft:cooked_mutton', 'minecraft:bone', 'minecraft:snowball'], ['minecraft:campfire'], '''
first|*uma flecha passa ao seu lado* Havia um lobo atrás de você. De nada. Fubuki.
stranger|Você cheira a estrada. Não é ruim.
known|{player}. Segui seu rastro por meia hora. Você anda em zigue-zague.
friend|Assei carne demais. Sente.
close|Lobos escolhem uma vez só. Pensei nisso hoje, sem motivo.
heart_open|Caço desde criança. Sei esperar dias por um rastro. Com você, não consigo esperar uma tarde.
flirt_good|...Errei o alvo. Eu não erro. Não conte.
love_yes|Aceito. *ela encosta a testa na sua, como fazem os lobos*
lover|Você demorou. Contei as nuvens. Quarenta e uma.
lover|Durma. Eu fico com o arco.
date|Venha. Sem barulho. Quero que veja os filhotes da toca do norte.
wed_yes|Os lobos não precisam de fio. Nós também não. Mas é bonito. Sim, {player}. Uma vez só. Você.
spouse|Rastro na porta. É seu. Bom.
spouse|A cama é macia demais. Estou me acostumando. Você ajuda.
spouse_gift|Cacei. Limpei. É a melhor parte.
hug|Quente. Fique.
breakup|Vou subir a montanha por uns dias. Não siga o rastro.
''', [T('wolf', 0, 'Você vive com lobos?', ['Uma loba me achou na neve quando eu era pequena. Ficou até o amanhecer. Devo a eles um inverno.'], ('Foi ela que ensinou você?', 5, 'Ensinou a escutar. O resto foi fome.', 'wolf2'), ('Você teve medo?', 4, 'Dela, não. Do silêncio depois.', 'wolf2')),
       T('wolf2', 999, '', ['As pessoas da vila deixam comida na minha porta e correm. Acham que eu mordo.'], ('E morde?', 5, '...Hah. Só quem corre.'), ('Eu não vou correr.', 6, 'Percebi. É irritante. E bom.')),
       T('name', 45, 'O que quer dizer Fubuki?', ['Nevasca. Foi o que me trouxe e o que quase me levou.'], ('Combina com você.', 5, 'Todos dizem isso com medo. Você disse diferente.'))],
      [Q('wolf', 'Ossos para a matilha', 'Traga 12 ossos para Fubuki.', 'collect', 'minecraft:bone', 12, 'Inverno duro. A matilha está magra. Doze ossos.', 'Eles vão lembrar do seu cheiro.', 'Certo. Divido a minha caça.', 'Eles uivaram ontem.', 'Comeram. A mais velha olhou na direção da sua casa.', 80, 15, [('minecraft:spectral_arrow', 12), (COIN, 18)], repeat=True)], [('minecraft:cooked_mutton', 4), ('minecraft:rabbit_hide', 3), ('minecraft:spectral_arrow', 6)], True)
