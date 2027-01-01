# C105 — benchmark ABBA do índice experimental POI

**Decisão: VETO. Não instalar o índice.** A versão integral C105 Aurora Solar + Contato 1 permanece intacta (`a9d17694d5a3c5b0e7d6a51702c7bac5374aa6abf7c29bbdab4771cbfe0cffce`). Esta entrega é evidência de controle de qualidade. Não foi reduzida a IA, alterado o Regente, removido código nem promovido o protótipo.

## Comparação nativa, 4 processos novos
Todos os quatro processos completaram 600 ticks contíguos, 250 participantes ativos, 2/2 GameTests aprovados, zero entidades inesperadas. Mesmo cenário, mesmo JAR de produção, mesma QA original, mesmos limites JVM (2 processadores lógicos, heap 1.200 MiB, G1 young até 25%), posições fixas; sem JFR e sem verificação em dupla no benchmark. Controle A sem o índice; candidato B inclui somente o JAR experimental V2. Ordem A1, B1, B2, A2. Não é teste do PC do jogador ou do FPS do cliente.

| Processo | Média (ms/tick) | p95 | p99 | Pico heap amostrado (MiB) | Moveram-se |
|---|---:|---:|---:|---:|---:|
| A1 | 21,892 | 29,123 | 40,385 | 622,0 | 224 |
| B1 | 22,189 | 43,721 | 69,056 | 642,5 | 225 |
| B2 | 18,387 | 33,344 | 56,491 | 630,5 | 223 |
| A2 | 20,714 | 36,932 | 52,510 | 625,0 | 219 |

Média dos dois resultados de cada condição: B reduz média em 4,77% e mediana em 11,54%, porém **piora p95 em 16,67%, p99 em 35,15% e aumenta pico de heap amostrado em 13 MiB** (623,5 → 636,5). A média dos ticks >50 ms passa de 4,5 a 12 por janela. B1 piora p95 em 50,13% em relação a A1; B2 melhora p95 em 9,71% em relação a A2, sem melhora de p99. Não satisfaz a barreira registrada antes dos testes em `gate.txt`. Há variabilidade natural entre processos; não é uma afirmação universal de regressão, mas não há evidência suficiente para integrar. A1, A2 e B2 satisfizeram o gate opcional histórico N500; B1 não. N500 não foi executado.

## Diagnóstico adicional JFR (separado do ABBA)
Dois processos adicionais, PA controle e PB candidato, com instrumentação JFR idêntica, modo de verificação desligado. Ambos 250 ativos/600 ticks, 2/2 testes, zero inesperados, saída 0. Não usar seus tempos no ABBA.

PA: 1.183 amostras de execução na thread do servidor, janela 14,258 s; 184 (15,55%) incluem AcquirePoi; 130 dessas (70,65%) no topo Long2ObjectOpenHashMap.get via SectionStorage. PB: 1.477 amostras, janela 19,341 s; 169 (11,44%) incluem AcquirePoi; 32 (18,93% das AcquirePoi) topo map.get, 15 topo ColumnIndex.get e 7 topo ColumnIndex.column. O índice mudou o perfil da rotina, mas não demonstrou benefício de ponta a ponta. Amostras inclusivas sobrepõem-se; não são porcentagens exatas de CPU, nem atribuição causal ao mod; duas janelas distintas, carga e jitter variáveis. A e B não possuem a mesma contagem de amostras. Nenhum dado bruto JFR distribuído por metadados da máquina.

Próxima hipótese independente: custo de movimento e colisão, não redução de comportamento. Em PA, 189 amostras incluem Entity.move; 121 Entity.collide, 88 BlockCollisions.computeNext (46,56% das de movimento), 36 findSupportingBlock, 24 getEntityCollisions. Em PB, 245 incluem movimento, 140 collide,109 computeNext (44,49%),56 supporting block,32 entity collisions. A aproximação por frame visível não identifica objeto/ator real; em PA, 94 sem frame do produto, 60 CatalogGolem.tick, 23 RpgSlime.tick, 9 ExpandedSlime.tick; os métodos podem apenas delegar ao tick nativo. Investigar iteradores e consultas de blocos em escopo de colisão, sem alterar AABB, física, pathfinding ou tick da IA. Não restaurar o índice experimental por causa da redução em uma função isolada.

## Reprodução e arquivos
O [pacote anterior do índice](https://raw.githubusercontent.com/bl366976-del/VillageMind/36c79a2705f4bebd75f60445315516830036d306/candidates/c105-poi-index-qa/VillageMind-C105-POI-Index-QA.zip) contém QA e fontes exatas. SHA-256 `1cbdd3fde8a176056ca12bef6643eec4066661e75b477fd8f90273215e52d61a`. Índice V2 `4db7c82253216bbd16766950a7fd179d6e0f39c07ec5317a4ee433bfa3fe07c1`; QA N250 `0fca081c82875b83eb5db33c8451cafd3a4e8a4fd06582806fdbb38eb3aa393e`. Preparar runtime pelo DevKit e C105 montador descritos no README anterior. Copiar scripts do benchmark para raiz do pacote anterior.
- `bash run.sh n250 A1`; `INDEX=1 VERIFY=false bash run.sh n250 B1`; B2 idem; `bash run.sh n250 A2`. Executar em processos novos sequenciais, nunca em paralelo.
- Para cada processo: `python3 analyze-native.py A1 > A1/analysis.json`. `python3 analyze-abba.py > abba.json`.
- JFR separado: `bash run-profile.sh n250 PA`; `INDEX=1 VERIFY=false bash run-profile.sh n250 PB`. Com Java 25: `java JfrCpuReport.java PA/profile.jfr START END` e `java FocusedReport.java PA/profile.jfr START END`, instantes do log.
- Inclui seis XML, quatro janelas ABBA e duas JFR, logs de QA filtrados, análises, scripts e hashes. Não contém JAR do jogo, runtime de terceiros, áudio ou vídeo.
