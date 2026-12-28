# Diagnóstico nativo de população — C81.3 e C82.2
Um processo de GameTest por versão, executados sequencialmente sem outras suítes concorrentes; Java 25, 2 CPUs efetivas configuradas, limite heap 1.2GB. Mesmo JAR de fixture SHA 0611720fb75e52aa261ae332623d0facf5f6205c38b0622aab5a0f1be2e090f5. Arena com 10, 50 e 100 moradores ativos, um jogador mock real não espectador e um husk real com IA desativada (estímulo controlado). IDs determinísticos, posições relativas e regras iguais. A localização do GameTest foi diferente entre processos; não é teste fixado por seed nem benchmark completo de servidor em produção. Cada fase: 80 ticks de aquecimento, 70 amostras do tempo nativo de trabalho do tick (ring de MinecraftServer), sem custo de espera para 20 TPS. Todos os moradores vivos e entity-ticking em todas as tranches.

| População ativa | C81 média ms/tick | C81 p95 | C82 média ms/tick | C82 p95 | C82 moradores com memória nessa observação |
|---:|---:|---:|---:|---:|---:|
| 10 | 3.0464 | 6.3415 | 3.8061 | 8.2839 | 1 |
| 50 | 7.8760 | 13.1719 | 7.5189 | 20.1758 | 16 |
| 100 | 9.8959 | 17.4585 | 9.2018 | 13.6721 | 24 |

C82 máximos nativos observados 16.8664 / 28.1646 / 26.8167 ms/tick. C81 máximos 8.8116 / 48.8149 / 77.6581. As duas execuções EXIT0 (1 teste de população + controle cada; separados das 67 execuções funcionais). O cenário evidencia que VCE foi exercido, não apenas mobs ociosos. Os valores são diagnóstico exploratório de uma execução por versão (não prova de ganho, não garantia de 20 TPS em qualquer mundo, não teste de 250–1.000 entidades). A existência de evidências para uma parte dos moradores não indica que todos viram o mesmo inimigo. Em futuros ciclos: seeds fixadas, múltiplas repetições, quantis, uso de memória/CPU e escalabilidade progressiva, com maior carga de tarefas e espécies.

Histórico: primeira fixture provocou erro em GameTestInfo porque adicionava callbacks dentro do próprio callback; não era crash da build C81. Corrigido registro antecipado. Segunda fixture sem jogador executou, mas não exercitava Awareness; mantida somente como histórico idle, não usada na comparação.
