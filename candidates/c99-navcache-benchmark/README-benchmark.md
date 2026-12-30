# VillageMind C99 — avaliação experimental de cache de navegação

**Decisão: manter a C99 original. NÃO instalar o módulo experimental por padrão.**
O ajuste de alocação foi comprovado, mas não trouxe ganho global consistente, e uma repetição não atingiu a meta temporal definida. O experimento fica arquivado, reversível, sem merge ou promoção de versão.

## Base e desenho

- Minecraft Java 26.4.1, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, JDK 25.0.5.1+2.
- JAR C99 intacto: `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`.
- B adiciona APENAS `navcache.jar`, SHA-256 `4ebe151d31a7fa22f289c3484aa867c0784f83ed2441b51cef97d388d4019ae5`; A não adiciona.
- O módulo, fonte e QA original estão no [checkpoint de equivalência](https://github.com/bl366976-del/VillageMind/tree/3b9b6ce7016880e4284f52b02133417af74a5c9d/candidates/c99-navcache-equivalence). Retirar somente esse JAR reverte o experimento. Não instalar em outra versão.
- Sequência ABBA em processos independentes, mesmo fixture C99 N250, mesmo seed85170023, G1, Xms/Xmx1200MiB, 2 processadores JVM, mesma opção G1MaxNewSizePercent=25, JFR profile em todos. Cada execução: 300 ticks de aquecimento e 600 ticks contíguos; 250 criaturas nativas ativas, sem mobs estranhos; 10 proprietários sintéticos e 15 adereços não contados como criaturas.
- Perfil de alocação exclusivamente do Server thread no intervalo medido. Peso de amostra JFR é estimativa de alocação acumulada, não RAM retida.
- Não se mediu diretamente FPS, RAM total do computador, nem compatibilidade com terceiros que redirecionem a mesma instrução. Não há edição de assets ou gravação de vídeo nesta etapa de servidor.

## Resultado

| Execução | Média ms/tick | p95 ms/tick | p99 ms/tick | Heap pico amostrado MiB | Mobs moveram | >50ms / >100ms | Gate |
|---|---:|---:|---:|---:|---:|---:|---|
| A1 | 18.113 | 29.919 | 42.887 | 634.5 | 229 | 3 / 1 | PASS |
| B1 | 21.132 | 33.869 | 46.178 | 637.0 | 217 | 4 / 1 | PASS |
| B2 | 18.624 | 40.064 | 60.306 | 620.5 | 218 | 14 / 2 | FAIL |
| A2 | 12.485 | 23.598 | 39.825 | 629.0 | 225 | 4 / 0 | PASS |

Quatro processos EXIT0, oito testes nativos passam; o gate temporal é uma métrica separada. 2.400 ticks amostrados. O módulo não atingiu gate em B2 (p95 >40ms e dois ticks >100ms), por isso N500 não foi executado nesta variante. Média aritmética dos p95 de A 26,758ms versus B 36,966ms; pico de heap médio 631,75 versus 628,75 MiB. A velocidade não melhorou nesta amostra; não há economia material de heap demonstrada. Os processos têm variação de host/JIT/atividade, por isso não estabelecemos causalidade definitiva da lentidão, mas o gate é conservador e impede promoção.

### Alocação alvo, medida e verificada
| Execução | amostras JFR (PathType.values chamado pelo método alvo) | Peso estimado acumulado (bytes) |
|---|---:|---:|
| A1 | 149 | 78.547.240 |
| B1 | 0 | 0 |
| B2 | 0 | 0 |
| A2 | 126 | 121.972.544 |

A verificação do bytecode carregado confirma uma única leitura do cache privado no local original do laço e que PathType.values só é chamado na inicialização; as cópias defensivas públicas permanecem. A ausência de amostras B é corroborada pela inspeção, não apenas por uma amostra estatística. Em A, peso médio estimado 100.259.892 bytes por janela de 600 ticks. Não equivale a economizar 100 MB de RAM. O digest de 38.268 estados de 1.510 blocos e a rota real de teste são idênticos a RED-v3; 4/4 testes nativos GREEN. Nenhum cache de terreno, mudanças de comportamento ou reduções de frequência foram introduzidos.

## Reproduzir

Recupere a C99 e dependências com o [DevKit fixado](https://github.com/bl366976-del/VillageMind/tree/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit). O ZIP deste relatório contém o fixture exato, seus fontes e scripts originais, scripts comparativos e evidências agregadas. Para reprodução, prepare o layout `nav-implementation/dev` e `nav-implementation/navcache.jar` ao lado do diretório que contém `run-sequence.sh`. Copie/extrai o fixture original N250 na subpasta `n250`, compile `NavigationAllocation.java` com JDK do DevKit, rode `bash run-sequence.sh`. Não coloque os JARs de QA em um mundo pessoal. Os arquivos JFR brutos não são redistribuídos (podem conter metadados de ambiente); análise reproduzível inclusa.

Próxima investigação: medir chamadas de navegação por entidade e decisões redundantes, começando pelos pontos do perfil N500 (Brain.startEachNonRunningBehavior, colisões, AcquirePoi). Não desativar comportamento, reduzir decisões nem usar cache global de estados sem prova de equivalência e ganho repetido.

## Regressão adicional
Nove testes nativos no mesmo C99 + módulo (EXIT0), incluindo cinco casos de substituição correta de destino parcial de construção, revogação/permissão/propriedade/urgência, três resgates de vento com custos e reserva, e controle vanilla. Resultado integral em `runs/regression/report.xml`. Somando esta suíte com equivalência e quatro cargas: 21 execuções de testes aprovadas (incluindo controles repetidos), não 21 funcionalidades novas. REDs do desenvolvimento preservados no checkpoint de equivalência.

Os caminhos locais dos arquivos de benchmark nos registros de argumentos/hashes foram substituídos por `[bench-dir]`; hashes e dados numéricos permanecem inalterados.
