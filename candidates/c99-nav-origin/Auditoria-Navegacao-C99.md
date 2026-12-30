# Auditoria estática C99 — pedidos de navegação

**Escopo e decisão:** análise independente dos métodos chamados por VillageMind e das condições nativas de reutilização. Não comprova ganho de desempenho, não altera produção e não autoriza suprimir pedidos. A C99 original permanece recomendada. Priorizar a instrumentação específica do custo do buscador nativo.

## Identidade e método

- VillageMind C99 completo 0.14.99-regente-redesign.1, 24.989.641 bytes; SHA-256 `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`. Recuperado pela concatenação das quatro partes fixadas no DevKit oficial e verificado.
- Minecraft 26.4.1 server empacotado SHA-256 `ca9ff6a1b27e603d4abb3660eb00884019675471f8cfe99a4f4659d2c79ffa96`; JAR servidor interno SHA-256 `806f583879ef42ce53b9f2bc27d4af5334168e1d1a6ce39112cfa5c9421aca5f`.
- Leitura de constant pools e instruções JVM por scripts próprios, sem executar jogos paralelamente ao perfilador. As instruções relevantes de PathNavigation foram iguais no servidor e no cliente. Os números a seguir são offsets de instruções no corpo dos métodos compilados, não números de linha nem multiplicidade de chamadas em execução. Não redistribuir classes vanilla nem despejo descompilado.
- Inventário restrito a referências diretas com proprietário PathNavigation (não inclui chamadas indiretas via Brain, subclassificação, Reflection, outros serviços, ou meta de profiler). Os redirects já presentes devem ser considerados ao medir as origens em runtime.

## Native PathNavigation — pedido != busca cara

1. `createPath(Entity,int)` lê blockPosition do alvo (offset 2) e chama a sobrecarga com conjunto unitário (5–12). Delegação subsequente até `createPath(Set,int,boolean,int,float)`.
2. Nesse método, offset 32 verifica `canUpdatePath()`; 41–75 devolve a rota existente se não nula, não concluída e seu targetPos estiver no conjunto. O `PathFinder.findPath` só ocorre a partir de offset 181 se a reutilização não acontecer. Portanto uma alta contagem de pedidos iguais não significa alta contagem de buscas: a regra nativa já otimiza esse caso.
3. `moveTo(Entity,int,double)` cria rota, checa nulidade e delega a `moveTo(Path,double)`. Esse último compara `Path.sameAs` em 16; instala rota diferente em 36; checa isDone em 40; executa trimPath em 49; checa comprimento; atualiza speedModifier em 66. ResetStuckCheck (75) apenas se mudou a rota. Suprimir a invocação indiscriminadamente pode omitir trimPath, atualização de velocidade, mudança de rota/timeout e verificação de validade. Rotas iguais e mesmo alvo não garantem que seja seguro retornar sucesso sem o método nativo.
4. `tick()` considera recomputação adiada (offsets 11–18), estado de conclusão e atualização da rota; não cachear o estado de terreno globalmente.

## Decisão por família

- **Catálogo / FollowBoundOwner.tick:** validade do proprietário, servidor; cooldown nextPath (63–72), orçamento global takePathBudget (73–105; fallback com dispersão baseada no UUID), atualização de prazo (106–113). createPath(Entity,1) em 127, canReach em 139, no máximo 64 nós em 147–152, senão stop. Cada nó é verificado carregado (191), região carregada com margem 2 (203), fronteira (215), com stop se falhar. moveTo(Path,D) em 250. Não fazer early-return só porque path está ativo: destruiria a revalidação de terreno/carregamento/fronteira ou a contabilidade de orçamento.
- **CatalogFollowLearningMixin:** vm$plan redireciona a criação e registra vm$outcome(false) se nulo/inalcançável (offset 23); vm$accept registra o resultado verdadeiro da chamada moveTo em 11. Não inventar resultado positivo ou remover as observações de aprendizagem ao contornar esse pipeline. Não assumir que os dois donos (Goal e Mixin) são duas buscas independentes.
- **Slimes passivos:** CompanionSlime, ExpandedSlime, RpgSlime Follow.tick verificam nearbyOwner, param quando nulo e decrementam delay; reiniciam a 10 por execução do goal e chamam moveTo(Entity,D) em 46, 64, 63 respectivamente. Atenção: 10 goal ticks, não afirmar 10 server ticks sem medir o scheduler. Expanded espécie 14 e RPG espécie 5 selecionam velocidade específica. Esse é o candidato mais simples para diagnóstico de redundância porque não tem múltiplos conjuntos/escolha de rota; entretanto o método nativo já reutiliza o caminho. Só considerar uma alteração local após comprovar frequência relevante de buscas de fato e compatibilidade de janela de revalidação; não mexer se o perfil mostrar somente pedidos reutilizados.
- **SlimeDefense.pursue:** early-return se tickFlank executa; janela nextPath de 12 (29–43); condição ownerBlocks e desvio antes do ataque (46–90), moveTo em 102. Preservar prevenção de bloqueio pelo dono e flanqueamento.
- **Route.vantage:** pontos candidatos filtrados espacialmente, stalled e preferência de proximidade. Três chamadas createPath(Set,0) em 310/353/378 têm conjuntos distintos (completo sem stalled, preferido sem stalled, completo fallback); não são três chamadas idênticas. Preservar replanejamento, invalidação e correções recentes de build, incluindo aliases parciais. Route.rendezvous também filtra reachability.
- **Golems de utilidade:** customServerAiStep / steer têm planejamento, busca de posição direta segura, bloqueio e detour, caminhos de fallback; não generalizar otimização. Exemplo StoneGolem.steer: directTarget e directSample, controle de progresso, bloqueio com cooldown e nextPlan antes de criar rota.
- **Fauna, zumbi, cargo e música:** invocam a navegação no start das Goals, não há evidência estática de repetição per tick nesses pontos. Prioridade mais baixa até perfil.
- **NativeCutHandoffMixin:** vm$compareOldPath redireciona createPath; caminho parcial/autorização/stale alias exige preservar os testes da correção C98.

## Inventário de 26 classes, offsets

| Classe (prefixo br.villagemind) | Método | createPath / moveTo |
|---|---|---|
| ClayGolem | customServerAiStep | 422 / 447 |
| CompanionSlime$Follow | tick | — / 46 |
| ExpandedSlime$Follow | tick | — / 64 |
| Route | rendezvous; vantage | 174; 310,353,378 / — |
| RpgSlime$Follow | tick | — / 63 |
| SolarBoar | tick | — / 418 |
| SteelGolem | steer | 649 / 676 |
| StoneGolem | steer | 609 / 636 |
| TerracottaGolem | customServerAiStep | 403 / 428 |
| WoodGolem | customServerAiStep | 513 / 538 |
| combat.SlimeDefense | pursue | — / 102 |
| BeaconGolem | tick | — / 528 |
| dwarf.DwarfEntity | followParent | — / 163 |
| catalog.CatalogGolem$FollowBoundOwner | tick | 127 / 250 |
| SolarOrc | tick | — / 689 |
| vce.catalog.mixin.CatalogFollowLearningMixin | vm$plan; vm$accept | 3 / 3 |
| vce.fauna.SheepPredatorGoal | start | 260 / 292 |
| vce.fauna.CowHerdGoal | start | 280 / 310 |
| vce.hostile.ZombieShadeGoal | start | 278 / 308 |
| vce.fauna.PigForageGoal | start | 235 / 267 |
| CatalogCargo$CargoGoal | start | 449 / 479 |
| handoffguard.mixin.NativeCutHandoffMixin | vm$compareOldPath | 15 / — |
| vce.fauna.ChickenNestGoal | start | 380 / 412 |
| vce.fauna.RabbitCoverGoal | start | 434 / 474 |
| vce.fauna.PolarCubCareGoal | start | 377 / 415 |
| solar.music.SolarMusicApproach | start | 442 / 473 |

## Gate para continuar

1. Contar separadamente createPath, reused return (identidade da rota original presente e retornada), PathFinder.findPath efetivo, null/partial/new, moveTo e origem root. Não acumular sobrecargas delegadas como trabalho distinto. Amostrar callsite com orçamento e indicar custo/limitação do diagnóstico.
2. Comparar grupo de espécies e mod vs vanilla, papéis, repetição por alvo, caminho válido, novo caminho, bloqueio e recuperação. Não inferir origem de CPU somente por contagem.
3. Caso haja candidato positivo, limitar à família/callsite, preservar alteração de alvo inclusive dimensão, proprietário revogado/morto/fora de distância, velocidade por espécie, colisão, replanejamento, terrain/chunk/border, comportamento quando path.isDone, canUpdatePath, stuck timer, atrasos e invalidações. Não reduzir frequência geral da IA.
4. QA primeiro: comparação fixa de proprietário estacionário e móvel, chegada, desvio, porta aberta/fechada, obstáculo alterado, bloqueio, recuperação, dano/combate, permissão e unload/reload. Se tocar Catálogo, também orçamento por tick, nós carregados/limite 64, fronteira e contagem VCE de resultado. Se tocar Route, regressões de alias e permissão.
5. Se o custo for principalmente chamadas reutilizadas pequenas, não promover mudança. Só afirmar melhoria mediante ABBA nativa em fixture idêntico, contagem real de entidades, same seed/configurações e gate de qualidade. Sem intervenção em C101 nem gastos.

**Resultado estático:** oportunidade a investigar nos três Follow de slime, não correção demonstrada. Os caminhos críticos existentes têm condições que não permitem uma deduplicação genérica.
