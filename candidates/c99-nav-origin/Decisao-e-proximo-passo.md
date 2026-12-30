# C99 — diagnóstico de rotas e decisão técnica

**Decisão:** manter o JAR C99 intacto. Não suprimir pedidos repetidos nem reduzir frequências de IA. A hipótese de recomputações de rota para o mesmo destino ativo não se confirmou neste cenário.

Dois ensaios diagnósticos de 600 ticks cada, 250 criaturas ativas. Quatro testes nativos aprovados, incluindo controles repetidos. Em 5.540 pedidos terminais createPath, 2.567 chegaram ao buscador PathFinder, 1.374 reutilizaram o objeto de caminho existente e 1.599 retornaram nulo; 2.444 pedidos tinham o mesmo destino ativo e nenhum iniciou busca. O V2 mede o campo targetPos tal como o Minecraft; não houve divergências com Path.getTarget. Dados de fontes e instrumentação QA no ZIP. As categorias de stack são amostras e não censos; o tempo do servidor instrumentado não prova ganho de desempenho.

A auditoria independente de 26 classes com chamadas diretas identificou restrições que seriam perdidas por uma deduplicação genérica: revisão de chunks/fronteira, permissão, orçamento de rotas, aprendizado VCE e regras nativas de movimento. A versão original já tem reutilização de caminho eficiente para o caso observado.

## Próxima hipótese verificável (não implementada)

A medida N500 anterior mostra trabalho em Brain.startEachNonRunningBehavior, AcquirePoi, colisões e chunks. Em CatalogGolem$FollowBoundOwner.tick, cada nó de um caminho alcançável e limitado a 64 nós passa pela verificação de carregamento, loadedBetween com raio 2 e world border. CatalogGolem.loadedBetween calcula limites dos chunks e chama ServerChunkCache.getChunkNow; o mesmo chunk pode aparecer várias vezes dentro da validação de uma rota. Antes de alterar, instrumentar o número de verificações de chunk por caminho, distintos por (mundo, X, Z), resultados e proporção de custo inclusive. Não considerar caixas geométricas sobrepostas como prova de redundância real; obter contagens no servidor.

Se o custo se mostrar material, estudar uma deduplicação **somente dentro da mesma validação síncrona**, nunca por entidade/mundo entre ticks. Não eliminar a checagem de borda por nó, preservar o primeiro resultado negativo, a possibilidade de alteração de chunk/efeitos de chamada nativa e o código de orçamento/learning. Testar fronteiras positivas/negativas, dimensões, portas/obstáculos, descarregamento e revogação, chegada e recuperação de caminho parcial. Antes da alteração confirmar semântica getChunkNow; se o estado pode mudar no meio, vetar. Executar ABBA com fixture idêntico, sem perfilador de diagnóstico, comparar p95/p99 e heap, exigir repetição de ganho. Se não for material, deixar intacto e voltar à investigação de decisões/POI e colisões.

Não tocar no Regente Solar externo em desenvolvimento. Não é uma nova versão jogável; os JARs inclusos são exclusivamente QA.
