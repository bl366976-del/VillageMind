# VillageMind · Cadência do Regente Solar · C104

[**Baixar o montador da C104**](https://raw.githubusercontent.com/bl366976-del/VillageMind/refs/heads/candidate/c104-cadencia/candidates/c104-cadencia/VillageMind-C104-Baixar.zip)

Extraia o ZIP. Abra Montar-C104.html no navegador e selecione o JAR, as fontes ou o vídeo. Você precisa de internet. Se a transferência automática não começar, toque em Salvar após a verificação. No computador também é possível executar python3 baixar.py com curl instalado. Use python3 baixar.py --all para baixar todos os arquivos. Nenhum download instala o mod automaticamente.

O vídeo público é silencioso. Para ouvir as cenas de Pigstep e Blocks com os arquivos do seu Minecraft, baixe C104-Machado-e-Discos.mp4 e C104-Captura.json na mesma pasta do montador. No computador com Python 3, FFmpeg e FFplay, abra o terminal nessa pasta e execute `python3 reproduzir.py .` ou `py reproduzir.py .` no Windows. A defesa e a aproximação ficam em silêncio.

Com o jogo fechado e o mundo salvo em backup, use apenas villagemind-0.15.4-cadencia.1.jar na pasta mods junto do Fabric API compatível. Requer Minecraft Java 26.4.1, Java 25 e Fabric Loader. O jogo não lê as partes .partXX.

O código, os testes e as referências internas abaixo ficam no ZIP de fontes.

[Vídeo no Minecraft](C104-Machado-e-Discos.mp4) · [Medições da captura](C104-Captura.json) · [Prévia interativa do saque](C104-Saque-3D.zip) · [Quinze vistas do machado](C104-Saque.png) · [Fontes das alterações e provas](VillageMind-C104-Fontes.zip)

## Onde olhar no vídeo

O MP4 de 29 segundos mostra o cliente Fabric com o JAR desta entrega. O vídeo público é silencioso. Para ouvir os discos nos dois últimos trechos, use o script reproduzir.py e os áudios da sua instalação. As instruções ficam em c104/capture/README.md.

| Tempo do vídeo | Cena |
|---|---|
| 00:01,65 | O Regente saca o machado para proteger o aldeão de dois invasores. |
| 00:07,30 | Ele devolve a arma ao suporte nas costas. |
| 00:09,20 | Ele se aproxima da jukebox a sete blocos e escuta o disco 11. |
| 00:16,30 | Pigstep começa. A dança entra em 1,410 s da música. |
| 00:22,25 | Blocks aparece a partir de 4,145 s da faixa. A entrada está marcada para 6,545 s e o primeiro quadro ativo foi registrado em 6,602 s. |

Os tempos de reação vêm do cursor local de áudio e dos quadros amostrados. O vídeo foi montado a 20 quadros por segundo com repetições quando o cliente renderizou mais devagar. O maior intervalo entre amostras de Blocks foi de 240 ms. O JSON detalha cada trecho. A verificação da saída de áudio compara frases longas com os arquivos originais e depois procura cada trecho curto numa janela de 250 ms para cada lado. A abertura de Blocks contém notas repetidas e dois trechos curtos isolados também coincidem com passagens posteriores. Os picos globais e locais estão registrados no JSON.

## Como jogar

Use Minecraft Java 26.4.1, Java 25, Fabric Loader 0.20.1 ou superior e Fabric API compatível. Com o jogo fechado, guarde uma cópia do mundo. Instale o mesmo JAR no cliente e no servidor. Mantenha uma única versão do VillageMind. Os arquivos de teste ficam fora da pasta de mods.

Após o juramento, aproxime-se do Regente em terra firme e sem ameaças. Coloque uma jukebox visível a três ou quatro blocos dele, fique por perto e insira um disco. Se esta for a primeira vez, deixe a cena de descoberta terminar. O Regente pode se aproximar por conta própria quando encontra uma rota segura. Se uma ameaça interromper a dança, ele volta a priorizar a defesa.

## O que observar

- **Machado.** Em paz, o cabo encaixa no suporte diagonal das costas. A mão direita fica livre para caminhar e dançar. Ao sacar, os dedos fecham no cabo antes de a arma acompanhar o pulso. O jogo usa uma única malha para o machado do Regente. O juramento, a defesa e as ações narrativas que usam a arma conservam a empunhadura.
- **Ritmo.** A jukebox toca o áudio instalado no Minecraft. O servidor reconhece o disco e a posição da caixa. No cliente, o relógio do OpenAL acompanha o canal daquela caixa, incluindo a troca dos blocos de áudio. Quando não há um cursor local disponível, vale o tempo de reprodução do servidor. O cálculo da dança interpola as marcações de cada faixa e reduz o movimento durante as pausas.
- **Chegada.** O início do disco avisa os Regentes próximos. Se o navegador considerar um ponto alcançado cedo demais, o controle normal de movimento pode completar o último trecho livre em piso plano. A caixa precisa continuar acessível. Não há teleporte.
- **Inspeção.** Extraia C104-Saque-3D.zip e abra C104-Saque.html. Arraste o modelo ou use as três câmeras. A barra percorre 121 poses amostradas do modelo da candidata. É uma visualização em câmera lenta, com o mesmo percurso em sentido inverso para guardar.

## Entradas do repertório

Os tempos são escolhas de coreografia baseadas na análise dos sons da versão 26.4.1. Os discos 5, 11 e 13 mantêm a atuação de escuta, com os pés plantados. As nove introduções leves crescem junto da percussão. Um pacote de recursos que substitua o áudio pode alterar a correspondência entre as batidas e a animação.

| Disco | Entrada em segundos | Mudança de intensidade |
|---|---:|---|
| 11 | — | Escuta |
| 13 | — | Escuta |
| 5 | — | Escuta |
| Blocks | 6,545 | Pela força das batidas |
| Bounce | 6,270 | Passos leves, reforço em 14,320 s |
| Cat | 4,295 | Passos leves, reforço em 29,980 s |
| Chirp | 0,545 | Pela força das batidas |
| Creator | 15,260 | Pela força das batidas |
| Creator (Music Box) | 2,605 | Pela força das batidas |
| Far | 4,630 | Passos leves, reforço em 42,915 s |
| Flurry | 6,845 | Pela força das batidas |
| Lava Chicken | 1,505 | Pela força das batidas |
| Mall | 8,350 | Passos leves, reforço em 50,085 s |
| Mellohi | 0,015 | Pela força das batidas |
| Otherside | 20,195 | Pela força das batidas |
| Pigstep | 1,410 | Pela força das batidas |
| Precipice | 0,440 | Passos leves, reforço em 8,830 s |
| Relic | 16,460 | Passos leves, reforço em 72,485 s |
| Stal | 0,010 | Pela força das batidas |
| Strad | 10,535 | Passos leves, reforço em 19,475 s |
| Tears | 2,465 | Passos leves, reforço em 19,505 s |
| Wait | 0,505 | Passos leves, reforço em 35,775 s |
| Ward | 26,915 | Pela força das batidas |
| A Aldeia que Respira | 0,010 | Pela força das batidas |
| Juramento Solar | 0,005 | Pela força das batidas |

## Verificações e limites

O servidor Fabric concluiu os 66 GameTests sem falhas. Os testes confirmaram 25 combinações distintas de fala e estilo, interrupção por ameaça, ejeção, troca de caixa e memória após recarga. Com o aviso imediato de início da música, as falas de Chirp e Wait duram menos que os 44 ticks até a verificação de movimento. A suíte da C104 observa a fala no tick 18 após a inserção nas trocas comuns e mantém o tempo especial da primeira descoberta. As verificações de movimento e ejeção preservam os prazos anteriores. O pacote inclui as duas versões do teste, o XML e os registros em c104/proof.

A suíte de geometria cobre 8.460 poses em combate, deslocamento, dança, gestos sociais, guarda e descoberta, além de 1.092 etapas da montagem do ritual. O desvio máximo medido no encaixe foi de 0,000014 texel. O teste usa amostras e não cobre toda combinação possível de terreno, animação e mod instalado.

O catálogo contém 23 discos do Minecraft e dois do VillageMind. Há 6.510 marcações em 35 trechos. Na análise dos arquivos originais, 3.804 de 4.094 pontos fortes ficaram a até 50 ms de uma subida de energia. A medida compara marcações com o sinal de áudio. A latência entre alto-falantes e tela depende do computador. Veja os resultados por faixa em c104/proof/beatmaps.log. O visualizador foi exercitado com controles simulados no Node.

## Compilação em Linux

Extraia o [Astra DevKit](https://raw.githubusercontent.com/bl366976-del/VillageMind/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit/VillageMind-Astra-DevKit.zip) e o arquivo de fontes na mesma pasta. Monte a [C103](https://raw.githubusercontent.com/bl366976-del/VillageMind/8ee36406c184a03f6253fe90d96a271a73678b84/candidates/c103-compasso/VillageMind-C103-Baixar.zip) e coloque o JAR da C103 sozinho em b103. O compilador confere os hashes da C99 integral e da C103, compila contra ambas e verifica as entradas preservadas. A branch main não participa do build.

```bash
python3 setup.py setup VillageMind-Dev --history
mkdir -p tmp104 deliver104
python3 c104/build.py VillageMind-Dev b103/*.jar b104r
bash c104/axe-qa/check.sh b104r/*.jar
bash c104/rhythm-qa/check.sh b104r/*.jar
bash c104/regression.sh b104r reg104r
python3 c100/story-qa/verify.py b104r/*.jar reg104r
bash c104/viewer/build.sh b104r/*.jar deliver104/C104-Saque-3D.zip
```

As etapas de análise e captura estão em c104/tempo/README.md e c104/capture/README.md. Os arquivos originais do Minecraft ficam no computador de teste. Os créditos da voz herdada constam em c100/CREDITS.md e c101/research/VOZ.md.

SHA-256 do JAR completo  `4f3a0311e08f8614557823587b4b3274d38dd511ee221cae423d7d6db4c41871`
