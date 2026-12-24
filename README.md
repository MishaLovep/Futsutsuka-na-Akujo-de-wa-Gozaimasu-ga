# Futsutsuka na Akujo: Corte das Donzelas

Modpack de fã, não oficial, para **Minecraft 1.21.1 (Fabric)**, inspirado em *Futsutsuka na Akujo de wa Gozaimasu ga*.

![Corte das Donzelas](docs/img/corte.jpg)

## Baixar a versão 0.1.1

| Arquivo | Para quem |
|---|---|
| **[Modpack completo (.mrpack)](downloads/Futsutsuka-na-Akujo-Modpack-0.1.1.mrpack?raw=1)** | Recomendado. Importe no Prism Launcher ou no Modrinth App |
| [Só os nove mods próprios (.zip)](downloads/Futsutsuka-na-Akujo-Modpack-0.1.1-mods-proprios.zip?raw=1) | Instalação manual. Exige a Fabric API |

Passo a passo: [docs/INSTALACAO.md](docs/INSTALACAO.md)

## O que cada atualização adiciona

**0.1.1: Correção e desempenho** (24/12/2026)
- Corrige o erro do Lithostitched que impedia o jogo de abrir
- Mais sete mods de otimização, além de Sodium, Lithium, FerriteCore e Iris
- Shader Complementary Reimagined incluído, desligado por padrão

**0.1.0: Corte das Donzelas** (24/12/2026)
- 14 personagens da obra, com diálogos, presentes e 35 missões que podem ser recusadas
- Cinco clãs, 13 artes, maldições e talismãs
- 60 níveis e árvore de habilidades
- Três chefes: Dragão Celestial, Rainha Kodoku e Leão da Provação
- 14 construções sorteadas pela semente do mundo
- Decoração, colheita sem destruir a planta e 8 ofícios

Lista completa: [CHANGELOG.md](CHANGELOG.md)

## Galeria

| | |
|---|---|
| ![Personagens](docs/img/personagens.jpg) | ![Mais personagens](docs/img/personagens2.jpg) |
| ![Diálogo com Keigetsu](docs/img/dialogo.jpg) | ![Escolha do clã](docs/img/clas.jpg) |
| ![Torre do Festival Qixi](docs/img/torre.jpg) | ![Templo do Dragão Celestial](docs/img/dragao.jpg) |
| ![Corte num mundo gerado](docs/img/corte-mundo.jpg) | ![Leão da Provação e Rainha Kodoku](docs/img/chefes.jpg) |

## Mods próprios

Cada um é um jar separado.

| Mod | Conteúdo |
|---|---|
| `akujo-core` | Qi, cinco clãs, 13 artes, 3 maldições, talismãs, pergaminhos, Arco Exorcista, minério de qi |
| `akujo-rpg` | 60 níveis e árvore com cinco ramos elementais |
| `akujo-bonds` | Relacionamentos, diálogos, presentes, missões que podem ser recusadas, diário |
| `akujo-characters` | 14 personagens da obra e 4 tipos de figurante, com modelos arredondados |
| `akujo-bestiary` | Dragão Celestial, Rainha Kodoku, Leão da Provação e mais 4 criaturas |
| `akujo-structures` | 14 construções sorteadas pela semente do mundo |
| `akujo-decor` | Telhas, laca, shoji, biombos, lanternas, folhagens e móveis |
| `akujo-harvest` | Colheita com clique direito, 6 culturas e 8 pratos |
| `akujo-jobs` | 8 ofícios com níveis, bônus e pagamento em moedas |

`core` é necessário para os demais, menos `decor`, que funciona sozinho. `characters` usa `bonds`. `structures` usa `bonds`, `characters`, `decor` e `bestiary`.

## Primeiros passos

1. Use o **Convite da Corte** para escolher seu clã. A escolha é única e dá a primeira arte.
2. Use o **Mapa do Mensageiro** para marcar a Corte das Donzelas mais próxima.
3. Converse, presenteie (um presente por dia para cada pessoa) e aceite missões.

| Tecla | Ação |
|---|---|
| R | Lançar a arte selecionada |
| G | Próxima arte (agachado: anterior) |
| V | Roda de artes |
| K | Árvore de habilidades |
| J | Diário de missões e laços |
| O | Ofícios |
| M | Mapa mundial |

Agachar parado recupera qi mais rápido. Usar uma enxada na colheita colhe uma área de 3 por 3. Em 2 de cada 6 dias acontece a troca borboleta-rato: Reirin e Keigetsu acordam uma no corpo da outra.

## Mods de terceiros

O `.mrpack` baixa cada um da página oficial no Modrinth. Nenhum é redistribuído aqui.

Receitas: JEI. Mapa: Xaero's World Map e Minimap. Comida: Farmer's Delight Refabricated. Decoração: Supplementaries, Handcrafted, Macaw's Roofs, Bridges e Lights. Mundo: Terralith, Waystones. Interface: Jade, AppleSkin, Mouse Tweaks, Mod Menu. Desempenho: Sodium (com Extra e Reese's Options), Lithium, FerriteCore, Iris, Entity Culling, ImmediatelyFast, More Culling, ModernFix, Dynamic FPS. Shader: Complementary Reimagined. As versões exatas estão em [pack/thirdparty.json](pack/thirdparty.json).

## O que é da obra e o que é invenção

- **Da obra:** os personagens nomeados, os cinco clãs, a troca de corpos, o kodoku, o Arco Exorcista, o rito do leão, a torre do festival, o armazém e a aldeia do sul.
- **Criado para o jogo:** o Dragão Celestial, a Rainha Kodoku, o onryō, os níveis, a maior parte das artes, a disposição dos prédios e todas as falas.
- **Interpretação:** as roupas e parte das cores de cabelo, feitas sem usar arte oficial.
- A obra se passa numa corte de inspiração chinesa. Torii, shoji e tatame foram somados a pedido, para lembrar o Japão.

## Limitações

- Os diálogos existem só em português. Itens e telas têm português e inglês.
- Os laços são de amizade e confiança; não há romance.
- Não há dublagem nem trilha sonora própria.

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
