# VillageMind: matriz do Prompt Mestre Ultimate

Atualização da 0.6.1 em [testes e desempenho](TESTES-0.6.1.md). Os identificadores do histórico local e do GitHub estão em [continuidade](CONTINUIDADE.md).

Base: 0.6.0, commit a15a7c55b2911f54c56c6e1de929c85d053f58e2. Escopo: `VillageMind_Master_Prompt_Ultimate(2).txt`, 43 seções. As seções de ferramentas são opções; as listas de conteúdo são candidatas sujeitas a balanceamento. O restante identifica requisitos ou marcos. “Parcial” significa que só a evidência indicada foi verificada; não equivale a feature pronta. Relatório-base: docs/TEST_RESULTS.md; evidências: docs/evidencias/0.6.0.

| Seção | Entrega | Depende de | Status | Evidência atual | Aceite |
|---|---|---|---|---|---|
| 01. MISSÃO E EQUIPE | G: Governança | — | Parcial | Handoff, mas sem publicação | Cada entrega preserva fonte, testes e limites. |
| 02. PRINCÍPIOS E AUDITORIA | G: Governança | — | Parcial | Inventário e permissões exercitados | Regressões, auditoria, custo zero sem aprovação. |
| 03. REFERÊNCIAS | G: Governança | — | Pendente | Referências no Prompt | Mapa de referências com licença e decisões. |
| 04. NÚCLEO COGNITIVO | N: Núcleo | G | Parcial | Memória, pedidos e planejamento em cadeia | Testar necessidades conflitantes e persistência da decisão. |
| 05. IDENTIDADE E VIDA | N: Núcleo | G | Parcial | Família, vínculo, luto e personalidade de base | Validar ciclo de vida, diferenças individuais e reinício. |
| 06. AÇÕES REAIS | N: Núcleo | G | Parcial | Corte, serra, obra, cultivo e logística em servidor | Demonstrar cadeia completa com saldo e permissões em cliente/servidor. |
| 07. SOCIEDADE E CONVERSAÇÃO | N: Núcleo | G | Parcial | Partilha, testemunhos e pedidos PT-BR | Validar reputação e diálogos contextualizados sem serviço remoto. |
| 08. PROFISSÕES | B: Ofícios e blocos | N | Parcial | Carpintaria e base de trabalhos | Vincular estações e tarefas à progressão de cada profissão. |
| 09. PROGRESSÃO E EDUCAÇÃO | B: Ofícios e blocos | N | Parcial | Oito níveis e busca ativa de professor conhecido | Verificar transferência, limites e persistência para cada trilha. |
| 10. MEDICINA | B: Ofícios e blocos | N | Pendente | Nenhuma evidência de medicina jogável | Ciclo fictício tratamento, insumos e recuperação. |
| 11. AGRICULTURA E ALIMENTAÇÃO | B: Ofícios e blocos | N | Parcial | Plantio e colheita em servidor | Completar preparo, alimentação, recursos e sazonalidade. |
| 12. FERRARIA E EQUIPAMENTOS | B: Ofícios e blocos | N | Parcial | Ferramentas e desgaste real | Bancada de ferraria, melhorias e consumo verificável. |
| 13. MATERIAIS E MAGIA | P: Mineração e golems | B | Pendente | Nenhum ciclo completo de magia comprovado | Prospecção, refino e uso de materiais com custo verificável. |
| 14. ENGENHARIA DE GOLEMS | P: Mineração e golems | B | Pendente | Não comprovado | Criar golem modular com materiais rastreados. |
| 15. CATÁLOGO DE GOLEMS | P: Mineração e golems | B | Pendente | Catálogo do Prompt, sujeito a balanceamento | Validar primeira família e ampliar por variantes distintas. |
| 16. NÚCLEOS E IA DE GOLEMS | P: Mineração e golems | B | Pendente | Não comprovado | Função, percurso, modo seguro e estado persistente. |
| 17. ARTE E ÁUDIO DOS GOLEMS | P: Mineração e golems | B | Pendente | Não comprovado | Checar animações, som, LOD e legibilidade em jogo. |
| 18. AVENTUREIROS | A: Aventura | N, B | Pendente | Não comprovado | Aventureiro nasce, evolui, aceita missão e retorna. |
| 19. GUILDAS | A: Aventura | N, B | Pendente | Não comprovado | Cadastro, contratação, reputação e estoque de guilda. |
| 20. RANKS E CLASSES | A: Aventura | N, B | Pendente | Não comprovado | Progressão com limites, especialização e equilíbrio. |
| 21. EQUIPES E COMBATE | A: Aventura | N, B | Pendente | Não comprovado | Testar composição, coordenação e retirada em combate de jogo. |
| 22. MISSÕES E GUILDA DO JOGADOR | A: Aventura | N, B | Pendente | Não comprovado | Jogador publica missão e recebe resultado verificável. |
| 23. EQUIPAMENTOS DE AVENTURA E MASMORRAS | A: Aventura | N, B | Pendente | Catálogo proposto | Equipamentos com economia de recursos e incursão jogável. |
| 24. CHEFES | A: Aventura | N, B | Pendente | Catálogo proposto | Chefe com fases, sinais legíveis e recompensa sem exploração. |
| 25. ECOLOGIA E COMPANHEIROS | E: Ecologia e vilas | N, B | Pendente | Não comprovado | Ciclo animal, habitats e companheiros sem sobrecarga. |
| 26. CÃES E LOBOS | E: Ecologia e vilas | N, B | Pendente | Não comprovado | Vínculo, ordens e persistência de cães e lobos. |
| 27. BANCADAS PROFISSIONAIS | B: Ofícios e blocos | N | Parcial | Serraria e mesa de projetos em servidor | Render, receita, permissões, uso e expansão por estação. |
| 28. CONSTRUÇÃO E VILAS | B: Ofícios e blocos | N | Parcial | Abrigo de 48 tábuas e reserva de lote | Mundo real, dois jogadores e reinício nas três etapas. |
| 29. CIVILIZAÇÃO, PESQUISA E ECONOMIA | E: Ecologia e vilas | N, B | Pendente | Logística básica, sem economia completa comprovada | Oferta, demanda, pesquisa e regras de progresso auditáveis. |
| 30. CULTURA E EVENTOS | E: Ecologia e vilas | N, B | Pendente | Interações familiares, não calendário cultural completo | Eventos com gatilhos, efeitos e persistência. |
| 31. DESIGN VISUAL ORIGINAL | V: Arte e cliente | N; cliente Fabric | Parcial | Seis texturas 16 × 16 estão no JAR | Aprovação no cliente sob várias luzes e revisão de licenças. |
| 32. UI/UX | V: Arte e cliente | N; cliente Fabric | Parcial | Comandos e painel no servidor | Interface, busca criativa, mensagens PT-BR e acessibilidade. |
| 33. DESEMPENHO E SEGURANÇA | G: Governança | — | Parcial | Arena controlada e testes de proprietário/território | Revisar picos, migração, permissões multiplayer e orçamento no hardware-alvo. |
| 34. ARQUITETURA | G: Governança | — | Parcial | Módulos e persistência existentes | Revisar limites do núcleo, fontes de verdade e extensões offline. |
| 35. IMPLEMENTAÇÃO E CONTINUIDADE | G: Governança | — | Parcial | Histórico migrado para a main privada com conferência de árvores | Base recuperável e branch validada no repositório privado. |
| 36. TESTES E ACEITAÇÃO | G: Governança | — | Parcial | 68 casos por rodada, leitura em JVM separada | Completar cliente, migração, multijogador real e regressões. |
| 37. DOCUMENTAÇÃO E ENTREGÁVEIS | G: Governança | — | Parcial | Guia 0.6.0 e manual, JAR e relatório 0.6.1 | Manter links, instruções e distinção entre simulação e gameplay. |
| 38. APRIMORAMENTO SUPERIOR DA INTELIGÊNCIA DOS ALDEÕES | N: Núcleo | G | Parcial | Planejamento de cadeia e rota revisada | Memórias, aprendizado, prioridades e escolhas em mundo natural. |
| 39. NOVO DESIGN PROFISSIONAL DOS VILLAGERS | V: Arte e cliente | N; cliente Fabric | Parcial | [0.7.0](TESTES-0.7.0.md) · 120 combinações, aceno e companhia no cliente | Avaliar armaduras, crianças, vilas naturais, packs e outros jogadores. |
| 40. NOVOS BLOCOS, ITENS, MINÉRIOS E PROSPECÇÃO | P: Mineração e golems | B | Parcial | Duas bancadas, sem prospecção demonstrada | Adicionar blocos/itens/minérios em rodada com geração e migração. |
| 41. NOVOS MOBS E CRIATURAS | E: Ecologia e vilas | N, B | Pendente | Nenhum novo mob comprovado | Validar spawn, IA, habitats e desempenho. |
| 42. PLUGINS E FERRAMENTAS — RESPONSABILIDADES | G: Governança | — | Parcial | GitHub e verificador de servidor; ver inventário | Evidência, finalidade, autorização e custo por ferramenta. |
| 43. ORDEM FINAL | G: Governança | — | Parcial | Ciclo ativo; implementação incremental | Manter matriz, checkpoint, próxima etapa e critérios sem salto. |

## Sequência das entregas

1. G + V: repetir os ensaios de pacote, abrir cliente gráfico limpo, inspecionar serraria e mesa de projetos, produzir captura real. A prévia do Work é ilustrativa, embora baseada em dados do servidor.
2. N + B: reforçar rota e persistência no mundo real; validar reinício em meio à obra, permissão, conflitos e novos ofícios por um ciclo jogável de cada vez.
3. P, A e E: expandir conteúdo em fatias pequenas, com primeiro bloco/mob funcional e legível, progressão testada e migração. Não assumir que todas as variantes do catálogo estão aprovadas.

## Inventário de ferramentas da seção 42

| Estado | Ferramenta | Evidência ou finalidade |
|---|---|---|
| Usada | GitHub | Histórico privado sincronizado e branch principal verificada. |
| Usadas | Gradle, Minecraft GameTest, Java Flight Recorder | Ver resultados por versão nos relatórios de servidor e de desempenho. |
| Consultado | Fabric Loom | POM 1.19.7 acessível; resolução completa ainda não demonstrada. |
| Consultados | Fabric Metadata, Mojang | Metadados oficiais da combinação Loader 0.20.1 e jogo 26.4.1. |
| Reservados | Consensus, Context7, Firecrawl, TinyFish, Wolfram | Pesquisa de IA, APIs e licenças, páginas interativas e balanceamento, conforme necessidade. |
| Reservados | Codex, Replit, Notion, Jam, GitHub Actions, Spark, JUnit | Implementação e revisão, protótipos, registro, reprodução, CI e perfil. As verificações Java não foram rotuladas de JUnit sem evidência. |
| Opcionais | Supabase, Railway, Vercel | Painel, documentação ou serviço auxiliar apenas se autorizado; sem dependência na versão local. |
| Reservados | Figma, Blender Bridge, Blender, Blockbench, GeckoLib, Meshy 3D, Photo2Skin | Arte e GUI na etapa de conteúdo. A prévia antiga em Blender não comprova uso do Bridge. |
| Reservados | Magnific, fal, Picsart, Canva | Referências ou guias; não iniciar render ou upload pago. |
| Reservados | Runway, Higgsfield, Topview, Topview 3D Builder, ElevenLabs, Suno | Demonstração, áudio ou protótipo 3D; não substituem o cliente real. |
| Reservados | vidIQ, YouTube by Windsor.ai | Somente com fase de divulgação e canal autorizado; sem publicar automaticamente. |

A seleção automática de Astra e Sol e a leitura de franquia não foram verificadas. Revisão profunda pendente: rotas em florestas naturais, retomada completa em cliente, custo de picos do servidor e permissões com dois jogadores reais. Não houve publicação ou gasto neste ciclo.
