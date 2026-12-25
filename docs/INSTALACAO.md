# Instalação

Requisitos: Minecraft Java **1.21.1**, **Fabric Loader 0.20.1** ou mais novo e **Java 21**.

## Jeito recomendado: arquivo `.mrpack`

1. Baixe `Futsutsuka-na-Akujo-Modpack-1.1.1.mrpack` na [página do projeto](../README.md).
2. No Prism Launcher ou no Modrinth App, escolha importar um modpack e selecione o arquivo.
3. O lançador baixa os mods de terceiros do Modrinth e cria a instância pronta.

## Instalação manual

1. Instale o Fabric Loader para 1.21.1.
2. Extraia `Futsutsuka-na-Akujo-Modpack-1.1.1-mods-proprios.zip` dentro de `.minecraft`. Ele traz só os mods deste projeto.
3. Baixe a **Fabric API** para 1.21.1 (obrigatória) e coloque em `.minecraft/mods`.
4. Os demais mods de terceiros são opcionais. A lista está no README.

## Mundo novo

A versão 0.2 precisa de um **mundo novo**, com o tipo de mundo "Padrão". Mundos da 0.1 não têm o reino e usavam o Terralith, que saiu do pacote: guarde a instância antiga se quiser continuar neles.

## Jogar com amigos

Não é preciso servidor. Quem recebe aperta Esc e escolhe **Abrir os portões**; quem visita escolhe **Entrar com código** no menu principal. Todos precisam da mesma versão do modpack. Na instalação manual, coloque também o mod **e4mc** para 1.21.1 em `.minecraft/mods`; sem ele, os portões abrem só na rede de casa.

## Servidor

Deixe `level-type=minecraft\:normal` no `server.properties`.


Use os mesmos jars na pasta `mods` de um servidor Fabric 1.21.1, junto com a Fabric API. Não coloque o e4mc no servidor.

Reserve pelo menos 4 GB (quatro gigabytes) de memória para o jogo.

## Shader

O modpack traz o **Akujo-Luz-do-Reino**, feito para ele, desligado. Abra Opções > Vídeo > Shaders, escolha-o na lista e ligue. Em "Opções do shader" escolha o nível: Leve para PC fraco, Médio ou Bonito. O Complementary Reimagined também está na lista e exige uma placa de vídeo melhor.
