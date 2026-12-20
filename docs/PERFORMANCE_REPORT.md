# Desempenho · VillageMind 0.6.0

## População em arena

Servidor de GameTest acelerado em Linux, JDK 25, três processadores visíveis à JVM, heap inicial de 768 MiB e máximo de 1.300 MiB, JFR em perfil. Cada execução aumenta a mesma população. Um jogador simulado permanece na arena e os chunks de ensaio são mantidos pelo teste. A referência carrega Fabric, API e módulo de medição. A segunda JVM acrescenta o JAR VillageMind. São 150 ticks de aquecimento e 1.000 medições por tamanho, sem encomendas ativas. As durações vêm de getTickTimesNanos. Cada população atingiu o mínimo de 990 atualizações por indivíduo em média.

| Aldeões | Média base (ms) | Média mod (ms) | p95 base | p95 mod | p99 mod | Máximo mod | Heap mod (MiB) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 10 | 1,5843 | 1,2061 | 2,6752 | 2,0863 | 3,0182 | 33,8914 | 578,5 |
| 50 | 4,0761 | 3,5340 | 6,8349 | 5,5371 | 7,1857 | 32,3676 | 415,3 |
| 100 | 6,4052 | 5,3251 | 9,6948 | 9,0951 | 13,1886 | 107,1931 | 585,5 |
| 200 | 9,6019 | 12,4293 | 13,7803 | 18,2686 | 32,1465 | 97,3623 | 400,3 |

Na arena com 200 aldeões, a média passou de 9,60 ms para 12,43 ms por tick. O percentil 95 com VillageMind foi 18,27 ms, com um máximo de 97,36 ms. A maior duração entre as populações com o mod foi 107,19 ms na etapa de 100 aldeões. Os resultados menores em alguns patamares podem refletir variação entre as execuções.

O heap indica uso da JVM ao final de cada patamar e inclui objetos disponíveis para coleta. Uma rodada por condição limita a comparação entre processos. A referência usa o mesmo ambiente Fabric sem VillageMind. Um servidor vanilla puro exigiria outro mecanismo de medição.

## Logística concorrente

Dez entregadores, um estoque inicial de 640 toras, um destinatário simulado e pedidos de 64. O ensaio devolve ao estoque somente o material recebido e confere o saldo a cada cinco ticks. A duração usa o histórico do tick anterior no servidor e inclui os primeiros ticks do teste. Pedidos em andamento ficam abertos ao atingir o limite.

| Ticks | Abertos no total | Concluídos | Interrompidos | Ativos no fim | Saldo | Média (ms) | p95 | p99 | Pico | Acima de 50 ms |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 6000 | 2748 | 2741 | 0 | 7 | 640 | 2,2418 | 3,8773 | 7,2199 | 688,4019 | 3 |
| 72000 | 18788 | 18779 | 0 | 9 | 640 | 1,3320 | 2,7633 | 4,3946 | 679,7824 | 6 |

A execução de 72.000 ticks registrou 18.779 entregas completas de 64, com 1.201.856 unidades devolvidas ao estoque pelo ensaio, nenhuma interrupção e nove pedidos em andamento. As três primeiras amostras ultrapassaram 50 ms. As outras três acima do orçamento apareceram nas amostras 2.044, 23.401 e 52.388. A maior duração observada após as três primeiras foi 67,30 ms. A fila de trabalho registrou um máximo de 13,96 ms em uma etapa de processamento no ensaio longo.

Os arquivos reasons.csv e soak-reasons.csv registram os encerramentos sem sucesso. Um arquivo só com cabeçalho significa zero interrupções registradas.

Um tick de 50 ms corresponde ao orçamento para 20 TPS. As medições aceleradas permitem identificar picos. A taxa sustentada em jogo normal, o FPS, o custo no Ryzen 7 5700G e o comportamento durante horas reais permanecem em aberto. O ensaio de 72 mil ticks equivale a uma hora de simulação a 20 TPS. A série do heap inclui lixo coletável e não exclui vazamentos.

Os arquivos CSV, relatórios XML e resumos JFR ficam em docs/evidencias/0.6.0. Use o procedimento de compilação e acrescente `--soak` para repetir a carga longa.
