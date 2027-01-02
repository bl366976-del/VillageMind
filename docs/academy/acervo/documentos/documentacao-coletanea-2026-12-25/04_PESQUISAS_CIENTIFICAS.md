# 04 — Base de pesquisas científicas, técnicas e artísticas
**VillageMind | Projeto Titã | Consolidação C19, 25/12/2026 BRT**  
Responsabilidade: P&D, engenharia, arte, animação, áudio e auditoria independente. Corpus: relatórios reais de C18 e evidência de laboratório C19, sem substituir as fontes originais. As referências históricas foram recuperadas dos documentos listados abaixo; não se declara nova leitura integral de cada artigo nem verificação em tempo real de suas URLs. Onde a fonte não informa ano/autoria, não se inventa dado. Nenhum custo extra.

## 1. Objetivo, método e classificação
Aumentar imersão, autonomia e linguagem visual de aldeões/golens, mantendo o mundo físico, guardas de autorização, saldo material, previsibilidade e desempenho. Os resultados de estudos independentes pertencem àquela amostra/ambiente; não constituem testes do mod.
- **FE — fonte/evidência externa:** princípio de artigo, documentação, palestra, observação visual; aplicar sem copiar recursos/código.
- **CO — conferido no código/binário:** assinatura, estrutura, implementação existente ou relevante; não equivale a teste comportamental.
- **EL — experimento local:** resultado de execução, inspeção de arte, benchmark ou teste delimitado; registrar versão, fixture, limitações.
- **HP — hipótese/proposta:** parâmetro, desenho ou arquitetura conceitual não validada.
- **RV — rejeitado/veto:** resultado falhou gate, preservado como experiência.
A pesquisa antecede o desenvolvimento; o auditor recebe evidência antes de promover recursos. Não usar notas subjetivas para esconder falhas.

## 2. Tecnologia e base compatível
| Fonte | Data/autoria | Evidência e aplicação | Limites |
|---|---|---|---|
| [Minecraft Java 26.4.1](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4-1), [Fabric para 26.4](https://www.fabricmc.net/2026/12/08/264.html), [Maven Fabric API](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.169.5%2B26.4.1/) | Mojang/Fabric, dezembro de 2026 no histórico | Target de C18: Java 26.4.1, JDK25, Loader 0.20.1, API 0.169.5+26.4.1, Gradle 9.8.0; artefatos pinados e assinaturas verificadas com javap. | Loom 1.19.7 declarado; compilação via server.gradle verificada historicamente, possível diferença do caminho Loom. Context7 nem sempre indexa versão exata. |
| [Fabric entidades](https://docs.fabricmc.net/develop/entities/first-entity), [testes automatizados](https://docs.fabricmc.net/develop/automatic-testing), [eventos](https://docs.fabricmc.net/develop/events/), [mappings](https://docs.fabricmc.net/develop/porting/mappings/) | Fabric, documentação geral | Registro e server authority; teste real cliente/servidor; nomes conferidos contra binário. | Verificação do runtime pinado obrigatória. |
| [Codecs](https://docs.fabricmc.net/develop/serialization/codecs), [attachments](https://docs.fabricmc.net/develop/serialization/data-attachments), [saved-data](https://docs.fabricmc.net/develop/serialization/saved-data), [networking](https://docs.fabricmc.net/develop/networking) | Fabric | Persistência aditiva, UUID/contexto/dimensão; validar payload no servidor. | Não implica transação ACID entre arquivos de mundo. |
| [UseBlockCallback 0.155.2+26.2](https://maven.fabricmc.net/docs/fabric-api-0.155.2%2B26.2/net/fabricmc/fabric/api/event/player/UseBlockCallback.html), [ServerLivingEntityEvents 0.169.2+26.4](https://maven.fabricmc.net/docs/fabric-api-0.169.2%2B26.4/net/fabricmc/fabric/api/entity/event/v1/ServerLivingEntityEvents.html) | Fabric | Pesquisa C18 argila: hook ocorre antes de checagem vanilla de espectador; ALLOW_DAMAGE cancela, AFTER_DAMAGE posterior; dano parcial não deve usar cancelamento+recursão/heal. | Versões próximas, não identidade comprovada; javap C18 confirma hurtServer, DamageSource, Player/Level/Entity APIs reais. |

## 3. IA cognitiva e simulações — repertório fundamentado
| Título/autor (ano registrado) e referência | FE: princípio | Custo/limite e aplicação HP ao VillageMind |
|---|---|---|
| Mark & Dill, *Improving AI Decision Modeling Through Utility Theory*, [GDC 2010](https://gdcvault.com/play/1012410/Improving-AI-Decision-Modeling-Through2d); Graham, [Utility Theory](https://www.gameaipro.com/GameAIPro/GameAIPro_Chapter09_An_Introduction_to_Utility_Theory.pdf) | Curvas e pesos de necessidades concorrentes; contexto. | O(K×F), limitar candidatos/fatores, histerese; não converter direitos/perigo em simples pesos. Evoluir Community.choose. |
| Orkin, [Agent Architecture Considerations for Real-Time Planning in Games (AIIDE 2005)](https://cs.uky.edu/~sgware/reading/papers/orkin2005agent.pdf); [Three States and a Plan, GDC 2006](https://gdcvault.com/play/1013459/Three-States-and-a-Plan) | Ações com efeitos/pré-condições e FSM enxuta; F.E.A.R. | Busca combinatória; GOAP somente para pequenos reparos, não universal a cada tick. |
| Kelly/Botea/Koenig, [Offline Planning with Hierarchical Task Networks in Video Games, AIIDE 2008](https://new.aaai.org/Library/AIIDE/2008/aiide08-010.php); Soemers/Winands, [HTN plan reuse in a real-time video game, IEEE CIG 2016](https://dke.maastrichtuniversity.nl/m.winands/documents/CIG2016_HTN.pdf); Nau et al., [SHOP2](https://arxiv.org/abs/1106.4869); [SquadSmart: Hierarchical Planning and Coordinated Plan Execution for Squads of Characters](https://cdn.aaai.org/ojs/18775/18775-52-22468-1-10-20210929.pdf) | Tarefas hierárquicas, templates offline, reutilização e coordenação. | Métodos e ramificação bounded; revalidar etapas. Não transferir números de estudos. Produção, logística, projetos/crew. |
| Colledanchise/Ögren, [Behavior Trees](https://arxiv.org/abs/1709.00084), [planejamento e ação reativa](https://arxiv.org/abs/1611.00230); Dragert/Kienzle/Verbrugge, [Statechart-Based Game AI in Practice, AIIDE 2012](https://cdn.aaai.org/ojs/12515/12515-52-16037-1-2-20201228.pdf) | Modularizar execução reativa, condições, eventos e recuperação. | Custo por nós visitados, sem inventar ações. Aproveitar Job/Route/Brain; BT/HFSM leve. |
| Rao/Georgeff, [BDI, ICMAS 1995](https://cdn.aaai.org/ICMAS/1995/ICMAS95-042.pdf); [manutenção de intenções, IJCAI 1995](https://ijcai.org/proceedings/1995/92) | Separar crença, desejo e intenção; revisão de compromisso. | Estado pode crescer; persistir motivo/owner/prazo, abandonar/revalidar com regras simples. |
| Neufeld/Mostaghim/Brand, [abordagem híbrida](https://consensus.app/papers/neufeld-mostaghim-a-hybrid-approach-to-planning-and-execution-in/w:23714160-f2ad-4f8c-8403-4af384162640/), [tese de Neufeld 2020](https://opendata.uni-halle.de/bitstream/1981185920/35893/1/Neufeld_Xenija_Dissertation_2020.pdf), [Hong et al., JMIS 2023](https://www.jmis.org/archive/view_article?pid=jmis-10-4-321), [Kedalo et al., SSCI 2023](https://consensus.app/papers/kedalo-zykov-comparing-behaviour-tree-and-hierarchical-task/w:37166c7b-d747-4881-a432-723ff2924216/) | Macroplanejamento + execução local. Parte consultada por resumo. | Complexidade não garante inteligência percebida; não extrapolar escala. |
| Park et al., [Generative Agents, 2023](https://arxiv.org/abs/2304.03442) | Experiência, recência, relevância, reflexão e planos; estudo de 25 agentes. | LLM caro/não determinístico, sem prova de desempenho Minecraft; inspirar diário compactado, não rodar API obrigatória. |
| Wang et al., [Voyager, 2023](https://arxiv.org/abs/2305.16291), [repositório](https://github.com/MineDojo/Voyager), [MIT](https://github.com/MineDojo/Voyager/blob/main/LICENSE) | Currículo, repertório de habilidades, feedback do resultado real. | Aprender apenas ações tipadas/testadas; nenhum código arbitrário gerado por NPC. |
| Sutton/Barto, [Reinforcement Learning](https://mitpress.mit.edu/9780262039246/reinforcement-learning/); Ross/Gordon/Bagnell, [DAgger, 2011](https://proceedings.mlr.press/v15/ross11a.html) | Recompensa, imitação, mudança de distribuição. | Pesquisa offline opcional, segurança/determinismo e custo; nenhuma dependência operacional. |
| Richard Evans, [Modeling Individual Personalities in The Sims 3, GDC](https://www.gdcvault.com/play/1012450/Modeling-Individual-Personalities-in-The) | Escolhas e personalidades; depurar fatores. | Inspiração, não copiar implementação. Necessidades, contexto, motivações distinctas. |
| Smith, [Contract Net Protocol, 1980](https://reidgsmith.com/The_Contract_Net_Protocol_Dec-1980.pdf) | Proposta/atribuição/contrato multiagente. | Evitar broadcast N²; indexar pedidos, leases, prioridade e envelhecimento. |

**Direção proposta (HP):** percepção/fatos → seleção Utility → intenção BDI → decomposição HTN → execução BT/HFSM/nativa → revalidação/commit → memória/feedback. GOAP limitado. Sem IA paga obrigatória, sem simular produção de recurso em chunk descarregado. Crença/desejo/intenção é separação conceitual, não declara BDI formal implantado.

**CO histórico em 0.14.8:** Community.choose tem utilidade para visita/partilha/notícia/consolo, Journal possui Fact/Traits/Bond/parentesco, Route mede deslocamento e guarda até 4 bloqueios, Job/Crew/BuildSite operam estoques/rotas/obras com validação, WoodGolem tem colheita/replantio por ordem de espécie e dono. IronPlan 0.12 calcula pré-condições de material/estoque/pedreira; não é um GOAP universal. Journal 0.12 registrava 48 eventos até 64 vínculos e 255 consultas por evento; futuras cotas diferentes são hipóteses, conferir código atual antes de alterar.

**HP de custo:** candidatos até 16 e 8 fatores; possibilidade de histerese de 0,10/cooldown; memórias 8–16 obstáculos por dimensão, TTL 200–1200 ticks, 32 fatos recentes e 128 eventos compactados propostos. Emergência é guard hard, sem cooldown. P&D C2 propôs 5/20/80 ticks LOD, posterior estudo propôs 10/20/40–60 para deliberação e 1–5 ameaça; são alternativas, não valores implantados. Orçamento experimental 2 ms/tick, até 2 novos paths/tick, 64 expansões GOAP/tick, 256/intent. Perfil real antes de escolher. 200 agentes × 8 candidatos a cada 20 ticks = 1.600 avaliações/s (80/tick), a cada 5 ticks = 6.400/s (320/tick), cálculo teórico e não CPU medida.

## 4. Navegação, cooperação, construção e economia
| Fonte | Aplicação | Limite |
|---|---|---|
| Silver, *Cooperative Pathfinding*, [AIIDE 2005](https://ocs.aaai.org/Papers/AIIDE/2005/AIIDE05-020.pdf); Okumura et al., *Priority Inheritance with Backtracking for Iterative Multi-agent Path Finding*, [IJCAI 2019](https://www.ijcai.org/proceedings/2019/0076.pdf) | Reservas espaço-temporais, prioridade de cessão, coordenar dupla. | Garantias dependem da topologia do grafo; Minecraft terreno dinâmico, colisão e jogadores não cooperativos. |
| Koenig/Likhachev, [D* Lite, AAAI 2002](https://aaai.org/Papers/AAAI/2002/AAAI02-072.pdf), [Incremental A* for video games](https://www.cs.cmu.edu/~maxim/files/incsearchingames_aiide06.pdf); Phillips/Likhachev, [SIPP, ICRA 2011](https://www.cs.cmu.edu/afs/cs/Web/People/maxim/files/sipp_icra11.pdf) | Reusar informação válida, replanejar e identificar janelas seguras. | Sem benchmark no mod; não reusar caminho inválido nem expandir busca indiscriminadamente. |
| van den Berg et al., [ORCA](https://gamma-web.iacs.umd.edu/ORCA/); Botea/Müller/Schaeffer, [HPA*, 2004](https://webdocs.cs.ualberta.ca/~mmueller/ps/2004/hpastar.pdf); Stern et al., [MAPF: Definitions, Variants and Benchmarks, 2019](https://arxiv.org/abs/1906.08291) | Evitação, hierarquia, comparabilidade de conflitos. | Premissas formais não valem automaticamente para escadas, colisão, ação temporal ou terreno variável. Não impor velocidade aos outros. |
| [Mineflayer Pathfinder](https://github.com/PrismarineJS/mineflayer-pathfinder) (MIT segundo histórico), [Baritone](https://github.com/cabaletta/baritone) (LGPL-3.0-or-later segundo histórico), [Yarn EntityNavigation 1.21.11](https://maven.fabricmc.net/docs/yarn-1.21.11%2Bbuild.3/net/minecraft/entity/ai/pathing/EntityNavigation.html) | Separar objetivo/rota/replanejamento e medir alcance. | Referência, não runtime; verificar licenças e compatibilidade alvo antes de incorporação. |
| Staaij/Prins, [Believable Minecraft settlements/decentralised planning](https://consensus.app/papers/staaij-prins-believable-minecraft-settlements-by-means-of/w:11c57b46-56e8-47d5-a75d-048c0a85ce32/); Green/Salge, [Organic Building Generation in Minecraft](https://consensus.app/papers/green-salge-organic-building-generation-in-minecraft/w:9d34adf8-44fd-432d-87b0-fd06ead06824/) | Referências para assentamentos, transformação de terreno e diversidade construtiva. | Resumos/consulta histórica; não copiar geradores nem alegar implementação direta. |
| [The Sims GDC](https://media.gdcvault.com/GD_Mag_Archives/GDM_August_2012.pdf#page=13), [Dwarf Fortress GDC](https://gdcvault.com/play/1023372/Practices-in-Procedural), [RimWorld/Dwarf Fortress análise](https://www.gamedeveloper.com/design/dwarf-fortress-and-rimworld-tell-very-different-stories), [RDR2 entrevista](https://www.rockstargames.com/newswire/article/9k1248838o7545/Red-Dead-Redemption-2-VG247-Interview), [Kenshi](https://lofigames.com/guard-ai/), [Bannerlord features](https://www.taleworlds.com/en/Games/Bannerlord/Features), [Shadow of Mordor análise](https://www.gamedeveloper.com/design/designing-i-shadow-of-mordor-i-s-nemesis-system) | Contexto, necessidades, cotidiano, histórias emergentes, reputação e consequências. | Documentação/entrevista/análise não é acesso aos algoritmos internos. GTA/RDR2/Kenshi/Mount & Blade não têm arquitetura interna confirmada neste corpus; não copiar IP. |

**HP operacional para profissões:** marcar POI/objetivos autorizados e validar terreno, fundação, entradas, suporte, iluminação, materiais → selecionar tipologia variada → fase por célula alcançável → consumo real e ocupação validada → revisar. Entrega exacta em lote, ferramenta real, loot, replantio, estoque, craft, contrato e destino. Cooperação via lease do próprio objeto/tarefa com UUID/dimensão/versão/TTL, ordem total para reservas, rota física e alternativas carregadas. AABB ocupada não recebe bloco; sem remoção de oponente, teleporte, fake player/OP, alongamento arbitrário de prazo ou apagar alvo alheio.

## 5. Estudo local C19 do autor de WALK_TARGET — experimento causal delimitado
**EL/RV, 25–26/12/2026.** Na investigação C18 e C19 javap 26.4.1 confirmou `VillageBoundRandomStroll.lambda$create$2(int,int,MemoryAccessor,float,ServerLevel,PathfinderMob,long)` escrevendo WALK_TARGET através de `MemoryAccessor.setOrErase`. C19 candidato isolado defere só essa rotina quando lease curto de estação autorizada PROJETO/CORTE ativo. Não altera caminhos nem apaga memórias de terceiros, não teleporta, não muda timeouts. Teste de servidor Fabric real com arena e ordem física:
- Focal C18 RED: retorno true, WalkTarget real; XML 1 falha esperada (tick1002).
- Focal C19 GREEN: retorno false, target nulo, lease válido (chamada2491, expiração2496), materiais originais intactos; XML 1/1, exit0.
- Físico C18 #1 6/12 toras, #2 4/12; ambos 0 tábuas, 0 obra, y=0 e falhas.
- Físico C19 #1 12/12 toras + 4 tábuas, #2 7/12 e 0 tábuas; ambos 0 obra, y=0 e falhas. Nos quatro casos 12 equivalentes de madeira conservados no saldo final. Sem atribuir ganho estatístico de produção: relógios/UUIDs diferem e bloqueio modifica sequência RNG.
- Candidato #1: autor real durante serraria (time5971, actorTick402, target16,-2,3) fora do lease CORTE/PROJETO. Candidato #2: CORTE após recolha, ready0/cracks ausentes/lease ausente (6330/231) recebe stroll target9,-2,-1; tick6331/232 MoveToTargetSink.start:103 grava PATH parcial com golpe novo armado e alcance verdadeiro. Ator cai. A proteção local não altera caminho já instalado. **Mecanismo completo reprovado; sem merge.**
- Próximo estudo: distinguir autorização da recolha estacionária, mudança de fase e posse segura de caminho; reproduzir somente escritores específicos, provar não interferência em perigo, descanso, outras ordens, alvo/revogação, carga e prazo. Não bloquear toda a IA vanilla.
Evidência: `route/C19-ROUTE-VETO.md`, `route/C19-route-summary.json`, `route/VillageMind-C19-Route-VETO-evidence.zip` SHA-256 `31630c5d3952722a235c8eb6da5f75b268bd85d0f6a096ddeca34f6d1c8db7a9`. Não confundir 1/1 focal com 0/2 de integração física. C18 experimental não é promovida.

## 6. Desempenho: distinguir medida histórico de meta
- [Kingdom Come GDC](https://gdcvault.com/play/1035718/), [Modular Utility AI/Influence Maps](https://gdcvault.com/play/1021848/building-a-better-centaur-ai), [LOD Trader](https://www.gameaipro.com/GameAIPro/GameAIPro_Chapter14_Phenomenal_AI_Level-of-Detail_Control_with_the_LOD_Trader.pdf), [Assassin’s Creed crowds](https://gdcvault.com/play/1022411/Massive-Crowd-on-Assassin-s), [Monolith performance GDC 2018](https://media.gdcvault.com/gdc2018/presentations/Mintus_Piotr_Performance%20and%20Memory.pdf): orçamentos, priorização, custo frame/server distinto; não transferir números entre jogos.
- [Oracle JDK25 JFR](https://docs.oracle.com/en/java/javase/25/troubleshoot/troubleshoot-performance-issues-using-jfr.html) para medir e debugar.
- [Mojang 1.20.3 tick control](https://www.minecraft.net/en-us/article/minecraft-java-edition-1-20-3): meta 20 TPS = 50ms/tick, validar ferramenta versão atual.
- **EL histórico**, citado no P&D 24/12, ensaio 0.14.0: 100 aldeões p95 5,8975ms; 200 p95 13,7800ms, mediana 8,9107ms e pico 81,4240ms; 10 entregadores 2603/2611 pedidos e saldo640 toras. Não é benchmark C18/C19 nem FPS do PC de Nick. 0.14.8 histórico 238 GameTests+1 leitura reportados não provam nova IA.
- **HP futuro:** baseline/candidato mesmas instalações, seeds, JDK, mods, distância e hardware; 0/25/100/200 entidades, warmup 2 min, 3–5 min medição e ≥3 reps. p50/p95/p99/max MSPT, TPS, CPU/heap/GC/JFR, perdas/retries e throughput; frame time/FPS/rede cliente separado. Metas provisórias p95<50ms e delta≤5ms ou ≤10% conforme protocolo específico; sem afirmar resultado medido e nenhuma violação de saldo/permissão/safety.

## 7. Arte, materiais, modelagem e expressão
| Fonte | Evidência externa e uso autoral |
|---|---|
| Mojang/Jasper [Try the new Minecraft Textures](https://www.minecraft.net/en-us/article/try-new-minecraft-textures); Mojang/Peter Sheff [Goblin Chef](https://www.minecraft.net/en-us/creator/article/minecraft-maker-series-episode-1--making-goblin-chef); [Caves & Cliffs Art Q&A](https://www.minecraft.net/en-us/article/caves---cliffs--part-i--dev-q-a), [Everyday Genius](https://www.minecraft.net/en-us/article/everyday-genius) | Iterar silhueta, massa, cor, UV, proporção e animação; estilo coeso, sem copiar texturas/modelos. |
| [The Golems of Minecraft Legends](https://www.minecraft.net/en-us/article/new-friends--the-golems-minecraft-legends), [pedra conceito oficial](https://www.minecraft.net/content/dam/minecraftnet/games/badger/game-characters/golems_stone-concept.jpg?v=1712646020210), [madeira conceito oficial](https://www.minecraft.net/content/dam/minecraftnet/games/badger/game-characters/golems_plank-concept.jpg?v=1712646023787) | Curadoria 24/12 efetivamente visualizou estas duas pranchas: anatomia corresponde à função, corpo/cabeça juntos, grãos/fibras e apoios; não copiar forma ou ataques. Outras imagens não abriram. |
| Mojang [Warden](https://www.minecraft.net/en-us/article/meet-warden), [Iron Golem](https://www.minecraft.net/en-us/article/iron-golem), [Copper Golem](https://www.minecraft.net/en-us/article/copper-golem), [The Copper Age](https://feedback.minecraft.net/hc/en-us/articles/39966147272589-Minecraft-Java-Edition-1-21-9-The-Copper-Age), [Snow](https://www.minecraft.net/en-us/article/block-week-snow), [Clay](https://www.minecraft.net/nb-no/article/block-week-clay) | Textos oficiais: identidade funcional e material, triagem pertence cobre, proteção ferro, escultura/queima distingue argila; comportamento e dimensão confirmar no runtime versão alvo. |
| [Blockbench Minecraft Style Guide](https://blockbench.net/wiki/guides/minecraft-style-guide/), [formatos](https://blockbench.net/wiki/blockbench/formats/), [Blender imagem 4.3](https://docs.blender.org/manual/nl/4.3/render/shader_nodes/textures/image.html), [IK Blender](https://docs.blender.org/manual/en/4.0/animation/armatures/posing/bone_constraints/inverse_kinematics/introduction.html) | Priorizar geometria simples, grupos de pixels, nearest, UV consistente, pivôs e foot lock; Bedrock ≠ Java/Fabric. |
| [USDA Wood Handbook](https://research.fs.usda.gov/treesearch/7154), [USDA Soil profile](https://www.nrcs.usda.gov/resources/education-and-teaching-materials/a-soil-profile) | Casca/cerne/fibra e anéis; terra com agregado, raízes e horizontes, não faixas decorativas. |
| [USGS ígneas](https://www.usgs.gov/faqs/what-are-igneous-rocks), [metamórficas](https://www.usgs.gov/faqs/what-are-metamorphic-rocks), [obsidiana](https://www.usgs.gov/observatories/yvo/news/yellowstones-tool-making-lava-flows), [Taphoni weathering granite](https://www.usgs.gov/media/images/taphoni-weathering-granite), [Granite domes](https://www.usgs.gov/media/images/exfoliating-domes-granite-ryan-mountain), [Along Park Boulevard](https://www.usgs.gov/media/images/along-park-boulevard) | Granulometria, foliação, fraturas, planos e cavidades naturais. Taphoni/domos/boulders observados em curadoria: crista e recessos do rosto pertencem à massa; evitar máscara, armadura e ruído. |
| [Smithsonian Geogallery](https://www.si.edu/spotlight/geogallery), [All Sorts of Quartz](https://naturalhistory.si.edu/education/teaching-resources/featured-collections/all-sorts-quartz), [Copper Development Association](https://www.copper.org/publications/pub_list/pdf/A1081.pdf) | Hábito mineral, facetas/reflexos, patina e desgaste localizado. Não inferir resistência só pela cor. |
| [The Met Condorhuasi, Feline Figure](https://www.metmuseum.org/art/collection/search/708746), [Seated Figure Mezcala](https://www.metmuseum.org/art/collection/search/821520), [Clay figurine](https://www.metmuseum.org/art/collection/search/556848) | Imagens observadas: continuidade da pedra, massa compacta, relevo e detalhe localizado. Respeitar contexto cultural, não copiar esculturas/iconografia. |
| [Pixar RenderMan Funkoverse](https://renderman.pixar.com/stories/renderman-and-funko-games), [Incredible Cinematography](https://renderman.pixar.com/stories/incredible-cinematography) | Blocagem, iluminação, câmera e pose; render de estúdio não prova aparência em jogo. |
| Wegrzyn et al. [PLOS ONE 2017](https://journals.plos.org/plosone/article?id=10.1371/journal.pone.0177239); Duran/Atkinson [PLOS ONE 2021](https://journals.plos.org/plosone/article?id=10.1371/journal.pone.0260814) | Regiões dos olhos e boca informam emoção, variam com expressão e observador; fotos humanas, não voxel. Testar sinais de crista/olhos/boca e postura, sem supergeneralizar. |

**P&D catálogo informado:** inspiração de Mojang Pale Garden/casca pálida (não copiar Creaking); tradição histórica de golem de argila como guardião, fonte de referência Jewish Museum Prague consultada no catálogo, sem copiar inscrições sagradas. Link específico não consta dos relatórios C18 consultados nesta consolidação: manter como referência a confirmar, não inventar URL/detalhes. Microsoft Learn [Entity modeling and animation](https://learn.microsoft.com/en-us/minecraft/creator/documents/entitymodelingandanimation) é referência Bedrock, não código Fabric. Referências não são assets de distribuição.

**EL arte histórica:** pedra laboratório D tem 31 volumes/186 quads, teto geométrico 372 triângulos, 0 overlaps/0 fora/0 interior transparente, .blend reopen com atlas packed; largura estática 2,6946 blocos reprova corredor estreito naquele protótipo, não é hitbox testada. Face e assimetria aprovadas exclusivamente para apresentação de conceito; rig, colisão e performance eram pendentes. A curadoria diagnosticou arte antiga a 48px (não teste cego, câmera antiga distinta). Catálogo de 102 estudos editáveis: 73 aceitos apenas para exposição, 29 requerem refino, zero novos redesigns certificados jogáveis/finais. Material e função devem alterar anatomia, não recolor de mesma forma; 2–3 silhuetas, frente/lado/costas/¾, comparação controlada a 48–96/128px, UV proporcional, albedo sem emissivo, mínimo de detalhes funcionais. Teste com leitores e critérios de legibilidade é HP, não validação concluída.

## 8. Animação e áudio — física percebida com contrato da IA
| Estudo | Evidência e decisão |
|---|---|
| John Lasseter, [Principles of Traditional Animation Applied to 3D Computer Animation, SIGGRAPH 1987](https://doi.org/10.1145/37401.37407) | Antecipação, timing, arcos, pose e ação secundária. Pedra move-se por juntas, não estica; madeira acompanha flexão de fibras; metal tem encaixe articulado. |
| Kovar/Gleicher/Schreiner, [Footskate Cleanup, 2002](https://research.cs.wisc.edu/graphics/Gallery/kovar.vol/Cleanup/); Glardon/Boulic/Thalmann, [Adaptive Footplant Detection, 2006](https://consensus.app/papers/glardon-boulic-robust-online-adaptive-footplant-detection-and/w:1b87dc97-4345-425c-a785-60d3c82dc686/) | Pés ancorados e continuidade nas transições; IK adaptativo. Segundo estudo consultado por resumo; não copiar algoritmo/script. |
| Lyard/Magnenat-Thalmann, [Motion Adaptation Based on Character Shape, 2008](https://consensus.app/papers/lyard-magnenat‐thalmann-motion-adaptation-based-on-character-shape/w:4ffb8b76-8ef0-44d3-a2ff-47a94d4f83fe/); Ren et al., [Learning Silhouette Features for Control of Human Motion, 2005](https://consensus.app/papers/ren-shakhnarovich-learning-silhouette-features-for-control-of-human/w:7b51fb29-995e-4d65-80fd-c080a60fae0a/) | Adaptar movimento ao formato corporal; contornos multivista informam pose. Resumos, não validação de estética/IK do mod. |

**HP concreto:** ciclo contato→descida→passagem→subida→contato oposto, f=v/L pela velocidade física medida e distância por passada. Fixar pé visual quanto possível e interpolar; não mover entidade servidor por pose. Propostas históricas variam: deriva pé ≤0,05 ou 0,10 bloco por fase de apoio, erro vertical ≤0,03, mão ≤0,12 ou 0,08 na janela de contato; calibrar por rig e cenário, não fingir medições. Preparação 4–8 ticks, recuperação 3–5, abort blend 3–6 são propostas. Atlas 128² RGBA8=64KiB, 256²=256KiB brutos; 102 atlas diferentes ≈6,375MiB ou 25,5MiB mais mipmaps (~1/3 se completos). Não é consumo GPU real; medir frame p95 e draw calls, não aumentar resolução por marketing.

**Contrato interdisciplinar:** lease → Navigate → Align → Prepare → Touch → Validate → Commit → Recover/Unlock. Estado/nonce/target observável e cancelamento, cliente interpola sem autorizar mudanças. Som de passo no contato, material de corpo predominante com camada de piso complementar opcional e limitada (≤0,10 ganho, ≤20% total propostos); sons de carga/êxito somente no evento efetivo; gravação em cancelamento e perigo, verificar não duplicação, distribuição de volumes, testes multientidade e acesso ao áudio. Pegadas/tremor leves configuráveis e sem sabotagem de gameplay são pendências do usuário, não já comprovadas nesta pesquisa.

**EL áudio restrito, docs/equipe/ciclo5-pedra/audio/RELATORIO-DIAGNOSTICO-C2.md:** cliente real Fabric exit0 para SHA eca69f4a535a5ee2cdad6900c3767cc02313c83a048cb20b2217087b9540b08f, oito contatos, load/deposit real total8, 15/15 eventos listener correspondentes, PCM 59,56s 48kHz estéreo, −17dBFS pico verdadeiro e −43 LUFS integrado (grande silêncio). Não comprova escuta humana, sync rig, mix em população ou release nem novo áudio; outros candidatos necessitam repetir. Outro ciclo confirma 9 OGG idênticos byte a byte; não declara nova composição. Sem custo, áudio instalado/autorizado por ID quando apropriado, música futura original/licenciada, sem cópia de obras.

## 9. Argila (006) e laboratório experimental C18
C18 P&D compara construção manual por estação existente e especialista autônomo. **FE/CO:** argila crua vs terracota distintos; API evento e dano confirmada localmente. C17 reparo de célula marcada consome 1 CLAY, mas não implica escudo, mineração, receita, umidade/calor ou integração especialista. **HP:** gesto manual de núcleo na mão principal, bancada e apoio cardinal válidos, proposta 1 núcleo + 4 CLAY reais; sem OP, claims, revalidação após callbacks, espaço e entidade ticking, reconciliação falha de spawn, inventário com rollback. Escudo experimental local à entidade, nunca dano recursivo/heal, fonte frontal direta próxima e tipos permitidos, BYPASSES_SHIELD/ambiente e demais tipos excluídos; prep8, janela≤40, cooldown100 e multiplicador .55 são hipóteses do estudo, não números certificados. Provar débito exato e uma entidade, owner, cancelamento, reload, colisão, creative e replay; depois validar visual/som/custo. A proteção/escopo local é prioridade sobre expansão dos 102 perfis. A pesquisa não é autorização de release.

## 10. Pesquisa contínua e responsabilidades
1. P&D mantém fontes com data/autor/URL e licenças; auditor recebe primeira revisão, inclui critérios quantificáveis. Engenheiro recebe proposta, mede RED/GREEN e cenários físicos.
2. Arte recebe pesquisa histórica/material e referências efetivamente visualizadas; modelagem produz alternativas originais, rig/UV e provas cliente; áudio faz efeitos originais e escuta quando ferramenta gratuita disponível.
3. Auditor independente pode vetar qualquer fase. Benchmarks ou notas só com artefatos comparáveis, incluindo execução servidor, cliente, persistência/restart e multiplayer quando aplicável.
4. Licenças: [Minecraft Usage Guidelines](https://www.minecraft.net/en-us/usage-guidelines), [Blockbench GPL-3.0](https://github.com/JannisX11/blockbench), [Blender License](https://www.blender.org/about/license/). Não incorporar artigos, códigos, assets ou imagens sem revisar direitos. Referências de artigos foram às vezes consultadas por metadados/resumos; não afirmar leitura integral.
5. Pesquisa adicional necessária: sociologia/economia e ecologia no modelo de vila; arquitetura/urbanismo e engenharia de construção; medicina/veterinária e agricultura com segurança e equilíbrio; magia/chakra e mundos fictícios como regras originais, sem fingir física comprovada; RPG e diálogo offline; benchmark de AI LOD/planejadores e render, mix de som por material. Pendências não são resultados.
6. Ferramentas registradas: Consensus gratuito, Context7, Firecrawl, Wolfram para contagens, Photo2Skin referências públicas, GitHub leitura (escrita antes bloqueada), tentativa Blender Bridge retornou erro, outros reservados. Não declarar execução Astra/Sol específica sem evidência de suporte. Ver documentação particular do ciclo por status e limites.

## 11. Manifesto de proveniência
Abaixo, documentos do acervo C18 (caminhos relativos à distribuição original), incluindo hashes SHA256 e índice dos links originais. Os relatórios contêm evidências, métodos, pressupostos e próximos passos mais completos que esta síntese; manter originais íntegros. A evidência C19 acima é experimental nova e separada.

- `docs/PESQUISA-0.12.0.md` — SHA256 `39a970f775a08ebd469056f776004eb0f7bdab4be9ec949794c5401b1cfd02f6`. Pesquisa técnica e decisões de engenharia

- `docs/PESQUISA-0.14.3.md` — SHA256 `f467a7a05945dc24ee5895daa6cda20afc0067fed8dabeaf22ff886336a6d924`. Auditoria de ferramentas e decisões — 0.14.3

- `docs/equipe/ciclo18/PESQUISA-C18.md` — SHA256 `b070945b8f42149da55b4529f8309a65d9062390687da4c25308fcc3703015b3`. P&D C18 — Argila, Escultor Vivo (25/12/2026)

- `docs/equipe/ciclo2/pesquisa/PD-CICLO2.md` — SHA256 `9dea9b25760c15e16ce7b1c3436268b196ec89c0df59a988a58798971fca7460`. P&D — segundo ciclo VillageMind: passagem, ocupação e resgate

- `docs/equipe/ciclo4-redesenho/pedra/PD-005-REDESIGN.md` — SHA256 `8c25679d6fb7eb281e8b7119a36e7df77d7dfd868c133ac961822eb30b970f21`. VillageMind 005 — laboratório de protótipo pedra B

- `docs/equipe/ciclo5-pedra/audio/RELATORIO-DIAGNOSTICO-C2.md` — SHA256 `f7b62648be9fca5c6d5577fb694e15dda7add896633f218f75a3400c1f58d16f`. Diagnóstico focal do áudio de pedra — candidato C2 (QA funcional RED)

- `docs/equipe/ciclo6-estudio/research/PD-Estudio-Golens.md` — SHA256 `c3d8db7b6586dcadaf2371770416b17ff15334faab42ca658722c521053d4c44`. VillageMind — P&D para direção artística e movimento de estúdio

- `docs/equipe/ciclo7-recriacao/critica/RESET-CURADORIA-VISUAL.md` — SHA256 `c0adb33200ac0c93301927e77e5d94065cb1235dbd6529e8c18ad48609ad1141`. VillageMind — reset artístico: curadoria visual e decisão de desenho

- `docs/equipe/ciclo7-recriacao/research/RESET-CURADORIA-VISUAL.md` — SHA256 `c0adb33200ac0c93301927e77e5d94065cb1235dbd6529e8c18ad48609ad1141`. VillageMind — reset artístico: curadoria visual e decisão de desenho

- `docs/equipe/pesquisa/2026-12-24-aprofundamento/01-Arte-Modelagem-e-Animacao.md` — SHA256 `909b55d61e1938e5df44e41bd6541cfacc77a50f046060691a17813e10916d88`. VILLAGEMIND | Caderno de pesquisa e direção artística

- `docs/equipe/pesquisa/2026-12-24-aprofundamento/02-Inteligencia-Artificial-e-Simulacao.md` — SHA256 `e78777add1d1a7acd001e34c36feb216013d562d315bfb39670d584834d6e8ef`. VILLAGEMIND | Pesquisa e plano técnico de IA

- `docs/equipe/pesquisa/2026-12-24-aprofundamento/03-Integracao-e-Ordens-de-Trabalho.md` — SHA256 `8e48a2e418768a34975fa2b5aa67fcb3bbe192d21dc38c8f1a8f765d1ea543ab`. VILLAGEMIND | Ordem de integração pós-pesquisa

- `docs/equipe/pesquisa/PESQUISA-PD-24-12-2026.md` — SHA256 `c9e5e67c974b103d0c4fb5f1623711d0903ee2673b1866982069e6f7205f9777`. P&D VillageMind — arquitetura cognitiva híbrida offline

### Índice de links originais recuperados (sem nova verificação nesta consolidação)
- <https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4-1>
- <https://docs.fabricmc.net/pt_br/players/installing-java/macos>
- <https://www.fabricmc.net/2026/12/08/264.html>
- <https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.169.5%2B26.4.1/>
- <https://docs.fabricmc.net/develop/porting/mappings/>
- <https://ijcai.org/proceedings/1995/92>
- <https://cs.uky.edu/~sgware/reading/papers/orkin2005agent.pdf>
- <https://arxiv.org/abs/2304.03442>
- <https://github.com/PrismarineJS/mineflayer-pathfinder>
- <https://github.com/cabaletta/baritone/blob/master/USAGE.md>
- <https://arxiv.org/abs/2305.16291>
- <https://media.gdcvault.com/GD_Mag_Archives/GDM_August_2012.pdf#page=13>
- <https://www.gamedeveloper.com/design/dwarf-fortress-and-rimworld-tell-very-different-stories>
- <https://www.rockstargames.com/newswire/article/9k1248838o7545/Red-Dead-Redemption-2-VG247-Interview>
- <https://www.gamedeveloper.com/design/breaking-down-gta-v-s-pedestrian-dialogue-system-an-analysis-with-speculative-examples>
- <https://gdcvault.com/play/1035718/>
- <https://www.gamedeveloper.com/design/designing-i-shadow-of-mordor-i-s-nemesis-system>
- <https://lofigames.com/guard-ai/>
- <https://www.taleworlds.com/en/Games/Bannerlord/Features>
- <https://consensus.app/papers/staaij-prins-believable-minecraft-settlements-by-means-of/w:11c57b46-56e8-47d5-a75d-048c0a85ce32/>
- <https://consensus.app/papers/green-salge-organic-building-generation-in-minecraft/w:9d34adf8-44fd-432d-87b0-fd06ead06824/>
- <https://docs.fabricmc.net/develop/blocks/blockstates>
- <https://www.minecraft.net/nb-no/article/block-week-clay>
- <https://maven.fabricmc.net/docs/fabric-api-0.155.2%2B26.2/net/fabricmc/fabric/api/event/player/UseBlockCallback.html>
- <https://maven.fabricmc.net/docs/fabric-api-0.169.2%2B26.4/net/fabricmc/fabric/api/entity/event/v1/ServerLivingEntityEvents.html>
- <https://ocs.aaai.org/Papers/AIIDE/2005/AIIDE05-020.pdf):>
- <https://www.ijcai.org/proceedings/2019/0076.pdf):>
- <https://aaai.org/Papers/AAAI/2002/AAAI02-072.pdf>
- <https://www.cs.cmu.edu/~maxim/files/incsearchingames_aiide06.pdf):>
- <https://www.cs.cmu.edu/afs/cs/Web/People/maxim/files/sipp_icra11.pdf):>
- <https://emotion.inrialpes.fr/fraichard/safety2010/10-vandenberg-etal-icraw.pdf):>
- <https://maven.fabricmc.net/docs/yarn-1.21.11%2Bbuild.3/net/minecraft/entity/ai/pathing/EntityNavigation.html>
- <https://www.usgs.gov/faqs/what-are-igneous-rocks):>
- <https://www.usgs.gov/faqs/what-are-metamorphic-rocks):>
- <https://www.minecraft.net/en-us/article/try-new-minecraft-textures):>
- <https://blockbench.net/wiki/guides/minecraft-style-guide/):>
- <https://research.cs.wisc.edu/graphics/Gallery/kovar.vol/Cleanup/):>
- <https://docs.fabricmc.net/develop/entities/first-entity):>
- <https://www.blender.org/about/license/):>
- <https://www.minecraft.net/en-us/article/try-new-minecraft-textures>
- <https://www.minecraft.net/en-us/article/caves---cliffs--part-i--dev-q-a>
- <https://www.minecraft.net/en-us/creator/article/minecraft-maker-series-episode-1--making-goblin-chef>
- <https://blockbench.net/wiki/guides/minecraft-style-guide/>
- <https://blockbench.net/wiki/blockbench/formats/>
- <https://docs.blender.org/manual/nl/4.3/render/shader_nodes/textures/image.html>
- <https://docs.blender.org/manual/en/4.0/animation/armatures/posing/bone_constraints/inverse_kinematics/introduction.html>
- <https://docs.fabricmc.net/develop/entities/first-entity>
- <https://docs.fabricmc.net/develop/automatic-testing>
- <https://renderman.pixar.com/stories/renderman-and-funko-games>
- <https://renderman.pixar.com/stories/incredible-cinematography>
- <https://journals.plos.org/plosone/article?id=10.1371/journal.pone.0177239>
- <https://journals.plos.org/plosone/article?id=10.1371/journal.pone.0260814>
- <https://doi.org/10.1145/37401.37407>
- <https://research.cs.wisc.edu/graphics/Gallery/kovar.vol/Cleanup/>
- <https://consensus.app/papers/glardon-boulic-robust-online-adaptive-footplant-detection-and/w:1b87dc97-4345-425c-a785-60d3c82dc686/>
- <https://consensus.app/papers/lyard-magnenat‐thalmann-motion-adaptation-based-on-character-shape/w:4ffb8b76-8ef0-44d3-a2ff-47a94d4f83fe/>
- <https://consensus.app/papers/ren-shakhnarovich-learning-silhouette-features-for-control-of-human/w:7b51fb29-995e-4d65-80fd-c080a60fae0a/>
- <https://www.usgs.gov/faqs/what-are-igneous-rocks>
- <https://feedback.minecraft.net/hc/en-us/articles/39966147272589-Minecraft-Java-Edition-1-21-9-The-Copper-Age>
- <https://www.copper.org/publications/pub_list/pdf/401OR-SheetCopperApplications.pdf>
- <https://research.fs.usda.gov/treesearch/7154):>
- <https://www.minecraft.net/en-us/article/minecraft-java-edition-1-21-4):>
- <https://www.nrcs.usda.gov/resources/education-and-teaching-materials/a-soil-profile>
- <https://www.nrcs.usda.gov/state-offices/illinois/soil-tech-note-4a-soil-structure>
- <https://www.nrcs.usda.gov/conservation-basics/soil/mollisols>
- <https://www.nrcs.usda.gov/resources/education-and-teaching-materials/soil-facts):>
- <https://www.usgs.gov/observatories/yvo/news/yellowstones-tool-making-lava-flows>
- <https://www.si.edu/spotlight/geogallery>
- <https://naturalhistory.si.edu/education/teaching-resources/featured-collections/all-sorts-quartz>
- <https://www.minecraft.net/en-us/article/block-week-snow>
- <https://www.blender.org/about/license/>
- <https://github.com/JannisX11/blockbench>
- <https://www.minecraft.net/en-us/usage-guidelines>
- <https://www.minecraft.net/en-us/article/new-friends--the-golems-minecraft-legends>
- <https://www.minecraft.net/content/dam/minecraftnet/games/badger/game-characters/golems_stone-concept.jpg?v=1712646020210)**>
- <https://www.minecraft.net/content/dam/minecraftnet/games/badger/game-characters/golems_plank-concept.jpg?v=1712646023787)**>
- <https://www.minecraft.net/en-us/article/meet-warden):>
- <https://www.minecraft.net/en-us/article/iron-golem>
- <https://www.minecraft.net/en-us/article/copper-golem>
- <https://www.usgs.gov/media/images/taphoni-weathering-granite)**>
- <https://d9-wret.s3.us-west-2.amazonaws.com/assets/palladium/production/s3fs-public/styles/medium/public/thumbnails/image/cor00053.jpg?itok=3PrA9n7o>
- <https://www.usgs.gov/media/images/exfoliating-domes-granite-ryan-mountain)**>
- <https://www.usgs.gov/media/images/along-park-boulevard)**>
- <https://www.metmuseum.org/art/collection/search/708746)**>
- <https://collectionapi.metmuseum.org/api/collection/v1/iiif/708746/1696935/main-image>
- <https://www.metmuseum.org/art/collection/search/821520)**>
- <https://collectionapi.metmuseum.org/api/collection/v1/iiif/821520/2305782/main-image>
- <https://www.metmuseum.org/art/collection/search/556848)**>
- <https://collectionapi.metmuseum.org/api/collection/v1/iiif/556848/2189882/main-image>
- <https://www.nrcs.usda.gov/sites/default/files/2022-11/NH%20Envirothon%20Soil%20Guide%202020.pdf#page=5>
- <https://www.minecraft.net/en-us/article/everyday-genius>
- <https://learn.microsoft.com/en-us/minecraft/creator/documents/entitymodelingandanimation>
- <https://research.fs.usda.gov/treesearch/7154>
- <https://www.usgs.gov/faqs/what-are-metamorphic-rocks>
- <https://www.copper.org/publications/pub_list/pdf/A1081.pdf>
- <https://www.gdcvault.com/play/1012410/Improving-AI-Decision-Modeling-Through2d):>
- <https://ocs.aaai.org/Library/AIIDE/2005/aiide05-018.php):>
- <https://new.aaai.org/Library/AIIDE/2008/aiide08-010.php):>
- <https://cdn.aaai.org/ojs/12515/12515-52-16037-1-2-20201228.pdf):>
- <https://arxiv.org/abs/1906.08291):>
- <https://arxiv.org/abs/2304.03442):>
- <https://arxiv.org/abs/2305.16291):>
- <https://docs.fabricmc.net/develop/automatic-testing):>
- <https://gdcvault.com/play/1013459/Three-States-and-a-Plan):>
- <https://www.gameaipro.com/GameAIPro/GameAIPro_Chapter09_An_Introduction_to_Utility_Theory.pdf):>
- <https://arxiv.org/abs/1709.00084>
- <https://arxiv.org/abs/1611.00230):>
- <https://arxiv.org/abs/1106.4869>
- <https://researchportalplus.anu.edu.au/en/publications/offline-planning-with-hierarchical-task-networks-in-video-games/):>
- <https://consensus.app/papers/neufeld-mostaghim-a-hybrid-approach-to-planning-and-execution-in/w:23714160-f2ad-4f8c-8403-4af384162640/>
- <https://opendata.uni-halle.de/bitstream/1981185920/35893/1/Neufeld_Xenija_Dissertation_2020.pdf):>
- <https://cdn.aaai.org/ICMAS/1995/ICMAS95-042.pdf):>
- <https://www.jmis.org/archive/view_article?pid=jmis-10-4-321>
- <https://consensus.app/papers/kedalo-zykov-comparing-behaviour-tree-and-hierarchical-task/w:37166c7b-d747-4881-a432-723ff2924216/):>
- <https://mitpress.mit.edu/9780262039246/reinforcement-learning/>
- <https://proceedings.mlr.press/v15/ross11a.html):>
- <https://www.gdcvault.com/play/1012450/Modeling-Individual-Personalities-in-The):>
- <https://store.steampowered.com/app/294100/RimWorld/):>
- <https://voyager.minedojo.org/):>
- <https://github.com/PrismarineJS/mineflayer-pathfinder):>
- <https://reidgsmith.com/The_Contract_Net_Protocol_Dec-1980.pdf):>
- <https://ocs.aaai.org/Library/AIIDE/2005/aiide05-020.php>
- <https://webdocs.cs.ualberta.ca/~mmueller/ps/2004/hpastar.pdf>
- <https://gamma-web.iacs.umd.edu/ORCA/):>
- <https://www.gdcvault.com/play/1021848/building-a-better-centaur-ai>
- <https://www.gameaipro.com/GameAIPro/GameAIPro_Chapter14_Phenomenal_AI_Level-of-Detail_Control_with_the_LOD_Trader.pdf>
- <https://gdcvault.com/play/1022411/Massive-Crowd-on-Assassin-s):>
- <https://www.minecraft.net/en-us/article/minecraft-java-edition-1-20-3>
- <https://docs.fabricmc.net/develop/serialization/codecs>
- <https://docs.fabricmc.net/develop/serialization/data-attachments>
- <https://docs.fabricmc.net/develop/serialization/saved-data>
- <https://docs.fabricmc.net/develop/events/>
- <https://docs.fabricmc.net/develop/networking>
- <https://github.com/cabaletta/baritone>
- <https://gdcvault.com/play/1023372/Practices-in-Procedural>
- <https://media.gdcvault.com/gdc2018/presentations/Mintus_Piotr_Performance%20and%20Memory.pdf):>
- <https://gdcvault.com/play/1012410/Improving-AI-Decision-Modeling-Through2d>
- <https://gdcvault.com/play/1013459/Three-States-and-a-Plan>
- <https://ijcai.org/proceedings/2015/236>
- <https://cdn.aaai.org/ojs/18775/18775-52-22468-1-10-20210929.pdf>
- <https://dke.maastrichtuniversity.nl/m.winands/documents/CIG2016_HTN.pdf>
- <https://consensus.app/papers/kelly-botea-offline-planning-with-hierarchical-task-networks/w:101249bb-909c-45be-8245-97311bfcdcf2/>
- <https://gdcvault.com/play/1021848>
- <https://github.com/MineDojo/Voyager>
- <https://github.com/MineDojo/Voyager/blob/main/LICENSE>
- <https://docs.oracle.com/en/java/javase/25/troubleshoot/troubleshoot-performance-issues-using-jfr.html>

Fontes internas: 13 arquivos. URLs únicas recuperadas: 146.
