# VillageMind C103 — verificação e perfil N250

A auditoria independente recuperou e recompilou o JAR C103 byte a byte; 66 de 66 testes nativos aprovados e testes de curvas/pose/comportamento reproduzidos. Consulte Auditoria-C103.md e c103-regression/. Não houve modificação da produção C103 ou C104.

## Perfil de CPU e memória

A C103 exata foi executada em dois ambientes novos com o mesmo fixture N250 original: 75 aldeões, 25 ovelhas, 25 vacas, 25 zumbis, 50 slimes, 50 golens de catálogo, 10 donos sintéticos, 15 adereços excluídos. Não há Regente ou jukeboxes neste fixture. Minecraft Java 26.4.1, Fabric Loader 0.20.1, Java 25.0.5.1, heap 1.200 MiB, G1, 2 CPUs lógicas JVM, G1MaxNewSizePercent=25 em ambas. Uma execução sem JFR e outra com JFR, sem instrumentação de produção. O único mixin do QA fixa o local da arena; relatórios observam 600 ticks contíguos após 300 ticks de aquecimento. Cada processo executou o mesmo teste de carga e controle vanilla, ambos EXIT 0. Nenhum mob estrangeiro.

| Medida | Sem JFR | Com JFR |
|---|---:|---:|
| Atores ativos | 250 | 250 |
| Atores deslocados > 0,25 bloco | 225 | 224 |
| Média MSPT | 31,832 | 31,438 |
| P95 MSPT | 68,556 | 67,130 |
| P99 MSPT | 93,367 | 100,511 |
| Pico amostrado de heap | 631,5 MiB | 632,5 MiB |
| Gate de capacidade N500 | Reprovado | Reprovado |

Sem ABBA/ambiente dedicado; não inferir ganho, FPS, desempenho do PC do Nick ou regressão contra C99. Não avançar para N500/N1000 com esses resultados. Diagnóstico de custo, não benchmark de patch. JFR medido em aproximadamente 19,019 s, 1.484 amostras de execução da thread servidor (não porcentagem exata do tempo) e 2.652 amostras de alocação, 1.457.444.384 bytes ponderados estimados (acumulados, não memória retida). Após GC, 344,5–350,5 MiB aproximadamente.

### Custo observado (amostras inclusivas, podem se sobrepor)
- Brain.tick: 595/1.484 (40,09%); startEachNonRunningBehavior: 418 (28,17%).
- AcquirePoi: 239 (16,11%); 160 dessas amostras têm topo Long2ObjectOpenHashMap.get, chamadas de SectionStorage.getOrLoad/get e PoiManager.getInChunk. Isso concentra um alvo de investigação, não prova redundância nem justifica atrasar aquisição de estações.
- Entity.move: 233 (15,70%); categoria de colisão 133 (8,96%).
- PathFinder 45 (3,03%), navegação 76 (5,12%); sem frame visível VillageMind 1.146 (77,22%). Não atribuir o custo inteiro da entidade ao mod. 120 dos 121 samples associados a CatalogGolem.tick delegam a Mob.tick; 91 dos 93 de RpgSlime/ExpandedSlime a AbstractCubeMob.tick.
- Alocações estimadas: Vec3 6,80%, PathType[] 6,38%, AABB 5,95%, iterador LinkedHashMap 5,71%, OffsetDoubleList 5,56%. A tentativa anterior de cache PathType já foi vetada em ABBA; não repetir sob justificativa só de alocação.

Próximo experimento sugerido: diagnosticar (sem alterar o resultado) as consultas de POI por AcquirePoi em carga N250, separar consultas por estação/lar/meeting point, custo de SectionStorage, misses, reuso e alterações de disponibilidade. A origem é vanilla, não há patch pronto. Qualquer alternativa deve preservar ocupação, desempate, caminho de NPC, unload/reload, outros mods e orçamento; provar equivalência e medir ABBA pareado antes de promoção. Nunca reduzir a percepção, a qualidade da IA ou a frequência de decisão indiscriminadamente.

## Reprodução
1. Baixar e preparar o Astra DevKit a1e833f7006fd1cfa78c652eebecaea28490515c em VillageMind-Dev. Recuperar C102 e C103 pelos montadores oficiais da candidata; preservar hashes. Usar pacote fontes C103 8ee36406c184a03f6253fe90d96a271a73678b84. Comandos originais em seu README. Recompilar C103 e comparar byte a byte antes de executar regression.sh, dance-qa/check.sh, intro.sh, c101/check.sh, c102/reactions.sh.
2. Extrair arquivos de performance na raiz do workspace e colocar stress-250-qa.jar e analyze-native.py em n250/ (script espera esse diretório). Colocar apenas JAR C103 em deliver103/. Executar bash run-profile.sh tuned n250-control, python3 n250/analyze-native.py n250-control, bash run-profile.sh profile n250-jfr, bash profile-report.sh n250-jfr. Use novas pastas em cada repetição.
3. Relatórios agregados JFR e logs/JSON/XML incluídos. Nenhum JFR bruto, áudio, vídeo, Minecraft runtime, JDK ou JAR de produção redistribuído neste pacote. C104-Cadência é frente externa separada. Não instalar QA em jogo normal.
