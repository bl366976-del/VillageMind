# VillageMind C106 • Relatório de testes e desempenho

**Candidata 0.15.6-vesper.1 · Minecraft Java 26.4.1 · Fabric Loader 0.20.1 · Java 25**

O servidor concluiu **70 de 70 testes obrigatórios**. Três exercícios focam Élyon. Na gravação da versão C106, a apresentação inicial chegou a **25,35 quadros capturados por segundo** e a sequência completa a **19,41**. A meta de 30–60 FPS permanece sem comprovação no Ryzen 7 5700G. A captura ocorreu por software em ambiente compartilhado.

O JAR da execução ampliada e o JAR da terceira tomada possuem o mesmo SHA-256.

```text
e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239
```

## 1. O que foi verificado no Minecraft

A suíte Fabric GameTest terminou com código de saída 0. O XML registra 42,487 s para o conjunto. São 66 testes de funcionalidades anteriores, um controle positivo do Minecraft e três casos novos. O tempo do conjunto inclui execução concorrente e não representa duração de jogo.

| Caso novo | Comportamento confirmado pelo servidor |
| --- | --- |
| Contrato, dano e persistência | O aldeão adulto recebe um único alaúde pelo evento de interação. Uma esmeralda muda de inventário. A cobrança duplicada é recusada. Dano real interrompe a apresentação. A reinserção da entidade com mesmo UUID conserva vínculo rompido, instrumento e desgaste, pagamento, local do palco e registro compartilhado do contrato. |
| Manutenção e magia | A faixa 100 inicia. Uma linha repara o instrumento. O teste verifica custo, bloqueio simultâneo, restrições de alvo e emergência, cura após preparação e recarga mantida após recarregar a entidade. |
| Jukebox | Foram inseridos e ejetados os 23 discos encontrados no registro oficial. A jukebox interrompeu a faixa em andamento. O teste conferiu 23 identificadores de movimento distintos, presença do canal vocal e saída da escuta. As animações podem compartilhar poses. |

**Correções durante a validação.** A primeira inicialização gráfica falhou na validação de argumentos do comando. O registro foi trocado para literais de faixa e magia. Na primeira bateria de servidor, a preparação do cenário usava a marca NoAI. As rotinas de observação e consulta de memória do VillageMind recusam essa marca. A nova preparação manteve a inteligência ativa e fixou a velocidade de caminhada em zero. A asserção de memória foi preservada e passou na repetição.

**Limites.** Os jogadores do servidor usam conexões locais simuladas. A persistência foi testada por gravação e reinserção da entidade. Ainda faltam a descarga natural de chunks, sessões prolongadas, múltiplos clientes remotos e medição de latência. O caso de magia cobre diretamente a cura e algumas restrições das demais, sem validar todas as sete habilidades em combate.

## 2. Captura do cliente

Cliente em 768 × 432, gráficos rápidos, distância de renderização de 2 chunks e simulação de 5, limite de 60 FPS e sincronização vertical desativada. O cliente utilizou OpenGL Mesa e renderização de software, com captura do framebuffer e compressão PNG em segundo plano. O gravador admite até dez imagens pendentes e pode descartar solicitações quando a fila enche.

Os tempos abaixo medem o intervalo entre imagens gravadas, antes de qualquer montagem. O FPS médio é o número de intervalos dividido pelo tempo entre a primeira e a última imagem. Os percentis usam interpolação linear. Em p95, por exemplo, 95% dos intervalos ficam até o valor indicado. As durações vêm dos marcadores da cena, de início inclusivo a fim exclusivo.

| Versão e trecho | Duração, s | Imagens | FPS médio | p50, ms | p95, ms | p99, ms |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| C105 · aldeão de referência | 6,744 | 116 | 17,21 | 55,65 | 86,62 | 126,68 |
| C106 · primeira música | 5,829 | 146 | 25,35 | 36,62 | 74,69 | 113,26 |
| C106 · rejeição | 3,268 | 78 | 23,83 | 39,77 | 65,91 | 85,35 |
| C106 · dança | 2,720 | 62 | 22,65 | 40,47 | 70,07 | 81,59 |
| C106 · magia | 3,204 | 60 | 18,65 | 49,45 | 106,52 | 127,20 |
| C106 · encontro com Pip | 4,583 | 98 | 21,54 | 41,25 | 77,43 | 88,10 |
| C106 · Regente Solar | 5,295 | 96 | 18,16 | 49,97 | 102,99 | 143,65 |
| C106 · IA liberada | 7,379 | 86 | 11,60 | 68,06 | 160,20 | 217,68 |
| **C106 · sequência inteira** | **32,278** | **626** | **19,41** | **44,27** | **115,12** | **158,55** |

A comparação inicial usa SONG–END na C105 e SONG–REJECT na C106. O rótulo SONG na C105 sinaliza o início da coleta com o aldeão de referência. Os programas de captura têm hashes diferentes e houve uma única execução de cada cenário selecionado. Essa amostra não permite atribuir ganhos ou perdas ao mod.

A parte final merece nova medição. **67 de 85 intervalos** durante AUTO excederam 50 ms, com máximo de **286,32 ms**. A cena muda a câmera, mantém outros personagens e libera a IA normal de Élyon por 85 ticks programados. É insuficiente para separar o custo de IA, cenário e gravação. Antes de AUTO a cena guiada mantém a IA vanilla do aldeão desativada e aciona comportamentos do mod. Os registros confirmam a fala de abertura, a resposta à rejeição, a dança e as réplicas a Pip e ao Regente. O cursor do áudio da faixa 001 avançou até 5.024 ms nas amostras registradas. O teste não verifica sincronismo de cada nota ou reprodução integral das cem músicas.

## 3. Servidor integrado e memória

A medição ELYON_PERF foi feita uma vez ao final do trecho inicial de cada tomada. Cada janela reúne os 100 tempos de tick mais recentes do servidor integrado. O heap corresponde à memória usada pela JVM na leitura. GC é o tempo acumulado das coletas desde a inicialização do processo.

| Amostra | Tick | Média, ms/tick | p50, ms | p95, ms | p99, ms | Máximo, ms | Heap, MiB | GC, ms |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| C105 | 162 | 2,248 | 1,730 | 6,791 | 7,571 | 8,022 | 372,79 | 1.244 |
| C106 | 160 | 2,426 | 1,768 | 4,769 | 13,248 | 15,096 | 386,13 | 1.045 |

A média da C106 ficou 0,178 ms/tick acima da referência. As duas janelas ficaram abaixo de 50 ms por tick. Isso indica folga durante a abertura, sem demonstrar TPS sustentado. O heap pontual não identifica o custo incremental de Élyon. Faltam contadores separados de CPU, GPU e áudio no jogo, métricas prolongadas de coleta e o perfil do trecho AUTO.

## 4. Lógica isolada

Os testes do controlador passaram com 707 verificações por execução em Java 21 e 25. Incluem vínculos individuais, recuperação após ameaça, presentes, consentimento, interrupção de narrativa, rejeição de estado corrompido, três dias simulados e respostas textuais distintas para 23 discos oficiais e três originais do VillageMind.

O microbenchmark em Java 25 mede lotes de decisões e serialização eventual. São 1.500 rodadas de aquecimento antes das séries, com 1.400 rodadas medidas por população. O tempo de parede é por lote, a CPU é por indivíduo e a alocação representa bytes temporários estimados. Mundo, navegação, rede, áudio e desenho estão fora deste ensaio.

| Bardos simulados | p50, µs | p95, µs | p99, µs | CPU média, µs por bardo | Bytes por bardo |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | 10,48 | 16,59 | 104,69 | 11,551 | 3.679 |
| 16 | 186,81 | 1.026,12 | 1.903,93 | 18,452 | 3.260 |
| 64 | 245,36 | 1.566,70 | 2.566,04 | 5,912 | 3.128 |

## 5. Reprodução e próximos testes

Na raiz dos fontes, execute os comandos abaixo. O primeiro recalcula as tabelas de captura e servidor com dados sanitizados de `qa/timings.json`. Os outros repetem a lógica isolada com o cliente local do DevKit e a JVM selecionada no PATH.

```bash
python3 qa/measure.py
bash mind/verify.sh VillageMind-Dev/deps/client.jar
bash mind/bench.sh
```

Para coletar novamente a partir das evidências brutas, use `python3 qa/measure.py --collect . --data nova-medicao.json` com as pastas before, take3 e extended e os registros baseline.log e take3.log. O script verifica o resultado do servidor e a coincidência do hash do mod com a captura. Os dados sanitizados guardam tempos originais, identificadores dos casos e hashes para conferência. Não é preciso distribuir arquivos do jogo.

A próxima avaliação deve repetir o mesmo percurso no Ryzen 7 5700G com 16 GB, primeiro com o gravador desligado. Comparar trajetos idênticos, repetir com populações distintas e instrumentar o trecho de IA liberada permitirá separar os custos de processamento do mundo, desenho e som.
