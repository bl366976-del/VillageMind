# 20 — Roadmap executivo, por gates e evidências

**VillageMind / Projeto Titã — consolidação C19.** Ordem de prioridade, não cronograma com datas prometidas. Não existe previsão objetiva de porcentagem global; cada fase depende de aprovação documentada. O mod final desejado excede em muito o atual núcleo funcional. Preservar versões e trabalhos rejeitados, usar o melhor material anterior quando houver autorização e validação.

## Situação de partida
- 0.14.17/C17 é a referência limpa registrada. C18/0.14.18 é candidata experimental, não release estável: regressão forest_to_house não resolvida, embora tenham sido adicionadas fatias validadas localmente. Não atribuir contagem global a C19 sem sua suíte final.
- C19 route experimental: 1/1 focal GREEN contra RED explícito, 0/2 fluxo físico de floresta à construção e 12 equivalentes de madeira conservados em cada teste; **VETO de integração**. Evidência encontra janelas entre recolha/golpe e na serraria. Não tratar a correção focal como geral.
- Catálogo Titã: 102 estudos editáveis, 73 aceitos exclusivamente para exposição/29 para refinamento, nenhum dos novos 102 redesigns certificados jogáveis e finais. O catálogo não equivale a 102 entidades registradas. Os pilotos reais e mecânicas devem ser inventariados por função efetivamente comprovada. 
- C19 demais laboratórios candidatos são independentes; verificar relatórios de QA atuais, não presumir que arte, argila, terracota, áudio, metal ou integração tenham sido aprovados só por existir arquivo.
- Sem recursos pagos, sem falsa declaração de uso de GPT-6.3 Astra quando indisponível. GitHub é central desejado, acesso/escrita a validar; preservar Library, códigos, hashes, fontes e backups sem contornar permissões.

## P0 — Corrigir fundação, regressão e preservação
| Trabalho | Resultado exigido e gate | Dependência / agente |
|---|---|---|
| Consolidar fontes, versões, prompts, catálogo, changelog e inventário | Documento pesquisável, referências e hashes, instalar reprodução do release, sem ocultar falhas | Diretor/P&D, já em execução documental |
| Resolver navegação na ordem de carpintaria | Reproduzir C18 e capturar escritores reais de WALK_TARGET/PATH. Tratar recolha estacionária, serraria e entrega/obra por autorização e leases curtos; não apagar caminho alheio, não teletransportar, preservar emergência/sono/rotas legítimas. Focais RED/GREEN, ≥2 replicações físicas, revisão independente, suíte completa, saldo e prazo exatos | Engenharia/QA/P&D, C19 tentativa **reprovada** |
| Robustez de execução | Morte, perigo, owner/revogação, ausência de path, chunks, reentrada/restart, estoque cheio; preservar mundos e saldo, zero efeito indevido | Engenharia/QA |
| Ambiente/Teste contínuo | Build real no target, testes unitários e Fabric GameTests, cliente real separado, logs XML/hash e relatório de execução. Retestar o último baseline sem mudanças | Engenharia/QA |
| Promover candidato | Nenhuma falha bloqueante, review independente, regressão completa, fonte+jar+notas; backup C17/C18 e ZIP | Diretor, depende dos gates acima |

## P1 — NPCs que trabalham e pensam como pessoas
- Refatorar de forma incremental o núcleo existente, com percepção/fatos, Utility explicável, intenções persistentes, HTN curta e execução nativa. Hard guards precedem scores. Comportamento contextual frente a perigo, necessidade, rotina, relacionamento, iniciativa e trabalho. Não impor LLM externo ou escrever ações geradas arbitrariamente.
- Memória compacta, fatos/rumores/testemunhas, aprendizagem por resultados reais, reputação, relação familiar, personalidade, humor, filho com características dos pais e transmissão de conhecimento. Progressão de profissão, mestres/aprendizes, cooperação, economia real e prontidão de serviços.
- Diálogo natural PT-BR contextual, ofício e memória, comandos de quantidade, negociar, sugerir solução e explicar bloqueios. Validação de linguagem offline e opção explícita de plugins/LLMs quando autorizados; não capturar dados privados nem transmitir telemetria automaticamente. Aprendizado no mundo deve funcionar offline; feedback externo depende de consentimento, minimização, transparência e mecanismo de retirada.
- Testes: distinguir perfis, mudar prioridades sob necessidade/danger, lembrar após restart, retomar ordem, respeitar dono, não gerar recurso espontâneo, agir em contato físico, transições sem loop repetitivo. Auditoria de NPC em cliente e benchmarks com centenas de entidades antes de avanço amplo.

## P2 — Trabalho cooperativo, arquitetura e economia de civilização
1. Completar contratos de coleta/armazenagem/entrega (quantidade exata, falta declarada), ferramentas adequadas, crafting e receitas, agricultura/animais, mineração/prospecção e proteção do terreno.
2. Construção por avaliação real de declive, fundação, acesso, recurso, orientação, estética e expansão. Tipologias autorais diversas, alterações adaptadas ao terreno e objetivos, interiores/detalhes, divisão de etapas e manutenção. Pedreiros/arquitetos/engenheiros não replicam a mesma caixa padrão.
3. Economia com estoque físico, trade, valor dependente de oferta/demanda e autorização; cooperação de aldeões, golens e especialidades, transporte e contratos, aldeia/bairro/cidade com decisões locais bounded.
4. Profissões restantes: medicina/veterinária/cuidados, cozinheiro/alquimista/farmacêutico, forja, pesquisadores, criadores de máquinas e golens, especialistas, guildas/aventureiros. Recursos e receitas devem ser validados individualmente.
**Gate:** cada tarefa demonstrada em mundo real, antes/depois e dados de material, rotas, permissões, owner, prazo; falhas/replanejamento; saldo e persistência; UX inteligível, desempenho medido. Não declarar sociedade completa por uma profissão.

## P3 — Pilotos de golem de qualidade estúdio
Prioridade pilotos existentes e suas funções específicas antes de multiplicar IDs.
- Ferro/cobre/neve: preservar papéis e mecânicas vanilla sem clones; visual original, articulações, expressões, sons coerentes, transições, verificação de comportamento nativo.
- Madeira 004: referência floresta pálida como linguagem de casca, não copiar Creaking; corpo vegetal, cerne, raízes e movimento natural. Colheita/replantio física e contato convincente, ampliar somente com estoque/reflorestamento autorizados.
- Pedra 005: trabalhador de construção/mineração/coleta e reparo com recursos reais, não mero triador de baú do cobre. Função de apoio aos pedreiros, coleta quantificada em área segura longe da cidade, reparo observado/conferido de blocos autorizados. Distinguir reparo de célula marcado já testado de reparo urbanístico autônomo ainda pendente. Transporte, peso evidente e design mineral assimétrico com expressão entalhada.
- Argila 006: restaurador/escultor, escudo/remodelação, água/calor, fragilidades e recuperação coerentes. Avaliar cada candidato C18/C19 estritamente; modelagem sem aceite visual e escopo não implementado não contam.
- Baú mágico equipável: 108 slots (dobro do baú duplo de 54) e 250 por slot desejados. Criar armazenamento custom versionado, evitar alterar limite vanilla global, testar UI/rede/transferência/extração, owner, cancelamento, morte, reload, anti-dupe, compatibilidade. Não dizer já implementado. Limites de peso, acessibilidade e desempenho a calibrar.
- Pegadas dos pesados, profundidade perceptível sem quebrar terreno por padrão e câmera ligeira com controle/desativação, distância/impacto limitado. Preservar acessibilidade, performance e terreno; validar como visual/efeito ligado a contato real, não dano de mundo.
**Gate por piloto:** lore/pesquisa e silhueta distinta, arte original, atlas/UV/fontes, rig e hitbox coerentes, poses/idle/locomoção/virar/trabalhar/cancelar/dano, ação física, expressão, sons de materiais e contatos, testes de cliente/servidor/restart/bench, revisão independente e aceite estético de Nick.

## P4 — Todos os 102 perfis, famílias e criaturas
Lotes de 3–5 por função/material, sem esquecer nenhuma ID. Utilizar lista Titã V2 como referência de materiais, história, recursos, funções, combos, limites, animações, ganhos/fragilidades e UI. Levar pesquisa para QA e jogadores exigentes antes de artistas, modeladores e engenheiro para cada lote. Criar bibliotecas reutilizáveis de capacidades/rigs sem repetir anatomia/visual/ação; evitar 102 loops independentes.
- Primeiro cobertura de modelos e textura/rig aprovados, depois ações e especialidades completas por lote; revisar 29 reprovados do catálogo e submeter também as 73 apresentações a gates reais.
- Bloqueantes: identidades genericamente repetidas, ação falsa, clip persistente, som incoerente, ganhos sem custo, duplicação, quebra de mundo, baixa legibilidade, regressão grave.
- Ampliar restante de mobs/espécies, skins/trajes/profissões, objetos e blocos com o mesmo padrão de excelência. Não declarar revisão global só porque golens foram trabalhados.

## P5 — Indústria, RPG, mundo e conteúdo
- Núcleo de máquinas próprias modulares, estações, energia/transmissão, automação, armazenamento, funções de especialistas, interfaces e sinais claros. Não prometer quantidade ilimitada literal; design extensível via dados e receitas testadas.
- Adaptação opcional Create e Mekanism: identificar mod apenas se presente, separar adaptador e core, conferir versões/APIs/uso de máquina/compatibilidade, validar com e sem cada mod. Sem dependência obrigatória.
- Minérios, ferramentas, armas/equipamentos fictícios, ligas, metalurgia, gemas, alquimia/magia/chakra, progressão e criaturas: regras originais, custo/risco/raridade/efeitos coerentes, dados e testes individuais. Priorizar utilidade, evitar sistemas inflados/recursos do nada.
- Música original, som ambiental por vila/bioma, som de material e ação, GUI e tutorial in-game/coerente visualmente. Reutilizar apenas materiais autorizados, geração musical original por ferramenta disponível conforme política; não copiar nem gastar créditos.
**Gate:** receitas, recursos reais, balanceamento, custo de CPU/RAM, compatibilidade mundo existente e servidores; gameplay e conteúdo demonstrados em cliente real, autorizações antes de qualquer publicação.

## P6 — Performance, acessibilidade e lançamento
- Perfil servidor 0/25/100/200 aldeões e golens, idle/trabalho/obstáculo/multiagente; ≥3 reps, warmup≥2min, medição≥3min e hardware/seed/versão equivalente. p50/p95/p99/max MSPT, TPS, CPU/heap/JFR, latência e throughput; cliente FPS/frame time/render/memória/rede separados. Sem afirmar meta atingida antes de medir.
- AI LOD e cache/eventos/ticks distribuídos; orçamento e replanejamento limitados, emergência prioritária, distantes descarregados sem trabalho mutável, transporte ativo persistente. Não reduzir a capacidade real para esconder falha.
- Teste de mundos antigos/backup, servidor dedicado e multiplayer, proteção/claims, idiomas, configurações de acessibilidade e rollback. Arte/sons e mix com teste de uso. 
- Release somente após gates técnicos, revisão independente e aceite de qualidade. Distribuição privada ao Nick, artefatos fontes + JAR + evidências + changelog; não publicar/contratar serviço sem autorização adequada.

## Sequência contínua e progresso verificável
Analisar → investigar → propor → experimentar isoladamente → implementar → validar RED/GREEN → testar fisicamente/cliente/servidor → auditar → corrigir → regressão → documentar/arquivar → versionar → fase seguinte. 
A meta de 9/10 em cada categoria de qualidade é critério de direção, não nota garantida. Usar matriz por funcionalidade: planejada / em desenvolvimento / protótipo / teste localizado / integração reprovada / revisada / aprovada / release. Teste aprovado vale apenas para o escopo real. Registrar caminho/arquivo, versão, hash, fixture, reproduções, resultados, pendências, próxima ação e agente. Quando Astra 6.3 realmente suportado, revisar arquitetura/código/arte/otimização; quando indisponível, normal pode continuar tarefas verificáveis com revisão futura. Nunca afirmar franquia ou modelo sem evidência e nunca gerar custo extra sem autorização.
