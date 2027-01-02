# Documento mestre — VillageMind

## 1. Identidade e propósito
**VillageMind** é um mod de Minecraft Java/Fabric de autoria conceitual de CRIADOR_DO_PROJETO, planejado como universo social vivo e RPG imersivo. A arquitetura deve levar o comportamento de aldeões e golens além dos NPCs estáticos: pessoas e criaturas reconhecíveis, que observam, aprendem, planejam, trabalham, cooperam e mudam o mundo respeitando suas regras. A inspiração declarada inclui Minecraft, RPGs, RDR2, The Sims, RimWorld, Dwarf Fortress e a sensação de descoberta dos isekai e Shangri-La Frontier, sem copiar recursos ou código protegido. A identidade deve continuar reconhecível como Minecraft, com design original e acabamento de estúdio. Não é necessário um criador de personagem do jogador; a skin existente permanece.

### Princípios de ouro
- Resultado físico depende de interação real com o mundo, rota, alcance, visão, ferramentas, material, autoridade, inventário, custos e tempo. Nada de teleporte injustificado ou recurso gerado do nada.
- Núcleo offline determinístico ou heurístico, essencial sem API externa, serviços pagos, internet ou LLM obrigatórios.
- Preservar mundos antigos, versões e identificadores; fazer backup antes da migração. Testar servidor e cliente, não prometer compatibilidade universal.
- Autonomia graduada, com segurança, preferências, permissões, limites de memória/tempo e replanejamento; evitar comportamentos travados, genéricos ou repetitivos.
- A arte comunica função, material, peso e personalidade; preferência por formas e expressões originais, não simples recoloração. Sons de movimento coerentes com madeira, pedra, argila, metal e outros materiais. Animação vinculada a evento real, transições e contatos.
- Custo de CPU/RAM e desempenho importam; medir cenários equivalentes, não sacrificar estética ou jogabilidade só por complexidade. Nenhum gasto, crédito adicional ou publicação externa sem autorização.
- A meta de qualidade 9/10 em cada categoria é direção de excelência, não prova ou nota concedida automaticamente. Veto independente é obrigatório quando evidências não sustentarem aprovação.

## 2. Escopo integral recuperado
| Sistema | Requisitos essenciais | Estado global |
|---|---|---|
| IA cognitiva | percepção, memória episódica/semântica/social/espacial, necessidades, emoção, identidade, utilidade/GOAP/HTN/BT/BDI quando adequados, solução de problemas e adaptação | Parcialmente implementada |
| Interação física | coleta, mineração, fabricação, armazenagem, agricultura, reparo, ensino, construção e entrega reais | Parcialmente implementada |
| Sociedade | amizades, reputação, confiança, notícias/testemunhas, família, hereditariedade, educação, cultura, economia e civilização | Parcialmente implementada |
| Profissões | todas as funções e especializações originais, tarefas reais, progressão, ferramentas e uniformes distintos, especialista de máquinas e de golens independentes | Parcialmente implementada |
| Golens | Titã V2: 102 tipos, história, material, núcleo, habilidades diversas, fraquezas, custos, progresso, defesa e trabalho, UI/sons/rig completos | Parcialmente implementada |
| Magia/RPG | energia, magia, alquimia, chakra, cristais/ligas, equipamento, aventureiros, guildas, criaturas, combate fictício, progressão e exploração | Parcialmente implementada; diversos subsistemas apenas planejados |
| Engenharia | estações/receitas, máquinas próprias expansíveis e automação; Create/Mekanism opcionais, somente adaptadores verificados | Parcial; integração não demonstrada |
| Vilas e cidades | arquitetura inteligente contextual, estradas, manutenção, especialização, logística, economia e expansão coletiva | Parcial; civilização completa pendente |
| Visual | skins, raças, trajes, rig/anim/expressão, item/bloco/mob, estética original profissional | Refinamento necessário |
| Áudio/UI | sons por material/ação, partitura original, ambientes dinâmicos, interfaces profissionais e acessíveis | Parcial; trilhas completas não verificadas |
| Engenharia/QA | Fabric/Java, versionamento, segurança, persistência, regressão, desempenho, auditor independente e documentação | Parcial; base experimental |

A especificação detalhada permanece integral no acervo, com os documentos de origem e seus hashes. O mapa acima não reduz o escopo. Cada linha e subrequisito está conectado ao [catálogo funcional](25_MATRIZ_DE_RASTREABILIDADE.md) e às áreas de documentação. As 30 seções iniciais, 43 do Ultimate, 18 complementares e fichas 102 do Titã são camadas complementares; a percepção criativa mais recente prevalece nas escolhas específicas, sem apagar a anterior.

## 3. Estado de referência, verificável
**C18 Titã experimental**, Minecraft Java 26.4.1, JDK25, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, Gradle 9.8.0. Fonte ZIP SHA256 99f31808afeafbcf327de175b12ae7ccb6875ddbde64f5d7ebf8a0f0c0e2f93d. JAR SHA256 4e834d85a21c63d9029f4d7838c288bf1b53ee37ffd754e24996eb0f65da6f54. 361/361 execuções de GameTests (360 nomes distintos, restart em duas fases), quatro processos exit0. Cliente real demonstrou montagem, escudo moldável, dano parcial e reparo real da mesma criatura. Evidências em `fontes/C18/docs/equipe/ciclo18/` e acervo histórico. Arte, modelos e gravação não certificam todos os poderes. C18 não é versão estável; a última base antiga limpa anterior foi 0.14.17, que também não é produto completo.

**6 tipos com alguma jogabilidade demonstrada ao longo das versões:** ferro, cobre, neve, madeira, pedra, argila. **96 sem demonstração cliente** e **zero dos 102 V2 completos**. A matriz visual histórica C16 registrava 79 estudos expositivos e 23 que pediam refinamento; não são 79 entidades. 1.938 clipes e 2.142 critérios de aceite catalogados como planejados, não executados. As categorias #006 e #007 precisam ser distinguidas: #006 real experimental C18 com reparo, escudo e fabricação, #007 C19 protótipo servidor separado sem renderer/cliente.

### C19 e novos limites
C19 foi iniciado por pedido de refinamento anterior à consolidação. Não incorporado à C18: 
- material Argila 8/8 GREEN isolados, umidade 0–100, calor/água e variação de defesa, 8 RED por API ausente; validação cliente e regressão integrada pendentes;
- visual Argila V1/V2: experimentos de forma, UV e poses; auditoria vetou visual por defeitos de sobreposição/z-fighting e identidade insuficiente. Não libera esse visual;
- Terracota #007: 13/13 GameTests Green isolados, reposição orientada de mosaico com recurso real; sem renderer, cliente ou comprovante definitivo de comando, não jogável/liberado;
- rota: protótipo focal para autoria concorrente bloqueia um escritor, mas testes físicos continuaram falhando; VETO, manter C18 intacto.
A partir do pedido de consolidação, não foram iniciadas novas alterações de código. O material experimental está preservado para retomar depois de autorização de desenvolvimento.

## 4. Direção estratégica
1. Preservar o acervo e congelar fontes evidenciadas. Reproduzir build/teste pelo entry point real e registrar hash.
2. Resolver P0 navegação de obra natural: conflitos entre o Brain e trabalho; segurança de perigo prevalece, sem apagar arbitrariamente metas alheias. Conservar 12 toras equivalentes/48 tábuas e completar casa. Em paralelo, qualidade central de IA de aldeões.
3. Evoluir cada golem como personagem, por família, executando pesquisa → mecânica → rig/animação → som → QA → cliente real; evitar adicionar 96 entidades vazias. No #006, corrigir forma e acabamento e validar material integrado quando autorizado; no #007, completar integração e visual originais de mosaico cerâmico.
4. Expandir profissões/estações, inteligência física, ecologia, sociedade, máquinas e sistemas RPG por fatias verticais testáveis. Cuidado com coexistência de mundos e servidores.
5. Completar auditoria de arte/áudio, testes de desempenho, compatibilidade Create/Mekanism opcional e comportamento emergente. Nunca declarar 100% concluído sem critérios.

## 5. Modelo de governança
Sete funções especializadas, coordenação com auditoria independente que pode reprovar diretor, equipe compartilha biblioteca, não faz trabalho conflitante e registra todas as decisões. Pesquisa antecede produção e vai primeiro à auditoria. Paralelizar quando houver agentes reais; não fingir autonomia. Astra 6.3 é preferido para revisão/refino quando suportado; tentativas Codex/ChatGPT C16 e C18 foram rejeitadas, então modelo não utilizado. Não afirmar acesso à franquia. As etapas atuais preservam o fluxo sem compra de créditos.

## 6. Método permanente
Registrar pedido original/data/origem, requisito/ID, sistema impactado, dependências, estado, artefato e hash, teste reproduzível, evidência e decisão QA. Atualizar a matriz sem apagar versões; reter propostas e vetos. Fonte autorizada central desejada é GitHub, porém main privada bl366976-del/VillageMind observada em 0.7.0, commit efc6d39f8d4c03ada2844c3fe64ee6ea0857df1f. Nenhum push recente autorizado/executado. A Library e os ZIPs versionados são os checkpoints reais; voltar ao GitHub requer identidade e acesso de escrita confirmados. Sem force push, merge automático ou publicação indevida.
