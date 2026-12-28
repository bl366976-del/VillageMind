# VillageMind Cognitive Engine (VCE) — primeira entrega incremental
Base de execução: C81.3, SHA-256 6a4ae24f07be302a8c620e533405c56652f170608c7fccc75341e81d655c9829. Minecraft Java 26.4.1 / Fabric Loader 0.20.1 / API 0.169.5+26.4.1 / Java 25. O documento mestre enviado pelo usuário é a direção de longo prazo, não uma lista de funcionalidades já prontas.

## Pesquisa aplicada (fontes primárias)
- Jeff Orkin, [GOAP e representação simbólica](https://cdn.aaai.org/Workshops/2004/WS-04-04/WS04-04-006.pdf), [arquitetura de F.E.A.R.](https://www.gdcvault.com/play/1013282/Three-States-and-a) e [custo de execução de NPCs](https://ocs.aaai.org/Library/AIIDE/2005/aiide05-018.php): separar seleção de objetivos de execução física com pré-condições reais.
- Park et al., [Generative Agents](https://arxiv.org/abs/2304.03442): recuperação de episódios por relevância, importância e recência. VCE implementa memória de evidências limitada e decaimento, não LLM.
- Wang et al., [Voyager](https://arxiv.org/abs/2305.16291): conservar conhecimento somente com feedback verificável. VCE registra desfecho real de ações cadastradas; não executa código gerado.
- Colledanchise et al., [Reactive Planning and Behavior Trees](https://arxiv.org/abs/1611.00230): revalidar ações quando pré-condições mudam. Manter a execução existente, sem presumir que uma observação histórica autoriza ação atual.
- Mark/Lewis, [Utility AI em grande escala](https://www.gdcvault.com/play/1021848): combinar fatores contextuais de modo modular; cada espécie ganha adaptador específico.
- [Adaptive agent level of detail](https://cdn.aaai.org/ojs/5219/5219-52-8317-1-10-20190920.pdf): gerenciar orçamento e evitar inconsistências na troca de fidelidade. C82 usa os orçamentos/cadências dos adaptadores; não implementa simulação distante completa.
- [Mineflayer oficial](https://github.com/prismarinejs/mineflayer): operações verificáveis no Minecraft; não é uma dependência Java server.
- [Dwarf Fortress, Tarn Adams](https://www.gameaipro.com/GameAIPro2/GameAIPro2_Chapter41_Simulation_Principles_from_Dwarf_Fortress.pdf), [RimWorld, GDC](https://gdcvault.com/play/1024232/-RimWorld-Contrarian-Ridiculous-and), [Kenshi, site do criador](https://lofigames.com/about/faq/): histórias emergentes pelas regras e diferenças entre agentes. [Rockstar Wildlife](https://www.rockstargames.com/newswire/article/51974aa3a8k847/Wildlife-in-Red-Dead-Redemption-2) e [EA autonomia](https://www.ea.com/games/the-sims/the-sims-4/news/update-3-17-2026) inspiram capacidades específicas e seleção contextual; não são reprodução de código proprietário.

## Direção técnica
1. Não substituir as Brain/Goal/Navigation existentes. A camada VCE compartilha evidência, tempo, posição observada, origem, confiança e experiência de ação; decisões específicas continuam nos adaptadores.
2. Persistência nativa por entidade, dados bounded, validação/migração conservadora; somente servidor e chunks existentes, sem APIs externas.
3. Percepção reporta o que foi observado; relato não equivale a certeza nem autorização de atacar. Aprendizado não inventa material, estoque, caminho, alvo, permissão ou resultado.
4. Teste RED/GREEN quando viável, execução real no servidor, regressão anterior, validação de origem, limites, save/load e espécie. Não declarar civilização emergente completa até testá-la em cenário autônomo.

## Matriz de implantação (revisar com resultados)
As 30 seções do Prompt Mestre são a direção contínua. Esta entrega concentra as seções 3-5 (núcleo híbrido, percepção e memória), 7-10 (insumo emocional e social, autocorreção/experiência), 18-20 (adaptadores de criaturas), 25-27 (orçamentos existentes, inspector e testes). Não é a implementação integral de todos os estágios cognitivos, todos os mobs ou todos os objetivos de longo prazo. Ações reais de profissões/rotinas já existentes são preservadas, mas não declaradas novamente sem testes.

Próximos lotes: aprendizagem procedural com resultado de trabalho/rota real e alternativa, transmissão social seletiva entre moradores, personalidades/educação e emoções persistentes, logística comunitária e alocação de trabalho, economia/tecnologia, navegação e assentamentos, mobs vanilla e mágicos especializados, Pip/Regente Solar, narrativa emergente, simulação LOD reconciliada, cenário populacional e escalabilidade (10,50,100,250,500,1000 entidades).
