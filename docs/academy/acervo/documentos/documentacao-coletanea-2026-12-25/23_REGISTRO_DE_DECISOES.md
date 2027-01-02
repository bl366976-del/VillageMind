# 23 · Registro de decisões (ADR e produto)
Decisões documentadas em retrospectiva, não autorizações adicionais. Cada linha registra contexto, decisão, consequência e gatilho de revisão. 
| ID / data | Decisão / motivo | Consequência, dependência e revisão |
|---|---|---|
| D001 01–02/12 | Começar nos villagers, aumentar escopo deliberadamente; NPCs devem agir no mundo como pessoas | Não substituir todos os mobs vanilla indiscriminadamente; o escopo cresceu em pedidos posteriores, distinguir mod próprio e entidade nativa |
| D002 19/12 | GitHub central, preservar original | Repositório privado bl366976-del/VillageMind, main observada em efc6d39f8d4c03ada2844c3fe64ee6ea0857df1f, 0.7.0. Estado atual C18 local/Library; push não comprovado/autorizado no contexto do conector |
| D003 19/12 | MC 26.4.1 / JDK 25 / Fabric Loader 0.20.1 / API 0.169.5+26.4.1 (base atual) | Legado 1.21.11 não automaticamente suportado; confirmar lock/gradle, ensaios clientes/servidor e migração |
| D004 19/12 | Astra 6.3 para deep review/otimização, Sol Instant/normal para implementação e documentação conforme disponibilidade | A API Codex com conta ChatGPT recusou a seleção de modelo Astra. Não é prova de franquia esgotada. Só afirmar uso quando ferramenta o confirmar; nenhum gasto para desbloquear |
| D005 19/12–24/12 | IA essencial offline, sensores/Brain/job route, Utility + HTN curtos, limites por tick | LLM e RL opcionais/experimentais. Necessitam avaliação de custo e privacidade; não substituir execução física com texto |
| D006 22/12 | Create e Mekanism opt-in, operação base sem mod adicional | Detectar dependência presente e falhar de modo seguro; nunca impor ambos como necessários |
| D007 23–24/12 | Reformular roupas/animações, identidade por função/material, construção variada | QA verifica silhuetas legíveis, expressões, modelos não clonados, transições e gameplay. Propostas rejeitadas permanecem evidências |
| D008 24/12 | Golem pedra não é sorter de cobre; extrai pedra, transporta, colabora com pedreiro e repara | Implementação parcial e limitada a tarefas marcadas/autorizadas; avaliar autonomia e logística futura, não confundir tarefa de baú/cobre |
| D009 24/12 | Golem de madeira inspirado em lógica material do Pale Garden, não copiar entidade | Diferenciar silhueta, rostos, texturas, função e movimento; confirmar originalidade/lincenças |
| D010 24/12 | Baú mágico 108×250, itens reais e proteção contra duplicação | Todos os golens devem equipar no alvo; implementação parcial específica necessita teste por entidade, falhas e persistência |
| D011 24/12 | 6→7→8 especialidades no histórico; no protocolo novo, exatamente 7 papéis | P&D informa QA primeiro; crítica independente é função indispensável; não fabricar agentes autônomos não disponíveis |
| D012 24/12 | Excelência em todo o mod e inspiração RPG/stúdio sem cópia | Não liberar só por imagens; avaliações 0–10 com evidência e objetivo >=9; pesquisa e teste em cliente/servidor |
| D013 24/12 | Retomar/reciclar componentes, reescrever do zero com Astra quando realmente disponível | Manter backup e APIs/saves, não remover silenciosamente. A regra mais recente é não editar código na consolidação |
| D014 25/12 | HeavyFX proporcional, marca mais profunda e câmera suave configurável | Efeito visual temporário, não alterar bloco/terrain. Testes movimento/superfície/acessibilidade e opção off |
| D015 25/12 | Titã V2 é especificação de 102 e não certificado de implementação | Catálogo 102 fichas; C18: 6 tipos parcialmente demonstrados, 96 sem gameplay, nenhum completo |
| D016 24–25/12 | Reprovação de rota forest_to_house/hand-off: preservar candidato isolado | C13 falhou; C17/C18 rota VETO, autor identificado em instrumentação VillageBoundRandomStroll, mas correção isolada não promovida. Exigir controlo RED/GREEN, autoridade de Brain WALK_TARGET, ledger e regressão; nada de teleporte/timeout artificial |
| D017 25/12 | C18 argila: criação 1 núcleo+4 clay, escudo parcial e reparo com argila real | C18 comprovado dentro da fatia; pode proteger e reparar onde permitido, não afirmar sistema completo de golem #006 |
| D018 25/12 | Refinar C18 criticado como simples | C19 inicia laboratório de aparência/material/rota/áudio/terracota; suspender mudanças de código durante consolidação atual até autorização |
| D019 25/12 22h06 | Consolidar toda a memória com rastreabilidade e versionamento protegido | Não modificar código; preservar dados e lacunas, reavaliar protocolos com fonte, relatório de estado e ZIP |
| D020 Permanente | Sem compras, créditos, assinaturas e telemetria externa não autorizada | Plugins apenas necessários e permitidos, aprendizado local padrão; proteger arquivos, dados e privacidade. 
