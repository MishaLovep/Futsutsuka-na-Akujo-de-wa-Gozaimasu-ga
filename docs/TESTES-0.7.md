# O Fio do Destino • testes no Minecraft

## Como comparar

Nas imagens abaixo, os personagens estão na mesma posição, em um mundo plano, pela manhã. A aparência dos moradores pode variar entre mundos.

| Tempestade na 0.6.0 | Tempestade na 0.7.0 |
|---|---|
| ![Chuva antiga](img/temporal-06.png) | ![Chuva e nuvens](img/temporal-07.png) |

Para conferir durante o dia, use `/time set 5000` e `/akujo_ceu storm` em um mundo de testes com comandos. Aguarde oito segundos. Troque para `/akujo_ceu snow` e depois para `/akujo_ceu clear`. Mantenha as nuvens ligadas e desative os shaders externos para a comparação.

![Shin-u em movimento com a bainha no cinto](img/passo-07.png)

## Resultados desta rodada

O cliente do Minecraft 1.21.1 carregou os 37 arquivos de mod da instalação do cliente e o módulo de teste. O servidor integrado confirmou uma entidade de cada tipo nos oito encontros. A instalação de servidor dedicado passou pela verificação de dependências com 26 arquivos. Esta rodada não incluiu sessões multijogador ou shaders externos.

A primeira passagem mostrou que uma camada de neve podia esconder partes da marca no chão e que o título de apresentação podia reaparecer após um golpe. Após elevar a marca, realçar as bordas e encerrar o título ao entrar em combate, repetimos os dois primeiros encontros no cliente de produção.

| Yuki-onna | Shuten-dōji |
|---|---|
| ![Nevasca em andamento](img/nevasca-07.png) | ![Faixa de perigo visível sobre a neve](img/investida-07.png) |

O último registro de cada encontro curto na neve mostrou, respectivamente, 10,50 e 10,34 pontos de vida do jogador, de um total de 20. São amostras com reposicionamento por comandos. A escolha de ataques varia entre as partidas. Esses números não permitem concluir a dificuldade de uma luta completa.

## Roteiros

Os roteiros em [tools/qa](../tools/qa) automatizam o cliente usando o módulo interno devtest. Os testes criam mundos planos e usam comandos para trocar equipamento, posicionar personagens e encerrar encontros. Use uma pasta de teste nova em cada execução. O módulo devtest fica fora da distribuição.

- **abertura.txt** percorre as telas de história, mostra dois NPCs e alterna o tempo. O modo de teste abre a sequência diretamente.
- **duelo.txt** coloca o jogador em sobrevivência, de armadura de diamante, sem resistência ou regeneração concedida por comando. Restaura a vida entre os dois combates. Serve para observar o dano acumulado quando se fica parado.
- **arena.txt** mostra a caminhada, os equipamentos, o clima e os oito chefes com a inteligência artificial ligada. Para manter a câmera viva, concede resistência III e regeneração II, reposiciona o jogador durante ataques e restaura a vida entre encontros. O foco é a apresentação dos ataques, sem medir o tempo de uma vitória.
- **neve.txt** repete Yuki-onna e Shuten-dōji sobre uma camada de neve, com armadura de diamante. Usa o mesmo reposicionamento da arena e cura entre lutas, sem conceder resistência ou regeneração. Confira se as bordas das áreas de perigo ficam acima da neve.

Para reproduzir no Linux com JDK 21 e Gradle 8.14.3, parta da raiz do projeto. Para executar outro roteiro, substitua o nome de arquivo em AKUJO_SCRIPT e use uma pasta nova em AKUJO_RUN.

```bash
gradle build
python3 tools/build_pack.py
python3 tools/check_visuals.py
instancia=$(mktemp -d)
python3 tools/install_pack.py dist/*.mrpack "$instancia" client
export AKUJO_THIRD="$instancia/mods"
export AKUJO_SCRIPT="$PWD/tools/qa/arena.txt"
export AKUJO_RUN="$instancia/jogo"
mkdir -p "$AKUJO_RUN"
cp -R "$instancia/config" "$AKUJO_RUN/"
gradle :devtest:prodClient
```

O cliente de produção usa Xvfb por padrão. Para acompanhar em uma tela, configure `useXVFB = false` na tarefa prodClient. Para reproduzir os cliques da abertura, use janela de 1280 × 720 e escala de interface 2. Os registros de vida aparecem no console e as imagens ficam em `$AKUJO_RUN/screenshots`.

## Referências de movimento

- [Fresh Animations](https://modrinth.com/resourcepack/fresh-animations) para a relação entre pose, passada e movimentos secundários.
- [Not Enough Animations](https://modrinth.com/mod/not-enough-animations) para leitura de ações em terceira pessoa.
- [Animation Overhaul](https://modrinth.com/mod/animationoverhaul) para escalada, rastejo e transições.
- [Better Combat](https://modrinth.com/mod/better-combat) para preparação, alcance e recuperação de ataques.

As animações foram implementadas nos módulos do projeto. Essas referências não são dependências novas.
