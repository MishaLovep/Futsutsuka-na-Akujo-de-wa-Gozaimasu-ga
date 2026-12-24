# Jardim ao Luar · 0.6.0

A tela de abertura combina o palácio à beira do lago com pétalas em movimento. Os botões e a barra de atalhos repetem o acabamento de laca e ouro dos pilares da corte. A ilustração do palácio é uma interpretação original criada com IA para o modpack.

![Menu em português](img/palacio.png)

## Como ler as barras

O medalhão identifica o chefe. O número acompanha a vida atual e a faixa clara mostra o dano recém-recebido. Os pequenos traços marcam mudanças de fase. O jogo exibe até duas barras, com prioridade para os chefes mais próximos.

![Yuki-onna com o retrato e a moldura de gelo](img/yuki.png)

Os flocos caem da barra de Yuki-onna. As brasas de Shuten-dōji sobem. As partículas de Tengu cruzam a tela em ondas. Cada um dos oito chefes tem retrato, moldura, paleta e movimento próprios.

![Yuki-onna após o golpe e Shuten-dōji na neve](img/nevada.png)

Em uma instalação nova, o painel do Jade fica à direita, a meia altura. Se uma configuração antiga do Jade cobrir as barras, mova o painel pelo menu do mod. Os efeitos podem ser vistos com os shaders desligados.

## Movimento e cenário

- Os moradores soltam as mãos ao correr e levam à boca os presentes comestíveis que aceitam. O jogador passa gradualmente do passo para a corrida.
- Os quadrúpedes compatíveis mudam o ritmo das patas à medida que aceleram. Animais reagem à alimentação e o grou recolhe as patas ao levantar voo.
- As animações acompanham ações que cada criatura já realiza. As espécies que não se alimentam continuam sem uma rotina de alimentação. Algumas reações corporais são compartilhadas.
- Os 24 cultivos têm cinco estágios e duas aparências de solo. Os sulcos escurecem e ganham reflexos depois da rega.
- As lanternas pulsam, a precipitação acompanha o vento e a aurora surge gradualmente.

![Canteiros com arroz, morangos, melões e lírios](img/canteiros.png)

As 90 armas e ferramentas usam as cores dos cinco clãs. Nos 30 itens lendários, um reflexo percorre o metal em oito quadros.

![Arsenal por clã e graduação](img/arsenal.png)

## Reproduzir a verificação

Use JDK 21, Gradle 8.14.3, Python 3 e Pillow. Execute na raiz do projeto. O instalador recria as pastas de mods e shaders no destino, por isso os exemplos usam diretórios de teste.

```bash
gradle build
python3 tools/build_pack.py
python3 tools/check_visuals.py
python3 tools/install_pack.py dist/*.mrpack build/visual-client client build/visual-cache
python3 tools/install_pack.py dist/*.mrpack build/visual-server server build/visual-cache
```

O verificador compara os 17 mods dos dois pacotes e confere versões, hierarquias e coordenadas dos 21 modelos articulados, retratos, texturas dos equipamentos e estados das plantações. O instalador confere os hashes dos downloads e as dependências declaradas de cada lado.

Para reproduzir as cenas no Linux, instale também o Xvfb e o xauth. A tarefa usa o cliente de produção com o módulo de teste. O roteiro cria um mundo plano descartável e mantém os chefes no enquadramento com `NoAI`.

```bash
export AKUJO_RUN="$PWD/build/visual-run"
export AKUJO_THIRD="$PWD/build/visual-client/mods"
export AKUJO_SCRIPT="$PWD/tools/visual_test.txt"
mkdir -p "$AKUJO_RUN"
cp -R build/visual-client/config "$AKUJO_RUN/"
printf '%s\n' 'version:3955' 'lang:pt_br' 'guiScale:2' 'onboardAccessibility:false' 'tutorialStep:none' > "$AKUJO_RUN/options.txt"
gradle :devtest:prodClient
```

Confira as imagens em `build/visual-run/screenshots`. Em `yuki`, a chefe deve estar com 100% de vida. Em `nevada`, ela deve estar com 54%, acima de Shuten-dōji. Em `jardim`, compare os dois canteiros regados com os dois secos. Em `alimentar`, procure a reação da vaca ao trigo. As outras seis capturas mostram os chefes individualmente. Esse roteiro verifica a apresentação em um jogador. Ele não mede FPS nem testa o equilíbrio das lutas ou um servidor dedicado.

## Manutenção da arte

Os recursos prontos estão em cada módulo. Para alterar a arte gerada por código, use Pillow, NumPy e as fontes DejaVu. O fundo do palácio está em `mods/core/src/main/resources/assets/akujo_core/textures/gui/palace.png`.

| Recurso | Gerador em `tools/` |
|---|---|
| Título, botões e atalhos | `gen_palace.py` |
| Chefes e modelos | `gen_bestiary.py`, que importa `gen_medallions.py` e `gen_rigs.py` |
| Armas e ferramentas | `gen_arsenal.py` |
| Plantações | `gen_rpg_jobs_harvest.py`, que importa `gen_farm.py` |
| Construção | `gen_decor.py` |
