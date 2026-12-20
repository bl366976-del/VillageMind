# Desempenho · VillageMind 0.5.0

## População em arena

Servidor de GameTest acelerado em Linux, JDK 25, três processadores visíveis à JVM, heap inicial de 768 MiB e máximo de 1.300 MiB, JFR em perfil. Cada execução aumenta a mesma população. Um jogador simulado permanece na arena e os chunks de ensaio são mantidos pelo teste. A referência carrega Fabric, API e módulo de medição. A segunda JVM acrescenta o JAR VillageMind. São 150 ticks de aquecimento e 1.000 medições por tamanho, sem encomendas ativas. As durações vêm de getTickTimesNanos. Cada população atingiu o mínimo de 990 atualizações por indivíduo em média.

| Aldeões | Média base (ms) | Média mod (ms) | p95 base | p95 mod | p99 mod | Máximo mod | Heap mod (MiB) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 10 | 1,3004 | 1,1885 | 2,0031 | 2,2254 | 3,3689 | 40,6490 | 732,0 |
| 50 | 2,8265 | 2,2056 | 5,7529 | 4,0970 | 6,5382 | 23,7699 | 759,8 |
| 100 | 4,2030 | 3,4053 | 6,9349 | 4,6003 | 7,6549 | 64,7880 | 607,4 |
| 200 | 8,2421 | 10,2432 | 11,7938 | 13,6501 | 19,8623 | 33,9435 | 786,6 |

A média com 200 aldeões subiu cerca de 2 ms. Com 100 houve um pico de 64,788 ms. Uma rodada por condição é insuficiente para atribuir as diferenças de tempo ao mod com precisão. O heap é uma amostra de uso da JVM ao final de cada patamar. Entre os métodos amostrados pelo JFR na execução com o mod estão consultas de mapas, Brain.getRunningBehaviors e a seleção de comportamentos do jogo.

## Logística concorrente

Dez entregadores, um estoque inicial de 640 toras, um destinatário simulado e pedidos de 64. O ensaio devolve ao estoque somente o material recebido e confere o saldo a cada cinco ticks. A cada amostra, o teste lê do histórico do servidor a duração do tick anterior, inclusive no início da rodada. Pedidos em andamento ficam abertos ao atingir o limite.

| Ticks | Abertos no total | Concluídos | Interrompidos | Ativos no fim | Saldo | Média (ms) | p95 | p99 | Pico | Acima de 50 ms |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 6000 | 2743 | 2736 | 0 | 7 | 640 | 2,2779 | 4,0464 | 8,7323 | 631,1873 | 3 |
| 72000 | 18807 | 18799 | 1 | 7 | 640 | 1,2003 | 2,4144 | 4,3390 | 638,6500 | 8 |

Entre as amostras 24.500 e 24.750, um pedido saiu da fila sem registrar sucesso. A causa individual não foi gravada pelo ensaio. O total de itens permaneceu em 640. O relatório do JFR cobre 112 segundos de relógio, incluindo a inicialização.

Um tick de 50 ms corresponde ao orçamento para 20 TPS. As medições aceleradas permitem identificar picos. A taxa sustentada em jogo normal, o FPS, o custo no Ryzen 7 5700G e o comportamento durante horas reais permanecem em aberto. O ensaio de 72 mil ticks equivale a uma hora de simulação a 20 TPS. A série do heap inclui lixo coletável e não exclui vazamentos.

Os arquivos CSV, relatórios XML e resumos JFR ficam em docs/evidencias/0.5.0. Use o procedimento de compilação e acrescente `--soak` para repetir a carga longa.
