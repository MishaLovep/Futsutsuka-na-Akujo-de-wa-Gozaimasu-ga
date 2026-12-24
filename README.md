# Futsutsuka na Akujo: Corte das Donzelas

Modpack de fã, não oficial, para **Minecraft 1.21.1 (Fabric)**, inspirado em *Futsutsuka na Akujo de wa Gozaimasu ga*.

![Portão da Corte das Donzelas](docs/img/corte.jpg)

## Baixar a versão 0.2.0

| Arquivo | Para quem |
|---|---|
| **[Modpack completo (.mrpack)](downloads/Futsutsuka-na-Akujo-Modpack-0.2.0.mrpack?raw=1)** | Recomendado. Importe no Prism Launcher ou no Modrinth App |
| [Só os mods próprios (.zip)](downloads/Futsutsuka-na-Akujo-Modpack-0.2.0-mods-proprios.zip?raw=1) | Instalação manual. Exige a Fabric API |

**Crie um mundo novo.** O reino é gerado junto com ele. Passo a passo: [docs/INSTALACAO.md](docs/INSTALACAO.md)

## O que cada atualização adiciona

**0.2.0: O Reino dos Cinco Clãs** (24/12/2026)
- Reino circular com uma região para cada clã, estradas, pontes, placas e pousadas
- Personagens refeitos em blocos, no estilo Minecraft
- Mapa em pergaminho e compêndio de receitas próprios
- Interface diferente para cada clã

**0.1.1: Correção e desempenho** (24/12/2026)
- Corrige o erro que impedia o jogo de abrir e soma mods de otimização e um shader

**0.1.0: Corte das Donzelas** (24/12/2026)
- Primeira versão

Lista completa: [CHANGELOG.md](CHANGELOG.md)

## O reino

| | |
|---|---|
| ![Planta do reino](docs/img/reino.png) | ![Mapa em pergaminho](docs/img/mapa.jpg) |

A Corte fica no centro. Em volta, cinco regiões separadas por rios. A forma é fixa; **qual clã fica em cada lugar muda a cada mundo**. Fora do mar que cerca o reino, o mundo segue normal.

| Região | Paisagem | Lugares |
|---|---|---|
| Kou | Planícies douradas e ginkgos | Celeiros, Torre do Festival Qixi |
| Shu | Colinas de bordos vermelhos | Arena da Provação, Aldeia do Sul, Armazém Abandonado |
| Kin | Vales de ameixeiras | Palco das Peônias, Casa de Chá |
| Ran | Bosques de glicínia e bambu | Grande Biblioteca, Casa de Chá |
| Gen | Neve e montanhas | Templo do Dragão Celestial, Santuário Amaldiçoado |

| | |
|---|---|
| ![Vila de Shu](docs/img/vila-shu.jpg) | ![Pousada](docs/img/pousada.jpg) |
| ![Região de Gen](docs/img/regiao-gen.jpg) | ![Região de Ran](docs/img/regiao-ran.jpg) |

## Personagens

| | |
|---|---|
| ![Personagens](docs/img/personagens.jpg) | ![Mais personagens](docs/img/personagens2.jpg) |
| ![Moradores](docs/img/moradores.jpg) | ![Diálogo](docs/img/dialogo.jpg) |

## Uma interface para cada clã

| | |
|---|---|
| ![Clã Kou](docs/img/cla-kou.jpg) | ![Clã Shu](docs/img/cla-shu.jpg) |
| ![Clã Kin](docs/img/cla-kin.jpg) | ![Clã Ran](docs/img/cla-ran.jpg) |
| ![Clã Gen](docs/img/cla-gen.jpg) | ![Compêndio de receitas](docs/img/compendio.jpg) |

## Mods próprios

Cada um é um jar separado.

| Mod | Conteúdo |
|---|---|
| `akujo-core` | Qi, cinco clãs, 13 artes, maldições, talismãs, Arco Exorcista e a interface |
| `akujo-rpg` | 60 níveis e árvore com cinco ramos elementais |
| `akujo-bonds` | Relacionamentos, diálogos, presentes, missões que podem ser recusadas, diário |
| `akujo-characters` | 14 personagens da obra e 8 tipos de morador |
| `akujo-bestiary` | Dragão Celestial, Rainha Kodoku, Leão da Provação e mais 4 criaturas |
| `akujo-realm` | O reino: relevo, regiões, biomas, estradas e placas |
| `akujo-structures` | Corte, sedes, vilas, pousadas e marcos de cada região |
| `akujo-map` | Mapa do Reino em pergaminho |
| `akujo-recipes` | Compêndio de receitas |
| `akujo-decor` | Telhas, laca, shoji, biombos, móveis e peças de época |
| `akujo-harvest` | Colheita com clique direito, 6 culturas e 8 pratos |
| `akujo-jobs` | 8 ofícios com níveis, bônus e pagamento em moedas |

`core` é necessário para os demais, menos `decor`, que funciona sozinho.

## Primeiros passos

1. Use o **Convite da Corte** para escolher seu clã. A escolha é única.
2. Leve o **Mapa do Reino** com você: ele se desenha conforme você anda.
3. Siga as estradas. A cor das lanternas diz de quem é a terra, e as placas dizem o rumo.
4. Converse, presenteie (um presente por dia para cada pessoa) e aceite missões.

| Tecla | Ação |
|---|---|
| R | Lançar a arte selecionada |
| G | Próxima arte (agachado: anterior) |
| V | Roda de artes |
| K | Árvore de habilidades |
| J | Diário de missões e laços |
| O | Ofícios |
| M | Mapa do Reino |
| H | Compêndio de receitas |
| Y / U | No inventário: receita / usos do item sob o cursor |

## Mods de terceiros

O `.mrpack` baixa cada um da página oficial no Modrinth. Nenhum é redistribuído aqui.

Comida: Farmer's Delight Refabricated. Interface: Jade, AppleSkin, Mouse Tweaks, Mod Menu. Desempenho: Sodium (com Extra e Reese's Options), Lithium, FerriteCore, Iris, Entity Culling, ImmediatelyFast, More Culling, ModernFix, Dynamic FPS. Shader: Complementary Reimagined, desligado por padrão. As versões exatas estão em [pack/thirdparty.json](pack/thirdparty.json).

## O que é da obra e o que é invenção

- **Da obra:** os personagens nomeados, os cinco clãs, a troca de corpos, o kodoku, o Arco Exorcista, o rito do leão, a torre do festival, o armazém e a aldeia do sul.
- **Criado para o jogo:** o desenho do reino e das regiões, os chefes Dragão Celestial e Rainha Kodoku, o onryō, os níveis, a maior parte das artes, os moradores sem nome na obra e todas as falas.
- **Interpretação:** as roupas e parte das cores de cabelo, feitas sem usar arte oficial.
- A obra se passa numa corte de inspiração chinesa. Torii, shoji e tatame foram somados a pedido, para lembrar o Japão.

## Limitações

- Os diálogos existem só em português. Itens e telas têm português e inglês.
- Os laços são de amizade e confiança; não há romance.
- Partidas longas, multiplayer e equilíbrio dos chefes ainda não foram testados.

## Compilar

```bash
gradle build
```

```bash
python3 tools/build_pack.py
```

As texturas e os dados saem dos scripts `tools/gen_*.py` (Python com Pillow e NumPy). O módulo `devtest` só serve para testes e não entra no pacote.

## Licença

Código, texturas, modelos e textos originais: MIT. A obra e seus personagens pertencem aos respectivos detentores de direitos.
