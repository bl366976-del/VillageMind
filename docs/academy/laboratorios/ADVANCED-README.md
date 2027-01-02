# Laboratórios quantitativos avançados

Rodar `node algorithms-lab.js` e `node art-math-lab.js`. Execução independente pelo coordenador em V8 após os estudos dos agentes; todos os seis grupos de assertions passaram (4 de algoritmo, 2 de arte).

**Algoritmos:** A* com heurística incorreta retorna custo 9 versus 2 de Dijkstra e 2 da heurística válida. 200 grids determinísticos 12×12 seed 12345, 169 alcançáveis e 31 inalcançáveis, 200/200 mesmos custos (não benchmark, fila JS ordenada só para prova). Round-robin de 100 agentes / 100 ticks / 8 slots: cursor reset só atende 8; persistente atende todos, 8 visitas por ator no cenário fechado. Reserva lógica: checar antes e não revalidar concede duas vezes e release obsoleto cancela dono novo; claim no commit + token preserva dono B. Simula interleaving de callbacks no single-thread, não data race real ou world state Minecraft.
**Arte:** contraste matemático de 3 pares sRGB e atlas 16² com 4 regiões, padding 1, dentro e 0 overlaps (50% pintado, 92,1875% com padding). Não é prova de acessibilidade/render ou ausência de bleeding em mip.
**Limites:** nenhuma implementação, performance real, rig de produção ou cena no jogo foi alterada. O agente deve repetir controles com os assets/JAR reais e casos nativos descritos em 05, 07 e capítulos avançados. Preserve logs, hash e controle RED, não declare bug corrigido só por laboratório.
