# Academia VillageMind — Manual técnico de formação e fiscalização

**Edição 1 • 02/01/2027.** Pesquisa orientada a desenvolvimento de jogos, mods Fabric Java e práticas públicas de estúdios, com prioridade em arte, modelos, texturas, animações e glitches de articulações. Sete capítulos de pesquisa, 120 URLs externas distintas e 4 referências internas ao projeto no corpo inicial; referências de indústria, documentação, ciência e repositórios dos criadores. Todas as recomendações de treinamento são propostas aplicáveis ao VillageMind, não certificações de Mojang, Riot ou outro estúdio. Links de ferramentas/documentos com versões diferentes ensinam fundamentos; verifique APIs e licenças exatas antes de implementar. Não reproduzimos apostilas, código de terceiros, assets ou músicas protegidas.

## Por que a academia existe
O projeto requer identidade de Minecraft, criaturas realmente vivas, modelos diferenciados, fluidez, texturas impecáveis e execução comprovada. É inaceitável substituir a arte aprovada por recolors ou modelos antigos, confundir vídeo de estúdio com jogo, perder fontes temporárias ou promover regressões. A aprendizagem aqui é recuperação de conhecimento, ensino entre agentes, exercícios, verificação e revisão. Não representa treinamento permanente dos pesos de um modelo nem promessa de que a leitura substitui anos de prática. Expertise é demonstrada por artefatos e provas, nunca por confiança do agente.

## Mapa de estudos
| Área | Leitura obrigatória | Exercício prioritário |
|---|---|---|
| Programação/Fabric | [01 Engenharia](01-engenharia.md), [07 QA](07-qa-performance.md) | Build reproduzível, teste save/multiplayer, recurso e item no JAR. |
| IA | [02 IA/NPCs](02-ia-npcs.md), [07 QA](07-qa-performance.md) | Tarefas físicas, percepção local, reserva e interrupções. |
| Direção de arte | [03 Arte](03-direcao-de-arte.md), [04 Animação](04-animacao-e-vfx.md), [05 Glitches](05-diagnostico-articulacoes.md) | Silhueta, 6 swatches 16×16, textura/UV/checker e comparação nativa. |
| Modelagem, rig, animação | [03 Arte](03-direcao-de-arte.md), [04 Animação](04-animacao-e-vfx.md), [05 Glitches](05-diagnostico-articulacoes.md) | Mini-rig, joints, transições, pé plantado, sockets, OBB/SAT, RED/GREEN. |
| Som, composição, VFX, roteiro | [04 Animação](04-animacao-e-vfx.md), [06 Produção áudio/design](06-producao-audio-design.md) | Cue sem duplicação, performance musical original e sincronização. |
| Auditoria/otimização | Todos aplicáveis, [07 QA](07-qa-performance.md) | Revisão adversarial, matriz de requisitos, replay, nativo e ABBA. |
| Direção | Todos | Coordenar dependências, escopo, status, aceite, persistência. |

## Regra de aprendizado em cada tarefa
1. Ler **AGENTS.md da main, esta academia na revisão apontada e os capítulos aplicáveis**; recuperar último candidato íntegro e feedback do criador. Identificar versão, paths, licença, restrições (serviços gratuitos, sem gastos, não misturar Minecraft Java e Bedrock).
2. Converter conhecimento em decisão: antes de criar novo módulo, fornecer 3 ou mais princípios relevantes com fonte, especificação da aplicação, risco, hipótese mensurável e maneira de refutar. Não copiar tutorial sem adaptar. Identificar desconhecidos e consultar fonte primária, não inventar.
3. Teach-back entre especialistas: artista entrega model sheet, mapa UV e pivôs; animador responde com clips/pontos de contato; programador confirma estados e APIs; áudio entrega IDs e relógio; auditor propõe caso negativo, prova e limite. Uma revisão de outro agente deve explicar a causa concreta e o teste que comprova a correção. Se a equipe estiver menor, registrar papéis realmente exercidos e revisão independente quando viável.
4. Praticar no laboratório isolado antes de alterar produção (RED→GREEN). Validar escalas, textura, articulações e comportamento em jogo real, recuperar/retomar sem regressão. Não dizer que aprendeu ou concluiu apenas por ter lido.
5. Cada módulo é salvo, versionado e reaberto no GitHub antes de tarefa longa/sessão arriscada. JAR fontes editáveis, modelos, texturas, animações, recursos, provas e checklist; build intermediário pode ser descartado apenas se reproduzível. Merge estável e gastos não autorizados ficam proibidos.
6. Promover apenas após gates técnicos e artísticos. O criador aprova gosto e identidade; o auditor pode vetar. Se faltar qualquer evidência, classificar estudo, protótipo, compilado, testado em servidor, validado em cliente ou aprovado; jamais confundir categorias.
7. Atualizar academia quando falha real ou nova técnica verificada justificar; registrar fonte/data, exemplo RED/GREEN, limitações, revisão por outro especialista. Sem assédio de avisos; informar progresso real.
## Entrega por fase e prova
- G0 requisitos/identidade/versionamento; G1 graybox e comportamento físico; G2 geometria+UV+rig/curvas com laboratório; G3 áudio/VFX/eventos e item visual; G4 GameTest nativo, cliente, save/reload/multiplayer, regressão e profiling; G5 publicação recuperável e comparação exata. Arte e mecânica não esperam pela perfeição de apresentação para fazer checkpoint.
- Evidência: E0 conceito; E1 estudo editável que abre; E2 export/runtime e build; E3 testes servidor; E4 captura cliente do JAR exact; E5 verificação independente, readback e aprovação artística quando exigida. E1 nunca equivale a E4.
- Rubrica artística em capítulo 03, glitches em 05, QA em 07. Reprovar qualquer textura/rig ausente, joelho/mão com salto ou clipping crítico, mudança visual não autorizada, resultado falso/incompleto, regressão séria, IP duvidosa ou arquivo temporário único.
- Estudo de caso histórico: a correção do salto de rotação do Regente (C104) não resolveu automaticamente todo contato braço/arma. Um teste isolado com modelo de estúdio não prova física do jogo. O índice de POI (C105) teve ganho local mas foi vetado no benchmark final. Não repetir soluções vetadas sem hipótese nova; preservar trabalho aprovado.
## Aplicação imediata
Prioridade transversal: antes de produzir outro lote de criaturas, identificar revisão em que glitch ocorre, reproduzir com a sequência/estado, medir pivôs e transições e validar caso por caso (capítulo 05). Não afirme que os problemas atuais estão corrigidos por leitura. Para Élyon, use conceito aprovado, verificar item alaúde, articulações de dedos/joelhos, mapeamento de notas e estados físicos; não duplicar trabalho externo em andamento. Em updates novos preservar todas as criaturas e sistemas já aprovados. 
[Modelo de relatório/exame](08-ficha-de-treinamento.md).

## Segunda tranche: formação avançada

A segunda etapa estende a academia a 15 capítulos e 232 links externos distintos. Consulte o [índice da formação avançada](avancado/00-INDICE.md) e os novos [laboratórios](laboratorios/ADVANCED-README.md). O roteiro de papéis acima continua obrigatório, complementado pelas leituras avançadas por especialidade. Os estudos e 10 grupos de verificações matemáticas isoladas não substituem teste nativo do mod.

## Programa de Formação Artística e Audiovisual AAA

A solicitação posterior do criador acrescentou nove departamentos e matriz de 19 seções. Consulte o [Programa AAA](aaa/00-LEIA-PRIMEIRO.md), a [matriz mestre](aaa/01-MATRIZ-PROGRAMA.md), as [fichas de biblioteca](aaa/biblioteca-registro.json), a [política de ferramentas](aaa/ferramentas.md) e os [laboratórios](aaa/laboratorios/README.md). O programa complementa todos os capítulos anteriores: leitura obrigatória conforme papel, estudo aplicado, autor não aprova o próprio trabalho. Laboratórios quantitativos isolados só provam propriedades didáticas, não o Minecraft real. O conjunto agora tem aproximadamente 20.805 palavras nos capítulos de pesquisa e documentação AAA (excluindo fichas auxiliares) e 352 links externos distintos pelos documentos, considerando os dois programas; não alegar leitura integral de cada fonte. Nenhuma publicação de produção sem autorização correspondente.

## Patrimônio intelectual histórico

Consulte o [Acervo histórico da Academy](acervo/LEIA-ME.md) antes de iniciar trabalho que retome estudos, bugs, personagens ou decisões anteriores. O acervo preserva snapshots públicos por commit, documentação original segura autorizada pelo criador, variantes/erros, índice por especialidade, lacunas explícitas e estudos novos reconstruídos. O [protocolo do acervo](acervo/04-LACUNAS-E-PROTOCOLO.md) exige registrar fonte, data, decisões, evidência, revisões e readback, sem apagar ou sobrescrever versões. Não publicar conversas privadas, links de acesso, inventário privado ou gravações protegidas. Use o branch de conhecimento como documentação, não como base Minecraft.
