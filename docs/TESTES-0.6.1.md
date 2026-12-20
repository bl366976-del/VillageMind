# VillageMind 0.6.1 · servidor Fabric

Versão de testes de 20/12/2026. Os arquivos desta rodada estão em [evidencias/0.6.1](evidencias/0.6.1/). O [JAR](../dist/villagemind-0.6.1.jar) foi produzido pelo Gradle Wrapper 9.8.0, em Linux, com Zulu JDK 25.0.5.1, pelo caminho de servidor `server.gradle`. O servidor de GameTest carregou Minecraft Java 26.4.1, Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1.

## Resultados

| Verificação | Resultado | Registro |
|---|---|---|
| Lógica Java | 22 verificações legadas e 81 adicionais passaram | [gradle.txt](evidencias/0.6.1/gradle.txt) |
| Ferramentas Python | 13 testes aprovados, incluindo rejeição de relatório incompleto | [python.txt](evidencias/0.6.1/python.txt) |
| GameTests | 68 de 68 em cada rodada, mesmos nomes nos três XMLs | [1](evidencias/0.6.1/write-1.xml) · [2](evidencias/0.6.1/write-2.xml) · [3](evidencias/0.6.1/write-3.xml) |
| Leitura em outra JVM | Um teste por rodada, três aprovações | [1](evidencias/0.6.1/read-1.xml) · [2](evidencias/0.6.1/read-2.xml) · [3](evidencias/0.6.1/read-3.xml) |
| Corte até o abrigo | 12 toras derrubadas, 12 de desgaste, 48 tábuas colocadas, mochila vazia | [2.036 registros](evidencias/0.6.1/forest.csv) |
| Pacote | CRC, JSON, entradas únicas, bytecode Java 25, modelos e texturas, chaves PT-BR e EN-US | [Conteúdo e SHA-256](evidencias/0.6.1/jar.txt) |

As três leituras reconstituíram dados NBT de entidade, diário, inventário, oficina e pedido. O teste de projeto grava o estado depois de zero, um e doze lotes de serragem. A última linha da trajetória é o tick 2.035. O vídeo ilustra a escolha de professor e a obra mista em dois casos controlados. A parte do mapa usa o trajeto de outro ensaio a dois ticks por quadro, 20 quadros por segundo. Trilha e marcadores são ilustrativos.

## Oito cenários novos

| GameTest | Comportamento observado |
|---|---|
| `seekMentor` | Diante dos dois professores, o aprendiz escolheu Dora, com prática 30, e aprendeu uma vez. Sem praticar, ficou impedido de repetir a aula. O teste avançou o relógio de decisão, deu um ponto de prática ao aluno e elevou explicitamente o medo de Dora. O aluno procurou Lia, com prática 6. |
| `reconsiderLesson` | O teste removeu a mesa após a decisão. A aula foi cancelada e ambos ficaram sem registro de ensino. |
| `quoteShortfall` | Com 8 tábuas e 4 toras na mochila e 4 tábuas e 2 toras na origem, faltaram 3 toras. As 32 toras de pinheiro ficaram fora da conta. |
| `privateQuote` | O segundo jogador simulado recebeu uma negativa. Com o aldeão distante, o dono obteve a mesma resposta para o barril cheio e vazio. |
| `blockedQuote` | Um bloco sólido sobre o baú impediu a leitura. Remover o obstáculo permitiu a consulta. |
| `quoteRepair` | Com uma posição faltante houve aviso da serraria ausente. Oferecer uma tábua pronta dispensou a estação. |
| `quoteOutputSpace` | A mochila comportava as 12 toras, mas o primeiro lote de tábuas ficaria sem espaço. As toras permaneceram no barril. |
| `sharedSupply` | Dois adultos com contratantes simulados distintos usaram a mesma origem. O primeiro recebeu 12 toras. O segundo esperou e usou 48 tábuas repostas. O cenário chama as etapas de estoque diretamente, com o relógio controlado. A disputa pelo mesmo terreno tem proteção separada. |

O caso anterior `mixedProject` agora compara o orçamento com a execução física. O aldeão retirou 7 tábuas e 11 das 14 toras. Após a construção sobraram 3 toras na origem e 3 tábuas na mochila. O jogador ainda precisa autorizar qualquer corte.

## Desempenho

Arena acelerada de GameTest. Uma JVM Fabric com o módulo de medição fez a referência e outra acrescentou o mod. Cada JVM enxergava três processadores, com heap de 768 a 1.300 MiB e Java Flight Recorder em perfil. Foram 150 ticks de aquecimento e 1.000 medições por patamar, com um jogador simulado e população crescente sem encomendas. O heap é uma amostra de uso total da JVM ao fim do patamar.

| Aldeões | Média de referência (ms) | Média com mod (ms) | p95 com mod (ms) | p99 com mod (ms) | Máximo com mod (ms) | Heap (MiB) |
|---:|---:|---:|---:|---:|---:|---:|
| 10 | 1,4136 | 1,1786 | 1,9909 | 3,9171 | 17,3793 | 322,0 |
| 50 | 2,1743 | 2,1588 | 3,8011 | 4,9957 | 35,7271 | 510,8 |
| 100 | 4,0523 | 3,9764 | 6,2510 | 8,0864 | 20,2086 | 641,2 |
| 200 | 9,5604 | 9,4678 | 12,4650 | 20,3974 | 36,0869 | 661,9 |

Uma execução por condição permite observar tempos desta arena. A variação entre JVMs impede concluir ganho de desempenho. O ensaio mede duração de ticks em servidor acelerado. FPS, TPS em jogo normal e desempenho no Ryzen 7 5700G seguem pendentes. [Referência](evidencias/0.6.1/baseline.csv) · [Com VillageMind](evidencias/0.6.1/withmod.csv)

Em 6.000 ticks com dez entregadores e um estoque compartilhado, o teste encerrou 2.709 entregas, com oito ordens ativas e zero interrupções. O destinatário devolveu 173.376 unidades em circulação. O saldo de 640 toras foi conferido a cada cinco ticks. A média foi 2,2404 ms, p95 de 4,9842 ms e p99 de 10,6849 ms. As amostras 1, 2, 126 e 3.104 excederam 50 ms. A primeira chegou a 666,0749 ms. [Logística](evidencias/0.6.1/traffic.csv) · [Tempos](evidencias/0.6.1/timing.csv) · [Picos](evidencias/0.6.1/spikes.csv)

No ensaio adicional de 72.000 ticks, os mesmos dez entregadores concluíram **19.021 entregas**, com sete em andamento e zero interrupções. As 640 toras foram preservadas. O tempo médio foi de 1,0221 ms e o p95 de 1,9214 ms. Três amostras excederam 50 ms, com pico de 660,7149 ms na primeira. Os dados de heap incluem memória que a JVM pode recuperar. Este cenário acelerado mede logística em ambiente controlado. A estabilidade em sessões prolongadas de jogo permanece em avaliação. [Saldo](evidencias/0.6.1/soak-traffic.csv) · [Tempos](evidencias/0.6.1/soak-timing.csv) · [Picos](evidencias/0.6.1/soak-spikes.csv)

## Reprodução e limites

Com Java 25 e Python 3.11 ou superior, siga a [preparação do ambiente](ENGENHARIA.md) e execute na raiz do projeto.

```sh
python3 tools/verify.py --repeat 3 --benchmark --trace --soak
python3 -m unittest discover -s tools -v
python3 tools/audit_evidence.py
```

O primeiro comando recompila e executa testes em pastas descartáveis. A auditoria final confere os arquivos desta entrega. O ensaio longo foi iniciado separadamente com a mesma função de execução e o JAR verificado. As cópias do mod usadas nos servidores foram comparadas byte a byte com a saída do Gradle.

Os lotes de testes funcionais registraram atrasos de 54, 42 e 58 ticks. A descoberta dos serviços externos do Minecraft falhou por DNS. Os testes locais usam jogadores simulados, com aviso de remoção futura dessa API. A recuperação de diário corrompido foi provocada pelo teste. [Log do servidor](evidencias/0.6.1/servidor.txt)

Ainda faltam o cliente gráfico, o modo integrado, dois jogadores autenticados, reabertura de mundo completo durante cada transição de trabalho e testes com outros mods de proteção. A validação desta versão cobre o caminho de servidor. A [matriz](MATRIZ_ULTIMATE.md) registra os sistemas de conteúdo que continuam pendentes.
